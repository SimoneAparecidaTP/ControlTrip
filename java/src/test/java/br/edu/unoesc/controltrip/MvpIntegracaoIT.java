package br.edu.unoesc.controltrip;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReaderBuilder;
import java.io.StringReader;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.*;
import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Aceite do JAR real em uma copia restaurada do banco.
 * Executar por scripts/Verificar-Entrega.ps1; o banco original e recusado.
 */
@EnabledIfEnvironmentVariable(named = "CONTROLTRIP_INTEGRACAO", matches = "true")
class MvpIntegracaoIT {
    private final ObjectMapper json = JsonMapper.builder().build();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final List<Map<String, Object>> casos = new ArrayList<>();
    private final Path projeto = Path.of("..").toAbsolutePath().normalize();
    private final Path evidencias = projeto.resolve("docs/evidencias");
    private final String url = System.getenv("CONTROLTRIP_TEST_DB_URL");
    private String origem;
    private int porta;
    private Process servidor;
    private int inicializacoes;

    @Test
    void conferirEntregaEmBancoRestaurado() throws Exception {
        assertNotNull(url, "Informe a conexao do banco de teste.");
        assertTrue(url.matches("jdbc:postgresql://127\\.0\\.0\\.1:[0-9]+/controltrip_restore_[a-zA-Z0-9_]+"),
                "O aceite so pode usar uma copia controltrip_restore_* em localhost.");
        Files.createDirectories(evidencias);
        boolean aprovado = false;
        try (Connection admin = conectar(System.getenv("CONTROLTRIP_TEST_ADMIN_USER"),
                System.getenv("CONTROLTRIP_TEST_ADMIN_PASSWORD"))) {
            exportarEsquema(admin);
            String marca = "Aceite MVP " + UUID.randomUUID().toString().substring(0, 8);
            int viagem = criarViagem(admin, marca + " A", "APROVADO", "BRL");
            int outra = criarViagem(admin, marca + " B", "APROVADO", "BRL");
            int fechada = criarViagem(admin, marca + " concluida", "CONCLUIDO", "BRL");
            int estrangeira = criarViagem(admin, marca + " USD", "APROVADO", "USD");
            int hospedagem = numero(admin, "SELECT id FROM categoria WHERE nome_da_categoria='Hospedagem'");
            int alimentacao = numero(admin, "SELECT id FROM categoria WHERE nome_da_categoria='Alimentação'");

            iniciar();
            assertTrue(requisicao("GET", "/", null, 200, "Pagina HTML disponivel").body().contains("Nova despesa"));
            assertTrue(arvore(requisicao("GET", "/api/viagens", null, 200, "Consultar viagens")).isArray());
            assertTrue(arvore(requisicao("GET", "/api/categorias", null, 200, "Consultar categorias")).size() > 0);
            conferirTotal(viagem, "0.00", 0, "Viagem vazia: lista vazia e total zero");

            int primeira = arvore(requisicao("POST", rota(viagem), dados(hospedagem, "120.00", "Visita técnica: hospedagem"), 201,
                    "Cadastrar hospedagem de R$ 120,00")).get("id").asInt();
            int segunda = arvore(requisicao("POST", rota(viagem), dados(alimentacao, "80.00", "Alimentação durante a visita"), 201,
                    "Cadastrar alimentacao de R$ 80,00")).get("id").asInt();
            conferirTotal(viagem, "200.00", 2, "Somar as duas despesas sem arredondamento");
            requisicao("PUT", rota(viagem) + "/" + segunda, dados(alimentacao, "85.00", "Alimentação corrigida"), 200,
                    "Editar alimentacao para R$ 85,00");
            conferirTotal(viagem, "205.00", 2, "Atualizar total para R$ 205,00");

            int temporaria = arvore(requisicao("POST", rota(viagem), dados(alimentacao, "10.00", "=1+1"), 201,
                    "Cadastrar despesa temporaria")).get("id").asInt();
            String csvFormula = requisicao("GET", rota(viagem) + ".csv", null, 200, "Exportar textos de formulario com seguranca").body();
            assertTrue(lerCsv(csvFormula).stream().anyMatch(l -> l.length == 9 && "'=1+1".equals(l[8])));
            registrar("Neutralizar formula no CSV", "APROVADO");
            requisicao("DELETE", rota(viagem) + "/" + temporaria, null, 204, "Excluir despesa temporaria");
            conferirTotal(viagem, "205.00", 2, "Exclusao preserva as duas despesas anteriores");

            for (String valor : List.of("0", "-1", "0.001", "10000000000000")) {
                requisicao("POST", rota(viagem), dados(alimentacao, valor, "Valor invalido"), 400, "Rejeitar valor " + valor);
            }
            requisicao("POST", rota(viagem), dados(alimentacao, "10.00", " "), 400, "Rejeitar observacao vazia");
            requisicao("POST", rota(viagem), dados(alimentacao, "10.00", "a".repeat(81)), 400, "Respeitar limite de observacao");
            requisicao("POST", rota(viagem), dados(Integer.MAX_VALUE, "10.00", "Categoria inexistente"), 400, "Rejeitar categoria inexistente");
            Map<String, Object> invalida = dados(alimentacao, "10.00", "Pagamento invalido");
            invalida.put("pagamento", "PIX");
            requisicao("POST", rota(viagem), invalida, 400, "Rejeitar enum de pagamento invalido");
            invalida = dados(alimentacao, "10.00", "Comprovante ausente"); invalida.put("anexo", "");
            requisicao("POST", rota(viagem), invalida, 400, "Exigir referencia do comprovante");
            invalida = dados(alimentacao, "10.00", "Data invalida"); invalida.put("data", "2026-02-30");
            requisicao("POST", rota(viagem), invalida, 400, "Rejeitar data inexistente");
            conferirTotal(viagem, "205.00", 2, "Validacoes rejeitadas nao gravam despesas");

            conferirTotal(outra, "0.00", 0, "Isolar a consulta por viagem");
            requisicao("PUT", rota(outra) + "/" + primeira, dados(hospedagem, "5.00", "Outra viagem"), 404,
                    "Recusar edicao de despesa de outra viagem");
            requisicao("DELETE", rota(outra) + "/" + primeira, null, 404, "Recusar exclusao em outra viagem");
            requisicao("GET", rota(Integer.MAX_VALUE), null, 404, "Informar viagem inexistente");
            requisicao("DELETE", rota(viagem) + "/2147483647", null, 404, "Informar despesa inexistente");
            requisicao("POST", rota(fechada), dados(hospedagem, "10.00", "Viagem concluida"), 409, "Bloquear escrita em viagem concluida");
            requisicao("POST", rota(estrangeira), dados(hospedagem, "10.00", "Moeda USD"), 409, "Bloquear escrita fora de BRL");
            requisicao("GET", rota(estrangeira), null, 200, "Manter consulta em moeda estrangeira");
            requisicao("GET", rota(estrangeira) + ".csv", null, 200, "Manter exportacao em moeda estrangeira");

            HttpResponse<String> arquivo = requisicao("GET", rota(viagem) + ".csv", null, 200, "Exportar CSV final");
            assertTrue(arquivo.body().startsWith("\uFEFF"));
            assertTrue(arquivo.headers().firstValue("Content-Type").orElse("").contains("text/csv"));
            assertTrue(arquivo.headers().firstValue("Content-Disposition").orElse("").contains(".csv"));
            List<String[]> linhas = lerCsv(arquivo.body());
            assertEquals(4, linhas.size());
            assertEquals("ID", linhas.get(0)[0]);
            assertEquals("Observação", linhas.get(0)[8]);
            assertEquals("TOTAL", linhas.get(3)[5]);
            assertEquals("205,00", linhas.get(3)[6]);
            assertTrue(linhas.stream().anyMatch(l -> l.length == 9 && "Alimentação corrigida".equals(l[8])));
            Files.writeString(evidencias.resolve("relatorio-aceite.csv"), arquivo.body(), StandardCharsets.UTF_8);
            registrar("CSV: UTF-8, acentos, separador, duas linhas e total 205,00", "APROVADO");

            parar(); iniciar();
            conferirTotal(viagem, "205.00", 2, "Persistir despesas apos reiniciar o JAR");
            JsonNode resumo = arvore(requisicao("GET", rota(viagem), null, 200, "Conferir IDs apos reinicio"));
            Set<Integer> ids = new HashSet<>(); resumo.get("despesas").forEach(n -> ids.add(n.get("id").asInt()));
            assertEquals(Set.of(primeira, segunda), ids);

            assertEquals(5, numero(admin, "SELECT count(*) FROM auditoria_despesa WHERE viagem_id=" + viagem));
            assertEquals(2, numero(admin, "SELECT count(*) FROM auditoria_despesa WHERE despesa_id=" + temporaria));
            assertEquals(5, numero(admin, "SELECT count(*) FROM auditoria_despesa WHERE viagem_id=" + viagem + " AND usuario='controltrip_app'"));
            registrar("Auditoria registra INSERT, UPDATE e DELETE com o login real", "APROVADO");
            rejeitarSql(admin, "UPDATE despesa SET viagemid=" + outra + " WHERE id=" + primeira, "23514", "Gatilho impede trocar a viagem");
            rejeitarSql(admin, "UPDATE despesa SET valor=0 WHERE id=" + primeira, "23514", "Constraint impede valor zero direto no SQL");

            try (Connection operador = conectar("controltrip_app", System.getenv("SPRING_DATASOURCE_PASSWORD"))) {
                assertEquals("controltrip_app", texto(operador, "SELECT current_user"));
                try (PreparedStatement p = operador.prepareStatement("CALL sp_registrar_despesa(?, ?, CURRENT_DATE, 'DINHEIRO', 50.00, 'procedure-aceite.pdf', 'Aceite da procedure')")) {
                    p.setInt(1, outra); p.setInt(2, alimentacao); p.execute();
                }
                int idProc = numero(operador, "SELECT id FROM despesa WHERE viagemid=" + outra + " AND anexo='procedure-aceite.pdf'");
                operador.createStatement().execute("CALL sp_corrigir_despesa(" + idProc + "," + outra + "," + alimentacao + ",CURRENT_DATE,'DINHEIRO',55.00,'procedure-aceite.pdf','Procedure corrigida')");
                assertEquals(0, new BigDecimal("55.00").compareTo(new BigDecimal(texto(operador, "SELECT valor FROM vw_despesas_por_viagem WHERE id=" + idProc))));
                operador.createStatement().executeUpdate("DELETE FROM despesa WHERE id=" + idProc);
                registrar("Login operador executa as duas procedures e o CRUD", "APROVADO");
            }
            try (Connection auditor = conectar("controltrip_auditor", System.getenv("CONTROLTRIP_TEST_AUDITOR_PASSWORD"))) {
                assertEquals("controltrip_auditor", texto(auditor, "SELECT current_user"));
                assertTrue(numero(auditor, "SELECT count(*) FROM vw_despesas_por_viagem") >= 2);
                registrar("Login auditor autenticado consulta a view", "APROVADO");
                rejeitarSql(auditor, "DELETE FROM despesa WHERE id=-1", "42501", "Auditor nao pode excluir");
                rejeitarSql(auditor, "CALL sp_registrar_despesa(" + outra + "," + alimentacao + ",CURRENT_DATE,'DINHEIRO',10,'x.pdf','x')", "42501", "Auditor nao pode executar procedure de escrita");
            }
            try (Statement s = admin.createStatement()) {
                boolean tem = s.execute(Files.readString(projeto.resolve("sql/05_consultas.sql")));
                int consultas = 0;
                do {
                    if (tem) { try (ResultSet r = s.getResultSet()) { while (r.next()) {} } consultas++; }
                    tem = s.getMoreResults();
                } while (tem || s.getUpdateCount() != -1);
                assertEquals(5, consultas);
                registrar("Cinco SELECTs dos relatorios executados no PostgreSQL", "APROVADO");
            }
            Map<String, Object> ambiente = new LinkedHashMap<>();
            ambiente.put("banco", url.substring(url.lastIndexOf('/') + 1)); ambiente.put("viagemAceite", viagem);
            ambiente.put("viagemSemDespesas", outra); ambiente.put("viagemConcluida", fechada);
            ambiente.put("viagemUSD", estrangeira); ambiente.put("descricaoViagem", marca + " A");
            ambiente.put("total", "205.00"); ambiente.put("despesas", List.of(primeira, segunda));
            ambiente.put("portaAceite", porta);
            Files.writeString(evidencias.resolve("ambiente-aceite.json"), json.writeValueAsString(ambiente));
            aprovado = true;
        } finally {
            parar();
            Map<String, Object> relatorio = new LinkedHashMap<>();
            relatorio.put("data", OffsetDateTime.now().toString()); relatorio.put("aprovado", aprovado);
            relatorio.put("inicializacoesDoJar", inicializacoes); relatorio.put("quantidadeDeConferencias", casos.size()); relatorio.put("casos", casos);
            Files.writeString(evidencias.resolve("aceite-integracao.json"), json.writeValueAsString(relatorio));
        }
    }

