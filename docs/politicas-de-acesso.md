# Políticas de acesso do ControlTrip

Os papéis do PostgreSQL separam a aplicação que registra despesas do usuário que apenas consulta. Eles não representam autenticação na página: o MVP usa um único login de banco para a aplicação.

| Grupo sem login | Login de demonstração | Permissões concedidas |
| --- | --- | --- |
| `controltrip_operador` | `controltrip_app` | Consultar referências e a view; consultar, inserir, editar e excluir despesas; executar as duas procedures de despesas. |
| `controltrip_consulta` | `controltrip_auditor` | Consultar referências e a view; sem permissão de escrita em despesas ou execução das procedures de escrita. |

O administrador definido em `.env` prepara o esquema e configura os logins. A aplicação usa `controltrip_app`, não o administrador. O login auditor não recebe acesso direto à tabela `auditoria_despesa`; neste recorte, ele demonstra a consulta da view e a recusa de escrita.

Os grupos operacionais não recebem `UPDATE` ou `DELETE` em `auditoria_despesa`. Os gatilhos registram o histórico e executam com as permissões definidas no SQL. Essa proteção se aplica aos perfis operacionais, não ao administrador do banco.

## Configuração e conferência

Na raiz do projeto, depois de preparar o banco:

```powershell
.\scripts\Configurar-Acessos.ps1
```

O script cria os logins ausentes, atribui os grupos, testa a autenticação e guarda as senhas no `.env`. Não troca automaticamente a senha de um login já existente. No DBeaver, use host `127.0.0.1`, porta `5433`, banco `controltrip` e a senha correspondente ao login escolhido. Para o auditor, use `AUDITOR_PASSWORD`; para a aplicação, `SPRING_DATASOURCE_PASSWORD`.

Com o login auditor, a consulta abaixo deve funcionar:

```sql
SELECT current_user;
SELECT * FROM vw_despesas_por_viagem ORDER BY viagemid, data, id;
```

O teste de integração confere a recusa de exclusão e de execução de procedure pelo auditor. Consulte `sql/verificar-mvp.sql` para o aceite SQL com rollback e `docs/evidencias/aceite-integracao.json` para o resultado mais recente, identificado pela data no arquivo.

## Decisões em relação ao exemplo do professor

O exemplo hoteleiro proíbe `DELETE` em tabelas transacionais. No recorte do ControlTrip, excluir despesas faz parte do CRUD solicitado: o operador recebe essa permissão, o gatilho confere viagem aprovada em BRL e a auditoria mantém o registro da exclusão. Essa diferença precisa ser explicada na apresentação, em vez de declarar que a política do exemplo foi copiada integralmente.

Fontes da configuração: `sql/07_papeis.sql`, `sql/configurar-logins.sql` e `sql/06_recursos_mvp.sql`.

## Conferência dos relatórios

Os grupos `controltrip_operador` e `controltrip_consulta` também recebem SELECT em `setor`: a quinta consulta de `sql/05_consultas.sql` faz JOIN nessa tabela. A inclusão permite executar os cinco relatórios com esses grupos sem conceder escrita nos cadastros. Reaplique `sql/07_papeis.sql` com o administrador nos bancos que já estavam preparados; o grupo é herdado pelos logins existentes.
