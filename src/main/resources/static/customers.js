const form = document.getElementById("form");
const nameInput = document.getElementById("name");
const emailInput = document.getElementById("email");
const rows = document.getElementById("rows");

let editingId = null; // null = creating a new customer

async function loadCustomers() {
  const customers = await api("GET", "/api/customers");
  rows.innerHTML = "";

  for (const customer of customers) {
    const row = document.createElement("tr");
    addCell(row, customer.name);
    addCell(row, customer.email);

    const actions = addCell(row, "");
    addButton(actions, "Edit", () => startEdit(customer));
    addButton(actions, "Delete", () => run(async () => {
      await api("DELETE", "/api/customers/" + customer.id);
      if (editingId === customer.id) {
        form.reset();
      }
      await loadCustomers();
    }));
    rows.appendChild(row);
  }
}

function startEdit(customer) {
  editingId = customer.id;
  nameInput.value = customer.name;
  emailInput.value = customer.email;
  nameInput.focus();
}

form.addEventListener("reset", () => {
  editingId = null;
});

form.addEventListener("submit", (event) => {
  event.preventDefault();
  run(async () => {
    const customer = { name: nameInput.value, email: emailInput.value };

    if (editingId === null) {
      await api("POST", "/api/customers", customer);
    } else {
      await api("PUT", "/api/customers/" + editingId, customer);
    }
    form.reset();
    await loadCustomers();
  });
});

run(loadCustomers);
