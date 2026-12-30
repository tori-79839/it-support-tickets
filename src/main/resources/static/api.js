// Shared helpers used by every page

// Sends a request to the REST API and returns the JSON answer
async function api(method, url, body) {
  const options = { method: method };
  if (body) {
    options.headers = { "Content-Type": "application/json" };
    options.body = JSON.stringify(body);
  }

  const response = await fetch(url, options);
  if (response.status === 204) {
    return null; // DELETE returns no content
  }

  const data = await response.json();
  if (!response.ok) {
    throw new Error(data.message || "Something went wrong");
  }
  return data;
}

// Runs an action and shows its error message on the page if it fails
async function run(action) {
  const error = document.getElementById("error");
  error.textContent = "";
  try {
    await action();
  } catch (e) {
    error.textContent = e.message;
  }
}

// textContent (not innerHTML) prevents XSS
function addCell(row, text) {
  const cell = document.createElement("td");
  cell.textContent = text;
  row.appendChild(cell);
  return cell;
}

// Creates a coloured label. The colour comes from the class in style.css,
// for example HIGH is red. The text "IN_PROGRESS" is shown as "In progress".
function createBadge(value) {
  const badge = document.createElement("span");
  badge.className = "badge " + value;
  const text = value.replace("_", " ").toLowerCase();
  badge.textContent = text[0].toUpperCase() + text.slice(1);
  return badge;
}

function addButton(cell, text, onClick) {
  const button = document.createElement("button");
  button.type = "button";
  button.className = text.toLowerCase(); // "delete" is red in style.css
  button.textContent = text;
  button.addEventListener("click", onClick);
  cell.appendChild(button);
}
