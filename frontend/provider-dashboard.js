
const API_URL = "http://localhost:8080";

const token = sessionStorage.getItem("token");
const user = JSON.parse(sessionStorage.getItem("user") || "null");

if (!token || !user || user.role !== "PROVIDER") {
    window.location.href = "index.html";
}

let providerId = null;
let services = [];
let bookings = [];
let editingServiceId = null;

const servicesGrid = document.getElementById("servicesGrid");
const allBookingsBody = document.getElementById("allBookingsBody");
const recentBookingsBody = document.getElementById("recentBookingsBody");

const serviceModal = document.getElementById("serviceModal");
const serviceForm = document.getElementById("serviceForm");

// ==========================================
// 1. DISPLAY USER INFORMATION
// ==========================================

function displayUser() {
    document.getElementById("welcomeName").textContent = user.name;
    document.getElementById("headerUserName").textContent = user.name;

    const initial = user.name.charAt(0).toUpperCase();

    document.getElementById("userAvatar").textContent = initial;
    document.getElementById("profileAvatar").textContent = initial;

    document.getElementById("profileName").textContent = user.name;
    document.getElementById("profileEmail").textContent = user.email;
}

// ==========================================
// 2. COMMON API REQUEST
// ==========================================

async function apiRequest(endpoint, options = {}) {
    const response = await fetch(API_URL + endpoint, {
        ...options,
        headers: {
            "Content-Type": "application/json",
            "Authorization": "Bearer " + token,
            ...options.headers
        }
    });

    if (response.status === 401 || response.status === 403) {
        throw new Error("Your session is invalid or access is denied.");
    }

    const responseText = await response.text();

    let data = null;

    try {
        data = responseText ? JSON.parse(responseText) : null;
    } catch {
        data = responseText;
    }

    if (!response.ok) {
        throw new Error(
            (data && data.message) ||
            (data && data.error) ||
            (typeof data === "string" && data) ||
            "Request failed: " + response.status
        );
    }

    return data;
}

// ==========================================
// 3. CHANGE PASSWORD
// ==========================================

const passwordModal = document.getElementById("passwordModal");
const passwordForm = document.getElementById("changePasswordForm");
const passwordMessage = document.getElementById("passwordMessage");

document.getElementById("changePasswordButton")
    .addEventListener("click", () => {
        passwordMessage.textContent = "";
        passwordModal.hidden = false;
    });

function closePasswordModal() {
    passwordModal.hidden = true;
    passwordForm.reset();
    passwordMessage.textContent = "";
}

document.getElementById("closePasswordModal")
    .addEventListener("click", closePasswordModal);

passwordModal.addEventListener("click", event => {
    if (event.target === passwordModal) {
        closePasswordModal();
    }
});

passwordForm.addEventListener("submit", async event => {
    event.preventDefault();

    const currentPassword =
        document.getElementById("currentPassword").value;

    const newPassword =
        document.getElementById("newPassword").value;

    const confirmPassword =
        document.getElementById("confirmPassword").value;

    const button = document.getElementById("savePasswordButton");

    passwordMessage.textContent = "";

    if (newPassword !== confirmPassword) {
        passwordMessage.textContent =
            "New password and confirm password do not match.";

        passwordMessage.style.color = "#d04444";
        return;
    }

    if (newPassword.length < 8) {
        passwordMessage.textContent =
            "New password must contain at least 8 characters.";

        passwordMessage.style.color = "#d04444";
        return;
    }

    button.disabled = true;
    button.textContent = "Updating...";

    try {
        await apiRequest("/auth/change-password", {
            method: "PUT",
            body: JSON.stringify({
                currentPassword,
                newPassword,
                confirmPassword
            })
        });

        passwordMessage.textContent =
            "Password changed successfully!";

        passwordMessage.style.color = "#16834a";

        passwordForm.reset();

        setTimeout(() => {
            closePasswordModal();
        }, 1200);

    } catch (error) {
        passwordMessage.textContent = error.message;
        passwordMessage.style.color = "#d04444";

    } finally {
        button.disabled = false;
        button.textContent = "Update Password";
    }
});

