# Documentação do ControlTrip

| Ordem | Documento | Conteúdo |
| --- | --- | --- |
| 1 | [README do projeto](../README.md) | Artigo em Markdown, requisitos, modelagem, execução e autoria. |
| 2 | [Especificação do MVP](especificacao-mvp.md) | Escopo aprovado, casos de uso e alternativas. |
| 3 | [Modelo relacional](diagrama-relacional.md) | ER, chaves, relações e normalização das 11 tabelas. |
| 4 | [Dicionário de dados](dicionario-de-dados.md) | 48 campos, tipos, nulidade e constraints. |
| 5 | [Diagramas UML](uml/LEIA-ME.md) | Cinco diagramas nativos e respectivos recortes. |
| 6 | [PostgreSQL local](ambiente-postgresql.md) | Preparação, conexão e execução. |
| 7 | [Políticas de acesso](politicas-de-acesso.md) | Logins, grupos e privilégios. |
| 8 | [Backup e restauração](backup-restore.md) | Dump e verificação em base separada. |
| 9 | [Verificação técnica](verificacao-mvp.md) | Evidências datadas e condições dos testes. |
| 10 | [Documentação histórica](legado/LEIA-ME.md) | Referências preservadas de Banco de Dados I. |
| 11 | [JavaDoc](javadoc/index.html) | Documentação HTML das classes, métodos, parâmetros e retornos. |

## Organização adotada

Os SQLs principais ficam diretamente em `sql/`, numerados de `01` a `07`. As quatro consultas históricas de Banco de Dados I estão em `sql/legado/`; os cinco relatórios do MVP estão em `sql/05_consultas.sql` e dependem da view criada em `sql/06_recursos_mvp.sql`.

O modelo e o dicionário atuais utilizam os nomes `diagrama-relacional.md` e `dicionario-de-dados.md`. As versões anteriores estão em `legado/`. O ER atual está disponível em [PDF](diagrama-er.pdf), [PNG](diagrama-er.png), [SVG](diagrama-er.svg) e [Mermaid](diagrama-er.mmd).
