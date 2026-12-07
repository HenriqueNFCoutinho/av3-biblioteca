package br.com.faculdadecatolicapb.ms_livro.dto.request;

import jakarta.validation.constraints.NotNull;

public record DisponibilidadeRequestDTO(
    @NotNull(message = "A propriedade disponivel é obrigatória.")
    Boolean disponivel
) { }
