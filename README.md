# Sistema de Controle de Viagens Corporativas — ControlTrip

> Trabalho Final Integrado — Programação II, Engenharia de Software I e Banco de Dados II
>
> Ciência da Computação | UNOESC São Miguel do Oeste | 2026/02
>
> Professores: Otília Donato Barbosa, Franciele Carla Petry e Roberson Junior Fernandes Alves

---

## Resumo

O **ControlTrip** organiza despesas de viagens corporativas e apoia a prestação de contas dos colaboradores. Este trabalho apresenta a evolução do modelo de Banco de Dados I para um MVP em Java, com persistência no PostgreSQL e documentação de Engenharia de Software. O recorte aprovado para esta entrega contempla o cadastro, a consulta, a edição e a exclusão de despesas em viagens previamente cadastradas, o cálculo de totais e a exportação de relatórios em CSV. A implementação utiliza Java 21, Spring Boot e JPA/Hibernate, na estrutura de classes trabalhada em aula. O banco conserva os cadastros e relacionamentos originais e acrescenta uma view, auditoria, gatilhos, procedures e grupos de acesso. Os valores monetários são tratados com precisão decimal e os totais respeitam a moeda de cada viagem. O código aplica encapsulamento, herança e polimorfismo e possui documentação JavaDoc. Os testes e as evidências registradas verificam validações, persistência, relatórios e regras de acesso. A aprovação completa de viagens, a autenticação web e a conversão histórica de moedas permanecem como evoluções do produto.

**Palavras-chave:** Java. PostgreSQL. Despesas de viagem. Programação orientada a objetos.

---

## Introdução e modelo de negócio

O controle de gastos em deslocamentos corporativos exige relacionar cada lançamento à viagem, classificar a despesa e disponibilizar informações para a prestação de contas. O ControlTrip modela funcionários, centros de custo, destinos, ordens de serviço, moedas, viagens e despesas.

No MVP, o colaborador seleciona uma viagem existente e registra categoria, data, pagamento, valor, referência do comprovante e observação. A página apresenta os lançamentos e o total atualizado e permite exportar os dados para uma planilha. A referência do comprovante é textual, como `nota-hotel.pdf`; não há upload do arquivo.

O escopo desta etapa foi aprovado como **CRUD de despesas**. A escrita é permitida para viagens com status **APROVADO** e moeda **BRL**; outras viagens podem ser consultadas e exportadas na moeda original. A descrição completa do produto do semestre anterior está no [README de Banco de Dados I](docs/legado/README-BDI.md).

## Requisitos Funcionais

| ID | Descrição no MVP | Caso de uso |
| --- | --- | --- |
| CT-RF10 | Registrar despesa com categoria, data, pagamento, valor, referência textual do comprovante e observação. | UC05 |
| CT-RF11 | Calcular o total das despesas da viagem na moeda original. | UC01 |
| CT-RF13 | Consultar o relatório detalhado da viagem selecionada. | UC01 |
| CT-RF18 | Editar uma despesa preservando seu identificador e sua viagem. | UC06 |
| CT-RF19 | Excluir uma despesa após confirmação. | UC07 |
| CT-RF20 | Exportar o relatório com cabeçalho, lançamentos e total em CSV. | UC08 |

A [especificação do MVP](docs/especificacao-mvp.md) contém as regras, pré-condições, fluxo principal, alternativas e rastreabilidade. Os cadastros de apoio e as viagens são preparados por SQL. Cadastro de viagens pela interface, fluxo completo de aprovação, login web e conversão histórica de moedas são evoluções.

## Requisitos Não Funcionais

