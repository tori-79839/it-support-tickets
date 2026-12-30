package pl.vistula.helpdesk;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final TicketRepository tickets;

    public StatisticsController(TicketRepository tickets) {
        this.tickets = tickets;
    }

    // The JSON returned to the client
    public record Statistics(long total, Map<TicketStatus, Long> byStatus, Map<TicketPriority, Long> byPriority) {
    }

    @GetMapping
    public Statistics getStatistics() {
        Map<TicketStatus, Long> byStatus = new LinkedHashMap<>();
        for (TicketStatus status : TicketStatus.values()) {
            byStatus.put(status, tickets.countByStatus(status));
        }

        Map<TicketPriority, Long> byPriority = new LinkedHashMap<>();
        for (TicketPriority priority : TicketPriority.values()) {
            byPriority.put(priority, tickets.countByPriority(priority));
        }

        return new Statistics(tickets.count(), byStatus, byPriority);
    }
}
