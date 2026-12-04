[CmdletBinding()]
param([ValidateRange(1, 65535)][int]$Porta = 8081)

$ErrorActionPreference = 'Stop'
Write-Host '[1/4] Carregando a configuracao do ControlTrip...'
. (Join-Path $PSScriptRoot 'Utilitarios.ps1')
if (-not $env:JAVA_HOME) {
    $pastaJava = Join-Path $env:ProgramFiles 'Java'
    if (Test-Path -LiteralPath $pastaJava) {
        $jdk = Get-ChildItem -LiteralPath $pastaJava -Directory -Filter 'jdk-21*' |
            Where-Object { Test-Path -LiteralPath (Join-Path $_.FullName 'bin\java.exe') } |
            Sort-Object Name -Descending | Select-Object -First 1
        if ($jdk) { $env:JAVA_HOME = $jdk.FullName }
    }
}
$config = Read-ProjectConfig
Write-Host ('[2/4] Java configurado. Pasta do JDK: ' + $env:JAVA_HOME)
if (-not $config['SPRING_DATASOURCE_PASSWORD']) { throw 'Prepare o banco e execute Configurar-Acessos.ps1 primeiro.' }
Write-Host ('[3/4] Conferindo PostgreSQL em ' + $config['POSTGRES_HOST'] + ':' + $config['POSTGRES_PORT'] + '...')
& (Join-Path $PSScriptRoot 'Iniciar-Banco.ps1')
$raiz = Split-Path $PSScriptRoot -Parent
$anteriorUrl = $env:SPRING_DATASOURCE_URL
$anteriorUsuario = $env:SPRING_DATASOURCE_USERNAME
$anteriorSenha = $env:SPRING_DATASOURCE_PASSWORD
$portaAnterior = $env:SERVER_PORT
Push-Location -LiteralPath (Join-Path $raiz 'java')
try {
    $env:SERVER_PORT = [string]$Porta
    Write-Host "[4/4] Iniciando ControlTrip em http://127.0.0.1:$Porta"
    $env:SPRING_DATASOURCE_URL = 'jdbc:postgresql://' + $config['POSTGRES_HOST'] + ':' + $config['POSTGRES_PORT'] + '/' + $config['POSTGRES_DB']
    $env:SPRING_DATASOURCE_USERNAME = 'controltrip_app'
    $env:SPRING_DATASOURCE_PASSWORD = $config['SPRING_DATASOURCE_PASSWORD']
    Invoke-NativeCommand -Executavel '.\mvnw.cmd' -Argumentos @('spring-boot:run')
} finally {
    $env:SPRING_DATASOURCE_URL = $anteriorUrl
    $env:SPRING_DATASOURCE_USERNAME = $anteriorUsuario
    $env:SPRING_DATASOURCE_PASSWORD = $anteriorSenha
    $env:SERVER_PORT = $portaAnterior
    Pop-Location
}