// ==========================================
// 4. FIND LOGGED-IN PROVIDER PROFILE
// ==========================================

async function loadProviderProfile() {
    const providers = await apiRequest("/providers");

    const provider = providers.find(
        item => item.email.toLowerCase() === user.email.toLowerCase()
    );

    if (!provider) {
        throw new Error("Provider profile not found.");
    }

    providerId = provider.id;
}

// ==========================================
// 5. LOAD PROVIDER SERVICES
// ==========================================

async function loadServices() {
    try {
        const data = await apiRequest("/services/manage");

        services = data.filter(
            service => service.providerId === providerId
        );

        displayServices();

        document.getElementById("totalServices").textContent =
            services.length;

    } catch (error) {
        console.error("Service loading error:", error);

        servicesGrid.innerHTML = `
            <p class="empty-message">Unable to load services.</p>
        `;
    }
}

// ==========================================
// 6. DISPLAY SERVICES
// ==========================================

function displayServices() {
    if (services.length === 0) {
        servicesGrid.innerHTML = `
            <p class="empty-message">
                You haven't added any services yet.
            </p>
        `;

        return;
    }

    servicesGrid.innerHTML = services.map(service => `
        <div class="service-card">

            <div class="service-icon">✦</div>

            <h3>${escapeHTML(service.name)}</h3>

            <div class="service-price">
                ₹${Number(service.price).toFixed(2)}
            </div>

            <div class="availability-label ${
                service.active ? "available" : "unavailable"
            }">
                ${service.active ? "● Active" : "● Inactive"}
            </div>

            <div class="service-actions">

                <button class="secondary-button edit-service"
                    data-id="${service.id}">
                    Edit
                </button>

                <button class="secondary-button toggle-service"
                    data-id="${service.id}"
                    data-active="${!service.active}">
                    ${service.active ? "Deactivate" : "Activate"}
                </button>

                <button class="danger-button delete-service"
                    data-id="${service.id}">
                    Delete
                </button>

            </div>

        </div>
    `).join("");
}

// ==========================================
// 7. OPEN ADD SERVICE MODAL
// ==========================================

document.getElementById("addServiceButton")
    .addEventListener("click", () => {

        editingServiceId = null;

        document.getElementById("serviceModalTitle").textContent =
            "Add a service";

        document.getElementById("saveServiceButton").textContent =
            "Save service";

        serviceForm.reset();

        document.getElementById("serviceMessage").textContent = "";

        serviceModal.hidden = false;
    });

// ==========================================
// 8. OPEN EDIT SERVICE MODAL
// ==========================================

servicesGrid.addEventListener("click", event => {
    const button = event.target.closest(".edit-service");

    if (!button) return;

    const service = services.find(
        item => item.id === Number(button.dataset.id)
    );

    if (!service) return;

    editingServiceId = service.id;

    document.getElementById("serviceModalTitle").textContent =
        "Edit service";

    document.getElementById("serviceName").value = service.name;
    document.getElementById("servicePrice").value = service.price;

    document.getElementById("saveServiceButton").textContent =
        "Update service";

    document.getElementById("serviceMessage").textContent = "";

    serviceModal.hidden = false;
});

// ==========================================
// 9. CLOSE SERVICE MODAL
// ==========================================

document.getElementById("closeServiceModal")
    .addEventListener("click", () => {
        serviceModal.hidden = true;
    });

serviceModal.addEventListener("click", event => {
    if (event.target === serviceModal) {
        serviceModal.hidden = true;
    }
});

// ==========================================
// 10. ADD OR UPDATE SERVICE
// ==========================================

