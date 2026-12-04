\getenv app_password CONTROLTRIP_APP_PASSWORD
\getenv auditor_password CONTROLTRIP_AUDITOR_PASSWORD
-- Usado por Configurar-Acessos.ps1 com variáveis de senha do psql.
-- Cada login é criado apenas quando ainda não existe.
SELECT format('CREATE ROLE controltrip_app LOGIN PASSWORD %L', :'app_password')
WHERE NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'controltrip_app')
\gexec
SELECT format('CREATE ROLE controltrip_auditor LOGIN PASSWORD %L', :'auditor_password')
WHERE NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'controltrip_auditor')
\gexec
GRANT controltrip_operador TO controltrip_app;
GRANT controltrip_consulta TO controltrip_auditor;
