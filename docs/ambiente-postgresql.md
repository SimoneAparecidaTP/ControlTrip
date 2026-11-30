# PostgreSQL local do ControlTrip

O projeto usa os executáveis do PostgreSQL 18 instalados no Windows. Os scripts mantêm um cluster próprio em `.postgres/data`, com autenticação SCRAM e acesso somente por `127.0.0.1:5433`. Não é necessário configurar um serviço do Windows para essa base.

## Primeira execução

```powershell
.\scripts\Preparar-Banco.ps1
.\scripts\Configurar-Acessos.ps1
.\scripts\Iniciar-Aplicacao.ps1
```

`Preparar-Banco.ps1` inicializa o cluster, cria o banco `controltrip` e executa os scripts de `sql/init/` na ordem. Se o banco já contém as tabelas do ControlTrip, reaplica somente os complementos do MVP. A carga inicial não é repetida em um banco preenchido.

O `.env` é criado automaticamente com uma senha local. Se necessário, configure `POSTGRES_BIN` com o caminho da pasta `bin` do PostgreSQL, por exemplo `C:\Program Files\PostgreSQL\18\bin`. O administrador local vem de `POSTGRES_USER`; a aplicação usa o login restrito `controltrip_app`.

## Conexão pelo DBeaver

| Campo | Valor |
| --- | --- |
| Host | `127.0.0.1` |
| Porta | Valor de `POSTGRES_PORT`, padrão `5433`. |
| Banco | Valor de `POSTGRES_DB`, padrão `controltrip`. |
| Aplicação | `controltrip_app`, senha `SPRING_DATASOURCE_PASSWORD`. |
| Consulta | `controltrip_auditor`, senha `AUDITOR_PASSWORD`. |

As senhas ficam apenas no `.env`. O administrador é usado para preparar, manter e restaurar o banco; a aplicação não usa esse login.

## Iniciar e parar

`Iniciar-Aplicacao.ps1` inicia o PostgreSQL local antes do Java. Para controlar apenas o banco:

```powershell
.\scripts\Iniciar-Banco.ps1
.\scripts\Parar-Banco.ps1
```

O encerramento preserva o conteúdo de `.postgres/data`. Não apague esse diretório para resolver problemas de conexão: ele contém os dados locais.

## Restaurar um dump

Em uma base nova e vazia, use `Preparar-Banco.ps1 -BackupPath CAMINHO_DO_DUMP`. O script restaura o conteúdo, reaplica as regras e permissões do MVP e preserva as senhas locais. Depois execute `Configurar-Acessos.ps1`. Um banco preenchido não é sobrescrito por esse comando.

Para criar e conferir um novo backup, use `Backup-Restore.ps1`. O [roteiro de backup](backup-restore.md) detalha a comparação feita em um banco separado.
