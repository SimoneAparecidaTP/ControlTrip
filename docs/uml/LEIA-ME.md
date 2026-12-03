# Diagramas do ControlTrip

Abra `ControlTrip_MVP.vpp` no Visual Paradigm 18.0 Community Edition. Os diagramas usam elementos nativos e editáveis: é possível alterar nomes, atributos, operações, associações, mensagens, fluxos e posições.

| Diagrama | Conteúdo |
| --- | --- |
| UML 01 - Casos de uso - MVP | Colaborador e as cinco funcionalidades implementadas: consultar, cadastrar, editar, excluir e exportar CSV. |
| UML 02 - Classes - CRUD e relatorios | Recorte das entidades, controller, repositories e classes de relatório, com visibilidade, multiplicidades e herança. |
| UML 03 - Atividades - Registrar despesa | Cadastro com validação, correção dos campos, gravação, auditoria, sucesso e falhas. |
| UML 04 - Estados da viagem - Evolucao planejada | Ciclo completo projetado. As transições de estado não são executadas pelo MVP. |
| UML 05 - Sequencia - UC05 fluxo principal | Cenário de sucesso, com as chamadas entre colaborador, página, controller, repository e PostgreSQL. As alternativas estão na nota e no diagrama de atividades. |
| Entity Relationship Diagram1 | ER legado de dez tabelas, preservado no `.vpp`. Para o esquema atual, utilize o [ER de 11 tabelas](../diagrama-relacional.md). |

## Diagrama ER atualizado

O [PNG](../diagrama-er.png), o [PDF vetorial](../diagrama-er.pdf), o [SVG](../diagrama-er.svg) e a [fonte Mermaid](../diagrama-er.mmd) representam o esquema atual: 11 tabelas, 48 campos e 10 FKs, com PK, FK, NOT NULL e cardinalidades. Esses arquivos foram construídos a partir do catálogo do PostgreSQL e substituem a imagem ER antiga na documentação. O ER nativo dentro de `ControlTrip_MVP.vpp` ainda não foi sincronizado com essas exportações.

## Diagramas UML nativos

As imagens UML em `imagens/` foram exportadas pelo próprio Visual Paradigm. A identificação da Community Edition foi mantida na exportação.

O recorte segue os conteúdos das aulas 05 a 08 de Engenharia de Software: ator e casos de uso; mensagens e linhas de vida; decisões, guardas e estados; classes, visibilidade, associações, multiplicidades, interfaces e generalização. O código Java usa Controller → Repository → PostgreSQL, sem uma camada Service adicional.

No MVP, cadastrar, editar e excluir despesas exige uma viagem aprovada e em BRL. Consulta e exportação mantêm a moeda da viagem. A referência do comprovante é textual; o MVP não faz upload de arquivos nem autenticação de usuários.

Getters, setters, classes auxiliares e parte das colunas de `LinhaRelatorio` foram omitidos no diagrama de classes para facilitar a leitura. O diagrama de sequência mostra o fluxo principal; a especificação em `../especificacao-mvp.md` registra os retornos 400, 404 e 409 e os demais desvios.

Os arquivos `.puml` são os roteiros anteriores de modelagem e permanecem disponíveis como referência. O `.vpp` contém a versão nativa revisada para uso no Visual Paradigm.
