package pedro.biblioteca.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pedro.biblioteca.dto.relatorio.LivroRanking;
import pedro.biblioteca.entity.Emprestimo;
import pedro.biblioteca.entity.enums.StatusEmprestimo;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long>, JpaSpecificationExecutor<Emprestimo> {

    @EntityGraph(attributePaths = {"livro", "leitor"})
    Optional<Emprestimo> findComDetalhesById(Long id);

    @EntityGraph(attributePaths = {"livro", "leitor"})
    @Query("""
            SELECT e FROM Emprestimo e
            WHERE e.status = :status
              AND e.dataPrevistaDevolucao < :referencia
            """)
    Page<Emprestimo> buscarAtrasados(
            @Param("status") StatusEmprestimo status,
            @Param("referencia") Instant referencia,
            Pageable pageable
    );

    @Query("""
            SELECT COUNT(e) > 0 FROM Emprestimo e
            WHERE e.leitor.id = :leitorId
              AND e.status = :status
              AND e.dataPrevistaDevolucao < :referencia
            """)
    Boolean existeAtrasoParaLeitor(
            @Param("leitorId") Long leitorId,
            @Param("status") StatusEmprestimo status,
            @Param("referencia") Instant referencia
    );

    @Query("""
            SELECT new pedro.biblioteca.dto.relatorio.LivroRanking(l.id, l.titulo, COUNT(e))
            FROM Emprestimo e
            JOIN e.livro l
            GROUP BY l.id, l.titulo
            ORDER BY COUNT(e) DESC
            """)
    List<LivroRanking> buscarMaisEmprestados(Pageable pageable);

    Long countByLeitorIdAndStatus(Long leitorId, StatusEmprestimo status);

    Long countByLivroIdAndStatus(Long livroId, StatusEmprestimo status);

    Boolean existsByLivroIdAndStatus(Long livroId, StatusEmprestimo status);

    Boolean existsByLeitorIdAndStatus(Long leitorId, StatusEmprestimo status);
}