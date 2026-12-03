# Atendimento aos requisitos do trabalho integrado

Conferência de **02/12/2026**, comparando as orientações do portal das três disciplinas com o repositório atual. A equipe confirmou que os professores aprovaram o recorte de **MVP de CRUD de despesas**. As funções futuras do produto não são apresentadas como implementadas.

## Programação II

| Critério | Situação | Evidência ou ação |
| --- | --- | --- |
| 1. Implementação do projeto proposto | Implementado no recorte aprovado | Cadastro, listagem, edição, exclusão, totais e CSV de despesas em viagens existentes. |
| 2. Encapsulamento, herança e polimorfismo | Implementados | Atributos privados de `Despesa`; `RelatorioParaApi` e `RelatorioCsv` herdam de `RelatorioDespesas<T>` e sobrescrevem `formatar()`. |
| 3. JavaDoc | Disponível | Documentação das classes e operações; geração verificada sem avisos na revisão técnica. |
| 4. Legibilidade e convenções Java | Organizado conforme a aula | Pacotes `model`, `controller`, `repository` e `relatorio`; clareza final sujeita à avaliação docente. |
| 5. Persistência | Implementada e com evidência | PostgreSQL/JPA; aceite de 29/11 confere os dados após reiniciar o JAR. |
| 6. Recursos adicionais | Implementados | CSV, totais, auditoria e validações do recorte. |
| 7. GitHub | Publicação parcial | MVP publicado em `mvp-integrado-20261129-211502`, commit `2c92ec8`. A revisão atual precisa de novo commit/push. |
| 8. Apresentação oral | Material preparado | Nove slides principais, três apoios ER e roteiro para quatro integrantes. Ensaiar e apresentar em 03/12. |
| 9. Autoavaliação | Entrega individual | Enviar nota e justificativa no portal até 02/12. |
| 10. Avaliação dos colegas | Entrega individual | Cada integrante deve enviar as notas justificadas dos colegas até 02/12. |

A hierarquia de relatórios tem estrutura de Template Method. O enunciado não exige implementação explícita de Factory Method, Adapter ou Observer. Esses padrões não são declarados como recursos do MVP.

## Engenharia de Software I

| Critério | Situação | Evidência ou ação |
| --- | --- | --- |
| Casos de uso a partir dos requisitos | Disponível | [Especificação](especificacao-mvp.md), rastreabilidade e diagrama nativo. |
| Sequência | Disponível com recorte | Fluxo principal do UC05; alternativas na especificação e nas atividades. |
| Atividades | Disponível | Cadastro, validação, gravação, auditoria e falhas. |
| Estados | Disponível como evolução planejada | O ciclo de estados foi projetado; as transições completas não são executadas pelo MVP. |
| Classes | Disponível | Entidades, controller, repositories e hierarquia de relatórios. |
| Metodologia de planejamento | Em acompanhamento | [Quadro documental](planejamento.md) iniciado em 02/12. A equipe precisa atualizar responsáveis, revisão e evidências de uso. |
| Git/GitHub | Publicação parcial | Código do MVP publicado; atualização da documentação e dos artefatos ainda local. |
| Apresentação oral | Individual | Apresentação de 03/12 no Laboratório Verde, conforme a página da aula. |

Os cinco UMLs estão em `uml/ControlTrip_MVP.vpp` e nas imagens exportadas. O ER dentro do `.vpp` permanece legado; o modelo de banco atual é o [ER em PDF](diagrama-er.pdf), PNG e SVG. A exigência de banco solicita um diagrama legível; não determina a extensão `.vpp` para o ER.

Em 19/11 também houve uma atividade parcial de Engenharia: vídeo com a tela e pelo menos um estudante com a câmera ligada, explicando a modelagem, publicado em ferramenta de vídeo e apresentado por link no fórum com os nomes dos integrantes. A confirmação dessa entrega deve ser feita pelo grupo; essa atividade não deve ser confundida com o roteiro de slides da apresentação final.

