package pl.vistula.helpdesk;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// The JSON a client sends when creating or updating a ticket
public record TicketRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 100, message = "Title can have at most 100 characters")
        String title,

        @Size(max = 1000, message = "Description can have at most 1000 characters")
        String description,

        @NotNull(message = "Status is required")
        TicketStatus status,

        @NotNull(message = "Priority is required")
        TicketPriority priority,

        @NotNull(message = "Customer is required")
        Long customerId
) {
}
