package br.com.kaiksouza.emergencia.ficha;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "fichas")
public class Ficha {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false, length = 150)
    private String nome;
    @Column(nullable = false, length = 20)
    private String tipoSanguineo;
    @ElementCollection @OrderColumn(name = "posicao") @Column(length = 150, nullable = false)
    private List<String> alergias = new ArrayList<>();
    @ElementCollection @OrderColumn(name = "posicao") @Column(length = 150, nullable = false)
    private List<String> doencas = new ArrayList<>();
    @ElementCollection @OrderColumn(name = "posicao") @Column(length = 150, nullable = false)
    private List<String> medicamentos = new ArrayList<>();
    @Column(length = 2000)
    private String observacoes;
    @ElementCollection @OrderColumn(name = "posicao")
    private List<Contato> contatos = new ArrayList<>();
    @Column(nullable = false, updatable = false)
    private Instant criadoEm;

    protected Ficha() {}

    public Ficha(FichaRequest dados) {
        this.criadoEm = Instant.now();
        atualizar(dados);
    }

    public void atualizar(FichaRequest dados) {
        nome = dados.nome().strip();
        tipoSanguineo = dados.tipoSanguineo();
        substituir(alergias, dados.alergias());
        substituir(doencas, dados.doencas());
        substituir(medicamentos, dados.medicamentos());
        observacoes = dados.observacoes() == null ? "" : dados.observacoes().strip();
        contatos.clear();
        dados.contatos().forEach(c -> contatos.add(new Contato(c.nome(), c.telefone())));
    }

    private static void substituir(List<String> destino, List<String> origem) {
        destino.clear();
        origem.stream().map(String::strip).forEach(destino::add);
    }

    public UUID getId() { return id; }
    public String getNome() { return nome; }
    public String getTipoSanguineo() { return tipoSanguineo; }
    public List<String> getAlergias() { return List.copyOf(alergias); }
    public List<String> getDoencas() { return List.copyOf(doencas); }
    public List<String> getMedicamentos() { return List.copyOf(medicamentos); }
    public String getObservacoes() { return observacoes; }
    public List<Contato> getContatos() { return List.copyOf(contatos); }
    public Instant getCriadoEm() { return criadoEm; }
}