serviceForm.addEventListener("submit", async event => {
    event.preventDefault();

    const name = document.getElementById("serviceName").value.trim();

    const price = Number(
        document.getElementById("servicePrice").value
    );

    if (!name || !Number.isFinite(price) || price <= 0) {
        return;
    }

    const requestBody = {
        name: name,
        price: price,
        providerId: providerId
    };

    const button = document.getElementById("saveServiceButton");

    button.disabled = true;
    button.textContent = "Saving...";

    try {
        const endpoint = editingServiceId
            ? `/services/${editingServiceId}`
            : "/services";

        const method = editingServiceId ? "PUT" : "POST";

        await apiRequest(endpoint, {
            method: method,
            body: JSON.stringify(requestBody)
        });

        document.getElementById("serviceMessage").textContent =
            "Service saved successfully!";

        document.getElementById("serviceMessage").style.color =
            "#16834a";

        await loadServices();

        setTimeout(() => {
            serviceModal.hidden = true;
        }, 700);

    } catch (error) {
        document.getElementById("serviceMessage").textContent =
            error.message;

        document.getElementById("serviceMessage").style.color =
            "#d04444";

    } finally {
        button.disabled = false;

        button.textContent = editingServiceId
            ? "Update service"
            : "Save service";
    }
});

// ==========================================
// 11. ACTIVATE OR DEACTIVATE SERVICE
// ==========================================

servicesGrid.addEventListener("click", async event => {
    const button = event.target.closest(".toggle-service");

    if (!button) return;

    const id = button.dataset.id;
    const active = button.dataset.active;

    button.disabled = true;

    try {
        await apiRequest(
            `/services/${id}/availability?active=${active}`,
            { method: "PUT" }
        );

        await loadServices();

    } catch (error) {
        alert(error.message);
        button.disabled = false;
    }
});

// ==========================================
// 12. DELETE SERVICE
// ==========================================

servicesGrid.addEventListener("click", async event => {
    const button = event.target.closest(".delete-service");

    if (!button) return;

    const id = button.dataset.id;

    if (!confirm("Are you sure you want to delete this service?")) {
        return;
    }

    button.disabled = true;

    try {
        await apiRequest(`/services/${id}`, {
            method: "DELETE"
        });

        await loadServices();

    } catch (error) {
        alert(error.message);
        button.disabled = false;
    }
});

// ==========================================
// 13. LOAD PROVIDER BOOKINGS
// ==========================================

async function loadBookings() {
    try {
        const data = await apiRequest("/bookings/provider");

        bookings = Array.isArray(data) ? data : [];

        displayBookings();
        displayBookingStatistics();

    } catch (error) {
        console.error("Booking loading error:", error);

        allBookingsBody.innerHTML = `
            <tr>
                <td colspan="7" class="empty-message">
                    Unable to load bookings.
                </td>
            </tr>
        `;

        recentBookingsBody.innerHTML = `
            <tr>
                <td colspan="5" class="empty-message">
                    Unable to load bookings.
                </td>
            </tr>
        `;
    }
}

// ==========================================
// 14. DISPLAY BOOKING STATISTICS
// ==========================================

function displayBookingStatistics() {
    document.getElementById("pendingBookings").textContent =
        bookings.filter(b => b.status === "PENDING").length;

    document.getElementById("acceptedBookings").textContent =
        bookings.filter(b => b.status === "ACCEPTED").length;

    document.getElementById("completedBookings").textContent =
        bookings.filter(b => b.status === "COMPLETED").length;
}

// ==========================================
// 15. DATE FORMATTER
// ==========================================

function formatDate(date) {
    if (!date) return "-";

    return new Date(date + "T00:00:00").toLocaleDateString("en-IN", {
        day: "2-digit",
        month: "short",
        year: "numeric"
    });
}

// ==========================================
// 16. TIME FORMATTER
// ==========================================

function formatTime(time) {
    if (!time) return "-";

    const parts = time.split(":");
    const date = new Date();

    date.setHours(Number(parts[0]), Number(parts[1]), 0);

    return date.toLocaleTimeString("en-IN", {
        hour: "2-digit",
        minute: "2-digit"
    });
}

// ==========================================
// 17. ESCAPE BACKEND TEXT
// ==========================================

function escapeHTML(value) {
    return String(value ?? "").replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[character]);
}

// ==========================================
// 18. STATUS BADGE
// ==========================================

function statusBadge(status) {
    return `
        <span class="status status-${status.toLowerCase()}">
            ${escapeHTML(status)}
        </span>
    `;
}

// ==========================================
// 19. BOOKING ACTIONS
// ==========================================

