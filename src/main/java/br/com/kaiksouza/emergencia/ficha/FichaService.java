package br.com.kaiksouza.emergencia.ficha;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class FichaService {
    private final FichaRepository repository;

    public FichaService(FichaRepository repository) { this.repository = repository; }

    public record Pagina(List<FichaResponse> itens, int pagina, int tamanho, long totalItens, int totalPaginas) {}

    public Pagina listar(int pagina, int tamanho) {
        var resultado = repository.findAll(PageRequest.of(pagina, tamanho, Sort.by("criadoEm", "id")));
        return new Pagina(resultado.map(FichaResponse::de).getContent(), pagina, tamanho,
                resultado.getTotalElements(), resultado.getTotalPages());
    }

    public FichaResponse buscar(UUID id) { return FichaResponse.de(encontrar(id)); }

    @Transactional
    public FichaResponse criar(FichaRequest dados) { return FichaResponse.de(repository.save(new Ficha(dados))); }

    @Transactional
    public FichaResponse atualizar(UUID id, FichaRequest dados) {
        var ficha = encontrar(id);
        ficha.atualizar(dados);
        return FichaResponse.de(ficha);
    }

    @Transactional
    public void excluir(UUID id) { repository.delete(encontrar(id)); }

    private Ficha encontrar(UUID id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Ficha não encontrada."));
    }
}
