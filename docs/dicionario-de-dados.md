# Dicionário de dados do ControlTrip

O dicionário foi conferido contra o catálogo do PostgreSQL do banco restaurado. Contém as dez tabelas legadas e a tabela de auditoria adicionada pelo MVP. Os dados de negócio usados nos testes são fictícios. O arquivo `evidencias/esquema-banco.json` permite conferir tipos, nulabilidade, comentários e restrições.

`PK`: chave primária; `FK`: chave estrangeira; `UNIQUE`: unicidade. `SERIAL` é representado no catálogo por INTEGER com uma sequência no valor padrão.

## auditoria_despesa

Histórico dos eventos de inclusão, alteração e exclusão de despesas. Os identificadores são preservados sem FK para manter o histórico após a exclusão do registro de origem.

| Campo | Tipo | Aceita nulo | Padrão | Chaves | Descrição |
| --- | --- | --- | --- | --- | --- |
| `id` | BIGINT | Não | GENERATED ALWAYS AS IDENTITY | PK | Identificador gerado por identidade ALWAYS. |
| `despesa_id` | INTEGER | Não | — | — | Identificador original da despesa; permanece após sua exclusão. |
| `viagem_id` | INTEGER | Não | — | — | Identificador original da viagem. |
| `operacao` | VARCHAR(10) | Não | — | — | Operação auditada: INSERT, UPDATE ou DELETE. |
| `usuario` | TEXT | Não | CURRENT_USER | — | Login real da sessão que executou a alteração, obtido por SESSION_USER. |
| `instante` | TIMESTAMPTZ | Não | CURRENT_TIMESTAMP | — | Data e hora do evento com fuso horário. |
| `antes` | JSONB | Sim | — | — | Snapshot JSONB anterior; nulo na inclusão. |
| `depois` | JSONB | Sim | — | — | Snapshot JSONB posterior; nulo na exclusão. |

Restrições adicionais:

- `auditoria_despesa_despesa_id_not_null`: `NOT NULL despesa_id`.
- `auditoria_despesa_id_not_null`: `NOT NULL id`.
- `auditoria_despesa_instante_not_null`: `NOT NULL instante`.
- `auditoria_despesa_operacao_not_null`: `NOT NULL operacao`.
- `auditoria_despesa_pkey`: `PRIMARY KEY (id)`.
- `auditoria_despesa_usuario_not_null`: `NOT NULL usuario`.
- `auditoria_despesa_viagem_id_not_null`: `NOT NULL viagem_id`.

## categoria

Classificação dos gastos.

| Campo | Tipo | Aceita nulo | Padrão | Chaves | Descrição |
| --- | --- | --- | --- | --- | --- |
| `id` | INTEGER | Não | nextval('categoria_id_seq'::regclass) | PK | ID único da categoria de gasto (Chave Primária). |
| `nome_da_categoria` | VARCHAR(30) | Não | — | UNIQUE | Descrição textual da categoria de despesa. |

Restrições adicionais:

- `categoria_id_not_null`: `NOT NULL id`.
- `categoria_nome_da_categoria_not_null`: `NOT NULL nome_da_categoria`.
- `categoria_pkey`: `PRIMARY KEY (id)`.
- `uq_categoria_nome`: `UNIQUE (nome_da_categoria)`.

## cidade

Municípios de destino, vinculados aos estados.

| Campo | Tipo | Aceita nulo | Padrão | Chaves | Descrição |
| --- | --- | --- | --- | --- | --- |
| `id` | INTEGER | Não | nextval('cidade_id_seq'::regclass) | PK | ID único da cidade (Chave Primária). |
| `nome` | VARCHAR(60) | Não | — | UNIQUE composto (nome, estadoid) | Nome oficial do município. |
| `estadoid` | INTEGER | Não | — | FK; UNIQUE composto (nome, estadoid) | Chave estrangeira (FK) conectando a cidade ao seu respectivo estado. |

Restrições adicionais:

- `cidade_estadoid_not_null`: `NOT NULL estadoid`.
- `cidade_id_not_null`: `NOT NULL id`.
- `cidade_nome_not_null`: `NOT NULL nome`.
- `cidade_pkey`: `PRIMARY KEY (id)`.
- `fk_cidade_estado`: `FOREIGN KEY (estadoid) REFERENCES estado(id) ON UPDATE CASCADE ON DELETE RESTRICT`.
- `uq_cidade_estado`: `UNIQUE (nome, estadoid)`.

## despesa

Lançamentos de gastos vinculados à viagem e à categoria.