| ID | Descrição |
| --- | --- |
| RNF01 | Persistir os dados no PostgreSQL local; o ambiente atual utiliza PostgreSQL 18. |
| RNF02 | Manter o modelo relacional organizado em cadastros e associações, com justificativas de normalização até a 3FN. |
| RNF03 | Proteger os campos obrigatórios com NOT NULL e os relacionamentos com chaves estrangeiras. |
| RNF04 | Exigir CPF único com 11 caracteres numéricos por UNIQUE e CHECK. |
| RNF05 | Utilizar NUMERIC para valores e cotações; no Java, utilizar BigDecimal para despesas e totais. |
| RNF06 | Validar a ordem entre início e término da viagem por CHECK. |
| RNF07 | Validar o prazo de fechamento em relação à data de criação por CHECK. |
| RNF08 | Restringir os estados da viagem e as formas de pagamento aos valores previstos no banco. |
| RNF09 | Impedir exclusões de cadastros referenciados com RESTRICT. |
| RNF10 | Preservar as cascatas de despesas e participantes definidas para exclusão de viagem. |
| RNF11 | Manter índices para relacionamentos, situação e buscas por período. |

---

## Diagrama Entidade-Relacionamento

![Diagrama Entidade-Relacionamento — ControlTrip](docs/diagrama-er.png)

O esquema atual possui **11 tabelas, 48 campos e 10 chaves estrangeiras**. A notação apresenta PK, FK, unicidade, cardinalidades e campos obrigatórios. `viagem_funcionario` possui chave primária composta. A auditoria guarda IDs históricos sem FK para manter os eventos após a exclusão da despesa. Somente `antes` e `depois` da auditoria aceitam NULL.

- [Modelo relacional e normalização](docs/diagrama-relacional.md).
- [Dicionário de dados das 11 tabelas](docs/dicionario-de-dados.md).
- [ER em PDF vetorial](docs/diagrama-er.pdf), [SVG editável](docs/diagrama-er.svg) e [fonte Mermaid](docs/diagrama-er.mmd).

## Tecnologias Utilizadas

| Tecnologia | Finalidade |
| --- | --- |
| Java 21 | Entidades, regras de validação e geração de relatórios. |
| Spring Boot 4.1.1 | Inicialização da aplicação e API HTTP. |
| Spring Data JPA / Hibernate | Mapeamento e persistência dos dados. |
| PostgreSQL 18 | Tabelas, relacionamentos, view, constraints, gatilhos e procedures. |
| HTML, CSS e JavaScript | Página de consulta e manutenção das despesas. |
| Bootstrap Icons | Ícones junto aos textos dos controles. |
| OpenCSV 5.12.0 | Exportação dos lançamentos em CSV. |
| Maven Wrapper | Construção, dependências, testes e JavaDoc. |
| Git / GitHub | Versionamento do código e da documentação acadêmica. |

## Arquitetura e conceitos de POO

O fluxo da aplicação é **navegador → controller → repository → PostgreSQL**. Os pacotes `model`, `controller` e `repository` seguem a estrutura estudada em Programação II. As classes de relatório ficam no pacote `relatorio`.

| Conceito | Implementação |
| --- | --- |
| Encapsulamento | Atributos privados, métodos de acesso e validação em `Despesa`. |
| Herança | `RelatorioParaApi` e `RelatorioCsv` estendem `RelatorioDespesas<T>`. |
| Polimorfismo | `gerar()` utiliza `formatar()`, sobrescrito para JSON e CSV. |
| Classe abstrata | `RelatorioDespesas<T>` compartilha consulta e preparação do relatório. |
| Enumeração | `Pagamento` representa os métodos de pagamento permitidos. |
| JavaDoc | Classes e operações documentadas no código e exportadas em HTML. |

A hierarquia dos relatórios possui estrutura de Template Method. O trabalho demonstra os conceitos de POO exigidos; não declara uma implementação de Factory Method, Adapter ou Observer.

## Relação com o Exemplo do Professor

