[CmdletBinding()]
param([string]$BackupPath)

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'Utilitarios.ps1')
$config = Read-ProjectConfig
$raiz = Split-Path $PSScriptRoot -Parent
if ($BackupPath) {
    $BackupPath = (Resolve-Path -LiteralPath $BackupPath -ErrorAction Stop).Path
}
& (Join-Path $PSScriptRoot 'Iniciar-Banco.ps1')
$dbName = $config['POSTGRES_DB']
$existe = Invoke-Postgres -Config $config -Banco 'postgres' -Argumentos @('-Atq', '-c', "SELECT 1 FROM pg_database WHERE datname='$dbName';")
if ("$existe".Trim() -ne '1') {
    Invoke-Postgres -Config $config -Banco 'postgres' -Argumentos @('-c', "CREATE DATABASE $dbName;")
}
$tabelas = Invoke-Postgres -Config $config -Argumentos @('-Atq', '-c', "SELECT count(*) FROM information_schema.tables WHERE table_schema='public' AND table_type='BASE TABLE';")
if ([int]$tabelas -eq 0) {
    if ($BackupPath) {
        Invoke-Postgres -Config $config -Ferramenta 'pg_restore' -Argumentos @('--no-owner', '--no-privileges', '--exit-on-error', $BackupPath)
        Write-Output 'Backup restaurado no banco local.'
    } else {
        foreach ($nome in @('02_create_tables.sql','03_indexes.sql','04_dados_exemplo.sql')) {
            Invoke-Postgres -Config $config -Argumentos @('-f', (Join-Path $raiz ('sql\' + $nome)))
        }
    }
} elseif ($BackupPath) {
    throw 'A restauracao exige um banco vazio. O banco existente foi preservado.'
} else {
    $base = Invoke-Postgres -Config $config -Argumentos @('-Atq', '-c', "SELECT count(*) FROM information_schema.tables WHERE table_schema='public' AND table_name IN ('funcionario','setor','estado','cidade','categoria','moeda','os','viagem','viagem_funcionario','despesa');")
    if ([int]$base -ne 10) { throw 'O esquema existente nao corresponde ao ControlTrip. Os dados foram preservados.' }
}
foreach ($nome in @('06_recursos_mvp.sql','07_papeis.sql')) {
    Invoke-Postgres -Config $config -Argumentos @('-f', (Join-Path $raiz ('sql\' + $nome)))
}
Invoke-Postgres -Config $config -Argumentos @('-c', 'SELECT id, status, justificativa FROM viagem ORDER BY id;')
Write-Output 'Banco preparado. Execute Configurar-Acessos.ps1 e inicie Application.java pelo Eclipse. Consulte docs/ambiente-postgresql.md.'