| Campo | Tipo | Aceita nulo | Padrão | Chaves | Descrição |
| --- | --- | --- | --- | --- | --- |
| `id` | INTEGER | Não | nextval('despesa_id_seq'::regclass) | PK | ID único incremental do lançamento de despesa (Chave Primária). |
| `viagemid` | INTEGER | Não | — | FK | Chave estrangeira (FK) vinculando o gasto ao processo de viagem mãe. |
| `categoriaid` | INTEGER | Não | — | FK | Chave estrangeira (FK) mapeando a natureza econômica da despesa. |
| `data` | DATE | Não | — | — | Data real descrita no comprovante fiscal (nota fiscal/recibo). |
| `pagamento` | VARCHAR(25) | Não | — | — | Método de liquidação financeira (Ex: DINHEIRO, CARTAO_CORPORATIVO, REEMBOLSO). |
| `valor` | NUMERIC(15,2) | Não | — | — | Valor monetário exato do gasto (Armazenamento numérico com precisão fixa). |
| `anexo` | VARCHAR(255) | Não | — | — | Referência textual do comprovante, como o nome ou número da nota. O MVP não envia nem armazena o arquivo digitalizado. |
| `observacao` | VARCHAR(80) | Não | — | — | Notas complementares para detalhamento de gastos atípicos. |

Restrições adicionais:

- `ck_despesa_pagamento`: `CHECK (((pagamento)::text = ANY (ARRAY[('DINHEIRO'::character varying)::text, ('CARTAO_CORPORATIVO'::character varying)::text, ('REEMBOLSO'::character varying)::text])))`.
- `ck_despesa_valor`: `CHECK ((valor > (0)::numeric))`.
- `despesa_anexo_not_null`: `NOT NULL anexo`.
- `despesa_categoriaid_not_null`: `NOT NULL categoriaid`.
- `despesa_data_not_null`: `NOT NULL data`.
- `despesa_id_not_null`: `NOT NULL id`.
- `despesa_observacao_not_null`: `NOT NULL observacao`.
- `despesa_pagamento_not_null`: `NOT NULL pagamento`.
- `despesa_pkey`: `PRIMARY KEY (id)`.
- `despesa_valor_not_null`: `NOT NULL valor`.
- `despesa_viagemid_not_null`: `NOT NULL viagemid`.
- `fk_despesa_categoria`: `FOREIGN KEY (categoriaid) REFERENCES categoria(id) ON DELETE RESTRICT`.
- `fk_despesa_viagem`: `FOREIGN KEY (viagemid) REFERENCES viagem(id) ON DELETE CASCADE`.

## estado

Unidades federativas.

| Campo | Tipo | Aceita nulo | Padrão | Chaves | Descrição |
| --- | --- | --- | --- | --- | --- |
| `id` | INTEGER | Não | nextval('estado_id_seq'::regclass) | PK | ID único do estado (Chave Primária). |
| `nome` | VARCHAR(50) | Não | — | UNIQUE | Nome por extenso do estado. |
| `uf` | CHAR(2) | Não | — | UNIQUE | Sigla da Unidade Federativa (Ex: SC, SP, RJ). |

Restrições adicionais:

- `ck_estado_uf`: `CHECK ((uf ~ '^[A-Z]{2}$'::text))`.
- `estado_id_not_null`: `NOT NULL id`.
- `estado_nome_not_null`: `NOT NULL nome`.
- `estado_pkey`: `PRIMARY KEY (id)`.
- `estado_uf_not_null`: `NOT NULL uf`.
- `uq_estado_nome`: `UNIQUE (nome)`.
- `uq_estado_uf`: `UNIQUE (uf)`.

## funcionario

Colaboradores e seus identificadores.

| Campo | Tipo | Aceita nulo | Padrão | Chaves | Descrição |
| --- | --- | --- | --- | --- | --- |
| `id` | INTEGER | Não | nextval('funcionario_id_seq'::regclass) | PK | ID único incremental do funcionário (Chave Primária). |
| `cpf` | CHAR(11) | Não | — | UNIQUE | Número de inscrição no CPF (apenas 11 dígitos, único). |
| `nome` | VARCHAR(60) | Não | — | — | Nome completo do funcionário. |

Restrições adicionais:

- `ck_funcionario_cpf`: `CHECK ((cpf ~ '^\d{11}$'::text))`.
- `funcionario_cpf_not_null`: `NOT NULL cpf`.
- `funcionario_id_not_null`: `NOT NULL id`.
- `funcionario_nome_not_null`: `NOT NULL nome`.
- `funcionario_pkey`: `PRIMARY KEY (id)`.
- `uq_funcionario_cpf`: `UNIQUE (cpf)`.

## moeda

Unidades monetárias e cotação cadastrada. O MVP não converte os totais.

