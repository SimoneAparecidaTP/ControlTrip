[CmdletBinding()]
param([string]$ResultadoJson)

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'Utilitarios.ps1')
$config = Read-ProjectConfig
$raiz = Split-Path $PSScriptRoot -Parent
$id = (Get-Date -Format 'yyyyMMdd_HHmmss') + '_' + [guid]::NewGuid().ToString('N').Substring(0,6)
$bancoRestaurado = 'controltrip_restore_' + $id
$pasta = Join-Path $raiz 'backups'
[IO.Directory]::CreateDirectory($pasta) | Out-Null
$arquivo = Join-Path $pasta ('controltrip_' + $id + '.dump')
Invoke-Postgres -Config $config -Ferramenta 'pg_dump' -Argumentos @('-Fc','-f',$arquivo)
Invoke-Postgres -Config $config -Banco 'postgres' -Argumentos @('-c', "CREATE DATABASE $bancoRestaurado;")
Invoke-Postgres -Config $config -Banco $bancoRestaurado -Ferramenta 'pg_restore' -Argumentos @('--no-owner','--exit-on-error',$arquivo)
$query = "SELECT (SELECT count(*) FROM viagem), (SELECT count(*) FROM despesa), (SELECT count(*) FROM vw_despesas_por_viagem), (SELECT count(*) FROM auditoria_despesa), (SELECT count(*) FROM pg_trigger WHERE tgrelid='despesa'::regclass AND NOT tgisinternal), (SELECT count(*) FROM pg_proc WHERE pronamespace='public'::regnamespace AND prokind='p'), has_table_privilege('controltrip_consulta','vw_despesas_por_viagem','SELECT');"
$original = (Invoke-Postgres -Config $config -Argumentos @('-Atq','-c',$query)) -join ''
$restaurado = (Invoke-Postgres -Config $config -Banco $bancoRestaurado -Argumentos @('-Atq','-c',$query)) -join ''
if ($original -ne $restaurado) { throw 'As contagens diferem. Confira se houve gravacoes durante o backup.' }
$resultado = [ordered]@{data=(Get-Date -Format o); aprovado=$true; ambiente='PostgreSQL local'; bancoOriginal=$config['POSTGRES_DB']; bancoRestaurado=$bancoRestaurado; arquivoDump=('backups/' + [IO.Path]::GetFileName($arquivo)); assinaturaOriginal=$original; assinaturaRestaurada=$restaurado}
if ($ResultadoJson) {
    [IO.File]::WriteAllText([IO.Path]::GetFullPath($ResultadoJson), ($resultado | ConvertTo-Json), (New-Object Text.UTF8Encoding($false)))
}
Write-Output "Backup salvo em $arquivo"
Write-Output "Restauracao conferida no banco $bancoRestaurado"
Write-Output "Assinatura: $restaurado"
