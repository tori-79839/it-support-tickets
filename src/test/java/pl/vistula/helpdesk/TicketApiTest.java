package pl.vistula.helpdesk;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class TicketApiTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private TicketRepository tickets;
    @Autowired
    private CustomerRepository customers;

    private Long customerId;

    // Before each test: empty database with one customer
    @BeforeEach
    void setUp() {
        tickets.deleteAll();
        customers.deleteAll();
        Customer customer = new Customer();
        customer.setName("Anna");
        customer.setEmail("anna@example.com");
        customerId = customers.save(customer).getId();
    }

    private void createTicket(String status) throws Exception {
        String json = """
                {"title":"Printer broken","description":"","status":"%s","priority":"HIGH","customerId":%d}
                """.formatted(status, customerId);
        mvc.perform(post("/api/tickets").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
    }

    @Test
    void filtersTicketsByStatus() throws Exception {
        createTicket("OPEN");
        createTicket("RESOLVED");

        mvc.perform(get("/api/tickets?status=OPEN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].customer.name").value("Anna"));
    }

    @Test
    void doesNotDeleteCustomerWithTickets() throws Exception {
        createTicket("OPEN");

        mvc.perform(delete("/api/customers/" + customerId))
                .andExpect(status().isConflict());
    }

    @Test
    void countsTickets() throws Exception {
        createTicket("OPEN");
        createTicket("OPEN");

        mvc.perform(get("/api/statistics"))
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.byStatus.OPEN").value(2))
                .andExpect(jsonPath("$.byPriority.HIGH").value(2));
    }
}