| Campo | Tipo | Aceita nulo | Padrão | Chaves | Descrição |
| --- | --- | --- | --- | --- | --- |
| `id` | INTEGER | Não | nextval('moeda_id_seq'::regclass) | PK | ID único da moeda (Chave Primária). |
| `unidade_monetaria` | VARCHAR(5) | Não | — | UNIQUE | Código internacional ou símbolo da moeda (Ex: BRL, USD, EUR). |
| `cotacao_conversao` | NUMERIC(10,4) | Não | — | — | Fator multiplicador para conversão de valores para a moeda corrente padrão do ERP. |

Restrições adicionais:

- `ck_moeda_cotacao`: `CHECK ((cotacao_conversao > (0)::numeric))`.
- `moeda_cotacao_conversao_not_null`: `NOT NULL cotacao_conversao`.
- `moeda_id_not_null`: `NOT NULL id`.
- `moeda_pkey`: `PRIMARY KEY (id)`.
- `moeda_unidade_monetaria_not_null`: `NOT NULL unidade_monetaria`.
- `uq_moeda_unidade`: `UNIQUE (unidade_monetaria)`.

## os

Ordens de serviço que contextualizam o deslocamento.

| Campo | Tipo | Aceita nulo | Padrão | Chaves | Descrição |
| --- | --- | --- | --- | --- | --- |
| `id_os` | INTEGER | Não | nextval('os_id_os_seq'::regclass) | PK | ID único da Ordem de Serviço (Chave Primária). |
| `descricao` | VARCHAR(255) | Não | — | — | Detalhamento do escopo técnico ou comercial da Ordem de Serviço. |

Restrições adicionais:

- `os_descricao_not_null`: `NOT NULL descricao`.
- `os_id_os_not_null`: `NOT NULL id_os`.
- `os_pkey`: `PRIMARY KEY (id_os)`.

## setor

Centros de custo das viagens.

| Campo | Tipo | Aceita nulo | Padrão | Chaves | Descrição |
| --- | --- | --- | --- | --- | --- |
| `id` | INTEGER | Não | nextval('setor_id_seq'::regclass) | PK | ID único incremental do setor (Chave Primária). |
| `nome` | VARCHAR(60) | Não | — | UNIQUE | Nome descritivo do setor corporativo. |

Restrições adicionais:

- `setor_id_not_null`: `NOT NULL id`.
- `setor_nome_not_null`: `NOT NULL nome`.
- `setor_pkey`: `PRIMARY KEY (id)`.
- `uq_setor_nome`: `UNIQUE (nome)`.

## viagem

Solicitação de deslocamento com responsável, destino, centro de custo, ordem de serviço e moeda.

| Campo | Tipo | Aceita nulo | Padrão | Chaves | Descrição |
| --- | --- | --- | --- | --- | --- |
| `id` | INTEGER | Não | nextval('viagem_id_seq'::regclass) | PK | ID único da requisição de viagem (Chave Primária). |
| `funcionarioid` | INTEGER | Não | — | FK | Chave estrangeira (FK) identificando o funcionário solicitante/responsável. |
| `cidadeid` | INTEGER | Não | — | FK | Chave estrangeira (FK) do município de destino principal. |
| `setorid` | INTEGER | Não | — | FK | Chave estrangeira (FK) do departamento que absorverá os custos (Centro de Custo). |
| `osid_os` | INTEGER | Não | — | FK | Chave estrangeira (FK) ligando a viagem a uma Ordem de Serviço activa. |
| `moedaid` | INTEGER | Não | — | FK | Chave estrangeira (FK) definindo a moeda oficial do acerto de contas. |
| `status` | VARCHAR(20) | Não | 'RASCUNHO'::character varying | — | Estado atual do workflow (Ex: RASCUNHO, PENDENTE, APROVADO, REJEITADO, CONCLUIDO). |
| `justificativa` | VARCHAR(255) | Não | — | — | Argumentação de negócios para validação da gerência e auditoria. |
| `data_criacao` | DATE | Não | CURRENT_DATE | — | Data de abertura do processo no sistema. |
| `data_fechamento` | DATE | Não | — | — | Prazo limite do sistema para prestação de contas. |
| `data_inicio_viagem` | DATE | Não | — | — | Data real de início do deslocamento. |
| `data_termino_fechamento` | DATE | Não | — | — | Data de encerramento contábil e conciliação de saldos da viagem. |

Restrições adicionais:

