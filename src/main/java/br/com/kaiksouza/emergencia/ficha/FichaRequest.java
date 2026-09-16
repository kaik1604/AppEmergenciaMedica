package br.com.kaiksouza.emergencia.ficha;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record FichaRequest(
        @NotBlank @Size(max = 150) String nome,
        @NotBlank @Pattern(regexp = "(A|B|AB|O)[+-]|NAO_INFORMADO",
                message = "use A+, A-, B+, B-, AB+, AB-, O+, O- ou NAO_INFORMADO") String tipoSanguineo,
        @NotNull @Size(max = 30) List<@NotBlank @Size(max = 150) String> alergias,
        @NotNull @Size(max = 30) List<@NotBlank @Size(max = 150) String> doencas,
        @NotNull @Size(max = 30) List<@NotBlank @Size(max = 150) String> medicamentos,
        @Size(max = 2000) String observacoes,
        @NotNull @Size(max = 10) List<@NotNull @Valid ContatoRequest> contatos
) {
    public record ContatoRequest(
            @NotBlank @Size(max = 150) String nome,
            @NotBlank @Pattern(regexp = "\\+?(?=(?:\\D*\\d){8,15}\\D*$)[0-9 ()-]{8,25}",
                    message = "use de 8 a 15 dígitos; espaços, parênteses, hífen e + inicial são permitidos") String telefone
    ) {}
}
