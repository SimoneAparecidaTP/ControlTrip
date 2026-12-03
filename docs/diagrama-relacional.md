# Modelo relacional do ControlTrip

O modelo corresponde ao esquema validado pelo Hibernate e pelo catálogo do PostgreSQL: 11 tabelas, 48 colunas e 10 chaves estrangeiras. A tabela `auditoria_despesa` complementa as dez tabelas do semestre anterior. O ER abaixo mostra PK, FK, UNIQUE, campos obrigatórios e cardinalidades em pé de galinha.

![Diagrama ER atual do ControlTrip](diagrama-er.png)

Abra o [PDF vetorial em A3](diagrama-er.pdf) para ampliar ou imprimir, o [SVG](diagrama-er.svg) para edição gráfica, ou a [fonte Mermaid](diagrama-er.mmd) para editar o modelo em texto.

**Leitura:** PK identifica cada registro; FK referencia outra tabela; UK indica uma restrição UNIQUE simples; NN significa NOT NULL. Na tabela `cidade`, a unicidade é do par `(nome, estadoid)`. A chave primária de `viagem_funcionario` é composta pelas duas FKs. Todos os relacionamentos físicos são de 1 para 0..N: cada dependente exige um principal, mas um principal pode existir sem dependentes.

A auditoria aparece separada porque `despesa_id` e `viagem_id` são referências históricas sem FK. Somente os campos `antes` e `depois` aceitam NULL; os demais 46 campos são NOT NULL. A view `vw_despesas_por_viagem` não é uma tabela.

O arquivo `uml/ControlTrip_MVP.vpp` ainda conserva o ER legado de dez tabelas. Para o esquema atual e a apresentação, use as exportações acima; a sincronização do ER nativo no Visual Paradigm permanece pendente.

## auditoria_despesa

```text
auditoria_despesa(id BIGINT PK, despesa_id INTEGER, viagem_id INTEGER, operacao VARCHAR(10), usuario TEXT, instante TIMESTAMPTZ, antes JSONB, depois JSONB)
```

## categoria

```text
categoria(id INTEGER PK, nome_da_categoria VARCHAR(30))
```

## cidade

```text
cidade(id INTEGER PK, nome VARCHAR(60), estadoid INTEGER FK)
```

## despesa

```text
despesa(id INTEGER PK, viagemid INTEGER FK, categoriaid INTEGER FK, data DATE, pagamento VARCHAR(25), valor NUMERIC(15,2), anexo VARCHAR(255), observacao VARCHAR(80))
```

## estado

```text
estado(id INTEGER PK, nome VARCHAR(50), uf CHAR(2))
```

## funcionario

```text
funcionario(id INTEGER PK, cpf CHAR(11), nome VARCHAR(60))
```

## moeda

```text
moeda(id INTEGER PK, unidade_monetaria VARCHAR(5), cotacao_conversao NUMERIC(10,4))
```

## os

```text
os(id_os INTEGER PK, descricao VARCHAR(255))
```

## setor

```text
setor(id INTEGER PK, nome VARCHAR(60))
```

## viagem

```text
viagem(id INTEGER PK, funcionarioid INTEGER FK, cidadeid INTEGER FK, setorid INTEGER FK, osid_os INTEGER FK, moedaid INTEGER FK, status VARCHAR(20), justificativa VARCHAR(255), data_criacao DATE, data_fechamento DATE, data_inicio_viagem DATE, data_termino_fechamento DATE)
```

## viagem_funcionario

```text
viagem_funcionario(viagemid INTEGER PK FK, funcionarioid INTEGER PK FK)
```

## Relacionamentos

| Tabela de origem | Coluna | Referência | Cardinalidade |
| --- | --- | --- | --- |
| `cidade` | `estadoid` | `estado.id` | Cada origem referencia 1 destino; um destino pode ter 0..N origens. |
| `despesa` | `categoriaid` | `categoria.id` | Cada origem referencia 1 destino; um destino pode ter 0..N origens. |
| `despesa` | `viagemid` | `viagem.id` | Cada origem referencia 1 destino; um destino pode ter 0..N origens. |
| `viagem` | `cidadeid` | `cidade.id` | Cada origem referencia 1 destino; um destino pode ter 0..N origens. |
| `viagem` | `funcionarioid` | `funcionario.id` | Cada origem referencia 1 destino; um destino pode ter 0..N origens. |
| `viagem` | `moedaid` | `moeda.id` | Cada origem referencia 1 destino; um destino pode ter 0..N origens. |
| `viagem` | `osid_os` | `os.id_os` | Cada origem referencia 1 destino; um destino pode ter 0..N origens. |
| `viagem` | `setorid` | `setor.id` | Cada origem referencia 1 destino; um destino pode ter 0..N origens. |
| `viagem_funcionario` | `funcionarioid` | `funcionario.id` | Cada origem referencia 1 destino; um destino pode ter 0..N origens. |
| `viagem_funcionario` | `viagemid` | `viagem.id` | Cada origem referencia 1 destino; um destino pode ter 0..N origens. |

A auditoria mantém referências históricas sem chaves estrangeiras para os registros de origem. A exclusão de uma despesa não elimina o evento de auditoria. As políticas de acesso impedem a aplicação de escrever diretamente nessa tabela.

## Normalização e decisões de modelagem

Na primeira forma normal, o domínio usa colunas com valores individuais. A associação entre viagens e participantes fica em `viagem_funcionario`, evitando uma lista de funcionários dentro de `viagem`. Os snapshots JSONB da auditoria são registros documentais do evento, separados das tabelas transacionais.

Na segunda forma normal, os atributos das entidades dependem de sua chave primária. A tabela associativa possui somente os dois componentes da chave composta, sem atributos que dependam de apenas um dos componentes.

Na terceira forma normal, nomes de categorias, moedas, cidades, estados e setores ficam em tabelas próprias e são referenciados por chaves estrangeiras. `setorid` identifica o centro de custo da viagem; não é um atributo derivado do responsável, pois `funcionario` não possui setor no esquema legado.

A cotação em `moeda` é um cadastro atual. Como o MVP conserva a moeda da viagem e não executa conversões, ele não presume uma cotação histórica imutável. A conversão e seu histórico são evolução do produto. Os campos legados de datas foram preservados para compatibilidade, inclusive `data_termino_fechamento`; suas limitações de nomenclatura estão registradas na especificação.
