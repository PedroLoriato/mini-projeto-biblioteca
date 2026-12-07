package pedro.biblioteca.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import pedro.biblioteca.entity.Leitor;

public interface LeitorRepository extends JpaRepository<Leitor, Long>, JpaSpecificationExecutor<Leitor> {

    Boolean existsByEmailIgnoreCase(String email);

    Boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
