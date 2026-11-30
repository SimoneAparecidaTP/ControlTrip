[CmdletBinding()]
param()

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'Utilitarios.ps1')
$config = Read-ProjectConfig
if ($config['POSTGRES_HOST'] -notin @('127.0.0.1', 'localhost')) {
    throw 'Iniciar-Banco.ps1 inicia apenas o PostgreSQL local. Confira POSTGRES_HOST.'
}
$raiz = Split-Path $PSScriptRoot -Parent
$pastaBanco = Join-Path $raiz '.postgres'
$dados = Join-Path $pastaBanco 'data'
[IO.Directory]::CreateDirectory($pastaBanco) | Out-Null
$pgctl = Get-PostgresExecutable -Config $config -Nome 'pg_ctl'
Write-Host 'Verificando a base local do PostgreSQL...'
if (-not (Test-Path -LiteralPath (Join-Path $dados 'PG_VERSION'))) {
    if ((Test-Path -LiteralPath $dados) -and @(Get-ChildItem -LiteralPath $dados -Force).Count -gt 0) {
        throw 'A pasta .postgres/data nao esta vazia e nao e um cluster valido. Os arquivos foram preservados.'
    }
    $senhaArquivo = Join-Path $pastaBanco ('senha-' + [guid]::NewGuid().ToString('N') + '.tmp')
    try {
        [IO.File]::WriteAllText($senhaArquivo, $config['POSTGRES_PASSWORD'], (New-Object Text.UTF8Encoding($false)))
        $initdb = Get-PostgresExecutable -Config $config -Nome 'initdb'
        Invoke-NativeCommand -Executavel $initdb -Argumentos @('-D', $dados, '-U', $config['POSTGRES_USER'], '--pwfile', $senhaArquivo, '--auth-host=scram-sha-256', '--auth-local=scram-sha-256', '--encoding=UTF8', '--locale=C')
    } finally {
        if (Test-Path -LiteralPath $senhaArquivo) { Remove-Item -LiteralPath $senhaArquivo -Force }
    }
}
$pronto = Get-PostgresExecutable -Config $config -Nome 'pg_isready'
& $pronto -h $config['POSTGRES_HOST'] -p $config['POSTGRES_PORT'] -t 2 -q *> $null
if ($LASTEXITCODE -eq 0) {
    $diretorioAtivo = (Invoke-Postgres -Config $config -Banco 'postgres' -Argumentos @('-Atq', '-c', 'SHOW data_directory;')) -join ''
    if ([IO.Path]::GetFullPath($diretorioAtivo.Trim()) -ne [IO.Path]::GetFullPath($dados)) {
        throw 'A porta configurada esta sendo usada por outra base. Escolha outra POSTGRES_PORT; a base existente foi preservada.'
    }
    Write-Output 'PostgreSQL local ja esta em execucao.'
    return
}
$testePorta = [Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback, [int]$config['POSTGRES_PORT'])
try {
    $testePorta.Start()
} catch {
    throw ('A porta ' + $config['POSTGRES_PORT'] + ' esta ocupada ou indisponivel, mas o banco nao respondeu. Encerre a instancia anterior antes de iniciar novamente. Nenhuma nova instancia foi iniciada.')
} finally {
    $testePorta.Stop()
}
$opcoes = '-h 127.0.0.1 -p ' + $config['POSTGRES_PORT']
$identificador = (Get-Date -Format 'yyyyMMdd-HHmmss-fff') + '-' + [guid]::NewGuid().ToString('N').Substring(0,6)
$logBanco = Join-Path $pastaBanco ('postgresql-' + $identificador + '.log')
$erroInicio = Join-Path $pastaBanco ('inicio-' + $identificador + '.err')
$argumentos = @('-D', ('"' + $dados + '"'), '-l', ('"' + $logBanco + '"'), '-o', ('"' + $opcoes + '"'), '-w', '-t', '20', 'start')
Write-Host 'Iniciando PostgreSQL; a espera esta limitada a 25 segundos...'
Start-Process -FilePath $pgctl -ArgumentList $argumentos -WindowStyle Hidden -RedirectStandardOutput (Join-Path $pastaBanco ('inicio-' + $identificador + '.out')) -RedirectStandardError $erroInicio
if (-not (Wait-PostgresReady -Config $config -TimeoutSeconds 25)) {
    foreach ($arquivoLog in @($erroInicio, $logBanco)) {
        if (Test-Path -LiteralPath $arquivoLog) { Get-Content -LiteralPath $arquivoLog -Tail 12 | ForEach-Object { Write-Host $_ } }
    }
    throw "O PostgreSQL local nao iniciou. Consulte $erroInicio"
}
$diretorioAtivo = (Invoke-Postgres -Config $config -Banco 'postgres' -Argumentos @('-Atq', '-c', 'SHOW data_directory;')) -join ''
if ([IO.Path]::GetFullPath($diretorioAtivo.Trim()) -ne [IO.Path]::GetFullPath($dados)) {
    throw 'O servidor que respondeu pertence a outra base. Confira POSTGRES_PORT.'
}
Write-Output ('PostgreSQL local disponivel em 127.0.0.1:' + $config['POSTGRES_PORT'])
