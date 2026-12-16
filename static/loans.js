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

// Load all loans
async function loadLoans() {
    try {
        const response = await fetch(`${API}/loans`);

        if (!response.ok) {
            throw new Error("Failed to load loans");
        }

        const loans = await response.json();
        const tbody = document.getElementById("loansTable");

        if (loans.length === 0) {
            tbody.innerHTML =
                `<tr><td colspan="7">No loans found.</td></tr>`;
            return;
        }

        tbody.innerHTML = loans.map(loan => `
            <tr>
                <td>${escapeHTML(loan.lenderName)}</td>
                <td>${escapeHTML(loan.loanType)}</td>
                <td>${formatCurrency(loan.principalAmount)}</td>
                <td>${loan.annualInterestRate}%</td>
                <td>${loan.tenureMonths} months</td>
                <td>${escapeHTML(loan.startDate)}</td>
                <td>
                    <button onclick="editLoan(${loan.id})">Edit</button>
                    <button onclick="deleteLoan(${loan.id})">Delete</button>
                </td>
            </tr>
        `).join("");

    } catch (error) {
        console.error(error);

        document.getElementById("loansTable").innerHTML =
            `<tr><td colspan="7">Unable to load loans.</td></tr>`;
    }
}
// Save a new loan
document.getElementById("loanForm").addEventListener("submit", async function(event) {

    event.preventDefault();

    const loan = {
        lenderName: document.getElementById("lenderName").value.trim(),
        loanType: document.getElementById("loanType").value.trim(),
        principalAmount: Number(document.getElementById("principalAmount").value),
        annualInterestRate: Number(document.getElementById("annualInterestRate").value),
        tenureMonths: Number(document.getElementById("tenureMonths").value),
        startDate: document.getElementById("startDate").value
    };

    try {
        const response = await fetch(`${API}/loans`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(loan)
        });

        if (!response.ok) {
            const error = await response.text();
            throw new Error(error || "Failed to save loan");
        }

        alert("Loan saved successfully!");

        document.getElementById("loanForm").reset();

        await loadLoans();

    } catch (error) {
        alert("Error: " + error.message);
        console.error(error);
    }
});
async function deleteLoan(id) {

    const confirmed = confirm(
        "Are you sure you want to delete this loan?"
    );

    if (!confirmed) {
        return;
    }

    try {
        const response = await fetch(`${API}/loans/${id}`, {
            method: "DELETE"
        });

        if (!response.ok) {
            const error = await response.text();
            throw new Error(error || "Failed to delete loan");
        }

        alert("Loan deleted successfully!");

        await loadLoans();

    } catch (error) {
        alert("Error: " + error.message);
        console.error(error);
    }
}
async function editLoan(id) {

    try {
        const response = await fetch(`${API}/loans/${id}`);

        if (!response.ok) {
            throw new Error("Unable to find loan");
        }

        const loan = await response.json();

        const lenderName = prompt(
            "Enter lender name:", loan.lenderName
        );
        if (lenderName === null) return;

        const loanType = prompt(
            "Enter loan type:", loan.loanType
        );
        if (loanType === null) return;

        const principalAmount = prompt(
            "Enter principal amount:", loan.principalAmount
        );
        if (principalAmount === null) return;

        const annualInterestRate = prompt(
            "Enter annual interest rate:", loan.annualInterestRate
        );
        if (annualInterestRate === null) return;

        const tenureMonths = prompt(
            "Enter tenure in months:", loan.tenureMonths
        );
        if (tenureMonths === null) return;

        const startDate = prompt(
            "Enter start date (YYYY-MM-DD):", loan.startDate
        );
        if (startDate === null) return;

        if (
            !lenderName.trim() ||
            !loanType.trim() ||
            !startDate.trim() ||
            !Number.isFinite(Number(principalAmount)) ||
            Number(principalAmount) <= 0 ||
            !Number.isFinite(Number(annualInterestRate)) ||
            Number(annualInterestRate) < 0 ||
            !Number.isInteger(Number(tenureMonths)) ||
            Number(tenureMonths) <= 0
        ) {
            alert("Please enter valid loan details.");
            return;
        }

        const updatedLoan = {
            lenderName: lenderName.trim(),
            loanType: loanType.trim(),
            principalAmount: Number(principalAmount),
            annualInterestRate: Number(annualInterestRate),
            tenureMonths: Number(tenureMonths),
            startDate: startDate
        };

        const updateResponse = await fetch(`${API}/loans/${id}`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(updatedLoan)
        });

        if (!updateResponse.ok) {
            throw new Error("Failed to update loan");
        }

        alert("Loan updated successfully!");

        await loadLoans();

    } catch (error) {
        alert("Error: " + error.message);
        console.error(error);
    }
}
// EMI Calculator
document.getElementById("emiCalculatorForm").addEventListener("submit", async function(event) {

    event.preventDefault();

    const emiRequest = {
        principal: Number(document.getElementById("calcPrincipal").value),
        annualInterestRate: Number(document.getElementById("calcInterest").value),
        tenureMonths: Number(document.getElementById("calcTenure").value)
    };

    try {
        const response = await fetch(`${API}/loans/calculate-emi`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(emiRequest)
        });

        if (!response.ok) {
            const error = await response.text();
            throw new Error(error || "EMI calculation failed");
        }

        const result = await response.json();

        document.getElementById("emiResult").innerHTML =
            `<h3>Monthly EMI: ${formatCurrency(result.monthlyEmi)}</h3>`;

    } catch (error) {
        alert("Error: " + error.message);
        console.error(error);
    }
});
// Load loans when page opens
loadLoans();