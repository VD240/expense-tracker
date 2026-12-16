const API = "http://localhost:8080/api";

// Format currency
function formatCurrency(amount) {
    return new Intl.NumberFormat("en-IN", {
        style: "currency",
        currency: "INR"
    }).format(amount);
}

// Load payment summary
async function loadPaymentSummary() {
    try {
        const results = await Promise.all([
            fetch(`${API}/dashboard/total-paid-emis`).then(r => r.json()),
            fetch(`${API}/dashboard/total-pending-emis`).then(r => r.json()),
            fetch(`${API}/dashboard/total-overdue-emis`).then(r => r.json())
        ]);

        const paid = results[0];
        const pending = results[1];
        const overdue = results[2];

        document.getElementById("paidPayments").textContent = paid;
        document.getElementById("pendingPayments").textContent = pending;
        document.getElementById("overduePayments").textContent = overdue;
        document.getElementById("totalPayments").textContent =
            paid + pending;

    } catch (error) {
        console.error("Summary loading failed:", error);
    }
}

// Load all EMI payments
async function loadPayments() {
    try {
        const response = await fetch(`${API}/emi-payments`);

        if (!response.ok) {
            throw new Error("Failed to load EMI payments");
        }

        const payments = await response.json();
        const tbody = document.getElementById("paymentsTable");

        if (payments.length === 0) {
            tbody.innerHTML =
                `<tr><td colspan="6">No EMI payments found.</td></tr>`;
            return;
        }

        tbody.innerHTML = payments.map(payment => `
            <tr>
                <td>${payment.loan?.id ?? "-"}</td>
                <td>${formatCurrency(payment.amount)}</td>
                <td>${payment.dueDate ?? "-"}</td>
                <td>${payment.paymentDate ?? "-"}</td>
                <td>${payment.status}</td>
                <td>
                    ${payment.status.toUpperCase() === "PAID"
                        ? "Paid"
                        : `<button onclick="markAsPaid(${payment.id})">
                            Mark as Paid
                           </button>`
                    }
                </td>
            </tr>
        `).join("");

    } catch (error) {
        console.error(error);

        document.getElementById("paymentsTable").innerHTML =
            `<tr><td colspan="6">Unable to load payments.</td></tr>`;
    }
}
async function markAsPaid(id) {

    const confirmed = confirm(
        "Are you sure you want to mark this EMI as paid?"
    );

    if (!confirmed) {
        return;
    }

    try {
        const response = await fetch(
            `${API}/emi-payments/${id}/pay`,
            {
                method: "PUT"
            }
        );

        if (!response.ok) {
            const error = await response.text();
            throw new Error(error || "Payment update failed");
        }

        alert("EMI payment marked as PAID successfully!");

        await loadPayments();
        await loadPaymentSummary();

    } catch (error) {
        alert("Error: " + error.message);
        console.error(error);
    }
}
// Load page data
loadPaymentSummary();
loadPayments();