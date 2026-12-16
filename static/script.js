const API = "http://localhost:8080/api";

// Format numbers as Indian Rupees
function formatCurrency(amount) {
    return new Intl.NumberFormat("en-IN", {
        style: "currency",
        currency: "INR",
        maximumFractionDigits: 2
    }).format(amount);
}

// Fetch data from backend
async function fetchData(endpoint) {
    const response = await fetch(`${API}${endpoint}`);

    if (!response.ok) {
        throw new Error(`API error: ${endpoint}`);
    }

    return await response.json();
}

// Display a value inside an HTML element
function displayValue(elementId, value) {
    document.getElementById(elementId).textContent = value;
}

// Load dashboard information
async function loadDashboard() {
    try {
        const results = await Promise.all([
            fetchData("/dashboard/monthly-expenses"),
            fetchData("/dashboard/total-loans"),
            fetchData("/dashboard/total-loan-principal"),
            fetchData("/dashboard/outstanding-principal"),
            fetchData("/dashboard/total-paid-emis"),
            fetchData("/dashboard/total-pending-emis"),
            fetchData("/dashboard/total-overdue-emis"),
            fetchData("/dashboard/total-paid-emi-amount")
        ]);

        displayValue("monthlyExpenses", formatCurrency(results[0]));
        displayValue("totalLoans", results[1]);
        displayValue("totalLoanPrincipal", formatCurrency(results[2]));
        displayValue("outstandingPrincipal", formatCurrency(results[3]));
        displayValue("paidEmis", results[4]);
        displayValue("pendingEmis", results[5]);
        displayValue("overdueEmis", results[6]);
        displayValue("paidEmiAmount", formatCurrency(results[7]));

    } catch (error) {
        console.error("Dashboard loading failed:", error);
        document.querySelectorAll(".card h2").forEach(card => {
            card.textContent = "Unavailable";
        });
    }
}

// Display today's date
function showCurrentDate() {
    const today = new Date();
	document.getElementById("currentDate").textContent=
        today.toLocaleDateString("en-IN", {
            day: "numeric",
            month: "long",
            year: "numeric"
        });
}
async function loadExpenseTrend() {
    try {
        const data = await fetchData("/dashboard/monthly-expense-trend");
        const container = document.getElementById("expenseTrendChart");

        const width = 600;
        const height = 280;
        const padding = 45;

        const maxAmount = Math.max(
            1000,
            ...data.map(item => Number(item.amount))
        );

        const points = data.map((item, index) => {
            const x = padding + index *
                (width - 2 * padding) / Math.max(data.length - 1, 1);

            const y = height - padding -
                (Number(item.amount) / maxAmount) *
                (height - 2 * padding);

            return { x, y, item };
        });

        const linePoints = points
            .map(point => `${point.x},${point.y}`)
            .join(" ");

        const areaPoints =
            `${padding},${height - padding} ` +
            linePoints +
            ` ${width - padding},${height - padding}`;

        const labels = points.map(point => {
            const parts = point.item.month.split(" ");
            const label = `${parts[0]} '${parts[1].slice(-2)}`;

            return `
                <text x="${point.x}" y="${height - 12}"
                    text-anchor="middle"
                    font-size="10" fill="#64748b">
                    ${label}
                </text>
            `;
        }).join("");

        const circles = points.map(point => `
            <circle cx="${point.x}" cy="${point.y}" r="5"
                fill="#2563eb" stroke="white" stroke-width="2">
                <title>${point.item.month}: ${formatCurrency(Number(point.item.amount))}</title>
            </circle>
        `).join("");

        container.innerHTML = `
            <svg viewBox="0 0 ${width} ${height}"
                width="100%" role="img"
                aria-label="Monthly expense trend">

                <defs>
                    <linearGradient id="expenseGradient"
                        x1="0" y1="0" x2="0" y2="1">
                        <stop offset="0%" stop-color="#2563eb"
                            stop-opacity="0.35"/>
                        <stop offset="100%" stop-color="#2563eb"
                            stop-opacity="0.02"/>
                    </linearGradient>
                </defs>

                <polygon points="${areaPoints}"
                    fill="url(#expenseGradient)"/>

                <polyline points="${linePoints}"
                    fill="none" stroke="#2563eb"
                    stroke-width="3"
                    stroke-linecap="round"
                    stroke-linejoin="round"/>

                ${circles}
                ${labels}
            </svg>
        `;

    } catch (error) {
        console.error("Trend chart error:", error);
        document.getElementById("expenseTrendChart").textContent =
            "Unable to load expense trend.";
    }
}

