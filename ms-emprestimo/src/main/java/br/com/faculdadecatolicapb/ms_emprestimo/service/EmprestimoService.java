package br.com.faculdadecatolicapb.ms_emprestimo.service;

import br.com.faculdadecatolicapb.ms_emprestimo.client.LivroClient;
import br.com.faculdadecatolicapb.ms_emprestimo.domain.Emprestimo;
import br.com.faculdadecatolicapb.ms_emprestimo.dto.request.DisponibilidadeRequestDTO;
import br.com.faculdadecatolicapb.ms_emprestimo.dto.request.EmprestimoRequestDTO;
import br.com.faculdadecatolicapb.ms_emprestimo.dto.response.EmprestimoResponseDTO;
import br.com.faculdadecatolicapb.ms_emprestimo.dto.response.LivroResponseDTO;
import br.com.faculdadecatolicapb.ms_emprestimo.exceptions.LivroIndisponivelException;
import br.com.faculdadecatolicapb.ms_emprestimo.exceptions.ResourceNotFoundException;
import br.com.faculdadecatolicapb.ms_emprestimo.mapper.EmprestimoMapper;
import br.com.faculdadecatolicapb.ms_emprestimo.repository.EmprestimoRepository;
import feign.FeignException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmprestimoService {
    private static final String EMPRESTIMO_NAO_ENCONTRADO = "Empréstimo não encontrado.";
    private static final String LIVRO_INDISPONIVEL = "O livro informado não está disponível para empréstimo.";

    private final EmprestimoRepository emprestimoRepository;
    private final EmprestimoMapper emprestimoMapper;
    private final LivroClient livroClient;

    public List<EmprestimoResponseDTO> buscarTodos() {
        return emprestimoRepository.findAll()
                .stream()
                .map(emprestimoMapper::toDTO)
                .toList();
    }

    public EmprestimoResponseDTO buscarPorId(UUID id) {
        return emprestimoMapper.toDTO(buscarEmprestimo(id));
    }

    @Transactional
    public EmprestimoResponseDTO cadastrar(EmprestimoRequestDTO emprestimoRequestDTO) {
        // Consulta o ms-livro via OpenFeign para saber se o livro existe e está disponível
        LivroResponseDTO livro = livroClient.buscarLivroPorId(emprestimoRequestDTO.livroId());

        if (!Boolean.TRUE.equals(livro.disponivel())) {
            throw new LivroIndisponivelException(LIVRO_INDISPONIVEL);
        }

        Emprestimo emprestimo = emprestimoMapper.toEntity(emprestimoRequestDTO);
        emprestimo.setDataEmprestimo(LocalDate.now());
        emprestimo = emprestimoRepository.save(emprestimo);

        // Marca o livro como emprestado
        livroClient.alterarDisponibilidade(livro.id(), new DisponibilidadeRequestDTO(false));

        return emprestimoMapper.toDTO(emprestimo);
    }

    @Transactional
    public EmprestimoResponseDTO editar(UUID id, EmprestimoRequestDTO emprestimoRequestDTO) {
        Emprestimo emprestimo = buscarEmprestimo(id);

        UUID livroAntigoId = emprestimo.getLivroId();
        UUID livroNovoId = emprestimoRequestDTO.livroId();

        // Consulta o ms-livro via OpenFeign
        LivroResponseDTO livro = livroClient.buscarLivroPorId(livroNovoId);
        boolean trocouDeLivro = !livroAntigoId.equals(livroNovoId);

        // Se o livro foi trocado, o novo precisa estar disponível.
        // Se é o mesmo livro, ele está indisponível justamente por causa deste empréstimo.
        if (trocouDeLivro && !Boolean.TRUE.equals(livro.disponivel())) {
            throw new LivroIndisponivelException(LIVRO_INDISPONIVEL);
        }

        emprestimo.setLivroId(livroNovoId);
        emprestimo.setNomeLeitor(emprestimoRequestDTO.nomeLeitor());
        emprestimo.setEmailLeitor(emprestimoRequestDTO.emailLeitor());
        emprestimo.setDataDevolucaoPrevista(emprestimoRequestDTO.dataDevolucaoPrevista());
        emprestimo = emprestimoRepository.save(emprestimo);

        if (trocouDeLivro) {
            livroClient.alterarDisponibilidade(livroNovoId, new DisponibilidadeRequestDTO(false));
            liberarLivro(livroAntigoId);
        }

        return emprestimoMapper.toDTO(emprestimo);
    }

    @Transactional
    public void deletar(UUID id) {
        Emprestimo emprestimo = buscarEmprestimo(id);

        emprestimoRepository.delete(emprestimo);

        // Excluir o empréstimo = devolver o livro
        liberarLivro(emprestimo.getLivroId());
    }

    private void liberarLivro(UUID livroId) {
        try {
            livroClient.alterarDisponibilidade(livroId, new DisponibilidadeRequestDTO(true));
        } catch (FeignException.NotFound ignored) {
            // O livro já não existe mais no ms-livro; não há o que liberar
        }
    }

    private Emprestimo buscarEmprestimo(UUID id) {
        return emprestimoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(EMPRESTIMO_NAO_ENCONTRADO));
    }
}
