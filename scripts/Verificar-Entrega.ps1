[CmdletBinding()]
param()

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'Utilitarios.ps1')
$raiz = Split-Path $PSScriptRoot -Parent
$evidencias = Join-Path $raiz 'docs\evidencias'
$temporarios = Join-Path $raiz 'java\target\verificacao-final'
[IO.Directory]::CreateDirectory($evidencias) | Out-Null
[IO.Directory]::CreateDirectory($temporarios) | Out-Null
$config = Read-ProjectConfig
if (-not $env:JAVA_HOME) { throw 'Configure JAVA_HOME para um JDK 21.' }
function Etapa([string]$nome) {
    [IO.File]::WriteAllText((Join-Path $temporarios 'etapa.txt'), $nome, (New-Object Text.UTF8Encoding($false)))
    Write-Output $nome
}
Push-Location -LiteralPath $raiz
try {
    Etapa 'Conferindo o PostgreSQL local e construindo o JAR com os testes unitarios.'
    & (Join-Path $PSScriptRoot 'Iniciar-Banco.ps1')
    Invoke-Postgres -Config $config -Argumentos @('-c','SELECT current_database(), version();') | Out-File (Join-Path $evidencias 'postgresql-local.txt') -Encoding utf8
    Push-Location -LiteralPath (Join-Path $raiz 'java')
    try {
        Invoke-NativeCommand '.\mvnw.cmd' @('verify') *> (Join-Path $temporarios 'maven-verify.log')
        if ($LASTEXITCODE -ne 0) { throw 'A construcao falhou; confira maven-verify.log.' }
    } finally { Pop-Location }

    Etapa 'Gerando backup e restaurando em um banco de teste separado.'
    & (Join-Path $PSScriptRoot 'Backup-Restore.ps1') -ResultadoJson (Join-Path $evidencias 'backup-restore.json') *> (Join-Path $temporarios 'backup-restore.log')
    $backup = Get-Content -Raw -Encoding UTF8 (Join-Path $evidencias 'backup-restore.json') | ConvertFrom-Json
    $bancoTeste = $backup.bancoRestaurado
    if ($bancoTeste -notmatch '^controltrip_restore_[a-zA-Z0-9_]+$') { throw 'Nome do banco de teste inesperado.' }
    Etapa 'Conferindo procedures, gatilhos e papeis no banco restaurado.'
    Invoke-Postgres -Config $config -Banco $bancoTeste -Argumentos @('-f',(Join-Path $raiz 'sql\verificar-mvp.sql')) *> (Join-Path $evidencias 'aceite-sql.log')

    $env:CONTROLTRIP_INTEGRACAO = 'true'
    $env:CONTROLTRIP_TEST_DB_URL = "jdbc:postgresql://127.0.0.1:$($config['POSTGRES_PORT'])/$bancoTeste"
    $env:CONTROLTRIP_TEST_ADMIN_USER = $config['POSTGRES_USER']
    $env:CONTROLTRIP_TEST_ADMIN_PASSWORD = $config['POSTGRES_PASSWORD']
    $env:SPRING_DATASOURCE_PASSWORD = $config['SPRING_DATASOURCE_PASSWORD']
    $env:CONTROLTRIP_TEST_AUDITOR_PASSWORD = $config['AUDITOR_PASSWORD']
    Etapa 'Executando o aceite HTTP do JAR, reinicio, CSV e logins reais.'
    Push-Location -LiteralPath (Join-Path $raiz 'java')
    try {
        Invoke-NativeCommand '.\mvnw.cmd' @('-Dtest=MvpIntegracaoIT','test') *> (Join-Path $temporarios 'maven-integracao.log')
        if ($LASTEXITCODE -ne 0) { throw 'O aceite de integracao falhou; confira maven-integracao.log.' }
        Etapa 'Gerando a documentacao JavaDoc.'
        $pastaJavadoc = Join-Path ([IO.Path]::GetTempPath()) ('controltrip-javadoc-' + [guid]::NewGuid().ToString('N'))
        Invoke-NativeCommand '.\mvnw.cmd' @('org.apache.maven.plugins:maven-javadoc-plugin:3.12.0:javadoc', "-Djavadoc.output.directory=$pastaJavadoc") *> (Join-Path $temporarios 'javadoc.log')
        if ($LASTEXITCODE -ne 0) { throw 'A geracao JavaDoc falhou; confira javadoc.log.' }
        $destinoJavadoc = Join-Path $raiz 'java\target\reports\apidocs'
        [IO.Directory]::CreateDirectory($destinoJavadoc) | Out-Null
        Copy-Item -Path (Join-Path $pastaJavadoc 'apidocs\*') -Destination $destinoJavadoc -Recurse -Force
    } finally { Pop-Location }
    Copy-Item -Path (Join-Path $raiz 'java\target\surefire-reports\TEST-*.xml') -Destination $evidencias -Force
    Etapa 'Verificacao concluida. Os resultados estao em docs/evidencias.'
} catch {
    [IO.File]::WriteAllText((Join-Path $temporarios 'falha.txt'), $_.Exception.Message, (New-Object Text.UTF8Encoding($false)))
    throw
} finally {
    $env:CONTROLTRIP_TEST_ADMIN_PASSWORD = $null
    $env:CONTROLTRIP_TEST_AUDITOR_PASSWORD = $null
    $env:SPRING_DATASOURCE_PASSWORD = $null
    $env:CONTROLTRIP_INTEGRACAO = $null
    Pop-Location
}