async function loadCategoryChart() {
    try {
        const data = await fetchData("/expenses/summary/category");

        const container = document.getElementById("categoryChart");

        if (!data || data.length === 0) {
            container.textContent = "No expense data available.";
            return;
        }

        const colors = [
            "#2563eb",
            "#06b6d4",
            "#f59e0b",
            "#8b5cf6",
            "#ef4444"
        ];

        const total = data.reduce(
            (sum, item) => sum + Number(item[1]), 0
        );

        if (total <= 0) {
            container.textContent = "No expenses recorded.";
            return;
        }

        let currentAngle = 0;

        const segments = data.map((item, index) => {
            const percentage = Number(item[1]) / total * 100;
            const start = currentAngle;
            currentAngle += percentage;

            return `${colors[index % colors.length]} ${start}% ${currentAngle}%`;
        });

        const legend = data.map((item, index) => `
            <div class="legend-item">
                <span class="legend-color"
                    style="background:${colors[index % colors.length]}">
                </span>
                <span>${item[0]}: ${formatCurrency(Number(item[1]))}</span>
            </div>
        `).join("");

        container.innerHTML = `
            <div class="donut-layout">
                <div class="donut-chart"
                    style="background:conic-gradient(${segments.join(",")})">
                    <div class="donut-center">
                        <strong>${formatCurrency(total)}</strong>
                        <small>Total Expenses</small>
                    </div>
                </div>

                <div class="chart-legend">
                    ${legend}
                </div>
            </div>
        `;

    } catch (error) {
        console.error("Category chart error:", error);
        document.getElementById("categoryChart").textContent =
            "Unable to load category chart.";
    }
}
async function loadRecentTransactions() {
    try {
        const expenses = await fetchData("/expenses");

        const tbody = document.getElementById("transactionsTable");

        if (!expenses || expenses.length === 0) {
            tbody.innerHTML = `
                <tr>
                    <td colspan="4">No transactions found.</td>
                </tr>
            `;
            return;
        }

        // Sort by date, newest first
        expenses.sort((a, b) =>
            new Date(b.expenseDate) - new Date(a.expenseDate)
        );

        // Display latest five transactions
        tbody.innerHTML = expenses.slice(0, 5).map(expense => `
            <tr>
                <td>${escapeHTML(expense.title)}</td>
                <td>${escapeHTML(expense.category)}</td>
                <td>${formatCurrency(Number(expense.amount))}</td>
                <td>${escapeHTML(expense.expenseDate)}</td>
            </tr>
        `).join("");

    } catch (error) {
        console.error("Transaction loading failed:", error);

        document.getElementById("transactionsTable").innerHTML = `
            <tr>
                <td colspan="4">Unable to load transactions.</td>
            </tr>
        `;
    }
}

function escapeHTML(value) {
    const element = document.createElement("span");
    element.textContent = value ?? "";
    return element.innerHTML;
}
showCurrentDate();
refreshDashboard();
window.addEventListener("focus",refreshDashboard);
async function refreshDashboard(){
	await Promise.all([loadDashboard(),
		          loadExpenseTrend(),
				  loadCategoryChart(),
				  loadRecentTransactions()
	]);
	}
window.addEventListener("storage",
	function(event){
		if(event.key ==="expensesUpdated"){ 
			refreshDashboard();
			}
			});
		
