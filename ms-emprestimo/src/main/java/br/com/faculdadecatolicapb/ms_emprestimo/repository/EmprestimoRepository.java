package br.com.faculdadecatolicapb.ms_emprestimo.repository;

import br.com.faculdadecatolicapb.ms_emprestimo.domain.Emprestimo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface EmprestimoRepository extends JpaRepository<Emprestimo, UUID> {
}
