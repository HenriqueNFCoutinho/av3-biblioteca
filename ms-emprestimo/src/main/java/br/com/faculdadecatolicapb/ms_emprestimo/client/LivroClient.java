package br.com.faculdadecatolicapb.ms_emprestimo.client;

import br.com.faculdadecatolicapb.ms_emprestimo.dto.request.DisponibilidadeRequestDTO;
import br.com.faculdadecatolicapb.ms_emprestimo.dto.response.LivroResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

/**
 * Cliente OpenFeign do ms-livro. As chamadas passam pelo gateway (8080),
 * que redireciona /api/livros/** para o ms-livro (8081).
 */
@FeignClient(
        url = "${ms-livro.url}",
        name = "ms-livro",
        path = "/api/livros"
)
public interface LivroClient {

    @GetMapping("/{id}")
    LivroResponseDTO buscarLivroPorId(@PathVariable UUID id);

    @PutMapping("/{id}/disponibilidade")
    LivroResponseDTO alterarDisponibilidade(
            @PathVariable UUID id,
            @RequestBody DisponibilidadeRequestDTO dto
    );
}
