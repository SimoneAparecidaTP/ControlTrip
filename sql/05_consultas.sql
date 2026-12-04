-- Uma viagem é uma linha por despesa, independentemente do número de participantes.
SELECT * FROM vw_despesas_por_viagem
WHERE viagemid = (SELECT id FROM viagem WHERE justificativa = 'Demonstração MVP A')
ORDER BY data, id;

-- Totais em moeda original, sem somar moedas diferentes.
SELECT viagemid, moeda, count(*) AS quantidade, sum(valor) AS total
FROM vw_despesas_por_viagem GROUP BY viagemid, moeda ORDER BY viagemid;

SELECT categoria, moeda, count(*) AS quantidade, sum(valor) AS total, avg(valor) AS media
FROM vw_despesas_por_viagem
GROUP BY categoria, moeda ORDER BY categoria, moeda;

SELECT date_trunc('month', data)::date AS mes, moeda, sum(valor) AS total
FROM vw_despesas_por_viagem GROUP BY mes, moeda ORDER BY mes, moeda;

SELECT v.id, f.nome AS responsavel, s.nome AS setor, v.status,
       coalesce(sum(d.valor), 0) AS total, m.unidade_monetaria AS moeda
FROM viagem v JOIN funcionario f ON f.id = v.funcionarioid
JOIN setor s ON s.id = v.setorid JOIN moeda m ON m.id = v.moedaid
LEFT JOIN vw_despesas_por_viagem d ON d.viagemid = v.id
GROUP BY v.id, f.nome, s.nome, m.unidade_monetaria ORDER BY v.id;