    private Connection conectar(String usuario, String senha) throws SQLException { return DriverManager.getConnection(url, usuario, senha); }
    private String rota(int viagem) { return "/api/viagens/" + viagem + "/despesas"; }
    private Map<String, Object> dados(int categoria, String valor, String observacao) {
        Map<String, Object> d = new LinkedHashMap<>();
        d.put("categoria", Map.of("id", categoria)); d.put("data", LocalDate.of(2026, 11, 22).toString());
        d.put("pagamento", "DINHEIRO"); d.put("valor", new BigDecimal(valor));
        d.put("anexo", "nota-aceite.pdf"); d.put("observacao", observacao); return d;
    }
    private void registrar(String caso, String resultado) { casos.add(Map.of("caso", caso, "resultado", resultado)); }
    private HttpResponse<String> requisicao(String metodo, String caminho, Object corpo, int esperado, String caso) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(origem + caminho)).timeout(Duration.ofSeconds(20));
        b.method(metodo, corpo == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(json.writeValueAsString(corpo), StandardCharsets.UTF_8));
        if (corpo != null) b.header("Content-Type", "application/json");
        HttpResponse<String> r = http.send(b.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        registrar(caso, "HTTP " + r.statusCode());
        assertEquals(esperado, r.statusCode(), caso + ": " + r.body()); return r;
    }
    private JsonNode arvore(HttpResponse<String> r) { return json.readTree(r.body()); }
    private void conferirTotal(int viagem, String total, int quantidade, String caso) throws Exception {
        JsonNode r = arvore(requisicao("GET", rota(viagem), null, 200, caso));
        assertEquals(0, new BigDecimal(total).compareTo(r.get("total").asDecimal()), caso);
        assertEquals(quantidade, r.get("despesas").size(), caso);
    }
    private List<String[]> lerCsv(String texto) throws Exception {
        try (var reader = new CSVReaderBuilder(new StringReader(texto.replaceFirst("^\\uFEFF", "")))
                .withCSVParser(new CSVParserBuilder().withSeparator(';').build()).build()) { return reader.readAll(); }
    }
    private int criarViagem(Connection c, String nome, String status, String unidade) throws SQLException {
        String sql = "INSERT INTO viagem(funcionarioid,cidadeid,setorid,osid_os,moedaid,status,justificativa,data_criacao,data_fechamento,data_inicio_viagem,data_termino_fechamento) "
                + "SELECT v.funcionarioid,v.cidadeid,v.setorid,v.osid_os,m.id,?,?,CURRENT_DATE,CURRENT_DATE+7,CURRENT_DATE,CURRENT_DATE+2 FROM viagem v CROSS JOIN moeda m WHERE m.unidade_monetaria=? ORDER BY v.id LIMIT 1 RETURNING id";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, status); p.setString(2, nome); p.setString(3, unidade);
            try (ResultSet r = p.executeQuery()) { assertTrue(r.next(), "Cadastros de referencia ausentes"); return r.getInt(1); }
        }
    }
    private int numero(Connection c, String sql) throws SQLException { return Integer.parseInt(texto(c, sql)); }
    private String texto(Connection c, String sql) throws SQLException {
        try (Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) { assertTrue(r.next(), sql); return r.getString(1); }
    }
    private void rejeitarSql(Connection c, String sql, String estado, String caso) {
        SQLException erro = assertThrows(SQLException.class, () -> { try (Statement s = c.createStatement()) { s.execute(sql); } }, caso);
        assertEquals(estado, erro.getSQLState(), caso); registrar(caso, "SQLSTATE " + erro.getSQLState());
    }
    private void iniciar() throws Exception {
        Path jar = projeto.resolve("java/target/controltrip-0.0.1-SNAPSHOT.jar");
        assertTrue(Files.isRegularFile(jar), "Empacote o projeto antes do aceite.");
        if (inicializacoes == 0) {
            try (var reserva = new java.net.ServerSocket(0, 1, java.net.InetAddress.getByName("127.0.0.1"))) {
                porta = reserva.getLocalPort();
                origem = "http://127.0.0.1:" + porta;
            }
        }
        ProcessBuilder b = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin/java.exe").toString(), "-jar", jar.toString(), "--server.port=" + porta);
        b.environment().put("SPRING_DATASOURCE_URL", url); b.environment().put("SPRING_DATASOURCE_USERNAME", "controltrip_app");
        b.redirectErrorStream(true); b.redirectOutput(evidencias.resolve("aplicacao-aceite-" + (++inicializacoes) + ".log").toFile());
        servidor = b.start();
        long limite = System.nanoTime() + Duration.ofSeconds(60).toNanos();
        while (System.nanoTime() < limite) {
            assertTrue(servidor.isAlive(), "O JAR encerrou; confira o log da aplicacao de aceite.");
            try {
                var r = http.send(HttpRequest.newBuilder(URI.create(origem + "/api/categorias")).timeout(Duration.ofSeconds(2)).GET().build(), HttpResponse.BodyHandlers.discarding());
                if (r.statusCode() == 200) return;
            } catch (java.io.IOException ignored) { }
            Thread.sleep(300);
        }
        fail("A aplicacao de aceite nao ficou disponivel em 60 segundos.");
    }
    private void parar() throws InterruptedException {
        if (servidor != null && servidor.isAlive()) { servidor.destroy(); if (!servidor.waitFor(10, TimeUnit.SECONDS)) servidor.destroyForcibly().waitFor(); }
    }
    private void exportarEsquema(Connection c) throws Exception {
        List<Map<String, Object>> colunas = new ArrayList<>();
        String sql = "SELECT c.table_name,c.column_name,c.data_type,c.udt_name,c.character_maximum_length,c.numeric_precision,c.numeric_scale,c.is_nullable,c.column_default,"
                + "col_description((quote_ident(c.table_schema)||'.'||quote_ident(c.table_name))::regclass,c.ordinal_position) AS descricao "
                + "FROM information_schema.columns c JOIN information_schema.tables t USING(table_schema,table_name) WHERE c.table_schema='public' AND t.table_type='BASE TABLE' ORDER BY c.table_name,c.ordinal_position";
        try (Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) { Map<String, Object> linha = new LinkedHashMap<>(); for (int i = 1; i <= r.getMetaData().getColumnCount(); i++) linha.put(r.getMetaData().getColumnLabel(i), r.getObject(i)); colunas.add(linha); }
        }
        List<Map<String, Object>> regras = new ArrayList<>();
        try (Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT cl.relname AS tabela,co.conname AS nome,co.contype AS tipo,pg_get_constraintdef(co.oid) AS definicao FROM pg_constraint co JOIN pg_class cl ON cl.oid=co.conrelid JOIN pg_namespace n ON n.oid=cl.relnamespace WHERE n.nspname='public' ORDER BY cl.relname,co.conname")) {
            while (r.next()) { Map<String, Object> l = new LinkedHashMap<>(); for (int i = 1; i <= 4; i++) l.put(r.getMetaData().getColumnLabel(i), r.getString(i)); regras.add(l); }
        }
        Files.writeString(evidencias.resolve("esquema-banco.json"), json.writeValueAsString(Map.of("colunas", colunas, "restricoes", regras)));
    }
}
