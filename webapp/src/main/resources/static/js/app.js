const $ = (s) => document.querySelector(s);
const $$ = (s) => document.querySelectorAll(s);

const colors = ["#2a7fff", "#0c8f73", "#d96d1f", "#c83352"];

function toISODate(days = 0) {
  const d = new Date();
  d.setDate(d.getDate() + days);
  return d.toISOString().slice(0, 10);
}

async function api(url, options) {
  const res = await fetch(url, {
    headers: { "Content-Type": "application/json" },
    ...options,
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({ error: "Request failed" }));
    throw new Error(err.error || "Request failed");
  }
  return res.json();
}

function switchTab(tabId) {
  $$(".nav-btn").forEach((b) => b.classList.toggle("active", b.dataset.tab === tabId));
  $$(".tab").forEach((t) => t.classList.toggle("active", t.id === tabId));
}

async function loadDashboard() {
  const data = await api("/api/dashboard");
  const statRoot = $("#stats");
  statRoot.innerHTML = "";
  [
    ["Total Books", data.totalBooks],
    ["Total Members", data.totalMembers],
    ["Active Loans", data.activeLoans],
    ["Overdue", data.overdue],
  ].forEach(([name, value], i) => {
    const el = document.createElement("div");
    el.className = "stat";
    el.style.background = `linear-gradient(135deg, ${colors[i]}, #233446)`;
    el.innerHTML = `<h3>${name}</h3><p>${value}</p>`;
    statRoot.appendChild(el);
  });

  const body = $("#recentTable tbody");
  body.innerHTML = "";
  (data.recent || []).forEach((t) => {
    body.insertAdjacentHTML("beforeend", `<tr>
      <td>${t.id}</td><td>${t.bookTitle}</td><td>${t.memberName}</td>
      <td>${t.issueDate}</td><td>${t.dueDate}</td><td>${t.status}</td>
    </tr>`);
  });
}

async function loadBooks(q = "") {
  const books = await api(`/api/books${q ? `?q=${encodeURIComponent(q)}` : ""}`);
  const body = $("#bookTable tbody");
  body.innerHTML = "";
  books.forEach((b) => {
    body.insertAdjacentHTML("beforeend", `<tr>
      <td>${b.id}</td><td>${b.title}</td><td>${b.author}</td><td>${b.isbn || ""}</td>
      <td>${b.category || ""}</td><td>${b.totalCopies}</td><td>${b.availableCopies}</td>
      <td><button class="danger" data-del-book="${b.id}">Delete</button></td>
    </tr>`);
  });
}

async function loadMembers(q = "") {
  const members = await api(`/api/members${q ? `?q=${encodeURIComponent(q)}` : ""}`);
  const body = $("#memberTable tbody");
  body.innerHTML = "";
  members.forEach((m) => {
    body.insertAdjacentHTML("beforeend", `<tr>
      <td>${m.id}</td><td>${m.name}</td><td>${m.email || ""}</td><td>${m.phone || ""}</td>
      <td>${m.membershipDate}</td><td>${m.status}</td>
      <td><button class="danger" data-del-member="${m.id}">Delete</button></td>
    </tr>`);
  });
}

async function loadIssueOptions() {
  const [members, books] = await Promise.all([
    api("/api/members/active"),
    api("/api/books/available"),
  ]);
  const memberSel = $("#issueMember");
  const bookSel = $("#issueBook");
  memberSel.innerHTML = members.map((m) => `<option value="${m.id}">${m.name}</option>`).join("");
  bookSel.innerHTML = books.map((b) => `<option value="${b.id}">${b.title} (${b.availableCopies})</option>`).join("");
}

async function loadIssued() {
  const tx = await api("/api/transactions?status=ISSUED");
  const body = $("#issuedTable tbody");
  body.innerHTML = "";

  for (const t of tx) {
    const preview = await api(`/api/fine-preview?dueDate=${encodeURIComponent(t.dueDate)}`);
    body.insertAdjacentHTML("beforeend", `<tr>
      <td>${t.id}</td><td>${t.bookTitle}</td><td>${t.memberName}</td>
      <td>${t.dueDate}</td><td>₹${preview.fine.toFixed(2)}</td>
      <td><button class="warn" data-return="${t.id}">Return</button></td>
    </tr>`);
  }
}

async function loadTransactions() {
  const status = $("#txFilter").value;
  const tx = await api(`/api/transactions${status ? `?status=${status}` : ""}`);
  const body = $("#txTable tbody");
  body.innerHTML = "";
  tx.forEach((t) => {
    body.insertAdjacentHTML("beforeend", `<tr>
      <td>${t.id}</td><td>${t.bookTitle}</td><td>${t.memberName}</td>
      <td>${t.issueDate}</td><td>${t.dueDate}</td><td>${t.returnDate || "-"}</td>
      <td>₹${(t.fineAmount || 0).toFixed(2)}</td><td>${t.status}</td>
    </tr>`);
  });
}

async function refreshAll() {
  await Promise.all([loadDashboard(), loadBooks(), loadMembers(), loadIssueOptions(), loadIssued(), loadTransactions()]);
}

function setupHandlers() {
  $$(".nav-btn").forEach((btn) => btn.addEventListener("click", () => switchTab(btn.dataset.tab)));

  $("#dueDate").value = toISODate(window.defaultLoanDays || 14);

  $("#bookSearch").addEventListener("input", (e) => loadBooks(e.target.value));
  $("#memberSearch").addEventListener("input", (e) => loadMembers(e.target.value));
  $("#txFilter").addEventListener("change", loadTransactions);

  $("#bookForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const data = Object.fromEntries(new FormData(e.target).entries());
    data.totalCopies = Number(data.totalCopies);
    await api("/api/books", { method: "POST", body: JSON.stringify(data) });
    e.target.reset();
    e.target.totalCopies.value = 1;
    await refreshAll();
  });

  $("#memberForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const data = Object.fromEntries(new FormData(e.target).entries());
    await api("/api/members", { method: "POST", body: JSON.stringify(data) });
    e.target.reset();
    await refreshAll();
  });

  $("#issueForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const data = Object.fromEntries(new FormData(e.target).entries());
    data.memberId = Number(data.memberId);
    data.bookId = Number(data.bookId);
    await api("/api/transactions/issue", { method: "POST", body: JSON.stringify(data) });
    await refreshAll();
  });

  document.body.addEventListener("click", async (e) => {
    const delBook = e.target.closest("[data-del-book]");
    if (delBook) {
      if (confirm("Delete this book?")) {
        await api(`/api/books/${delBook.dataset.delBook}`, { method: "DELETE" });
        await refreshAll();
      }
      return;
    }

    const delMember = e.target.closest("[data-del-member]");
    if (delMember) {
      if (confirm("Delete this member?")) {
        await api(`/api/members/${delMember.dataset.delMember}`, { method: "DELETE" });
        await refreshAll();
      }
      return;
    }

    const returnBtn = e.target.closest("[data-return]");
    if (returnBtn) {
      const result = await api(`/api/transactions/${returnBtn.dataset.return}/return`, { method: "POST" });
      alert(`Returned. Fine: ₹${Number(result.fine).toFixed(2)}`);
      await refreshAll();
    }
  });
}

(async function init() {
  setupHandlers();
  try {
    await refreshAll();
  } catch (e) {
    console.error(e);
    alert(e.message || "Failed to load LMS data");
  }
})();