O [exemplo do professor](https://github.com/robersonjfa/bd2-exemplo-hotel) orienta a organização em `java/`, `sql/` e `docs/`, a documentação e os recursos de banco. O ControlTrip preserva o formato acadêmico e a autoria da sua main e utiliza Spring/JPA com controller/repository, conforme Programação II. O exemplo utiliza JDBC/DAO/service e menu de console.

O CRUD do ControlTrip grava via JPA e demonstra as duas procedures no SQL; a exclusão de despesas é permitida ao operador e fica registrada na auditoria. O backup utiliza PowerShell no Windows. A [comparação completa](docs/atendimento-requisitos.md) relaciona essas escolhas aos requisitos oficiais.

## Telas do sistema

![Consulta e manutenção de despesas](docs/imagens/tela-despesas.jpg)

Captura de um ensaio anterior: seleção da viagem, responsável, situação, total, tabela, edição, exclusão e exportação. Os valores dessa imagem pertencem ao ensaio registrado. O roteiro atual prepara Hospedagem de R$ 120,00 e cadastra Alimentação de R$ 80,00, depois editada para R$ 85,00.

## Diagramas UML

O [projeto nativo do Visual Paradigm](docs/uml/ControlTrip_MVP.vpp) contém os cinco diagramas UML. O [guia de leitura](docs/uml/LEIA-ME.md) explica o recorte de cada um. O ER dentro desse `.vpp` ainda é legado; o ER atual de 11 tabelas é o apresentado acima em PNG/PDF/SVG.

### Casos de uso

![Casos de uso](docs/uml/imagens/01-UML-01-Casos-de-uso-MVP.png)

O colaborador consulta, cadastra, edita, exclui e exporta despesas.

### Classes

![Classes do CRUD e dos relatórios](docs/uml/imagens/02-UML-02-Classes-CRUD-e-relatorios.png)

As entidades, repositories e classes de relatório representam o recorte implementado. Getters, setters e parte dos membros foram omitidos para facilitar a leitura.

### Atividades

![Atividades de registro](docs/uml/imagens/03-UML-03-Atividades-Registrar-despesa.png)

O cadastro inclui preenchimento, validação, gravação, auditoria, sucesso e falhas.

### Estados

![Estados da viagem](docs/uml/imagens/04-UML-04-Estados-da-viagem-Evolucao-planejada.png)

O diagrama documenta o ciclo completo planejado. O MVP consulta os estados e restringe a escrita; as transições do fluxo de aprovação são evolução do produto.

### Sequência

![Sequência do UC05](docs/uml/imagens/05-UML-05-Sequencia-UC05-fluxo-principal.png)

O diagrama apresenta o fluxo principal do cadastro. As alternativas estão na especificação e no diagrama de atividades.

---

## Estrutura do Repositório

| Caminho | Conteúdo |
| --- | --- |
| `README.md` | Apresentação do trabalho, requisitos, modelagem, resultados e execução. |
| `java/` | Projeto Maven, código Java, página e testes. |
| `scripts/` | Preparação, inicialização, logins, backup e verificação no Windows. |
| `sql/01_create_database.sql` | Referência de criação da base no formato do projeto original. |
| `sql/02_create_tables.sql` | Tabelas, chaves e constraints. |
| `sql/03_indexes.sql` | Índices do modelo. |
| `sql/04_dados_exemplo.sql` | Dados fictícios de demonstração. |
| `sql/05_consultas.sql` | Cinco relatórios atuais, com view e agregações. |
| `sql/06_recursos_mvp.sql` | View, auditoria, dois gatilhos e duas procedures. |
| `sql/07_papeis.sql` | Grupos e concessões de acesso. |
| `sql/legado/` | Consultas preservadas de Banco de Dados I. |
| `docs/diagrama-relacional.md` | Modelo atual e justificativas de normalização. |
| `docs/dicionario-de-dados.md` | Tipos, chaves, nulidade e restrições do esquema atual. |
| `docs/uml/` | Diagramas nativos, imagens e roteiros. |
| `docs/apresentacao/` | Slides, roteiro, apoios do ER e conferência da entrega. |
| `docs/evidencias/` | Registros de teste identificados por data e escopo. |
| `docs/legado/` | Documentação histórica do semestre anterior. |

As tabelas e os índices originais foram preservados. A sequência SQL principal está em `sql/`, seguindo a organização da `main`. Os arquivos antigos de modelo, dicionário e consultas estão identificados nas pastas de legado.

## Como Executar

Instale Git, JDK 21 e PostgreSQL 18. Configure `JAVA_HOME` para o JDK 21. Na primeira execução, o Maven Wrapper baixa o Maven e as dependências.

```powershell
git clone --branch mvp-integrado-20261129-211502 https://github.com/SimoneAparecidaTP/ControlTrip.git
Set-Location -LiteralPath '.\ControlTrip'
.\scripts\Preparar-Banco.ps1
.\scripts\Configurar-Acessos.ps1
.\scripts\Iniciar-Aplicacao.ps1
```

O MVP está na branch indicada no comando; a `main` ainda preserva a entrega de Banco de Dados I. Se o Windows bloquear os scripts, habilite a execução somente na janela atual:

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
```

Os arquivos de relatório (`05_consultas.sql`) devem ser executados depois da preparação, pois dependem da view do SQL 06.

O preparo cria `.env` a partir de `.env.example`, configura uma base própria em `.postgres/data` e carrega os SQLs do MVP. Os logins e as senhas ficam no `.env`, fora do Git. Cada integrante utiliza sua própria base local. O script preserva os dados se a base já estiver preparada; para receber atualizações de `06` e `07`, execute novamente `Preparar-Banco.ps1`.

| Recurso | Endereço ou arquivo |
| --- | --- |
| Página e API | [http://127.0.0.1:8081](http://127.0.0.1:8081) |
| PostgreSQL / DBeaver | `127.0.0.1:5433`, banco `controltrip` |
| JavaDoc gerado | `java/target/reports/apidocs/index.html` |

Para retomar no Windows, abra `Iniciar-ControlTrip.cmd` e mantenha a janela aberta. `Ctrl+C` encerra a aplicação Java. Para outra porta, execute `scripts/Iniciar-Aplicacao.ps1 -Porta 8082`. Pela IDE, configure `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` e, se necessário, `SERVER_PORT`.

No Eclipse, importe `java/pom.xml` como projeto Maven e selecione JDK 21. Os scripts `Iniciar-Banco.ps1` e `Parar-Banco.ps1` controlam a base local. Consulte o [guia do PostgreSQL](docs/ambiente-postgresql.md) para detalhes do ambiente.

## Consultas e Relatórios

Os cinco relatórios abaixo estão em [`sql/05_consultas.sql`](sql/05_consultas.sql). A view une despesa, viagem, categoria e moeda, mantendo uma linha por despesa. Os participantes da viagem não são unidos às linhas usadas na soma, evitando duplicação de valores. As agregações separam as moedas.

| Consulta | Resultado | Recursos SQL |
| --- | --- | --- |
| 1 | Despesas detalhadas de uma viagem | View com JOINs, filtro e ordenação. |
| 2 | Quantidade e total por viagem e moeda | COUNT, SUM e GROUP BY. |
| 3 | Quantidade, total e média por categoria e moeda | COUNT, SUM, AVG e GROUP BY. |
| 4 | Total mensal por moeda | DATE_TRUNC, SUM e GROUP BY. |
| 5 | Responsável, setor, situação e total da viagem | JOIN, LEFT JOIN, COALESCE, SUM e GROUP BY. |

```sql
-- Uma viagem é uma linha por despesa, independentemente do número de participantes.
SELECT * FROM vw_despesas_por_viagem
WHERE viagemid = (SELECT id FROM viagem WHERE justificativa = 'Demonstração MVP A')
ORDER BY data, id;

-- Totais em moeda original, sem somar moedas diferentes.
SELECT viagemid, moeda, count(*) AS quantidade, sum(valor) AS total
FROM vw_despesas_por_viagem GROUP BY viagemid, moeda ORDER BY viagemid;

SELECT categoria, moeda, count(*) AS quantidade, sum(valor) AS total, avg(valor) AS media
FROM vw_despesas_por_viagem
GROUP BY categoria, moeda ORDER BY categoria, moeda;

SELECT date_trunc('month', data)::date AS mes, moeda, sum(valor) AS total
FROM vw_despesas_por_viagem GROUP BY mes, moeda ORDER BY mes, moeda;

SELECT v.id, f.nome AS responsavel, s.nome AS setor, v.status,
       coalesce(sum(d.valor), 0) AS total, m.unidade_monetaria AS moeda
FROM viagem v JOIN funcionario f ON f.id = v.funcionarioid
JOIN setor s ON s.id = v.setorid JOIN moeda m ON m.id = v.moedaid
LEFT JOIN vw_despesas_por_viagem d ON d.viagemid = v.id
GROUP BY v.id, f.nome, s.nome, m.unidade_monetaria ORDER BY v.id;
```

## Validação, acesso e auditoria

O formulário e a API exigem dados válidos. O banco complementa a validação com constraints e gatilhos. A API retorna 400 para dados inválidos, 404 para registros ausentes e 409 para conflitos de elegibilidade ou integridade. As consultas usam parâmetros vinculados e o CRUD utiliza JPA.

| Recurso | Implementação |
| --- | --- |
| Elegibilidade da escrita | Viagem aprovada em BRL, conferida no Java e no gatilho. |
| Integridade monetária | Valor positivo, NUMERIC(15,2) e BigDecimal. |
| Gatilhos | `tg_validar_despesa_mvp` e `tg_auditar_despesa`. |
| Procedures | `sp_registrar_despesa` e `sp_corrigir_despesa`. |
| Operador | Grupo `controltrip_operador`, login `controltrip_app`, com CRUD e execução das procedures. |
| Consulta | Grupo `controltrip_consulta`, login `controltrip_auditor`, com leitura dos relatórios. |
| Auditoria | Operação, usuário da sessão, horário e snapshots antes/depois em JSONB. |

Os dois grupos recebem SELECT em `setor` para executar a quinta consulta. As permissões são do PostgreSQL; o MVP não possui login na página. A API grava por JPA e as procedures são demonstradas no aceite SQL. Consulte as [políticas de acesso](docs/politicas-de-acesso.md).

## Backup, Testes e JavaDoc

Com o banco funcionando, `scripts/Backup-Restore.ps1` gera o dump e confere a restauração em uma base separada. Os arquivos ficam em `backups/`, fora do Git. Para restaurar em uma base nova e vazia, utilize `scripts/Preparar-Banco.ps1 -BackupPath '.\backups\seu-backup.dump'`. A restauração é recusada quando já existem tabelas. Veja o [procedimento completo](docs/backup-restore.md).

Na pasta `java/`:

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
.\mvnw.cmd org.apache.maven.plugins:maven-javadoc-plugin:3.12.0:javadoc
```

O roteiro `scripts/Verificar-Entrega.ps1` verifica construção, backup/restore, regras SQL, integração em uma cópia separada e JavaDoc. Os registros disponíveis incluem cinco testes unitários e o aceite HTTP de 46 conferências de 29/11/2026. Os resultados têm data e escopo próprios em [verificação do MVP](docs/verificacao-mvp.md); a conferência técnica e acadêmica está em [atendimento aos requisitos](docs/atendimento-requisitos.md).

## Metodologia de Planejamento

O trabalho utiliza um quadro documental com as etapas **A fazer → Em andamento → Em revisão → Concluído**. O [planejamento da reta final](docs/planejamento.md), iniciado em 02/12/2026, reúne os artefatos existentes e as tarefas restantes, com critérios de conclusão e responsáveis a confirmar pela equipe. Os registros devem ser atualizados conforme as atividades são executadas e revisadas.

## Apresentação

A apresentação de **03/12/2026** possui nove slides principais e três apoios do ER, com duração prevista de dez minutos para quatro integrantes. Os apoios ficam ocultos na sequência normal do PowerPoint e são acessados pelos botões do slide 3; no PDF, aparecem ao final com links de navegação.

- [PowerPoint editável](docs/apresentacao/ControlTrip_Apresentacao.pptx).
- [Apresentação em PDF](docs/apresentacao/ControlTrip_Apresentacao.pdf).
- [Roteiro de falas, demonstração e perguntas](docs/apresentacao/ControlTrip_Roteiro.pdf).
- [Conferência da entrega](docs/apresentacao/ControlTrip_Conferencia.pdf).

Para o demo, prepare Hospedagem de R$ 120,00 em uma viagem aprovada em BRL. Cadastre Alimentação de R$ 80,00, edite para R$ 85,00, cadastre e exclua um gasto temporário e exporte o CSV. O total final será R$ 205,00 sobre essa base preparada. Faça o ensaio com cronômetro e mantenha o PDF e as capturas disponíveis para o plano B.

## Resultados e Conclusões

O recorte implementado integra a interface, a API Java e o PostgreSQL para registrar, consultar, editar, excluir e exportar despesas. A persistência e as validações são complementadas pelos recursos do banco. A documentação descreve os relacionamentos e distingue o funcionamento atual das evoluções do produto.

As principais dificuldades envolveram configurar o ambiente local, conferir a prontidão do PostgreSQL e manter código, modelo e consultas coerentes. Os conceitos de POO foram aplicados nas entidades e na hierarquia de relatórios, e as consultas relacionais permitiram consolidar os gastos sem misturar moedas nem duplicar despesas pelos participantes.

Os próximos passos do produto incluem autenticação web, aprovação completa das viagens e conversão histórica de moedas. A entrega acadêmica deve conferir o formato do artigo no modelo UNOESC, registrar o uso do planejamento e cumprir as avaliações individuais previstas nas disciplinas.

---

## Desenvolvedores

<table>
  <tr>
    <td align="center">
      <img src="https://github.com/Arthur-AHC.png" width="100"><br/>
      <strong>Arthur Huf Coliselli</strong><br/>
      Matrícula: 446863
    </td>
    <td align="center">
      <img src="https://github.com/brunohjandt.png" width="100"><br/>
      <strong>Bruno Jandt</strong><br/>
      Matrícula: 448409
    </td>
    <td align="center">
      <img src="https://github.com/RafaelHammesFeil.png" width="100"><br/>
      <strong>Rafael Hammes Feil</strong><br/>
      Matrícula: 373989
    </td>
    <td align="center">
      <img src="https://github.com/SimoneAparecidaTP.png" width="100"><br/>
      <strong>Simone A. Trombini Perosso</strong><br/>
      Matrícula: 350375
    </td>
  </tr>
</table>

## Referências

- UNOESC. [Trabalho Final Integrado — Programação II, Engenharia de Software I e Banco de Dados II](https://on.unoesc.edu.br/course/section.php?id=187652). 2026/02.
- UNOESC. [Programação II — Trabalho final e avaliações individuais](https://on.unoesc.edu.br/course/section.php?id=143287). 2026/02.
- UNOESC. [Engenharia de Software I — Apresentação dos trabalhos](https://on.unoesc.edu.br/course/section.php?id=143241). 2026/02.
- ALVES, Roberson Junior Fernandes. [Exemplo de projeto para Banco de Dados II](https://github.com/robersonjfa/bd2-exemplo-hotel).
- EQUIPE CONTROLTRIP. [Versão de Banco de Dados I](docs/legado/README-BDI.md). 2026/01.

---

*Trabalho Final Integrado — Ciência da Computação — UNOESC São Miguel do Oeste — 2026/02.*
