# Verificação da implementação do MVP

Este documento registra a verificação da execução local e o histórico dos ensaios anteriores. Cada resultado corresponde à data indicada.

## Execução local de 29/11/2026

A aplicação foi executada com JDK 21 e PostgreSQL 18.3 instalado no Windows, usando uma base própria na porta 5433. O dump de 22/11 foi restaurado em uma base vazia; os dados posteriores àquele backup não fazem parte da migração.

| Verificação | Resultado |
| --- | --- |
| Construção Maven e JAR | Aprovados; a interface atual está incluída no JAR. |
| Testes unitários | Cinco testes aprovados, sem falhas. |
| Integração HTTP e banco | 46 conferências aprovadas, com duas inicializações do JAR. |
| CRUD e totais | Cadastro, consulta, edição e exclusão conferidos com valores conhecidos. |
| CSV | Conteúdo, acentos, total e neutralização de fórmula conferidos. |
| Persistência | IDs e despesas preservados após reinício do JAR. |
| Regras, auditoria e permissões | Conferidas pelo aceite SQL e pela integração. |
| Relatórios | Cinco consultas executadas no banco local. |
| Backup/restore local | Dump gerado e restaurado em outro banco, com assinaturas iguais. |
| JavaDoc | HTML gerado pelo JDK 21, sem avisos de documentação após a revisão para versionamento. |
| Inicialização normal | Aplicação iniciada com o banco local; a porta padrão atual é 8081. |

Os resultados atuais estão em `evidencias/aceite-integracao.json` e `evidencias/backup-restore.json`. O dump fica em `backups/`, fora do Git. Os testes de integração usam um banco `controltrip_restore_*`, separado do banco da aplicação.

## Aceite de integração de 22/11/2026

O aceite anterior registrou **46 conferências aprovadas**, com duas inicializações do JAR. O arquivo `evidencias/aceite-integracao.json` contém a execução mais recente, identificada pela data. Os testes utilizaram um banco restaurado separado do banco de uso da aplicação.

| Área | Resultado registrado |
| --- | --- |
| Página e consultas de viagens e categorias | HTTP 200. |
| Cadastro, edição e exclusão de despesas | HTTP 201, 200 e 204; totais de 200,00 e 205,00 conferidos. |
| Validação de campos e valores | Recusa de zero, negativo, três casas decimais, valor excessivo, textos inválidos, categoria inexistente e pagamento inválido. |
| Identificação e isolamento por viagem | HTTP 404 para recursos inexistentes ou despesas de outra viagem. |
| Regras do recorte | HTTP 409 para escrita em viagem concluída ou fora de BRL; consulta e exportação preservadas. |
| CSV | UTF-8, acentos, separador, duas despesas, total 205,00 e neutralização de fórmula. |
| Persistência | Dados e IDs mantidos após reiniciar o JAR. |
| Auditoria | INSERT, UPDATE e DELETE registrados com o login do banco. |
| Procedures, gatilhos e restrições | Execução pelo operador e recusa de alterações inválidas. |
| Login de consulta | Leitura permitida; exclusão e procedure de escrita recusadas com SQLSTATE 42501. |
| Consultas para apresentação | Cinco SELECTs dos relatórios executados no PostgreSQL. |

A conferência anterior de backup/restore também foi aprovada em 22/11. O registro de [backup e restauração](evidencias/backup-restore.json) contém o resultado local mais recente. As quantidades desse registro são históricas: cadastros e exclusões posteriores alteram as contagens e a auditoria.

Os cinco testes unitários de `DespesaTest` também foram aprovados naquela verificação. Os relatórios brutos do Maven podem conter caminhos e propriedades locais e não são incluídos no Git; serão gerados novamente em `java/target/`.

## Interface de 24/11/2026

O ensaio no Chrome conferiu cadastro, edição, confirmação e cancelamento de exclusão, campos obrigatórios, viagem somente consulta e formulário em tela estreita. Os lançamentos fictícios criados no ensaio foram removidos; a auditoria foi preservada.

O CSV foi validado pela integração HTTP. A conferência manual do download pelo navegador e da abertura em uma planilha continua pendente para o ensaio da apresentação.

