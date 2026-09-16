package br.com.kaiksouza.emergencia.ficha;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class Contato {
    @Column(name = "contato_nome", nullable = false, length = 150)
    private String nome;
    @Column(nullable = false, length = 25)
    private String telefone;

    protected Contato() {}

    public Contato(String nome, String telefone) {
        this.nome = nome.strip();
        this.telefone = telefone.strip();
    }

    public String getNome() { return nome; }
    public String getTelefone() { return telefone; }
}
