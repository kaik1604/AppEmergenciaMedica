package br.com.kaiksouza.emergencia;

import br.com.kaiksouza.emergencia.ficha.FichaRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FichaApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired FichaRepository repository;

    private static final String EXEMPLO = """
            {
              "nome": "Pessoa Exemplo", "tipoSanguineo": "O+",
              "alergias": ["Alergia fictícia"], "doencas": [], "medicamentos": [],
              "observacoes": "Registro fictício para testes.",
              "contatos": [{"nome": "Contato Exemplo", "telefone": "+55 (11) 90000-0000"}]
            }
            """;

    @BeforeEach void limparBanco() { repository.deleteAll(); }

    private String criar(String corpo) throws Exception {
        var resultado = mvc.perform(post("/api/fichas").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("/api/fichas/")))
                .andExpect(jsonPath("$.criadoEm").isNotEmpty())
                .andReturn();
        return resultado.getResponse().getHeader("Location");
    }

    @Test void cadastraConsultaAtualizaEExcluiComPersistencia() throws Exception {
        String local = criar(EXEMPLO);
        mvc.perform(get(local)).andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Pessoa Exemplo"))
                .andExpect(jsonPath("$.alergias[0]").value("Alergia fictícia"))
                .andExpect(jsonPath("$.contatos[0].telefone").value("+55 (11) 90000-0000"));

        ObjectNode atualizacao = (ObjectNode) json.readTree(EXEMPLO);
        atualizacao.put("nome", "  Outro Exemplo  ");
        atualizacao.putArray("alergias");
        atualizacao.putArray("doencas").add("Condição fictícia");
        atualizacao.putArray("medicamentos").add("Medicamento fictício");
        atualizacao.putArray("contatos");
        mvc.perform(put(local).contentType(MediaType.APPLICATION_JSON).content(atualizacao.toString()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nome").value("Outro Exemplo"));
        mvc.perform(get(local)).andExpect(jsonPath("$.alergias").isEmpty())
                .andExpect(jsonPath("$.contatos").isEmpty())
                .andExpect(jsonPath("$.doencas[0]").value("Condição fictícia"))
                .andExpect(jsonPath("$.medicamentos[0]").value("Medicamento fictício"));

        mvc.perform(delete(local)).andExpect(status().isNoContent());
        mvc.perform(get(local)).andExpect(status().isNotFound());
        assertThat(repository.count()).isZero();
    }

    @Test void exportaTextoComAcentosEContato() throws Exception {
        String local = criar(EXEMPLO);
        mvc.perform(get(local + "/texto")).andExpect(status().isOk())
                .andExpect(content().contentType("text/plain;charset=UTF-8"))
                .andExpect(content().string(allOf(containsString("Pessoa Exemplo"),
                        containsString("Alergia fictícia"), containsString("Tipo sanguíneo: O+"),
                        containsString("Doenças crônicas: Não informado"),
                        containsString("Contato Exemplo - Tel: +55 (11) 90000-0000"))));
    }

    @Test void paginaResultadosSemRepeticao() throws Exception {
        criar(EXEMPLO);
        criar(EXEMPLO.replace("Pessoa Exemplo", "Segunda Pessoa"));
        String primeira = mvc.perform(get("/api/fichas?pagina=0&tamanho=1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.itens", hasSize(1)))
                .andExpect(jsonPath("$.totalItens").value(2)).andExpect(jsonPath("$.totalPaginas").value(2))
                .andReturn().getResponse().getContentAsString();
        String segunda = mvc.perform(get("/api/fichas?pagina=1&tamanho=1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.itens", hasSize(1)))
                .andReturn().getResponse().getContentAsString();
        assertThat(json.readTree(primeira).at("/itens/0/id")).isNotEqualTo(json.readTree(segunda).at("/itens/0/id"));
    }

    @Test void validaDadosSemGravarNemDevolverValoresEnviados() throws Exception {
        String invalido = EXEMPLO.replace("Pessoa Exemplo", " ").replace("O+", "X+");
        mvc.perform(post("/api/fichas").contentType(MediaType.APPLICATION_JSON).content(invalido))
                .andExpect(status().isBadRequest()).andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.erros[*].campo", hasItems("nome", "tipoSanguineo")))
                .andExpect(content().string(not(containsString("Alergia fictícia"))));
        assertThat(repository.count()).isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = {"        ", "123", "abc12345678", "1234567890123456"})
    void rejeitaTelefoneInvalido(String telefone) throws Exception {
        mvc.perform(post("/api/fichas").contentType(MediaType.APPLICATION_JSON)
                        .content(EXEMPLO.replace("+55 (11) 90000-0000", telefone)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.erros[0].campo").value("contatos[0].telefone"));
    }

    @Test void rejeitaListasAusentesItensNulosEItensEmBranco() throws Exception {
        for (String alteracao : new String[]{"{}", EXEMPLO.replace("[\"Alergia fictícia\"]", "[null]"),
                EXEMPLO.replace("[\"Alergia fictícia\"]", "[\"  \"]")}) {
            mvc.perform(post("/api/fichas").contentType(MediaType.APPLICATION_JSON).content(alteracao))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test void erroDeValidacaoNaoAlteraRegistroExistente() throws Exception {
        String local = criar(EXEMPLO);
        mvc.perform(put(local).contentType(MediaType.APPLICATION_JSON).content(EXEMPLO.replace("O+", "X")))
                .andExpect(status().isBadRequest());
        mvc.perform(get(local)).andExpect(jsonPath("$.tipoSanguineo").value("O+"));
    }

    @Test void retorna404ParaIdInexistente() throws Exception {
        String local = "/api/fichas/" + UUID.randomUUID();
        mvc.perform(get(local)).andExpect(status().isNotFound()).andExpect(jsonPath("$.detail").value("Ficha não encontrada."));
        mvc.perform(put(local).contentType(MediaType.APPLICATION_JSON).content(EXEMPLO)).andExpect(status().isNotFound());
        mvc.perform(delete(local)).andExpect(status().isNotFound());
        mvc.perform(get(local + "/texto")).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/fichas/nao-e-uuid", "/api/fichas?pagina=-1", "/api/fichas?tamanho=0",
            "/api/fichas?tamanho=101", "/api/fichas?pagina=abc"})
    void rejeitaParametrosInvalidos(String url) throws Exception {
        mvc.perform(get(url)).andExpect(status().isBadRequest());
    }

    @Test void rejeitaJsonMalformadoECamposDesconhecidos() throws Exception {
        for (String corpo : new String[]{"{", EXEMPLO.replace("\"nome\":", "\"nomeErrado\":" )}) {
            mvc.perform(post("/api/fichas").contentType(MediaType.APPLICATION_JSON).content(corpo))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("Requisição inválida"));
        }
    }

    @Test void aceitaTipoNaoInformadoEListasVazias() throws Exception {
        String local = criar("""
                {"nome":"Exemplo","tipoSanguineo":"NAO_INFORMADO","alergias":[],
                 "doencas":[],"medicamentos":[],"contatos":[]}
                """);
        mvc.perform(get(local + "/texto")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Nenhum informado")));
    }
}
