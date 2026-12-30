package pl.vistula.helpdesk;

import org.springframework.data.jpa.repository.JpaRepository;

// Spring creates findAll, findById, save, deleteById... automatically
public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