Antes de distribuir ou apresentar a aplicação, gere um novo JAR a partir dos fontes atuais para incluir a versão mais recente da interface.

## Reproduzir as verificações

Prepare o ambiente conforme o [README](../README.md), com JDK 21, PostgreSQL 18 local, banco e logins configurados. Para testes unitários e construção:

```powershell
Push-Location -LiteralPath '.\java'
.\mvnw.cmd test
.\mvnw.cmd package
Pop-Location
```

Para o roteiro completo, a partir da raiz:

```powershell
.\scripts\Verificar-Entrega.ps1
```

O roteiro constrói o JAR, gera backup, restaura um banco separado, confere SQL, executa `MvpIntegracaoIT` com as variáveis próprias, reinicia o JAR e gera JavaDoc. Ele regrava evidências locais e deixa o banco restaurado disponível para conferência. O teste de integração não faz parte da execução padrão de `mvnw.cmd test`.

Para uma verificação apenas de procedures e regras, consulte `sql/verificar-mvp.sql`: suas operações de teste ficam em uma transação revertida ao final.

## Documentação e pendências

O arquivo `docs/uml/ControlTrip_MVP.vpp` contém cinco diagramas UML nativos, com imagens em `docs/uml/imagens/`. O diagrama de estados descreve uma evolução planejada; a sequência contém o fluxo principal. O [ER atual](diagrama-relacional.md) está disponível em PNG, PDF, SVG e Mermaid. O ER dentro do `.vpp` ainda é legado e precisa ser sincronizado.

A entrega acadêmica ainda requer o artigo no modelo da UNOESC, autoria, slides, ensaio de todos os integrantes e a sincronização do ER no Visual Paradigm. Resultados históricos aprovados não encerram essas atividades.

## Conferência do ER atualizado

As exportações de `diagrama-er` representam o catálogo versionado em `evidencias/esquema-banco.json` e `evidencias/relacionamentos.json`: 11 tabelas, 48 colunas, 11 chaves primárias (12 colunas, devido à chave composta), 10 FKs e 46 campos NOT NULL. Os únicos campos opcionais são `auditoria_despesa.antes` e `auditoria_despesa.depois`.

A imagem mantém os nomes e tipos do SQL, inclusive `data_termino_fechamento`, a unicidade composta de `cidade` e a associação N:N em `viagem_funcionario`. A auditoria aparece sem relacionamento de FK e a view não é contada como tabela.

Essa conferência é documental, baseada nos catálogos já extraídos. Os resultados de execução do sistema continuam sendo os registros datados nas seções anteriores.

## Revisão para a apresentação — 01/12/2026

O JAR foi reconstruído com Maven `package`, os cinco testes unitários passaram e o objetivo de JavaDoc terminou sem avisos. As evidências históricas de integração HTTP e backup do banco de trabalho foram preservadas com suas datas.

Os slides e o roteiro estão em `docs/apresentacao/`. A consulta por responsável/setor exige SELECT em `setor` nos grupos operador e consulta; esse privilégio foi incluído em `07_papeis.sql`. O banco existente precisa receber novamente esse script para aplicar a correção.

A validação dinâmica da permissão nova ainda está pendente: o `initdb` do servidor isolado excedeu 45 segundos na inicialização. A revisão estática confirmou que os objetos usados pelas cinco consultas constam dos GRANTs corrigidos. O teste não alterou a base do grupo. A evidência desta revisão está em `evidencias/revisao-entrega.json`; não deve ser confundida com o aceite HTTP histórico.

## Padronização e conferência — 02/12/2026

A organização foi alinhada à main e ao exemplo do professor: `java/`, `sql/`, `docs/`, documentos canônicos e SQLs de 01 a 07. Os SQLs originais de tabelas, índices e dados de exemplo foram preservados byte a byte. As consultas históricas ficaram em `sql/legado/` e os cinco relatórios do MVP em `sql/05_consultas.sql`. Os caminhos de preparo e do teste de integração foram atualizados.

Depois da reorganização, Maven `package` foi aprovado em 02/12, com cinco testes unitários sem falhas e JAR reconstruído. A sintaxe dos scripts PowerShell e os links locais foram conferidos. Não houve novo aceite HTTP ou teste dinâmico de PostgreSQL nesta etapa.
