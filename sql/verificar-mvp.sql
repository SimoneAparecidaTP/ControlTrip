-- Aceite executado dentro de uma transação que é revertida ao final.
BEGIN;
DO $$
DECLARE
    viagem_a INTEGER;
    viagem_b INTEGER;
    categoria_teste INTEGER;
    despesa_teste INTEGER;
    total_teste NUMERIC;
BEGIN
    SELECT id INTO STRICT viagem_a FROM viagem WHERE justificativa = 'Demonstração MVP A';
    SELECT id INTO STRICT viagem_b FROM viagem WHERE justificativa = 'Demonstração MVP B';
    SELECT id INTO STRICT categoria_teste FROM categoria WHERE nome_da_categoria = 'Alimentação';

    CALL sp_registrar_despesa(viagem_a, categoria_teste, CURRENT_DATE,
        'DINHEIRO', 80.00, 'teste-aceite.pdf', 'Teste de aceite');
    SELECT id INTO STRICT despesa_teste FROM despesa
        WHERE viagemid = viagem_a AND anexo = 'teste-aceite.pdf';
    CALL sp_corrigir_despesa(despesa_teste, viagem_a, categoria_teste, CURRENT_DATE,
        'DINHEIRO', 85.00, 'teste-aceite.pdf', 'Teste de aceite corrigido');
    SELECT valor INTO STRICT total_teste FROM vw_despesas_por_viagem WHERE id = despesa_teste;
    IF total_teste <> 85 THEN RAISE EXCEPTION 'A correção não chegou ao relatório.'; END IF;

    BEGIN
        UPDATE despesa SET viagemid = viagem_b WHERE id = despesa_teste;
        RAISE EXCEPTION 'O gatilho permitiu trocar a viagem.';
    EXCEPTION WHEN check_violation THEN
        RAISE NOTICE 'Troca de viagem recusada.';
    END;

    BEGIN
        CALL sp_registrar_despesa(viagem_a, categoria_teste, CURRENT_DATE,
            'DINHEIRO', 0.00, 'teste-aceite.pdf', 'Inválido');
        RAISE EXCEPTION 'A procedure permitiu valor zero.';
    EXCEPTION WHEN check_violation THEN
        RAISE NOTICE 'Valor zero recusado.';
    END;

    BEGIN
        CALL sp_registrar_despesa(viagem_a, categoria_teste, CURRENT_DATE,
            'DINHEIRO', 0.001, 'teste-aceite.pdf', 'Inválido');
        RAISE EXCEPTION 'A procedure permitiu arredondamento de valor.';
    EXCEPTION WHEN check_violation THEN
        RAISE NOTICE 'Valor com três casas decimais recusado.';
    END;

    BEGIN
        CALL sp_corrigir_despesa(despesa_teste, viagem_b, categoria_teste, CURRENT_DATE,
            'DINHEIRO', 10.00, 'teste-aceite.pdf', 'Inválido');
        RAISE EXCEPTION 'A correção aceitou uma despesa de outra viagem.';
    EXCEPTION WHEN no_data_found THEN
        RAISE NOTICE 'Despesa de outra viagem recusada.';
    END;

    UPDATE viagem SET status = 'CONCLUIDO' WHERE id = viagem_a;
    BEGIN
        DELETE FROM despesa WHERE id = despesa_teste;
        RAISE EXCEPTION 'O gatilho permitiu excluir em viagem concluída.';
    EXCEPTION WHEN check_violation THEN
        RAISE NOTICE 'Exclusão em viagem concluída recusada.';
    END;
    UPDATE viagem SET status = 'APROVADO' WHERE id = viagem_a;
    DELETE FROM despesa WHERE id = despesa_teste;

    IF (SELECT count(*) FROM auditoria_despesa WHERE despesa_id = despesa_teste) <> 3 THEN
        RAISE EXCEPTION 'A auditoria deveria ter uma inclusão, alteração e exclusão.';
    END IF;
    IF EXISTS (SELECT 1 FROM despesa WHERE id = despesa_teste) THEN
        RAISE EXCEPTION 'A exclusão não foi persistida.';
    END IF;
    RAISE NOTICE 'Procedures, view e gatilhos conferidos.';
END;
$$;

SET LOCAL ROLE controltrip_operador;
INSERT INTO despesa (viagemid, categoriaid, data, pagamento, valor, anexo, observacao)
SELECT v.id, c.id, CURRENT_DATE, 'DINHEIRO', 10, 'teste-operador.pdf', 'Teste de papel'
FROM viagem v CROSS JOIN categoria c
WHERE v.justificativa = 'Demonstração MVP B' AND c.nome_da_categoria = 'Alimentação';
DELETE FROM despesa WHERE anexo = 'teste-operador.pdf';
RESET ROLE;

SET LOCAL ROLE controltrip_consulta;
SELECT count(*) AS despesas_visiveis FROM vw_despesas_por_viagem;
DO $$
BEGIN
    BEGIN
        DELETE FROM despesa WHERE id = -1;
        RAISE EXCEPTION 'O papel de consulta recebeu permissão de escrita.';
    EXCEPTION WHEN insufficient_privilege THEN
        RAISE NOTICE 'Escrita do papel consulta recusada.';
    END;
END;
$$;
RESET ROLE;
ROLLBACK;
