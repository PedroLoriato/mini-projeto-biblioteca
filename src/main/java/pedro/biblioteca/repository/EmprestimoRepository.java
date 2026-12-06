package pedro.biblioteca.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pedro.biblioteca.domain.enums.StatusEmprestimo;
import pedro.biblioteca.dto.relatorio.LivroRanking;
import pedro.biblioteca.entity.Emprestimo;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    @Override
    @EntityGraph(attributePaths = {"livro", "leitor"})
    Page<Emprestimo> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"livro", "leitor"})
    Page<Emprestimo> findByLeitorId(Long leitorId, Pageable pageable);

    @EntityGraph(attributePaths = {"livro", "leitor"})
    Page<Emprestimo> findByStatus(StatusEmprestimo status, Pageable pageable);

    @EntityGraph(attributePaths = {"livro", "leitor"})
    Page<Emprestimo> findByLeitorIdAndStatus(Long leitorId, StatusEmprestimo status, Pageable pageable);

    @EntityGraph(attributePaths = {"livro", "leitor"})
    Page<Emprestimo> findByStatusAndDataPrevistaDevolucaoBefore(
            StatusEmprestimo status,
            Instant referencia,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"livro", "leitor"})
    Optional<Emprestimo> findComDetalhesById(Long id);

    long countByLeitorIdAndStatus(Long leitorId, StatusEmprestimo status);

    long countByLivroIdAndStatus(Long livroId, StatusEmprestimo status);

    boolean existsByLeitorIdAndStatusAndDataPrevistaDevolucaoBefore(
            Long leitorId,
            StatusEmprestimo status,
            Instant referencia
    );

    boolean existsByLivroIdAndStatus(Long livroId, StatusEmprestimo status);

    boolean existsByLeitorIdAndStatus(Long leitorId, StatusEmprestimo status);

    @Query("""
            select new pedro.biblioteca.dto.LivroRankingResponse(l.id, l.titulo, count(e))
            from Emprestimo e join e.livro l
            group by l.id, l.titulo
            order by count(e) desc
            """)
    List<LivroRanking> buscarMaisEmprestados(Pageable pageable);
}