- `ck_viagem_datas_prazo`: `CHECK ((data_fechamento >= data_criacao))`.
- `ck_viagem_datas_viagem`: `CHECK ((data_termino_fechamento >= data_inicio_viagem))`.
- `ck_viagem_status`: `CHECK (((status)::text = ANY (ARRAY[('RASCUNHO'::character varying)::text, ('PENDENTE'::character varying)::text, ('APROVADO'::character varying)::text, ('REJEITADO'::character varying)::text, ('CONCLUIDO'::character varying)::text])))`.
- `fk_viagem_cidade`: `FOREIGN KEY (cidadeid) REFERENCES cidade(id) ON UPDATE CASCADE ON DELETE RESTRICT`.
- `fk_viagem_funcionario`: `FOREIGN KEY (funcionarioid) REFERENCES funcionario(id) ON UPDATE CASCADE ON DELETE RESTRICT`.
- `fk_viagem_moeda`: `FOREIGN KEY (moedaid) REFERENCES moeda(id) ON UPDATE CASCADE ON DELETE RESTRICT`.
- `fk_viagem_os`: `FOREIGN KEY (osid_os) REFERENCES os(id_os) ON UPDATE CASCADE ON DELETE RESTRICT`.
- `fk_viagem_setor`: `FOREIGN KEY (setorid) REFERENCES setor(id) ON UPDATE CASCADE ON DELETE RESTRICT`.
- `viagem_cidadeid_not_null`: `NOT NULL cidadeid`.
- `viagem_data_criacao_not_null`: `NOT NULL data_criacao`.
- `viagem_data_fechamento_not_null`: `NOT NULL data_fechamento`.
- `viagem_data_inicio_viagem_not_null`: `NOT NULL data_inicio_viagem`.
- `viagem_data_termino_fechamento_not_null`: `NOT NULL data_termino_fechamento`.
- `viagem_funcionarioid_not_null`: `NOT NULL funcionarioid`.
- `viagem_id_not_null`: `NOT NULL id`.
- `viagem_justificativa_not_null`: `NOT NULL justificativa`.
- `viagem_moedaid_not_null`: `NOT NULL moedaid`.
- `viagem_osid_os_not_null`: `NOT NULL osid_os`.
- `viagem_pkey`: `PRIMARY KEY (id)`.
- `viagem_setorid_not_null`: `NOT NULL setorid`.
- `viagem_status_not_null`: `NOT NULL status`.

## viagem_funcionario

Participantes associados às viagens, com chave primária composta.

| Campo | Tipo | Aceita nulo | Padrão | Chaves | Descrição |
| --- | --- | --- | --- | --- | --- |
| `viagemid` | INTEGER | Não | — | PK, FK | Componente da PK Composta: Identificador da viagem associada. |
| `funcionarioid` | INTEGER | Não | — | PK, FK | Componente da PK Composta: Identificador do funcionário passageiro/acompanhante. |

Restrições adicionais:

- `fk_vf_funcionario`: `FOREIGN KEY (funcionarioid) REFERENCES funcionario(id) ON DELETE RESTRICT`.
- `fk_vf_viagem`: `FOREIGN KEY (viagemid) REFERENCES viagem(id) ON DELETE CASCADE`.
- `pk_viagem_funcionario`: `PRIMARY KEY (viagemid, funcionarioid)`.
- `viagem_funcionario_funcionarioid_not_null`: `NOT NULL funcionarioid`.
- `viagem_funcionario_viagemid_not_null`: `NOT NULL viagemid`.

## View do relatório

`vw_despesas_por_viagem` retorna uma linha por despesa. Une `despesa`, `viagem`, `categoria` e `moeda`; não une a tabela de participantes, o que evita multiplicar o valor de uma despesa quando a viagem tem mais de um participante.

| Coluna | Origem |
| --- | --- |
| `id` | `despesa.id` |
| `viagemid` | `despesa.viagemid` |
| `categoriaid` | `despesa.categoriaid` |
| `data` | `despesa.data` |
| `categoria` | `categoria.nome_da_categoria` |
| `pagamento` | `despesa.pagamento` |
| `valor` | `despesa.valor` |
| `moeda` | `moeda.unidade_monetaria` |
| `anexo` | `despesa.anexo` |
| `observacao` | `despesa.observacao` |

O total é calculado por viagem, preservando a moeda original. A consulta parametrizada e as agregações estão em `sql/05_consultas.sql`.

## Recursos programáveis

| Recurso | Finalidade |
| --- | --- |
| `tg_validar_despesa_mvp` | Impede trocar a viagem; restringe escrita a APROVADO e BRL; confere os textos obrigatórios. |
| `tg_auditar_despesa` | Audita INSERT, UPDATE e DELETE na mesma transação. |
| `sp_registrar_despesa` | Inclui despesa com valor positivo de até duas casas decimais. |
| `sp_corrigir_despesa` | Altera os campos permitidos da despesa identificada por ID e viagem. |
