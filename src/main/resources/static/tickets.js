const form = document.getElementById("form");
const titleInput = document.getElementById("title");
const descriptionInput = document.getElementById("description");
const customerSelect = document.getElementById("customer");
const prioritySelect = document.getElementById("priority");
const statusSelect = document.getElementById("status");
const filter = document.getElementById("filter");
const rows = document.getElementById("rows");

let editingId = null; // null = creating a new ticket

// Fills the customer dropdown
async function loadCustomers() {
  const customers = await api("GET", "/api/customers");
  if (customers.length === 0) {
    throw new Error("Add a customer first, on the Customers page");
  }
  for (const customer of customers) {
    customerSelect.add(new Option(customer.name, customer.id));
  }
}

async function loadTickets() {
  let url = "/api/tickets";
  if (filter.value !== "") {
    url += "?status=" + filter.value;
  }

  const tickets = await api("GET", url);
  rows.innerHTML = "";

  for (const ticket of tickets) {
    const row = document.createElement("tr");
    addCell(row, ticket.title);
    addCell(row, ticket.description);
    addCell(row, ticket.customer.name);
    addCell(row, "").appendChild(createBadge(ticket.priority));
    addCell(row, "").appendChild(createBadge(ticket.status));
    addCell(row, new Date(ticket.createdAt).toLocaleString());

    const actions = addCell(row, "");
    addButton(actions, "Edit", () => startEdit(ticket));
    addButton(actions, "Delete", () => run(async () => {
      await api("DELETE", "/api/tickets/" + ticket.id);
      if (editingId === ticket.id) {
        form.reset();
      }
      await loadTickets();
    }));
    rows.appendChild(row);
  }
}

function startEdit(ticket) {
  editingId = ticket.id;
  titleInput.value = ticket.title;
  descriptionInput.value = ticket.description;
  customerSelect.value = ticket.customer.id;
  prioritySelect.value = ticket.priority;
  statusSelect.value = ticket.status;
  titleInput.focus();
}

form.addEventListener("reset", () => {
  editingId = null;
});

form.addEventListener("submit", (event) => {
  event.preventDefault();
  run(async () => {
    const ticket = {
      title: titleInput.value,
      description: descriptionInput.value,
      customerId: Number(customerSelect.value),
      priority: prioritySelect.value,
      status: statusSelect.value
    };

    if (editingId === null) {
      await api("POST", "/api/tickets", ticket);
    } else {
      await api("PUT", "/api/tickets/" + editingId, ticket);
    }
    form.reset();
    await loadTickets();
  });
});

filter.addEventListener("change", () => run(loadTickets));

run(async () => {
  await loadTickets();
  await loadCustomers();
});
