# Atendimento aos requisitos do trabalho integrado

Conferência de 29/11/2026, considerando o enunciado do Trabalho Final Integrado e o recorte de MVP descrito na especificação. A execução do sistema e a conclusão da entrega acadêmica são verificações distintas.

## Estrutura estudada em Programação II

O backend mantém os pacotes `model`, `repository` e `controller`, com `@Entity`, relacionamentos JPA, `JpaRepository`, `@RestController`, `@RequestBody` e `ResponseEntity`, conforme a Parte 10a de Spring Boot API. A persistência usa Java 21 e PostgreSQL, conteúdos da Parte 9. A exportação usa OpenCSV, estudado na Parte 6.

O fluxo é página → controller → repository → PostgreSQL. As validações do recorte estão nas entidades e no controller, complementadas pelas restrições e gatilhos do banco.

| Conceito | Aplicação no código |
| --- | --- |
| Encapsulamento | Atributos privados, getters, setters e operações `validar()` e `atualizar()` em `Despesa`. |
| Herança | `RelatorioParaApi` e `RelatorioCsv` estendem `RelatorioDespesas<T>`. |
| Polimorfismo | O controller usa referências do tipo base; `gerar()` chama `formatar()`, sobrescrito nas subclasses. |
| Classe abstrata e sobrescrita | `RelatorioDespesas<T>` define o comportamento comum e a operação abstrata `formatar()`, conforme as Partes 2e e 2f. |
| Interfaces | Repositories estendem as interfaces do Spring Data. |
| Enumeração | `Pagamento` representa as formas de pagamento permitidas pelo banco. |

A hierarquia de relatórios tem a estrutura de Template Method: o algoritmo de consulta e preparação é fixo em `gerar()`, e a formatação varia por sobrescrita. Esse é um padrão comportamental. O MVP não implementa explicitamente Factory Method, Adapter ou Observer, estudados no artigo de padrões. O enunciado do trabalho integrado exige os conceitos de POO; não exige esses padrões específicos.

## Programação II

| Critério | Situação | Evidência ou pendência |
| --- | --- | --- |
| 1. Implementação | Atendido no MVP | CRUD de despesas, consulta de viagens, total e CSV. O sistema completo de viagens permanece como evolução. |
| 2. Encapsulamento, herança e polimorfismo | Implementados | Entidades e hierarquia de relatórios descritas acima. |
| 3. JavaDoc | Implementado | HTML gerado sem avisos de documentação após a revisão de construtores, constantes e contratos. |
| 4. Legibilidade e convenções Java | Implementado, sujeito à avaliação | Pacotes, classes, métodos e responsabilidades organizados conforme o exemplo de aula. |
| 5. Persistência | Atendido | PostgreSQL/JPA; integração confere os dados após reiniciar o JAR. |
| 6. Funcionalidades adicionais | Atendido | CSV, totais, auditoria e validações do recorte. |
| 7. GitHub | Pendente de publicação | O código atual precisa ser commitado e disponibilizado no repositório do grupo. |
| 8. Apresentação oral | Pendente | Preparação, ensaio e apresentação de cada integrante. |
| 9. Autoavaliação | Individual | Cada integrante deve preencher conforme a orientação da disciplina. |
| 10. Avaliação dos colegas | Individual | Depende da avaliação feita pela equipe. |

Os cinco testes unitários e as 46 conferências de integração registrados nas evidências são apoio técnico; não substituem a avaliação individual ou a conferência do professor.

## Engenharia de Software I

| Exigência | Situação |
| --- | --- |
| Casos de uso, sequência, atividades, estados e classes | Os cinco diagramas nativos estão no `.vpp`, com imagens exportadas. Falta a revisão final entre diagramas, requisitos e código. |
| Coerência do recorte | O diagrama de estados representa o ciclo completo planejado. O diagrama de sequência mostra o fluxo principal; os desvios estão na especificação e no diagrama de atividades. |
| Metodologia de planejamento | O Kanban está descrito na especificação. Ainda é necessário registrar o uso real pelo grupo, com tarefas, responsáveis, andamento e evidência da revisão. |
| Git/GitHub e apresentação | Publicação e apresentação ainda precisam ser concluídas. |

## Banco de Dados II

| Exigência | Situação |
| --- | --- |
| Modelo relacional e normalização | Modelo textual e dicionário atuais disponíveis. O ER legado do `.vpp` ainda precisa incluir `auditoria_despesa` e mostrar PK, FK, cardinalidades e NOT NULL de forma legível. |
| Relatórios com JOIN e views | Cinco consultas em `sql/relatorios.sql`, baseadas na view com junções e em agregações. Outros relatórios previstos para o produto completo não estão automaticamente cobertos por essas cinco consultas. |
| Scripts, índices e constraints | Disponíveis em `sql/init/`, com preparação pelo script local. |
| Usuários, grupos e privilégios | Operador e consulta configurados e testados. São logins do banco; não há login na página. |
| Dois gatilhos | Validação de despesas e auditoria implementadas e testadas. |
| Duas procedures | Registro e correção de despesas implementados e demonstrados no aceite SQL. O CRUD da API utiliza JPA. |
| Backup/restore | Dump local gerado e restaurado em banco separado, com comparação aprovada. |
| README e apresentação | O README atual é um guia de execução; falta organizar a entrega acadêmica e a apresentação. |

## Entrega acadêmica comum

O enunciado exige artigo no modelo da UNOESC e entrega no README em Markdown. É necessário organizar telas, scripts da base, modelo relacional, UML, consultas dos relatórios, dicionário, descrição do negócio e conclusões. Ter esses arquivos em pastas separadas ainda não equivale a concluir o artigo.

Para a apresentação, faltam os slides, a divisão das falas, o ensaio cronometrado e o plano B da demonstração. A existência dos diagramas e do CRUD não encerra essas atividades.
