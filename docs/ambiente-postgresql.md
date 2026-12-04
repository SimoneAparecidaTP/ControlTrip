# PostgreSQL local e execução pelo Eclipse

O ControlTrip utiliza o PostgreSQL 18 instalado no Windows. O banco é executado pelo serviço do PostgreSQL; o Eclipse inicia a aplicação Java e se conecta a essa instalação.

## Configuração

| Campo | Valor padrão |
| --- | --- |
| Host | `127.0.0.1` |
| Porta do banco | `5432` |
| Banco do MVP | `controltrip` |
| Administrador da preparação | `POSTGRES_USER`, padrão `postgres` |
| Aplicação | `controltrip_app`, senha `SPRING_DATASOURCE_PASSWORD` |
| Consulta | `controltrip_auditor`, senha `AUDITOR_PASSWORD` |
| Página e API | [http://127.0.0.1:8081](http://127.0.0.1:8081) |

Copie `.env.example` para `.env` e informe a senha do administrador definida na instalação do PostgreSQL. `Configurar-Acessos.ps1` acrescenta as credenciais dos logins restritos ao arquivo local. O `.env` e os backups ficam fora do Git.

O `application.properties` importa o `.env` da raiz do repositório quando o diretório de trabalho é a raiz ou `java/`. Variáveis de ambiente continuam tendo prioridade.

## Preparar o banco

Na raiz do clone:

```powershell
.\scripts\Preparar-Banco.ps1
.\scripts\Configurar-Acessos.ps1
```

`Iniciar-Banco.ps1` apenas confere se o PostgreSQL instalado está acessível e se as credenciais administrativas funcionam. Ele não cria nem inicia um cluster próprio. Se o serviço estiver parado, inicie-o pelos Serviços do Windows; na instalação PostgreSQL 18 utilizada, seu nome é `postgresql-x64-18`.

`Preparar-Banco.ps1` cria o banco quando necessário. Em uma base vazia, executa `02`, `03` e `04`; depois aplica `06` e `07`. Em uma base já preenchida, confere as tabelas do projeto e reaplica somente os complementos do MVP. A carga de exemplo não é repetida. A base padrão tem o nome `controltrip`, em letras minúsculas.

## Executar no Eclipse

1. Importe `java/` por **File → Import → Maven → Existing Maven Projects**.
2. Use **JDK 21** e pressione **F5** se os arquivos foram atualizados externamente.
3. Abra `src/main/java/br/edu/unoesc/controltrip/Application.java` e execute **Run As → Java Application**.
4. Aguarde `Started Application` no Console e abra [http://127.0.0.1:8081](http://127.0.0.1:8081).

A aplicação utiliza `ddl-auto=validate`: verifica as tabelas existentes, sem recriar sua estrutura. Se houver configurações antigas em **Run Configurations → Environment**, ajuste-as ou remova-as para utilizar o `.env`.

Use **Terminate** no Eclipse para encerrar o Java. O PostgreSQL pode continuar disponível para a próxima execução e para o DBeaver. `Parar-Banco.ps1` apresenta essa orientação, sem encerrar o serviço compartilhado com outros projetos.

## DBeaver, manutenção e backup

Na conexão do DBeaver, selecione host `127.0.0.1`, porta `5432` e banco `controltrip`. O perfil de consulta acessa os relatórios pela view; o perfil da aplicação possui o CRUD de despesas. As políticas estão em [políticas de acesso](politicas-de-acesso.md).

Para criar e conferir um dump, execute `scripts/Backup-Restore.ps1`. Para restaurar em uma base nova e vazia, utilize `scripts/Preparar-Banco.ps1 -BackupPath CAMINHO_DO_DUMP` e depois `Configurar-Acessos.ps1`. Um banco preenchido não é sobrescrito. Consulte o [procedimento de backup e restauração](backup-restore.md).

Registros de testes anteriores podem mencionar a porta 5433 e um cluster em `.postgres/data`. Eles documentam o ambiente utilizado nas respectivas datas; a configuração atual é a instalação local na porta 5432. Diretórios antigos de dados devem ser preservados até que seus backups e a migração sejam conferidos.
