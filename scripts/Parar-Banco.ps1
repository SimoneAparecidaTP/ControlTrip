[CmdletBinding()]
param()

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'Utilitarios.ps1')
$config = Read-ProjectConfig
$dados = Join-Path (Split-Path $PSScriptRoot -Parent) '.postgres\data'
if (-not (Test-Path -LiteralPath (Join-Path $dados 'PG_VERSION'))) {
    Write-Output 'O banco local ainda nao foi criado.'
    return
}
$pgctl = Get-PostgresExecutable -Config $config -Nome 'pg_ctl'
& $pgctl -D $dados status *> $null
if ($LASTEXITCODE -ne 0) { Write-Output 'O banco local ja esta parado.'; return }
Invoke-NativeCommand -Executavel $pgctl -Argumentos @('-D', $dados, '-m', 'fast', '-w', '-t', '20', 'stop')
