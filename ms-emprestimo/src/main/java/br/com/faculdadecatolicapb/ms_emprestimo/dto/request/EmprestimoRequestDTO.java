package br.com.faculdadecatolicapb.ms_emprestimo.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record EmprestimoRequestDTO(
    @NotNull(message = "O campo livroId é obrigatório.")
    UUID livroId,

    @NotBlank(message = "O campo nomeLeitor é obrigatório.")
    @Size(max = 100, message = "O tamanho máximo para o nome do leitor é de 100 caracteres.")
    String nomeLeitor,

    @NotBlank(message = "O campo emailLeitor é obrigatório.")
    @Email(message = "O email precisa ser um email válido.")
    String emailLeitor,

    @NotNull(message = "O campo dataDevolucaoPrevista é obrigatório.")
    @FutureOrPresent(message = "A data de devolução não pode estar no passado.")
    LocalDate dataDevolucaoPrevista
) { }
