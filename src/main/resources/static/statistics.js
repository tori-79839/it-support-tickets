// Shows an object such as {"OPEN": 2, "RESOLVED": 1} as coloured bars
function showBars(boxId, counts, total) {
  const box = document.getElementById(boxId);
  for (const name in counts) {
    const row = document.createElement("div");
    row.className = "stat";

    const track = document.createElement("div");
    track.className = "track";
    const bar = document.createElement("div");
    bar.className = "bar " + name;
    // The width is the share of all tickets, in percent
    bar.style.width = (total === 0 ? 0 : counts[name] / total * 100) + "%";
    track.appendChild(bar);

    const number = document.createElement("strong");
    number.textContent = counts[name];

    row.append(createBadge(name), track, number);
    box.appendChild(row);
  }
}

run(async () => {
  const statistics = await api("GET", "/api/statistics");
  document.getElementById("total").textContent = statistics.total;
  showBars("byStatus", statistics.byStatus, statistics.total);
  showBars("byPriority", statistics.byPriority, statistics.total);
});
