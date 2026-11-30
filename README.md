# ControlTrip

MVP do trabalho integrado de Programação II, Engenharia de Software I e Banco de Dados II da UNOESC São Miguel do Oeste. Consulta viagens cadastradas e permite cadastrar, listar, editar e excluir despesas, calcular o total e exportar CSV.

A aplicação usa Java 21, Spring Boot 4.1.1 e JPA/Hibernate, na estrutura Controller → Repository → PostgreSQL. A página usa HTML, CSS e JavaScript, com Bootstrap Icons. A aplicação e o PostgreSQL executam diretamente no Windows.

## Preparar o ambiente

Instale Git, JDK 21 e PostgreSQL 18. O Maven Wrapper baixa o Maven e as dependências na primeira execução. Configure `JAVA_HOME` para o seu JDK 21.

```powershell
git clone https://github.com/SimoneAparecidaTP/ControlTrip.git
Set-Location -LiteralPath '.\ControlTrip'
.\scripts\Preparar-Banco.ps1
.\scripts\Configurar-Acessos.ps1
.\scripts\Iniciar-Aplicacao.ps1
```

Se o MVP estiver em uma branch de desenvolvimento, selecione essa branch antes da preparação. Se o Windows bloquear os scripts, habilite a execução apenas na janela atual:

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
```

Abra [http://127.0.0.1:8081](http://127.0.0.1:8081). `Ctrl+C` encerra a aplicação Java.

O script cria `.env` a partir de `.env.example`, gera uma senha de administrador local e inicializa uma base própria em `.postgres/data`. O PostgreSQL escuta somente em `127.0.0.1:5433`. Os dados desse diretório não entram no Git. O serviço global do PostgreSQL instalado no Windows não é necessário para essa execução.

`Preparar-Banco.ps1` cria o banco e carrega tabelas, dados fictícios, view, auditoria, procedures e papéis. `Configurar-Acessos.ps1` cria os logins da aplicação e de consulta e guarda as senhas no `.env`. Cada integrante tem uma base local independente.

Se os executáveis do PostgreSQL não estiverem no PATH, configure `POSTGRES_BIN` no `.env`, apontando para a pasta `bin` da instalação. `POSTGRES_PORT` permite escolher outra porta antes da primeira inicialização. Não altere a senha ou o nome do administrador no `.env` depois de criar a base sem atualizar o login correspondente no PostgreSQL.

## Retomar e parar

No Windows, dê dois cliques em `Iniciar-ControlTrip.cmd`, na raiz do projeto. Mantenha a janela aberta enquanto usa o sistema; as mensagens de inicialização e eventuais erros aparecem nela.

Para iniciar pelo PowerShell:

```powershell
.\scripts\Iniciar-Aplicacao.ps1
```

Esse comando inicia também o banco local. Para iniciar ou parar apenas o PostgreSQL:

```powershell
.\scripts\Iniciar-Banco.ps1
.\scripts\Parar-Banco.ps1
```

Parar o banco preserva os dados. Encerre a aplicação antes de parar o PostgreSQL.

| Serviço | Endereço padrão |
| --- | --- |
| Página e API | `http://127.0.0.1:8081` |
| PostgreSQL / DBeaver | `127.0.0.1:5433`, banco `controltrip` |
| JavaDoc gerado | `java/target/reports/apidocs/index.html` |

No Eclipse, importe `java/pom.xml` como projeto Maven e use JDK 21. Para executar a classe `Application` pela IDE, configure `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD` conforme o `.env`; a IDE não lê esse arquivo automaticamente. A URL padrão é `jdbc:postgresql://127.0.0.1:5433/controltrip`, com usuário `controltrip_app`. Para escolher outra porta, use `scripts/Iniciar-Aplicacao.ps1 -Porta 8082`. Pela IDE, a variável `SERVER_PORT` também permite configurar a porta HTTP.

## Demonstrar o CRUD

Selecione uma viagem aprovada de demonstração em BRL. Confira os lançamentos existentes antes do ensaio. Em uma viagem vazia:

1. Cadastre Hospedagem de R$ 120,00 e Alimentação de R$ 80,00.
2. Edite Alimentação para R$ 85,00 e confira o total de R$ 205,00.
3. Cadastre e exclua uma despesa temporária, conferindo a confirmação e o total.
4. Exporte o CSV e abra em uma planilha.
5. Reinicie a aplicação e confira a persistência.

A escrita exige viagem **APROVADO** em **BRL**. A referência do comprovante é textual, sem upload. Viagens de outros estados e moedas permitem consulta e exportação. O MVP não implementa login na página, cadastro de viagens nem o fluxo completo de aprovação.

Os ícones são carregados por CDN; os textos dos botões permanecem disponíveis sem eles.

## Organização

| Pasta | Conteúdo |
| --- | --- |
| `java/` | Aplicação, interface e testes. |
| `scripts/` | Banco local, preparação, logins, execução, backup e testes. |
| `sql/init/` | Esquema, dados e recursos do MVP. |
| `sql/relatorios.sql` | Cinco consultas com JOIN e/ou agregação. |
| `docs/` | Especificação, modelo, dicionário, políticas, backup e testes. |
| `docs/uml/` | Diagramas nativos `.vpp`, imagens e roteiros PlantUML. |

Leia o [índice da documentação](docs/README.md). O `.vpp` abre no Visual Paradigm Desktop. O ER nele contido ainda é legado; o SQL e o dicionário descrevem as 11 tabelas atuais. O enunciado e os materiais de aula ficam no portal das disciplinas.

## Backup e migração

Com o banco funcionando e sem gravações durante a conferência:

```powershell
.\scripts\Backup-Restore.ps1
```

O script salva um dump em `backups/` e testa a restauração em outro banco, sem substituir o original. Para carregar um dump em uma base nova e vazia:

```powershell
.\scripts\Preparar-Banco.ps1 -BackupPath '.\backups\seu-backup.dump'
.\scripts\Configurar-Acessos.ps1
```

A restauração é recusada se o banco já possui tabelas. Um dump contém os dados da data em que foi gerado; alterações posteriores não são recuperadas por ele.

## Testes e JavaDoc

Na pasta `java/`:

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
.\mvnw.cmd org.apache.maven.plugins:maven-javadoc-plugin:3.12.0:javadoc
```

Para o roteiro completo, com banco e logins preparados, na raiz:

```powershell
.\scripts\Verificar-Entrega.ps1
```

Esse roteiro constrói o JAR, testa backup/restore, executa o aceite SQL e os testes de integração em uma base restaurada separada, reinicia o JAR e gera JavaDoc. Consulte [os resultados e condições dos testes](docs/verificacao-mvp.md).

## Trabalho em equipe

Revisem as alterações em branches antes de integrar. Versionem código, SQL, documentação acadêmica e diagramas. Não versionem `.env`, `.postgres/`, `target/`, backups ou logs. A entrega ainda requer revisar o ER, montar o artigo no modelo da UNOESC e preparar os slides e o ensaio.

O projeto evolui o [ControlTrip](https://github.com/SimoneAparecidaTP/ControlTrip). A organização segue o [exemplo do professor](https://github.com/robersonjfa/bd2-exemplo-hotel).
