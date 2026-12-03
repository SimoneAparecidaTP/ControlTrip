BEGIN;
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'controltrip_operador') THEN
        CREATE ROLE controltrip_operador NOLOGIN;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'controltrip_consulta') THEN
        CREATE ROLE controltrip_consulta NOLOGIN;
    END IF;
END;
$$;

GRANT USAGE ON SCHEMA public TO controltrip_operador, controltrip_consulta;
GRANT SELECT ON funcionario, cidade, moeda, categoria, setor, viagem, vw_despesas_por_viagem
    TO controltrip_operador, controltrip_consulta;
GRANT SELECT, INSERT, UPDATE, DELETE ON despesa TO controltrip_operador;
GRANT USAGE, SELECT ON SEQUENCE despesa_id_seq TO controltrip_operador;
REVOKE EXECUTE ON PROCEDURE sp_registrar_despesa(INTEGER, INTEGER, DATE, TEXT, NUMERIC, TEXT, TEXT) FROM PUBLIC;
REVOKE EXECUTE ON PROCEDURE sp_corrigir_despesa(INTEGER, INTEGER, INTEGER, DATE, TEXT, NUMERIC, TEXT, TEXT) FROM PUBLIC;
GRANT EXECUTE ON PROCEDURE sp_registrar_despesa(INTEGER, INTEGER, DATE, TEXT, NUMERIC, TEXT, TEXT) TO controltrip_operador;
GRANT EXECUTE ON PROCEDURE sp_corrigir_despesa(INTEGER, INTEGER, INTEGER, DATE, TEXT, NUMERIC, TEXT, TEXT) TO controltrip_operador;
COMMIT;
