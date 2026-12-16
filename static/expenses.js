const API = "http://localhost:8080/api";

// Format currency
function formatCurrency(amount) {
    return new Intl.NumberFormat("en-IN", {
        style: "currency",
        currency: "INR"
    }).format(amount);
}

// Prevent HTML injection
function escapeHTML(value) {
    const element = document.createElement("span");
    element.textContent = value ?? "";
    return element.innerHTML;
}

// Load all expenses
async function loadExpenses() {
    try {
        const response = await fetch(`${API}/expenses`);

        if (!response.ok) {
            throw new Error("Failed to load expenses");
        }

        const expenses = await response.json();
        const tbody = document.getElementById("expensesTable");

        if (expenses.length === 0) {
            tbody.innerHTML =
                `<tr><td colspan="5">No expenses found.</td></tr>`;
            return;
        }

        tbody.innerHTML = expenses.map(expense => `
            <tr>
                <td>${escapeHTML(expense.title)}</td>
                <td>${escapeHTML(expense.category)}</td>
                <td>${formatCurrency(expense.amount)}</td>
                <td>${escapeHTML(expense.expenseDate)}</td>
                <td>
                    <button onclick="editExpense(${expense.id})">Edit</button>
                    <button onclick="deleteExpense(${expense.id})">Delete</button>
                </td>
            </tr>
        `).join("");

    } catch (error) {
        console.error(error);

        document.getElementById("expensesTable").innerHTML =
            `<tr><td colspan="5">Unable to load expenses.</td></tr>`;
    }
}

// Save a new expense
document.getElementById("expenseForm").addEventListener("submit", async function(event) {

    event.preventDefault();

    const expense = {
        title: document.getElementById("title").value.trim(),
        amount: Number(document.getElementById("amount").value),
        category: document.getElementById("category").value.trim(),
        expenseDate: document.getElementById("expenseDate").value
    };

    try {
        const response = await fetch(`${API}/expenses`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(expense)
        });

        if (!response.ok) {
            const error = await response.text();
            throw new Error(error || "Failed to save expense");
        }

        alert("Expense saved successfully!");

        document.getElementById("expenseForm").reset();

        await loadExpenses();

    } catch (error) {
        alert("Error: " + error.message);
        console.error(error);
    }
});

// Delete an expense
async function deleteExpense(id) {
  
    const confirmed = confirm("Are you sure you want to delete this expense?");

    if (!confirmed) {
        return;
    }

    try {
        const response = await fetch(`${API}/expenses/${id}`, {
            method: "DELETE"
        });

        if (!response.ok) {
            throw new Error("Failed to delete expense");
        }

        alert("Expense deleted successfully!");

        await loadExpenses();

    } catch (error) {
        alert("Error: " + error.message);
        console.error(error);
  }  
}
window.deleteExpense=deleteExpense;
async function editExpense(id) {

    try {
        // Get existing expense
        const response = await fetch(`${API}/expenses/${id}`);

        if (!response.ok) {
            throw new Error("Unable to find expense");
        }

        const expense = await response.json();

        // Ask for updated details
        const title = prompt("Enter expense title:", expense.title);
        if (title === null) return;

        const amount = prompt("Enter amount:", expense.amount);
        if (amount === null) return;

        const category = prompt("Enter category:", expense.category);
        if (category === null) return;

        const expenseDate = prompt(
            "Enter date (YYYY-MM-DD):",
            expense.expenseDate
        );
        if (expenseDate === null) return;

        if (!title.trim() || !category.trim() ||
            !amount.trim() || !expenseDate.trim() ||
            !Number.isFinite(Number(amount)) ||
            Number(amount) <= 0) {
            alert("Please enter valid expense details.");
            return;
        }

        const updatedExpense = {
            title: title.trim(),
            amount: Number(amount),
            category: category.trim(),
            expenseDate: expenseDate
        };

        const updateResponse = await fetch(`${API}/expenses/${id}`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(updatedExpense)
        });

        if (!updateResponse.ok) {
            throw new Error("Failed to update expense");
        }

        alert("Expense updated successfully!");

        await loadExpenses();
		localStorage.setItem("expensesUpdated", Date.now());

    } catch (error) {
        alert("Error: " + error.message);
        console.error(error);
    }
}
// Load expenses when page opens
loadExpenses();


