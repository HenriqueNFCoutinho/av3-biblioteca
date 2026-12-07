package br.com.faculdadecatolicapb.ms_livro.service;

import br.com.faculdadecatolicapb.ms_livro.domain.Livro;
import br.com.faculdadecatolicapb.ms_livro.dto.request.LivroRequestDTO;
import br.com.faculdadecatolicapb.ms_livro.dto.response.LivroResponseDTO;
import br.com.faculdadecatolicapb.ms_livro.exceptions.RegraNegocioException;
import br.com.faculdadecatolicapb.ms_livro.exceptions.ResourceNotFoundException;
import br.com.faculdadecatolicapb.ms_livro.mapper.LivroMapper;
import br.com.faculdadecatolicapb.ms_livro.repository.LivroRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LivroService {
    private static final String LIVRO_NAO_ENCONTRADO = "Livro não encontrado.";
    private static final String ISBN_JA_CADASTRADO = "Já existe um livro cadastrado com esse ISBN.";

    private final LivroRepository livroRepository;
    private final LivroMapper livroMapper;

    public List<LivroResponseDTO> buscarTodos() {
        return livroRepository.findAll()
                .stream()
                .map(livroMapper::toDTO)
                .toList();
    }

    public LivroResponseDTO buscarPorId(UUID id) {
        return livroMapper.toDTO(buscarLivro(id));
    }

    @Transactional
    public LivroResponseDTO cadastrar(LivroRequestDTO livroRequestDTO) {
        if (livroRepository.existsByIsbn(livroRequestDTO.isbn())) {
            throw new RegraNegocioException(ISBN_JA_CADASTRADO);
        }

        Livro livro = livroMapper.toEntity(livroRequestDTO);
        livro = livroRepository.save(livro);

        return livroMapper.toDTO(livro);
    }

    @Transactional
    public LivroResponseDTO editar(UUID id, LivroRequestDTO livroRequestDTO) {
        Livro livro = buscarLivro(id);

        if (livroRepository.existsByIsbnAndIdNot(livroRequestDTO.isbn(), id)) {
            throw new RegraNegocioException(ISBN_JA_CADASTRADO);
        }

        livro.setTitulo(livroRequestDTO.titulo());
        livro.setAutor(livroRequestDTO.autor());
        livro.setIsbn(livroRequestDTO.isbn());
        livro.setAnoPublicacao(livroRequestDTO.anoPublicacao());

        livro = livroRepository.save(livro);

        return livroMapper.toDTO(livro);
    }

    /**
     * Usado pelo ms-emprestimo (via OpenFeign) para marcar o livro como
     * emprestado (false) ou devolvido (true).
     */
    @Transactional
    public LivroResponseDTO alterarDisponibilidade(UUID id, Boolean disponivel) {
        Livro livro = buscarLivro(id);

        livro.setDisponivel(disponivel);
        livro = livroRepository.save(livro);

        return livroMapper.toDTO(livro);
    }

    @Transactional
    public void deletar(UUID id) {
        Livro livro = buscarLivro(id);

        if (!livro.getDisponivel()) {
            throw new RegraNegocioException("Não é possível excluir um livro que está emprestado.");
        }

        livroRepository.delete(livro);
    }

    private Livro buscarLivro(UUID id) {
        return livroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(LIVRO_NAO_ENCONTRADO));
    }
}
