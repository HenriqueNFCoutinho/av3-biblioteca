package br.com.faculdadecatolicapb.ms_emprestimo.dto.response;

import java.time.LocalDate;
import java.util.UUID;

public record EmprestimoResponseDTO(
    UUID id,
    UUID livroId,
    String nomeLeitor,
    String emailLeitor,
    LocalDate dataEmprestimo,
    LocalDate dataDevolucaoPrevista
) { }
