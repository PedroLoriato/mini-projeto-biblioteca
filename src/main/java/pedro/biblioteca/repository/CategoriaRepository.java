package pedro.biblioteca.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pedro.biblioteca.entity.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    Boolean existsByNomeIgnoreCase(String nome);
}
