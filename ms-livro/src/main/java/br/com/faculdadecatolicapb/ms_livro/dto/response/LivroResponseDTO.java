package br.com.faculdadecatolicapb.ms_livro.dto.response;

import java.util.UUID;

public record LivroResponseDTO(
    UUID id,
    String titulo,
    String autor,
    String isbn,
    Integer anoPublicacao,
    Boolean disponivel
) { }
