package pedro.biblioteca.repository;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pedro.biblioteca.entity.Livro;

import java.util.List;
import java.util.Optional;

@NullMarked
public interface LivroRepository extends JpaRepository<Livro, Long>, JpaSpecificationExecutor<Livro> {

    @Override
    @EntityGraph(attributePaths = {"categoria"})
    Page<Livro> findAll(@Nullable Specification<Livro> spec, Pageable pageable);

    Boolean existsByIsbn(String isbn);

    Boolean existsByIsbnAndIdNot(String isbn, Long id);

    Boolean existsByCategoriaId(Long categoriaId);

    @EntityGraph(attributePaths = {"categoria", "autores", "autores.autor"})
    Optional<Livro> findComDetalhesById(Long id);

    @Query("""
            SELECT DISTINCT l FROM Livro l
            LEFT JOIN FETCH l.autores la
            LEFT JOIN FETCH la.autor
            WHERE l.id IN :ids
            """)
    List<Livro> buscarComAutoresPorIds(@Param("ids") List<Long> ids);
}
