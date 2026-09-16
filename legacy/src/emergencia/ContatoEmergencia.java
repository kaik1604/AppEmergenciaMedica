package emergencia;

public class ContatoEmergencia {
    private String nome;
    private String telefone;

    public ContatoEmergencia(String nome, String telefone){
        this.nome = nome;
        this.telefone= telefone;
    }

    public String getNome() {
        return nome;
    }

    public String getTelefone() {
        return telefone;
    }

    @Override
    public String toString() {
        return nome + "- Tel: " + telefone;
    }
}