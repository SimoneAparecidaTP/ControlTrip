# Verificação da implementação do MVP

Os resultados abaixo têm data e escopo próprios. Os testes de integração utilizam uma cópia restaurada em banco separado do banco da aplicação.

## Resultados registrados

| Data | Verificação | Resultado |
| --- | --- | --- |
| 24/11/2026 | Interface no Chrome | Cadastro, edição, confirmação e cancelamento de exclusão, campos obrigatórios, viagem somente consulta e formulário em tela estreita conferidos. |
| 29/11/2026 | Integração HTTP e PostgreSQL local | 46 conferências aprovadas, com duas inicializações do JAR. |
| 29/11/2026 | Backup e restauração | Dump restaurado em outro banco, com assinaturas iguais. |
| 01/12/2026 | JavaDoc | HTML gerado com JDK 21, sem avisos de documentação. |
| 02/12/2026 | Construção Maven | `package` aprovado, cinco testes unitários sem falhas e JAR reconstruído. |
| 02/12/2026 | Organização dos arquivos | Links locais e sintaxe dos scripts PowerShell conferidos após a reorganização. |

A integração e o backup de 29/11 foram executados com JDK 21 e PostgreSQL 18.3 no Windows. As evidências estão em [aceite de integração](evidencias/aceite-integracao.json) e [backup e restauração](evidencias/backup-restore.json). Os dumps ficam em `backups/`, fora do Git.

## Cobertura da integração

| Área | Resultado registrado |
| --- | --- |
| Página, viagens e categorias | HTTP 200. |
| Cadastro, edição e exclusão | HTTP 201, 200 e 204; totais de R$ 200,00 e R$ 205,00 conferidos. |
| Valores e campos | Recusa de zero, negativo, três casas decimais, valor excessivo, textos inválidos, categoria inexistente e pagamento inválido. |
| Identificação e isolamento | HTTP 404 para recursos inexistentes e despesas de outra viagem. |
| Elegibilidade da viagem | HTTP 409 para escrita em viagem concluída ou fora de BRL; consulta e exportação preservadas. |
| CSV | UTF-8, acentos, separador, duas despesas, total e neutralização de fórmula. |
| Persistência | Dados e IDs preservados após reiniciar o JAR. |
| Auditoria | INSERT, UPDATE e DELETE registrados com o login do banco. |
| Procedures e restrições | Execução pelo operador e recusa de alterações inválidas. |
| Usuário de consulta | Leitura permitida; exclusão e procedure de escrita recusadas com SQLSTATE 42501. |
| Relatórios | Cinco SELECTs executados no PostgreSQL. |

As contagens de registros nos arquivos de evidência correspondem à execução identificada pela data. Cadastros e exclusões posteriores alteram essas contagens e a auditoria. Os relatórios brutos do Maven são gerados em `java/target/` e não são versionados.

## Atualização das permissões

O script `sql/07_papeis.sql` inclui SELECT em `setor` para os grupos operador e consulta, necessário à quinta consulta de `sql/05_consultas.sql`. Execute novamente `scripts/Preparar-Banco.ps1` nos bancos existentes para aplicar os scripts atualizados.

A concessão foi conferida nos SQLs, mas ainda não possui um novo resultado de execução com os dois perfis. O aceite HTTP de 29/11 é anterior à correção e não comprova essa permissão nova. A construção de 02/12 não incluiu uma nova execução de integração HTTP ou de PostgreSQL.

## Conferência dos diagramas

O [ER atual](diagrama-relacional.md) corresponde aos catálogos em [esquema do banco](evidencias/esquema-banco.json) e [relacionamentos](evidencias/relacionamentos.json): 11 tabelas, 48 colunas, 11 chaves primárias, 10 FKs e 46 campos NOT NULL. A chave primária de `viagem_funcionario` é composta, totalizando 12 colunas de chave primária. Os únicos campos opcionais são `auditoria_despesa.antes` e `auditoria_despesa.depois`.

A auditoria guarda IDs históricos sem FK e a view não é contada como tabela. O [projeto do Visual Paradigm](uml/ControlTrip_MVP.vpp) contém cinco diagramas UML nativos e um ER legado. As exportações PNG, PDF, SVG e Mermaid representam o ER atualizado; o ER nativo ainda precisa ser sincronizado.

## Reproduzir as verificações

Prepare o ambiente conforme o [README](../README.md), com JDK 21, PostgreSQL local, banco e logins configurados.

Para os testes unitários e a construção:

```powershell
Push-Location -LiteralPath '.\java'
.\mvnw.cmd test
.\mvnw.cmd package
Pop-Location
```

Para a verificação completa, a partir da raiz:

```powershell
.\scripts\Verificar-Entrega.ps1
```

O script constrói o JAR, gera backup, restaura um banco separado, verifica SQL, executa `MvpIntegracaoIT`, reinicia o JAR e gera JavaDoc. O teste de integração não faz parte da execução padrão de `mvnw.cmd test`.

Para verificar apenas procedures e regras, utilize `sql/verificar-mvp.sql`: suas operações ficam em uma transação revertida ao final. O CSV foi conferido pela integração HTTP; a abertura manual do arquivo em uma planilha ainda não possui resultado registrado.
