package emergencia;

import java.util.ArrayList;
import java.util.List;

public class PessoaEmergencia {
    private String nome;
    private String tipoSanguineo;
    private List<String> alergias;
    private List<String> doencas;
    private List<String> medicamentos;
    private String observacoes;
    private List<ContatoEmergencia> contatoEmergencias;

    public PessoaEmergencia(String nome,String tipoSanguineo, String observacoes){
        this.nome = nome;
        this.tipoSanguineo = tipoSanguineo;
        this.observacoes = observacoes;
        this.alergias = new ArrayList<>();
        this.doencas = new ArrayList<>();
        this.medicamentos = new ArrayList<>();
        this.contatoEmergencias = new ArrayList<>();
    }

    public void adicionarAlergia(String alergia){
        alergias.add(alergia);
    }

    public void adicionarDoenca(String doencas){
        this.doencas.add(doencas);
    }

    public void adicionarMedicamento(String medicamentos){
        this.medicamentos.add(medicamentos);
    }

    public void adicionarContato(ContatoEmergencia contato){
        contatoEmergencias.add(contato);
    }
    public String getFichaCompleta() {
        StringBuilder ficha = new StringBuilder();
        ficha.append("======= FICHA MÉDICA DE EMERGÊNCIA =======\n");
        ficha.append("Nome: ").append(nome).append("\n");
        ficha.append("Tipo Sanguíneo: ").append(tipoSanguineo).append("\n");
        ficha.append("Alergias: ").append(formatarLista(alergias)).append("\n");
        ficha.append("Doenças Crônicas: ").append(formatarLista(doencas)).append("\n");
        ficha.append("Medicamentos: ").append(formatarLista(medicamentos)).append("\n");
        ficha.append("Observações: ").append(observacoes).append("\n");
        ficha.append("Contatos de Emergência:\n");
        for (ContatoEmergencia c : contatoEmergencias) {
            ficha.append("- ").append(c.toString()).append("\n");
        }
        return ficha.toString();
    }

    private String formatarLista(List<String> lista) {
        if (lista.isEmpty()) {
            return "Nenhum";
        }
        return String.join(", ", lista);
    }
}
