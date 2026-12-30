package pl.vistula.helpdesk;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketRepository tickets;
    private final CustomerRepository customers;

    public TicketController(TicketRepository tickets, CustomerRepository customers) {
        this.tickets = tickets;
        this.customers = customers;
    }

    // GET /api/tickets  or  GET /api/tickets?status=OPEN
    @GetMapping
    public List<Ticket> getAll(@RequestParam(required = false) TicketStatus status) {
        if (status == null) {
            return tickets.findAll();
        }
        return tickets.findByStatus(status);
    }

    @GetMapping("/{id}")
    public Ticket getOne(@PathVariable Long id) {
        return find(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Ticket create(@Valid @RequestBody TicketRequest request) {
        return copyAndSave(request, new Ticket());
    }

    @PutMapping("/{id}")
    public Ticket update(@PathVariable Long id, @Valid @RequestBody TicketRequest request) {
        return copyAndSave(request, find(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        tickets.delete(find(id));
    }

    private Ticket find(Long id) {
        return tickets.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket not found"));
    }

    private Ticket copyAndSave(TicketRequest request, Ticket ticket) {
        Customer customer = customers.findById(request.customerId()).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer does not exist"));

        ticket.setTitle(request.title());
        ticket.setDescription(request.description());
        ticket.setStatus(request.status());
        ticket.setPriority(request.priority());
        ticket.setCustomer(customer);
        return tickets.save(ticket);
    }
}
