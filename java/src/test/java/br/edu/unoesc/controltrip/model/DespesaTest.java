package br.edu.unoesc.controltrip.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Exercícios de validação das regras monetárias, usando JUnit como na aula. */
class DespesaTest {
    private Despesa despesaValida(String valor) {
        Categoria categoria = new Categoria();
        categoria.setId(1);
        Despesa despesa = new Despesa();
        despesa.setCategoria(categoria);
        despesa.setData(LocalDate.of(2026, 11, 22));
        despesa.setPagamento(Pagamento.DINHEIRO);
        despesa.setValor(new BigDecimal(valor));
        despesa.setAnexo("nota-hotel.pdf");
        despesa.setObservacao("Hospedagem");
        return despesa;
    }

    @Test
    void aceitaDespesaValida() {
        assertDoesNotThrow(() -> despesaValida("120.00").validar());
    }

    @Test
    void rejeitaValorZeroENegativo() {
        assertThrows(IllegalArgumentException.class, () -> despesaValida("0").validar());
        assertThrows(IllegalArgumentException.class, () -> despesaValida("-1").validar());
    }

    @Test
    void rejeitaValorQueSeriaArredondadoPeloBanco() {
        assertThrows(IllegalArgumentException.class, () -> despesaValida("0.001").validar());
        assertThrows(IllegalArgumentException.class, () -> despesaValida("10000000000000").validar());
    }

    @Test
    void atualizaValorMantendoAViagem() {
        Despesa despesa = despesaValida("80.00");
        Viagem viagem = new Viagem();
        despesa.setViagem(viagem);
        despesa.atualizar(despesaValida("85.00"));
        assertEquals(new BigDecimal("85.00"), despesa.getValor());
        assertSame(viagem, despesa.getViagem());
    }

    @Test
    void rejeitaObservacaoMaiorQueOEsquema() {
        Despesa despesa = despesaValida("120.00");
        despesa.setObservacao("a".repeat(81));
        assertThrows(IllegalArgumentException.class, despesa::validar);
    }
}
