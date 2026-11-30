-- Executar após os três scripts legados, no banco controltrip.
BEGIN;

CREATE OR REPLACE VIEW vw_despesas_por_viagem AS
SELECT d.id, d.viagemid, d.categoriaid, d.data,
       c.nome_da_categoria AS categoria, d.pagamento, d.valor,
       m.unidade_monetaria AS moeda, d.anexo, d.observacao
FROM despesa d
JOIN viagem v ON v.id = d.viagemid
JOIN categoria c ON c.id = d.categoriaid
JOIN moeda m ON m.id = v.moedaid;

CREATE TABLE IF NOT EXISTS auditoria_despesa (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    despesa_id INTEGER NOT NULL,
    viagem_id INTEGER NOT NULL,
    operacao VARCHAR(10) NOT NULL,
    usuario TEXT NOT NULL DEFAULT CURRENT_USER,
    instante TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    antes JSONB,
    depois JSONB
);

-- O histórico guarda os IDs e snapshots mesmo após a exclusão do lançamento.
CREATE OR REPLACE FUNCTION fn_auditar_despesa() RETURNS TRIGGER
LANGUAGE plpgsql SECURITY DEFINER SET search_path = pg_catalog, public AS $$
BEGIN
    IF TG_OP = 'DELETE' THEN
        INSERT INTO auditoria_despesa (despesa_id, viagem_id, operacao, usuario, antes)
        VALUES (OLD.id, OLD.viagemid, TG_OP, SESSION_USER, to_jsonb(OLD));
        RETURN OLD;
    ELSIF TG_OP = 'UPDATE' THEN
        INSERT INTO auditoria_despesa (despesa_id, viagem_id, operacao, usuario, antes, depois)
        VALUES (NEW.id, NEW.viagemid, TG_OP, SESSION_USER, to_jsonb(OLD), to_jsonb(NEW));
    ELSE
        INSERT INTO auditoria_despesa (despesa_id, viagem_id, operacao, usuario, depois)
        VALUES (NEW.id, NEW.viagemid, TG_OP, SESSION_USER, to_jsonb(NEW));
    END IF;
    RETURN NEW;
END;
$$;

CREATE OR REPLACE FUNCTION fn_validar_despesa_mvp() RETURNS TRIGGER
LANGUAGE plpgsql SECURITY DEFINER SET search_path = pg_catalog, public AS $$
DECLARE
    viagem_id INTEGER;
    situacao TEXT;
    unidade TEXT;
BEGIN
    IF TG_OP = 'UPDATE' AND NEW.viagemid IS DISTINCT FROM OLD.viagemid THEN
        RAISE EXCEPTION 'A viagem de uma despesa cadastrada não pode ser alterada.'
            USING ERRCODE = '23514';
    END IF;
    IF TG_OP = 'DELETE' THEN
        viagem_id := OLD.viagemid;
    ELSE
        viagem_id := NEW.viagemid;
    END IF;

    -- A trava na viagem serializa a validação com mudanças concorrentes de status.
    SELECT v.status, m.unidade_monetaria INTO situacao, unidade
    FROM viagem v JOIN moeda m ON m.id = v.moedaid
    WHERE v.id = viagem_id FOR UPDATE OF v;

    -- Permite a cascata definida no modelo legado quando a viagem é excluída.
    IF TG_OP = 'DELETE' AND NOT FOUND THEN
        RETURN OLD;
    END IF;
    IF situacao IS DISTINCT FROM 'APROVADO' OR unidade IS DISTINCT FROM 'BRL' THEN
        RAISE EXCEPTION 'O MVP permite alterar despesas de viagens aprovadas em BRL.'
            USING ERRCODE = '23514';
    END IF;
    IF TG_OP = 'DELETE' THEN
        RETURN OLD;
    END IF;
    IF btrim(NEW.anexo) = '' OR btrim(NEW.observacao) = '' THEN
        RAISE EXCEPTION 'Informe a referência do comprovante e a observação.'
            USING ERRCODE = '23514';
    END IF;
    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS tg_validar_despesa_mvp ON despesa;
CREATE TRIGGER tg_validar_despesa_mvp BEFORE INSERT OR UPDATE OR DELETE ON despesa
FOR EACH ROW EXECUTE FUNCTION fn_validar_despesa_mvp();

DROP TRIGGER IF EXISTS tg_auditar_despesa ON despesa;
CREATE TRIGGER tg_auditar_despesa AFTER INSERT OR UPDATE OR DELETE ON despesa
FOR EACH ROW EXECUTE FUNCTION fn_auditar_despesa();

CREATE OR REPLACE PROCEDURE sp_registrar_despesa(
    p_viagem INTEGER, p_categoria INTEGER, p_data DATE, p_pagamento TEXT,
    p_valor NUMERIC, p_anexo TEXT, p_observacao TEXT)
LANGUAGE plpgsql AS $$
BEGIN
    IF p_valor IS NULL OR p_valor <= 0 OR p_valor <> round(p_valor, 2) THEN
        RAISE EXCEPTION 'Informe um valor positivo com até duas casas decimais.'
            USING ERRCODE = '23514';
    END IF;
    INSERT INTO despesa (viagemid, categoriaid, data, pagamento, valor, anexo, observacao)
    VALUES (p_viagem, p_categoria, p_data, p_pagamento, p_valor, p_anexo, p_observacao);
END;
$$;

CREATE OR REPLACE PROCEDURE sp_corrigir_despesa(
    p_despesa INTEGER, p_viagem INTEGER, p_categoria INTEGER, p_data DATE,
    p_pagamento TEXT, p_valor NUMERIC, p_anexo TEXT, p_observacao TEXT)
LANGUAGE plpgsql AS $$
BEGIN
    IF p_valor IS NULL OR p_valor <= 0 OR p_valor <> round(p_valor, 2) THEN
        RAISE EXCEPTION 'Informe um valor positivo com até duas casas decimais.'
            USING ERRCODE = '23514';
    END IF;
    UPDATE despesa SET categoriaid = p_categoria, data = p_data, pagamento = p_pagamento,
        valor = p_valor, anexo = p_anexo, observacao = p_observacao
    WHERE id = p_despesa AND viagemid = p_viagem;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'Despesa não encontrada nessa viagem.' USING ERRCODE = 'P0002';
    END IF;
END;
$$;

-- Viagens vazias reservadas à demonstração, sem alterar as viagens do semestre anterior.
DO $$
DECLARE
    descricao_demo TEXT;
BEGIN
    FOREACH descricao_demo IN ARRAY ARRAY['Demonstração MVP A', 'Demonstração MVP B'] LOOP
        IF NOT EXISTS (SELECT 1 FROM viagem WHERE justificativa = descricao_demo) THEN
            INSERT INTO viagem (funcionarioid, cidadeid, setorid, osid_os, moedaid,
                status, justificativa, data_criacao, data_fechamento,
                data_inicio_viagem, data_termino_fechamento)
            SELECT f.id, c.id, s.id, o.id_os, m.id, 'APROVADO', descricao_demo,
                CURRENT_DATE, CURRENT_DATE + 7, CURRENT_DATE, CURRENT_DATE + 2
            FROM funcionario f, cidade c, setor s, os o, moeda m
            WHERE f.cpf = '11122233344' AND c.nome = 'Chapecó'
                AND s.nome = 'Tecnologia da Informação'
                AND o.descricao = 'OS-101: Implantação de ERP na Filial Sul'
                AND m.unidade_monetaria = 'BRL';
        END IF;
    END LOOP;
END;
$$;
COMMIT;
