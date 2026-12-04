[CmdletBinding()]
param()
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'Utilitarios.ps1')
$config = Read-ProjectConfig
if (-not (Wait-PostgresReady -Config $config -TimeoutSeconds 3)) {
    throw 'O PostgreSQL nao respondeu. Inicie o servico postgresql-x64-18 nos Servicos do Windows.'
}
Invoke-Postgres -Config $config -Banco 'postgres' -Argumentos @('-Atq', '-c', 'SELECT 1;')
Write-Output 'PostgreSQL instalado disponivel. Execute Application.java pelo Eclipse.'