## Banco de Dados II

| Critério | Situação | Evidência ou ação |
| --- | --- | --- |
| Modelo lógico e normalização | Disponível | [Modelo atual](diagrama-relacional.md), 11 tabelas, 48 campos, 10 FKs e justificativas de normalização. |
| Relatórios com junções e views | Implementados no MVP | Cinco consultas em `sql/05_consultas.sql`, baseadas na view com JOINs e em agregações. |
| Criação, índices e constraints | Disponível | Sequência principal `sql/01` a `sql/07`. |
| Usuários, grupos e privilégios | Implementados; correção a validar | Operador e consulta possuem evidências de autenticação/acesso. O SELECT novo em `setor` precisa ser reaplicado e testado na base existente. |
| Dois ou mais gatilhos | Implementados | `tg_validar_despesa_mvp` e `tg_auditar_despesa`. |
| Dois procedimentos armazenados | Implementados | `sp_registrar_despesa` e `sp_corrigir_despesa`, demonstrados no aceite SQL. A API usa JPA. |
| Backup e restore | Disponível com evidência | Script de dump e restauração em outra base; registro aprovado de 29/11. |
| README | Conteúdo reunido; formato a conferir | Oito itens técnicos do enunciado reunidos no README e nos documentos ligados. O formato deve ser conferido com o modelo UNOESC. |
| Apresentação oral | Material preparado | Relatórios, ER, decisões, CRUD e validações previstos nos slides. A execução é individual. |

## Relação com o exemplo do professor

