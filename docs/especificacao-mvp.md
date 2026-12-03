# Especificação do MVP ControlTrip

O MVP registra e consulta despesas em viagens pré-cadastradas e exporta o relatório em CSV. Usa Java 21, Spring Boot 4.1.1 e os pacotes `model`, `repository` e `controller`, conforme o projeto local `progII` da disciplina. As classes de relatório aplicam herança e sobrescrita estudadas em POO. O banco mantém as dez tabelas legadas e acrescenta `auditoria_despesa`, totalizando 11 tabelas.

## Regras adotadas para a demonstração

O CRUD permite incluir, editar e excluir despesas de viagens com status **APROVADO** e moeda **BRL**. Essa correspondência foi adotada para usar os estados reais do ControlTrip. As viagens dos demais estados e moedas podem ser consultadas e exportadas. Cada total usa a moeda original da viagem. O cadastro registra uma referência textual do comprovante, como `nota-hotel.pdf`. A referência e a observação são obrigatórias no formulário.

O script `06_recursos_mvp.sql` acrescenta as viagens **Demonstração MVP A** e **Demonstração MVP B**. A regra de elegibilidade está no método `Viagem.isPermiteAlterarDespesas()` e no gatilho do banco. Os registros legados são carregados antes da criação dos gatilhos, preservando a base do semestre anterior.

## Requisitos e rastreabilidade

O prefixo CT identifica os requisitos do ControlTrip. Os números 10, 11 e 13 vêm do README legado. Os números 18 a 20 estendem a lista original. O levantamento da pasta de Engenharia de Software é uma referência para escrever os casos de uso. Seus identificadores pertencem àquele levantamento.

| Requisito | Descrição no MVP | Caso de uso | Evidência prevista |
| --- | --- | --- | --- |
| CT-RF10 | Registrar despesa com categoria, data, pagamento, valor, referência de comprovante e observação. | UC05 | POST válido, linha persistida e tela atualizada. |
| CT-RF11 | Calcular o total das despesas da viagem na moeda original. | UC01 | Lista e total conferidos com valores conhecidos. |
| CT-RF13 | Consultar o relatório detalhado por viagem. | UC01 | Consulta da view, JSON e tabela na página. |
| CT-RF18 | Editar os campos de uma despesa preservando seu ID e a viagem. | UC06 | PUT alterando R$ 80,00 para R$ 85,00. |
| CT-RF19 | Excluir uma despesa da viagem após confirmação. | UC07 | DELETE e histórico da exclusão no banco. |
| CT-RF20 | Exportar as linhas da viagem com cabeçalho e total em CSV. | UC08 | Arquivo UTF-8 aberto em uma planilha. |

Os valores são positivos, têm até 13 dígitos inteiros e duas casas decimais. O Java usa `BigDecimal` e o banco `NUMERIC(15,2)`. Campos inválidos retornam HTTP 400, registros ausentes retornam 404 e uma viagem inelegível retorna 409. A página informa o motivo e permite corrigir o formulário.

## UC05 Registrar despesa

**Ator** · Colaborador.

**Pré-condições** · Viagem selecionada, aprovada e em BRL. Categoria cadastrada. Aplicação conectada ao banco.

**Gatilho** · O colaborador escolhe Nova despesa.

1. A página abre o formulário associado à viagem selecionada.
2. O colaborador preenche os campos e escolhe Salvar despesa.
3. A página envia POST para `/api/viagens/{viagemId}/despesas`.
4. O controller confere a viagem, as validações de `Despesa` e a categoria.
5. O repository grava um novo lançamento. O gatilho confere a elegibilidade e registra a auditoria na mesma transação.
6. A API retorna 201. A página consulta novamente o relatório e mostra a linha e o total.

**Alternativas** · No passo 4, campos inválidos retornam 400 e a página conserva o formulário. Viagem ausente retorna 404. Viagem inelegível retorna 409. Se a gravação falhar, a transação é revertida. Se apenas a atualização da lista falhar após o sucesso da gravação, a mensagem informa que a despesa foi salva e pede recarregar a lista.

**Pós-condição** · Uma despesa e seu evento de auditoria são persistidos na viagem escolhida. Os fluxos de validação rejeitada mantêm o banco sem o novo lançamento.

## Diagramas e planejamento

O projeto nativo `docs/uml/ControlTrip_MVP.vpp` reúne cinco diagramas UML editáveis, revisados no Visual Paradigm 18.0 Community Edition. As imagens foram exportadas em `docs/uml/imagens/`. A notação segue as aulas 05 a 08. O diagrama de estados documenta a evolução planejada; a sequência mostra o fluxo principal do UC05, com as alternativas detalhadas no diagrama de atividades e nesta especificação. O diagrama relacional legado foi preservado como referência histórica. Os arquivos PlantUML permanecem como roteiros anteriores. Consulte `docs/uml/LEIA-ME.md` para os recortes adotados.

| Etapa Kanban | Critério de saída |
| --- | --- |
| A fazer | Tarefa com requisito, responsável e resultado esperado. |
| Em andamento | Código ou diagrama em elaboração. O grupo define o limite de WIP. |
| Em revisão | Outro integrante confere a tarefa e a evidência. |
| Concluído | Evidência registrada e critério de aceite atendido. |

## Origem dos scripts

`02_create_tables.sql`, `03_indexes.sql` e `04_dados_exemplo.sql` foram recuperados do repositório original, branch `main`, cuja versão consultada terminava no commit `44bdb8c710a9849bf9ef49df7ce8994acc402c92`. Os arquivos foram copiados sem edição e conferidos por SHA-256. O script `Preparar-Banco.ps1` cria o banco local `controltrip`. Executar os arquivos em `sql/` em ordem numérica carrega o legado e acrescenta os recursos do MVP.

O artigo final deve usar o modelo da UNOESC e incluir as imagens exportadas, o dicionário de dados completo, o modelo relacional, as capturas reais da aplicação e os resultados de verificação. O ciclo completo de aprovação, a autenticação e a conversão histórica fazem parte da evolução do produto.
