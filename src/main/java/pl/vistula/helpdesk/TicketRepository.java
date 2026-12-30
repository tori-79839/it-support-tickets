package pl.vistula.helpdesk;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

// Spring builds the SQL from the method names,
// e.g. findByStatus -> SELECT * FROM tickets WHERE status = ?
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByStatus(TicketStatus status);

    long countByStatus(TicketStatus status);

    long countByPriority(TicketPriority priority);
}
