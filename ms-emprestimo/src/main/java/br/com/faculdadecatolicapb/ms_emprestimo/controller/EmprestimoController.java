package br.com.faculdadecatolicapb.ms_emprestimo.controller;

import br.com.faculdadecatolicapb.ms_emprestimo.dto.request.EmprestimoRequestDTO;
import br.com.faculdadecatolicapb.ms_emprestimo.dto.response.EmprestimoResponseDTO;
import br.com.faculdadecatolicapb.ms_emprestimo.service.EmprestimoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/emprestimos")
@RequiredArgsConstructor
public class EmprestimoController {
    private final EmprestimoService emprestimoService;

    @GetMapping
    public ResponseEntity<List<EmprestimoResponseDTO>> buscarTodos() {
        return ResponseEntity.ok(emprestimoService.buscarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmprestimoResponseDTO> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(emprestimoService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<EmprestimoResponseDTO> cadastrar(@Valid @RequestBody EmprestimoRequestDTO emprestimoRequestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(emprestimoService.cadastrar(emprestimoRequestDTO));
    }

    @PutMapping("/{id}/editar")
    public ResponseEntity<EmprestimoResponseDTO> editar(
            @PathVariable UUID id,
            @Valid @RequestBody EmprestimoRequestDTO emprestimoRequestDTO
    ) {
        return ResponseEntity.ok(emprestimoService.editar(id, emprestimoRequestDTO));
    }

    @DeleteMapping("/{id}/deletar")
    public ResponseEntity<Void> deletar(@PathVariable UUID id) {
        emprestimoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
