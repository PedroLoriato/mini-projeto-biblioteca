package pedro.biblioteca.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import pedro.biblioteca.entity.Livro;

import java.util.Optional;

public interface LivroRepository extends JpaRepository<Livro, Long>, JpaSpecificationExecutor<Livro> {

    Boolean existsByIsbn(String isbn);

    Boolean existsByIsbnAndIdNot(String isbn, Long id);

    Boolean existsByCategoriaId(Long categoriaId);

    @EntityGraph(attributePaths = {"categoria", "autores", "autores.autor"})
    Optional<Livro> findComDetalhesById(Long id);
}