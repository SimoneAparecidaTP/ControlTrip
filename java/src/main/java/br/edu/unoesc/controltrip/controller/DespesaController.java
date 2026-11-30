package br.edu.unoesc.controltrip.controller;

import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import br.edu.unoesc.controltrip.model.Despesa;
import br.edu.unoesc.controltrip.model.Viagem;
import br.edu.unoesc.controltrip.relatorio.*;
import br.edu.unoesc.controltrip.repository.*;

/** CRUD de despesas e relatórios, seguindo a organização Controller e Repository da aula. */
@RestController
@RequestMapping("/api/viagens/{viagemId}")
public class DespesaController {
    /** Cria o controlador do CRUD de despesas e dos relatórios. */
    public DespesaController() {
    }

    @Autowired
    private DespesaRepository despesaRepository;
    @Autowired
    private ViagemRepository viagemRepository;
    @Autowired
    private CategoriaRepository categoriaRepository;
    @Autowired
    private RelatorioRepository relatorioRepository;

    /**
     * Consulta o relatório da viagem com as linhas e o total.
     * @param viagemId identificador da viagem existente
     * @return HTTP 200 com despesas e total
     * @throws ResponseStatusException quando a viagem não existe
     */
    @GetMapping("/despesas")
    public ResponseEntity<ResumoDespesas> listar(@PathVariable Integer viagemId) {
        obterViagem(viagemId);
        RelatorioDespesas<ResumoDespesas> relatorio = new RelatorioParaApi(relatorioRepository);
        return ResponseEntity.ok(relatorio.gerar(viagemId));
    }

    /**
     * Cadastra uma despesa na viagem e aciona os gatilhos do banco.
     * @param viagemId identificador da viagem aprovada em BRL
     * @param dados campos informados no formulário
     * @return HTTP 201 com a despesa persistida e seu identificador
     * @throws IllegalArgumentException quando os campos ou a categoria são inválidos
     * @throws ResponseStatusException quando a viagem não existe ou é inelegível
     */
    @PostMapping("/despesas")
    @Transactional
    public ResponseEntity<Despesa> cadastrar(@PathVariable Integer viagemId, @RequestBody Despesa dados) {
        Viagem viagem = obterViagem(viagemId);
        conferirEdicao(viagem);
        dados.validar();
        dados.setCategoria(categoriaRepository.findById(dados.getCategoria().getId())
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada.")));
        Despesa nova = new Despesa();
        nova.atualizar(dados);
        nova.setViagem(viagem);
        return ResponseEntity.status(HttpStatus.CREATED).body(despesaRepository.saveAndFlush(nova));
    }

    /**
     * Atualiza os campos editáveis, preservando a viagem e o identificador.
     * @param viagemId identificador da viagem da rota
     * @param despesaId identificador da despesa dessa viagem
     * @param dados campos substitutos informados no formulário
     * @return HTTP 200 com os dados persistidos
     * @throws IllegalArgumentException quando os campos são inválidos
     * @throws ResponseStatusException quando o registro não existe ou a viagem é inelegível
     */
    @PutMapping("/despesas/{despesaId}")
    @Transactional
    public ResponseEntity<Despesa> atualizar(@PathVariable Integer viagemId,
            @PathVariable Integer despesaId, @RequestBody Despesa dados) {
        Viagem viagem = obterViagem(viagemId);
        conferirEdicao(viagem);
        Despesa despesa = obterDespesa(viagemId, despesaId);
        dados.validar();
        dados.setCategoria(categoriaRepository.findById(dados.getCategoria().getId())
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada.")));
        despesa.atualizar(dados);
        return ResponseEntity.ok(despesaRepository.saveAndFlush(despesa));
    }

    /**
     * Exclui a despesa vinculada à viagem informada na rota.
     * @param viagemId identificador da viagem aprovada em BRL
     * @param despesaId identificador da despesa que será excluída
     * @return HTTP 204 sem corpo
     * @throws ResponseStatusException quando o registro não existe ou a viagem é inelegível
     */
    @DeleteMapping("/despesas/{despesaId}")
    @Transactional
    public ResponseEntity<Void> excluir(@PathVariable Integer viagemId, @PathVariable Integer despesaId) {
        Viagem viagem = obterViagem(viagemId);
        conferirEdicao(viagem);
        despesaRepository.delete(obterDespesa(viagemId, despesaId));
        despesaRepository.flush();
        return ResponseEntity.noContent().build();
    }

    /**
     * Gera o CSV da viagem com cabeçalho, linhas e total.
     * @param viagemId identificador da viagem existente
     * @return arquivo CSV em UTF-8, com BOM e separador ponto e vírgula
     * @throws ResponseStatusException quando a viagem não existe
     */
    @GetMapping("/despesas.csv")
    public ResponseEntity<byte[]> exportar(@PathVariable Integer viagemId) {
        obterViagem(viagemId);
        RelatorioDespesas<String> relatorio = new RelatorioCsv(relatorioRepository);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=despesas-viagem-" + viagemId + ".csv")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(relatorio.gerar(viagemId).getBytes(StandardCharsets.UTF_8));
    }

    private Viagem obterViagem(Integer id) {
        return viagemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Viagem não encontrada."));
    }

    private Despesa obterDespesa(Integer viagemId, Integer despesaId) {
        return despesaRepository.findByIdAndViagem_Id(despesaId, viagemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Despesa não encontrada nessa viagem."));
    }

    private void conferirEdicao(Viagem viagem) {
        if (!viagem.isPermiteAlterarDespesas()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No MVP, altere despesas de viagens aprovadas em BRL.");
        }
    }

    /**
     * Converte uma falha de validação em uma mensagem para o formulário.
     * @param erro falha de validação dos dados
     * @return HTTP 400 com a descrição do problema
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> dadosInvalidos(IllegalArgumentException erro) {
        return ResponseEntity.badRequest().body(erro.getMessage());
    }

    /**
     * Preserva o código HTTP e a mensagem de uma falha de negócio.
     * @param erro registro ausente ou viagem inelegível
     * @return resposta com o código e o motivo da falha
     */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<String> registroIndisponivel(ResponseStatusException erro) {
        return ResponseEntity.status(erro.getStatusCode()).body(erro.getReason());
    }

    /**
     * Informa que o JSON contém data ou pagamento inválidos.
     * @return HTTP 400 com orientação para corrigir o formulário
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<String> formatoInvalido() {
        return ResponseEntity.badRequest().body("Confira os campos. Use data no formato AAAA-MM-DD e pagamento válido.");
    }

    /**
     * Informa que uma restrição de integridade recusou a operação.
     * @return HTTP 409 com orientação para conferir os dados
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> integridade() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("O banco recusou a operação. Atualize a viagem e confira os vínculos e os campos.");
    }
}
