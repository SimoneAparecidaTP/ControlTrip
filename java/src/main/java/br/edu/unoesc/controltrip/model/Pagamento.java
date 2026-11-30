package br.edu.unoesc.controltrip.model;

/** Formas de pagamento aceitas pela constraint do banco legado. */
public enum Pagamento {
    /** Pagamento em dinheiro. */
    DINHEIRO,
    /** Pagamento com cartão corporativo. */
    CARTAO_CORPORATIVO,
    /** Despesa registrada para reembolso. */
    REEMBOLSO
}
