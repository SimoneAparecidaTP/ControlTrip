function Invoke-NativeCommand {
    param([string]$Executavel, [string[]]$Argumentos)
    # No Windows PowerShell 5, stderr tambem recebe progresso e avisos normais.
    # O codigo de saida do programa determina se a operacao realmente falhou.
    $preferenciaAnterior = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    try {
        & $Executavel @Argumentos
        $codigo = $LASTEXITCODE
    } finally {
        $ErrorActionPreference = $preferenciaAnterior
    }
    if ($codigo -ne 0) { throw "O programa $Executavel encerrou com codigo $codigo." }
}

function Read-ProjectConfig {
    $raiz = Split-Path $PSScriptRoot -Parent
    $arquivo = Join-Path $raiz '.env'
    if (-not (Test-Path -LiteralPath $arquivo)) {
        Copy-Item -LiteralPath (Join-Path $raiz '.env.example') -Destination $arquivo
        $texto = [IO.File]::ReadAllText($arquivo)
        $texto = $texto.Replace('troque_esta_senha_local', [guid]::NewGuid().ToString('N'))
        [IO.File]::WriteAllText($arquivo, $texto, (New-Object Text.UTF8Encoding($false)))
    }
    $config = @{}
    foreach ($linha in Get-Content -LiteralPath $arquivo -Encoding UTF8) {
        if ($linha -match '^\s*([A-Z_]+)=(.*)$') { $config[$matches[1]] = $matches[2].Trim() }
    }
    foreach ($item in @{POSTGRES_HOST='127.0.0.1'; POSTGRES_PORT='5433'; POSTGRES_DB='controltrip'; POSTGRES_USER='controltrip'}.GetEnumerator()) {
        if (-not $config[$item.Key]) { $config[$item.Key] = $item.Value }
    }
    foreach ($nome in @('POSTGRES_DB', 'POSTGRES_USER')) {
        if ($config[$nome] -notmatch '^[a-z_][a-z0-9_]*$') { throw "Valor invalido em $nome no .env." }
    }
    $porta = 0
    if (-not [int]::TryParse($config['POSTGRES_PORT'], [ref]$porta) -or $porta -lt 1 -or $porta -gt 65535) {
        throw 'POSTGRES_PORT deve ser uma porta valida.'
    }
    if (-not $config['POSTGRES_PASSWORD']) { throw 'Configure POSTGRES_PASSWORD no .env.' }
    return $config
}

function Get-PostgresExecutable {
    param([hashtable]$Config, [string]$Nome)
    if ($Config['POSTGRES_BIN']) {
        $caminho = Join-Path $Config['POSTGRES_BIN'] ($Nome + '.exe')
        if (-not (Test-Path -LiteralPath $caminho)) { throw "Executavel nao encontrado: $caminho" }
        return $caminho
    }
    $comando = Get-Command ($Nome + '.exe') -ErrorAction SilentlyContinue
    if ($comando) { return $comando.Source }
    $caminho = Join-Path $env:ProgramFiles ('PostgreSQL\18\bin\' + $Nome + '.exe')
    if (Test-Path -LiteralPath $caminho) { return $caminho }
    throw 'Instale PostgreSQL 18 ou configure POSTGRES_BIN no .env.'
}

function Wait-PostgresReady {
    param([hashtable]$Config, [int]$TimeoutSeconds = 25)
    $pronto = Get-PostgresExecutable -Config $Config -Nome 'pg_isready'
    $limite = (Get-Date).AddSeconds($TimeoutSeconds)
    do {
        & $pronto -h $Config['POSTGRES_HOST'] -p $Config['POSTGRES_PORT'] -t 1 -q *> $null
        if ($LASTEXITCODE -eq 0) { return $true }
        if ((Get-Date) -ge $limite) { break }
        Start-Sleep -Milliseconds 250
    } while ((Get-Date) -lt $limite)
    return $false
}

function Invoke-Postgres {
    param(
        [hashtable]$Config,
        [string]$Banco,
        [string]$Ferramenta = 'psql',
        [string[]]$Argumentos = @(),
        [string]$Usuario,
        [string]$Senha
    )
    if (-not $Banco) { $Banco = $Config['POSTGRES_DB'] }
    if (-not $Usuario) { $Usuario = $Config['POSTGRES_USER'] }
    if (-not $Senha) { $Senha = $Config['POSTGRES_PASSWORD'] }
    $executavel = Get-PostgresExecutable -Config $Config -Nome $Ferramenta
    $base = @('-h', $Config['POSTGRES_HOST'], '-p', $Config['POSTGRES_PORT'], '-U', $Usuario, '-d', $Banco, '-w')
    if ($Ferramenta -eq 'psql') { $base += @('-X', '-v', 'ON_ERROR_STOP=1') }
    $anteriorSenha = $env:PGPASSWORD
    $anteriorTimeout = $env:PGCONNECT_TIMEOUT
    $anteriorEncoding = $env:PGCLIENTENCODING
    try {
        $env:PGPASSWORD = $Senha
        $env:PGCONNECT_TIMEOUT = '5'
        $env:PGCLIENTENCODING = 'UTF8'
        Invoke-NativeCommand -Executavel $executavel -Argumentos ($base + $Argumentos)
    } finally {
        $env:PGPASSWORD = $anteriorSenha
        $env:PGCONNECT_TIMEOUT = $anteriorTimeout
        $env:PGCLIENTENCODING = $anteriorEncoding
    }
}
