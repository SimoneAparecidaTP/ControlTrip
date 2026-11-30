# Documentação do ControlTrip

Este índice separa o funcionamento do MVP das partes planejadas para a entrega acadêmica.

| Ordem de leitura | Documento | Para que serve |
| --- | --- | --- |
| 1 | [Guia de execução](../README.md) | Preparar o ambiente e executar a aplicação. |
| 2 | [Especificação do MVP](especificacao-mvp.md) | Entender requisitos, escopo, UC05 e alternativas. |
| 3 | [Modelo relacional](modelo-relacional.md) | Entender as 11 tabelas, chaves e normalização. |
| 4 | [Dicionário de dados](dicionario-dados.md) | Conferir tipos, nulidade e restrições do banco. |
| 5 | [Diagramas UML](uml/LEIA-ME.md) | Abrir o `.vpp` e interpretar o recorte de cada diagrama. |
| 6 | [PostgreSQL local](ambiente-postgresql.md) | Conferir conexão e preparação do banco. |
| 6a | [Políticas de acesso](politicas-de-acesso.md) | Entender operador, consulta e a proteção da auditoria. |
| 6b | [Backup e restauração](backup-restore.md) | Gerar o dump e conferir um banco restaurado separado. |
| 7 | [Verificação do MVP](verificacao-mvp.md) | Consultar resultados históricos e limites dos testes. |
| 8 | [Atendimento aos requisitos](atendimento-requisitos.md) | Relacionar os critérios das disciplinas ao código e às pendências. |

## O que está disponível

- Código do CRUD de despesas, consulta de viagens, total e exportação CSV.
- Scripts SQL, cinco consultas de relatório, auditoria, procedures e papéis do banco.
- Cinco diagramas UML nativos no Visual Paradigm e suas imagens exportadas.
- Modelo relacional textual e dicionário do esquema atual.
- Testes automatizados e evidências históricas em `evidencias/`.

## Pendências para a apresentação

- Atualizar o diagrama ER legado do `.vpp` para o esquema atual de 11 tabelas, com PK, FK, cardinalidades e NOT NULL legíveis.
- Revisar os diagramas com o código; o diagrama de estados representa uma evolução planejada, e a sequência mostra o fluxo de sucesso.
- Montar o artigo no modelo da UNOESC e preencher autoria.
- Preparar os nove slides sugeridos pelo professor, dividir as falas e ensaiar em dez minutos.
- Conferir manualmente o download CSV no navegador e preparar capturas ou vídeo de reserva.

Os resultados de teste são datados. Não substituem uma execução no computador de cada integrante, e não constituem prova de que todas as exigências acadêmicas já estão concluídas.

## Continuidade do repositório

O MVP evolui o [ControlTrip de Banco de Dados I](https://github.com/SimoneAparecidaTP/ControlTrip). O [README original](legado/README-BDI.md) foi preservado com os requisitos e integrantes daquela etapa. Na branch publicada, os arquivos antigos de `sql/` e os documentos antigos continuam preservados; para executar o MVP, siga o README atual e os scripts de `sql/init/`. O modelo atual de 11 tabelas está em `modelo-relacional.md` e `dicionario-dados.md`.

O [exemplo do professor](https://github.com/robersonjfa/bd2-exemplo-hotel) orienta a organização em `java/`, `sql/` e `docs/` e a documentação de UML, acesso e backup. O ControlTrip mantém Java 21, Spring e repositories conforme a referência de Programação II usada no projeto; o exemplo hoteleiro usa Java 17, JDBC, DAO e service. As duas estruturas não são idênticas. As procedures existem no banco e são demonstradas no aceite SQL; o CRUD da API usa JPA.