function bookingActions(booking) {
    if (booking.status === "PENDING") {
        return `
            <button class="text-button update-booking"
                data-id="${booking.bookingId}"
                data-status="ACCEPTED">
                Accept
            </button>

            <button class="danger-button update-booking"
                data-id="${booking.bookingId}"
                data-status="REJECTED">
                Reject
            </button>
        `;
    }

    if (booking.status === "ACCEPTED") {
        return `
            <button class="text-button update-booking"
                data-id="${booking.bookingId}"
                data-status="COMPLETED">
                Complete
            </button>
        `;
    }

    return "-";
}

// ==========================================
// 20. DISPLAY ALL AND RECENT BOOKINGS
// ==========================================

function displayBookings() {
    if (bookings.length === 0) {
        allBookingsBody.innerHTML = `
            <tr>
                <td colspan="7" class="empty-message">
                    No customer bookings found.
                </td>
            </tr>
        `;

        recentBookingsBody.innerHTML = `
            <tr>
                <td colspan="5" class="empty-message">
                    No recent bookings.
                </td>
            </tr>
        `;

        return;
    }

    const sortedBookings = [...bookings].sort(
        (a, b) => b.bookingId - a.bookingId
    );

    allBookingsBody.innerHTML = sortedBookings.map(booking => `
        <tr>
            <td>#${booking.bookingId}</td>

            <td>${escapeHTML(booking.customerName)}</td>

            <td>${escapeHTML(booking.serviceName)}</td>

            <td>${formatDate(booking.bookingDate)}</td>

            <td>${formatTime(booking.bookingTime)}</td>

            <td>${statusBadge(booking.status)}</td>

            <td>${bookingActions(booking)}</td>
        </tr>
    `).join("");

    recentBookingsBody.innerHTML = sortedBookings.slice(0, 5).map(booking => `
        <tr>
            <td>${escapeHTML(booking.customerName)}</td>
            <td>${escapeHTML(booking.serviceName)}</td>
            <td>${formatDate(booking.bookingDate)}</td>
            <td>${formatTime(booking.bookingTime)}</td>
            <td>${statusBadge(booking.status)}</td>
        </tr>
    `).join("");
}

// ==========================================
// 21. UPDATE BOOKING STATUS
// ==========================================

allBookingsBody.addEventListener("click", async event => {
    const button = event.target.closest(".update-booking");

    if (!button) return;

    const id = button.dataset.id;
    const status = button.dataset.status;

    const confirmed = confirm(
        `Are you sure you want to mark this booking as ${status}?`
    );

    if (!confirmed) return;

    button.disabled = true;

    try {
        await apiRequest(
            `/bookings/${id}/status?status=${status}`,
            { method: "PUT" }
        );

        await loadBookings();

    } catch (error) {
        alert(error.message);
        button.disabled = false;
    }
});

// ==========================================
// 22. DASHBOARD NAVIGATION
// ==========================================

document.querySelectorAll("[data-section]").forEach(button => {
    button.addEventListener("click", () => {
        const sectionName = button.dataset.section;

        document.querySelectorAll(".dashboard-section").forEach(section => {
            section.hidden = true;
        });

        document.getElementById(
            sectionName + "Section"
        ).hidden = false;

        document.querySelectorAll(".nav-item").forEach(item => {
            item.classList.remove("active");
        });

        const navButton = document.querySelector(
            `.nav-item[data-section="${sectionName}"]`
        );

        if (navButton) {
            navButton.classList.add("active");
        }

        document.querySelector(".breadcrumb").textContent =
            "PROVIDER PORTAL / " + sectionName.toUpperCase();
    });
});

// ==========================================
// 23. LOGOUT
// ==========================================

document.getElementById("logoutButton").addEventListener("click", () => {
    sessionStorage.removeItem("token");
    sessionStorage.removeItem("user");

    window.location.href = "index.html";
});

// ==========================================
// 24. INITIALIZE DASHBOARD
// ==========================================

async function initializeDashboard() {
    displayUser();

    try {
        await loadProviderProfile();

        await Promise.all([
            loadServices(),
            loadBookings()
        ]);

    } catch (error) {
        console.error("Dashboard initialization error:", error);

        document.getElementById("dashboardMessage").textContent =
            error.message;
    }
}

initializeDashboard();
