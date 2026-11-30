package br.edu.unoesc.controltrip.model;

import jakarta.persistence.*;

/** Categoria contábil pré-cadastrada no banco. */
@Entity
@Table(name = "categoria")
public class Categoria {
    /** Cria uma categoria para preenchimento dos dados pelo JPA. */
    public Categoria() {
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nome_da_categoria", nullable = false, length = 30)
    private String nome;

    /**
     * Consulta identificador do registro.
     * @return identificador do registro
     */
    public Integer getId() {
        return id;
    }
    /**
     * Define identificador do registro.
     * @param id novo valor para identificador do registro
     */
    public void setId(Integer id) {
        this.id = id;
    }
    /**
     * Consulta nome do cadastro.
     * @return nome do cadastro
     */
    public String getNome() {
        return nome;
    }
    /**
     * Define nome do cadastro.
     * @param nome novo valor para nome do cadastro
     */
    public void setNome(String nome) {
        this.nome = nome;
    }
}
