package br.com.faculdadecatolicapb.ms_livro.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record LivroRequestDTO(
    @NotBlank(message = "A propriedade titulo é obrigatória.")
    @Size(max = 150, message = "O tamanho máximo para o titulo é de 150 caracteres.")
    String titulo,

    @NotBlank(message = "A propriedade autor é obrigatória.")
    @Size(max = 100, message = "O tamanho máximo para o autor é de 100 caracteres.")
    String autor,

    @NotBlank(message = "A propriedade isbn é obrigatória.")
    @Size(max = 20, message = "O tamanho máximo para o isbn é de 20 caracteres.")
    String isbn,

    @NotNull(message = "A propriedade anoPublicacao é obrigatória.")
    @Positive(message = "O ano de publicação deve ser maior que 0.")
    Integer anoPublicacao
) { }
