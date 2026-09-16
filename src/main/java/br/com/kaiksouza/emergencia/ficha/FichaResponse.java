package br.com.kaiksouza.emergencia.ficha;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record FichaResponse(UUID id, String nome, String tipoSanguineo,
        List<String> alergias, List<String> doencas, List<String> medicamentos,
        String observacoes, List<ContatoResponse> contatos, Instant criadoEm) {

    public record ContatoResponse(String nome, String telefone) {}

    static FichaResponse de(Ficha ficha) {
        return new FichaResponse(ficha.getId(), ficha.getNome(), ficha.getTipoSanguineo(),
                ficha.getAlergias(), ficha.getDoencas(), ficha.getMedicamentos(), ficha.getObservacoes(),
                ficha.getContatos().stream().map(c -> new ContatoResponse(c.getNome(), c.getTelefone())).toList(),
                ficha.getCriadoEm());
    }

    public String comoTexto() {
        StringBuilder texto = new StringBuilder("======= FICHA MÉDICA DE EMERGÊNCIA =======\n");
        texto.append("Nome: ").append(nome).append('\n');
        texto.append("Tipo sanguíneo: ").append(tipoSanguineo).append('\n');
        texto.append("Alergias: ").append(formatar(alergias)).append('\n');
        texto.append("Doenças crônicas: ").append(formatar(doencas)).append('\n');
        texto.append("Medicamentos: ").append(formatar(medicamentos)).append('\n');
        texto.append("Observações: ").append(observacoes.isBlank() ? "Não informadas" : observacoes).append('\n');
        texto.append("Contatos de emergência:\n");
        if (contatos.isEmpty()) texto.append("Nenhum informado\n");
        contatos.forEach(c -> texto.append("- ").append(c.nome()).append(" - Tel: ").append(c.telefone()).append('\n'));
        return texto.toString();
    }

    private static String formatar(List<String> itens) {
        return itens.isEmpty() ? "Não informado" : String.join(", ", itens);
    }
}