A organização adota um meio-termo entre a main do ControlTrip e o [exemplo de Banco de Dados II](https://github.com/robersonjfa/bd2-exemplo-hotel). A main orienta a identidade, autoria e estrutura acadêmica do README. O exemplo orienta as pastas e os componentes da entrega integrada. A implementação Java conserva os conteúdos de Programação II.

| Aspecto | Exemplo do professor | ControlTrip |
| --- | --- | --- |
| Organização | java/, sql/ e docs/ | Mesmas pastas, com scripts PowerShell de apoio no Windows. |
| README | Resumo, requisitos, ER, tecnologias, execução e desenvolvedores | Mesma organização acadêmica, com telas, resultados, planejamento e conclusões. |
| Java | Java 17, JDBC, DAO e service | Java 21, Spring/JPA, model, controller e repository, conforme a aula. |
| POO | Herança de Pessoa e interface Auditavel | Hierarquia abstrata de relatórios, sobrescrita de formatar() e encapsulamento de entidades. |
| Interface | Menu de console | Navegador com HTML, CSS e JavaScript. |
| Recursos SQL | Views, perfis, triggers e procedures em arquivos próprios | Uma view, dois perfis, dois gatilhos e duas procedures; recursos agrupados no SQL 06 e privilégios no SQL 07. |
| Uso de procedures | Service delega as transições ao banco | Procedures demonstradas no aceite SQL; a API grava com JPA e os gatilhos mantêm as regras. |
| Exclusão | Exemplo hoteleiro restringe DELETE nas transações | O operador exclui despesas do CRUD aprovado; a auditoria preserva o evento. |
| Backup | Script bash com pg_dump/restore | PowerShell com dump e conferência da restauração em outra base. |
| UML | Diagramas em Markdown/Mermaid | Cinco UMLs nativos no Visual Paradigm, com PNGs; ER atual em PNG/PDF/SVG/Mermaid. |

As escolhas do domínio hoteleiro não são repetidas como exigências universais. O enunciado integrado exige os recursos e os conceitos; a equipe confirmou a aprovação do recorte de CRUD de despesas.

No preparo, o script executa tabelas, índices e dados e depois aplica os recursos do MVP e os papéis. O arquivo 05 contém os relatórios e deve ser executado depois da preparação, pois utiliza a view criada pelo arquivo 06.

## Artigo no README

O enunciado e a página de Banco de Dados II pedem um artigo no formato UNOESC, **publicado no README do GitHub em Markdown**. Não foi encontrada exigência de um arquivo Word/PDF separado como entrega obrigatória. A análise anterior que tratava a ausência desse arquivo separado como pendência foi corrigida.

| Conteúdo exigido | Local atual |
| --- | --- |
| Telas do sistema | Seção de telas no README e captura de ensaio em `imagens/`. |
| Scripts de criação | Sequência numerada em `sql/`, ligada no README. |
| Modelo relacional | ER no README e [modelo detalhado](diagrama-relacional.md). |
| Diagramas UML | Cinco imagens no README e projeto nativo. |
| SELECTs dos relatórios | Código das cinco consultas no README e em `sql/05_consultas.sql`. |
| Dicionário de dados | [Dicionário das 11 tabelas](dicionario-de-dados.md). |
| Modelo de negócio | Resumo, introdução e escopo no README. |
| Conclusões | Seção de resultados e conclusões no README. |

O README foi reorganizado com base na `main`: resumo, requisitos funcionais e não funcionais, ER, tecnologias, estrutura, execução e desenvolvedores. Foram acrescentados os elementos do trabalho integrado, preservando a documentação anterior em `legado/`.

O modelo TCC em DOCX e o PDF de normas ABNT foram identificados no portal. Não foi possível concluir a leitura integral desses dois anexos nesta consulta. Portanto, o formato exato do modelo não é declarado como atendido integralmente.

## Prazos confirmados no portal

| Item | Data | Ação |
| --- | --- | --- |
| Compartilhar o repositório com a professora `otiliadb` | 02/12/2026 | Conferir convite e acesso na conta proprietária. Não foi possível confirmar essa permissão pela conexão GitHub disponível. |
| Autoavaliação e notas justificadas dos colegas | 02/12/2026 | Cada integrante envia pela tarefa do portal. O aviso informa que a ausência da nota resulta em zero naquele critério. |
| Apresentação final | 03/12/2026 | Ensaiar dez minutos; todos os quatro integrantes falam. |

## Evidências e limites da conferência

- Revisão técnica anterior: cinco testes unitários aprovados, JAR reconstruído e JavaDoc sem avisos. As datas estão nos registros correspondentes.
- Integração HTTP: último aceite completo registrado em 29/11/2026, com 46 conferências e duas inicializações do JAR.
- ER: conferido contra o catálogo versionado, com 46 campos NOT NULL e dois opcionais em auditoria.
- SQL: a permissão de SELECT em `setor` foi corrigida no arquivo. O teste dinâmico separado não iniciou; a conferência dessa correção permaneceu estática.
- As alterações atuais ainda precisam ser publicadas. O remoto consultado em 02/12 continuava em `2c92ec8` na branch do MVP.

## Fontes consultadas

- [Programação II — Trabalho final, prazos e critérios](https://on.unoesc.edu.br/course/section.php?id=143287).
- [Tarefa de autoavaliação e avaliação dos colegas](https://on.unoesc.edu.br/mod/assign/view.php?id=154382).
- [Banco de Dados II — Trabalho Final Integrado](https://on.unoesc.edu.br/course/section.php?id=187652).
- [Enunciado completo disponibilizado em PDF](https://on.unoesc.edu.br/mod/resource/view.php?id=120414), com cópia local de duas páginas utilizada na conferência.
- [Engenharia de Software I — Aula de 03/12](https://on.unoesc.edu.br/course/section.php?id=143241).
- [Engenharia de Software I — Atividade parcial de 19/11](https://on.unoesc.edu.br/course/section.php?id=143239).

O conjunto técnico atende ao recorte de MVP aprovado informado pela equipe. A conclusão da entrega depende também da publicação, da conferência do artigo, do acompanhamento do planejamento e das atividades individuais; não há garantia de pontuação integral.
