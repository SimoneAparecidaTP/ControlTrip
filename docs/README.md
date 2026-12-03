# Documentação do ControlTrip

| Ordem | Documento | Conteúdo |
| --- | --- | --- |
| 1 | [README do projeto](../README.md) | Artigo em Markdown, requisitos, modelagem, execução e autoria. |
| 2 | [Especificação do MVP](especificacao-mvp.md) | Escopo aprovado, casos de uso e alternativas. |
| 3 | [Modelo relacional](diagrama-relacional.md) | ER, chaves, relações e normalização das 11 tabelas. |
| 4 | [Dicionário de dados](dicionario-de-dados.md) | 48 campos, tipos, nulidade e constraints. |
| 5 | [Diagramas UML](uml/LEIA-ME.md) | Cinco diagramas nativos e respectivos recortes. |
| 6 | [Planejamento](planejamento.md) | Quadro documental de acompanhamento da reta final. |
| 7 | [PostgreSQL local](ambiente-postgresql.md) | Preparação, conexão e execução. |
| 8 | [Políticas de acesso](politicas-de-acesso.md) | Logins, grupos e privilégios. |
| 9 | [Backup e restauração](backup-restore.md) | Dump e verificação em base separada. |
| 10 | [Verificação técnica](verificacao-mvp.md) | Evidências datadas e condições dos testes. |
| 11 | [Atendimento aos requisitos](atendimento-requisitos.md) | Comparação com o portal, prazos e pendências. |
| 12 | [Documentação histórica](legado/LEIA-ME.md) | Referências preservadas de Banco de Dados I. |

## Apresentação de 03/12/2026

- [PowerPoint editável](apresentacao/ControlTrip_Apresentacao.pptx).
- [PDF com os apoios do ER](apresentacao/ControlTrip_Apresentacao.pdf).
- [Roteiro de falas, demo e perguntas](apresentacao/ControlTrip_Roteiro.pdf).
- [Conferência de entrega](apresentacao/ControlTrip_Conferencia.pdf).

São nove slides principais e três apoios do ER. Os apoios estão ocultos na sequência normal do PowerPoint e são abertos pelos botões do slide 3. A proposta de falas usa os quatro desenvolvedores da main e pode ser ajustada pela equipe.

## Organização adotada

Os SQLs principais ficam diretamente em `sql/`, numerados de `01` a `07`, conforme o padrão da main. As quatro consultas históricas de Banco de Dados I estão em `sql/legado/`; os cinco relatórios do MVP estão em `sql/05_consultas.sql`.

O modelo e o dicionário atuais utilizam os nomes `diagrama-relacional.md` e `dicionario-de-dados.md`. As versões anteriores estão em `legado/`. O ER atual está disponível em [PDF](diagrama-er.pdf), [PNG](diagrama-er.png), [SVG](diagrama-er.svg) e [Mermaid](diagrama-er.mmd).

## Conferências antes da entrega

Revisar o artigo no README com o modelo UNOESC, atualizar o quadro de tarefas, publicar as alterações e ensaiar a apresentação. O portal fixa 02/12 para o compartilhamento com a professora e para as avaliações individuais, e 03/12 para a apresentação. Os resultados de teste possuem data e escopo próprios.
