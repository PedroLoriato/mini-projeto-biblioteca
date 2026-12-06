package pedro.biblioteca.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pedro.biblioteca.entity.Leitor;
import pedro.biblioteca.entity.enums.TipoLeitor;

public interface LeitorRepository extends JpaRepository<Leitor, Long>, JpaSpecificationExecutor<Leitor> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    @Query("""
            SELECT l FROM Leitor l
            WHERE (:nome IS NULL OR LOWER(l.nome) LIKE :nome)
              AND (:tipo IS NULL OR l.tipo = :tipo)
            """)
    Page<Leitor> buscarComFiltros(
            @Param("nome") String nome,
            @Param("tipo") TipoLeitor tipo,
            Pageable pageable
    );
}