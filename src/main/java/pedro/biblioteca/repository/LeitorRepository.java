package pedro.biblioteca.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import pedro.biblioteca.domain.enums.TipoLeitor;
import pedro.biblioteca.entity.Leitor;

public interface LeitorRepository extends JpaRepository<Leitor, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    Page<Leitor> findByNomeContainingIgnoreCase(String nome, Pageable pageable);

    Page<Leitor> findByTipo(TipoLeitor tipo, Pageable pageable);

    Page<Leitor> findByNomeContainingIgnoreCaseAndTipo(String nome, TipoLeitor tipo, Pageable pageable);
}