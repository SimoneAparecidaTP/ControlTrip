[CmdletBinding()]
param()

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'Utilitarios.ps1')
$config = Read-ProjectConfig
$raiz = Split-Path $PSScriptRoot -Parent
$adicionais = @()
foreach ($chave in @('SPRING_DATASOURCE_PASSWORD','AUDITOR_PASSWORD')) {
    if (-not $config[$chave]) {
        $config[$chave] = [guid]::NewGuid().ToString('N')
        $adicionais += $chave + '=' + $config[$chave]
    }
}
if ($adicionais.Count -gt 0) {
    [IO.File]::AppendAllText((Join-Path $raiz '.env'), [Environment]::NewLine + ($adicionais -join [Environment]::NewLine) + [Environment]::NewLine)
}
$anteriorApp = $env:CONTROLTRIP_APP_PASSWORD
$anteriorAuditor = $env:CONTROLTRIP_AUDITOR_PASSWORD
try {
    $env:CONTROLTRIP_APP_PASSWORD = $config['SPRING_DATASOURCE_PASSWORD']
    $env:CONTROLTRIP_AUDITOR_PASSWORD = $config['AUDITOR_PASSWORD']
    Invoke-Postgres -Config $config -Argumentos @('-f', (Join-Path $raiz 'sql\configurar-logins.sql'))
    Invoke-Postgres -Config $config -Usuario 'controltrip_app' -Senha $config['SPRING_DATASOURCE_PASSWORD'] -Argumentos @('-c','SELECT current_user;')
    Invoke-Postgres -Config $config -Usuario 'controltrip_auditor' -Senha $config['AUDITOR_PASSWORD'] -Argumentos @('-c','SELECT current_user;')
} finally {
    $env:CONTROLTRIP_APP_PASSWORD = $anteriorApp
    $env:CONTROLTRIP_AUDITOR_PASSWORD = $anteriorAuditor
}
Write-Output 'Logins locais configurados. As senhas permanecem no .env.'
