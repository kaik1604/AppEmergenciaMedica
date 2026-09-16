package br.com.kaiksouza.emergencia.ficha;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/fichas")
public class FichaController {
    private final FichaService service;

    public FichaController(FichaService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<FichaResponse> criar(@Valid @RequestBody FichaRequest dados) {
        var ficha = service.criar(dados);
        return ResponseEntity.created(URI.create("/api/fichas/" + ficha.id())).body(ficha);
    }

    @GetMapping
    public FichaService.Pagina listar(@RequestParam(defaultValue = "0") @Min(0) int pagina,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int tamanho) {
        return service.listar(pagina, tamanho);
    }

    @GetMapping("/{id}")
    public FichaResponse buscar(@PathVariable UUID id) { return service.buscar(id); }

    @PutMapping("/{id}")
    public FichaResponse atualizar(@PathVariable UUID id, @Valid @RequestBody FichaRequest dados) {
        return service.atualizar(id, dados);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value = "/{id}/texto", produces = "text/plain;charset=UTF-8")
    public String exportar(@PathVariable UUID id) { return service.buscar(id).comoTexto(); }
}
