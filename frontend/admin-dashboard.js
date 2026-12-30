
const API_URL = "http://localhost:8080";

// ==========================================
// 1. AUTHENTICATION
// ==========================================

const token = sessionStorage.getItem("token");
const user = JSON.parse(sessionStorage.getItem("user") || "null");

if (!token || !user || user.role !== "ADMIN") {
    window.location.href = "index.html";
}

// ==========================================
// 2. API REQUEST
// ==========================================

async function apiRequest(endpoint, options = {}) {
    const response = await fetch(`${API_URL}${endpoint}`, {
        ...options,
        headers: {
            "Content-Type": "application/json",
            "Authorization": `Bearer ${token}`,
            ...(options.headers || {})
        }
    });

    if (!response.ok) {
        const errorText = await response.text();
        throw new Error(errorText || `Request failed: ${response.status}`);
    }

    if (response.status === 204) {
        return null;
    }

    return response.json();
}

// ==========================================
// 3. ADMIN PROFILE
// ==========================================

function loadAdminProfile() {
    document.getElementById("adminName").textContent = user.name;
    document.getElementById("profileName").textContent = user.name;
    document.getElementById("profileEmail").textContent = user.email;
    document.getElementById("profileRole").textContent = user.role;

    document.querySelector(".avatar").textContent =
        user.name.charAt(0).toUpperCase();
}

// ==========================================
// 4. CHANGE PASSWORD
// ==========================================

const passwordModal = document.getElementById("passwordModal");

document.getElementById("changePasswordBtn")
    .addEventListener("click", () => {
        passwordModal.classList.add("show");
    });

function closePasswordModal() {
    passwordModal.classList.remove("show");
    document.getElementById("changePasswordForm").reset();
}

document.getElementById("closePasswordModal")
    .addEventListener("click", closePasswordModal);

document.getElementById("cancelPasswordBtn")
    .addEventListener("click", closePasswordModal);

document.getElementById("changePasswordForm")
    .addEventListener("submit", async event => {

        event.preventDefault();

        const currentPassword =
            document.getElementById("currentPassword").value;

        const newPassword =
            document.getElementById("newPassword").value;

        const confirmPassword =
            document.getElementById("confirmPassword").value;

        const submitButton =
            document.getElementById("savePasswordBtn");

        if (newPassword !== confirmPassword) {
            alert("New password and confirm password do not match.");
            return;
        }

        if (newPassword.length < 8) {
            alert("New password must contain at least 8 characters.");
            return;
        }

        submitButton.disabled = true;
        submitButton.textContent = "Updating...";

        try {
            await apiRequest("/auth/change-password", {
                method: "PUT",
                body: JSON.stringify({
                    currentPassword,
                    newPassword,
                    confirmPassword
                })
            });

            alert("Password changed successfully!");
            closePasswordModal();

        } catch (error) {
            console.error("Password change error:", error);
            alert("Unable to change password: " + error.message);

        } finally {
            submitButton.disabled = false;
            submitButton.textContent = "Update Password";
        }
    });

// ==========================================
// 5. DASHBOARD STATISTICS
// ==========================================

async function loadDashboardStats() {
    try {
        const data = await apiRequest("/admin/dashboard");

        document.getElementById("totalUsers").textContent = data.totalUsers;
        document.getElementById("totalCustomers").textContent = data.totalCustomers;
        document.getElementById("totalProviders").textContent = data.totalProviders;
        document.getElementById("totalServices").textContent = data.totalServices;
        document.getElementById("totalBookings").textContent = data.totalBookings;
        document.getElementById("pendingBookings").textContent = data.pendingBookings;

        document.getElementById("activeServices").textContent = data.activeServices;
        document.getElementById("inactiveServices").textContent = data.inactiveServices;

        document.getElementById("acceptedBookings").textContent = data.acceptedBookings;
        document.getElementById("rejectedBookings").textContent = data.rejectedBookings;
        document.getElementById("completedBookings").textContent = data.completedBookings;
        document.getElementById("cancelledBookings").textContent = data.cancelledBookings;

    } catch (error) {
        console.error("Dashboard statistics error:", error);
        alert("Unable to load dashboard statistics.");
    }
}

// ==========================================
// 6. HTML ESCAPING
// ==========================================

function escapeHTML(value) {
    return String(value ?? "").replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#039;"
    })[character]);
}

// ==========================================
// 7. USER MANAGEMENT
// ==========================================

async function loadUsers() {
    try {
        const users = await apiRequest("/admin/users");
        const tbody = document.getElementById("usersTableBody");

        tbody.innerHTML = "";

        users.forEach(userData => {
            const row = document.createElement("tr");

            row.innerHTML = `
                <td>${escapeHTML(userData.id)}</td>
                <td>${escapeHTML(userData.name)}</td>
                <td>${escapeHTML(userData.email)}</td>
                <td>${escapeHTML(userData.role)}</td>
                <td>
                    <button class="action-btn edit-btn"
                        data-action="change-role"
                        data-id="${escapeHTML(userData.id)}"
                        data-role="${escapeHTML(userData.role)}">
                        Change Role
                    </button>

                    <button class="action-btn delete-btn"
                        data-action="delete-user"
                        data-id="${escapeHTML(userData.id)}">
                        Delete
                    </button>
                </td>
            `;

            tbody.appendChild(row);
        });

    } catch (error) {
        console.error("Users loading error:", error);
        alert("Unable to load users.");
    }
}

// Change role
async function changeUserRole(id, currentRole) {
    const newRole = prompt(
        "Enter new role: CUSTOMER or PROVIDER",
        currentRole
    );

    if (!newRole) return;

    const role = newRole.trim().toUpperCase();

    if (!["CUSTOMER", "PROVIDER"].includes(role)) {
        alert("Please enter CUSTOMER or PROVIDER.");
        return;
    }

    if (role === currentRole) {
        alert("User already has this role.");
        return;
    }

    if (!confirm(`Change user role to ${role}?`)) return;

    try {
        await apiRequest(`/admin/users/${id}/role`, {
            method: "PUT",
            body: JSON.stringify({ role: role })
        });

        alert("User role updated successfully.");

        await loadUsers();
        await loadDashboardStats();

    } catch (error) {
        console.error("Role update error:", error);
        alert("Unable to update user role: " + error.message);
    }
}

// Delete user
async function deleteUser(id) {
    if (!confirm("Are you sure you want to delete this user?")) return;

    try {
        await apiRequest(`/admin/users/${id}`, {
            method: "DELETE"
        });

        alert("User deleted successfully.");

        await loadUsers();
        await loadDashboardStats();
        await loadProviders();

    } catch (error) {
        console.error("User deletion error:", error);
        alert("Unable to delete user: " + error.message);
    }
}

// ==========================================
// 8. PROVIDER MANAGEMENT
// ==========================================

const providerModal = document.getElementById("providerModal");

function openProviderModal() {
    providerModal.classList.add("show");
}

function closeProviderModal() {
    providerModal.classList.remove("show");
    document.getElementById("providerForm").reset();
}

document.getElementById("addProviderBtn")
    .addEventListener("click", openProviderModal);

document.getElementById("closeProviderModal")
    .addEventListener("click", closeProviderModal);

document.getElementById("cancelProviderBtn")
    .addEventListener("click", closeProviderModal);

// Create provider
document.getElementById("providerForm")
    .addEventListener("submit", async event => {

        event.preventDefault();

        const submitButton = document.getElementById("createProviderBtn");

        const providerData = {
            name: document.getElementById("providerName").value.trim(),
            email: document.getElementById("providerEmail").value.trim(),
            password: document.getElementById("providerPassword").value,
            phone: document.getElementById("providerPhone").value.trim(),
            experience: Number(
                document.getElementById("providerExperience").value
            )
        };

        submitButton.disabled = true;
        submitButton.textContent = "Creating...";

        try {
            await apiRequest("/admin/providers", {
                method: "POST",
                body: JSON.stringify(providerData)
            });

            alert("Provider account created successfully!");

            closeProviderModal();

            await loadProviders();
            await loadUsers();
            await loadDashboardStats();

        } catch (error) {
            console.error("Provider creation error:", error);
            alert("Unable to create provider: " + error.message);

        } finally {
            submitButton.disabled = false;
            submitButton.textContent = "Create Provider";
        }
    });

// Load providers
async function loadProviders() {
    try {
        const providers = await apiRequest("/providers");
        const tbody = document.getElementById("providersTableBody");

        tbody.innerHTML = "";

        providers.forEach(provider => {
            const row = document.createElement("tr");

            row.innerHTML = `
                <td>${escapeHTML(provider.id)}</td>
                <td>${escapeHTML(provider.name)}</td>
                <td>${escapeHTML(provider.email)}</td>
                <td>${escapeHTML(provider.phone)}</td>
                <td>${escapeHTML(provider.experience)}</td>
            `;

            tbody.appendChild(row);
        });

    } catch (error) {
        console.error("Provider loading error:", error);
        alert("Unable to load providers.");
    }
}

// ==========================================
// 9. SERVICE MANAGEMENT
// ==========================================

async function loadServices() {
    try {
        const services = await apiRequest("/services/manage");
        const tbody = document.getElementById("servicesTableBody");

        tbody.innerHTML = "";

        services.forEach(service => {
            const row = document.createElement("tr");

            row.innerHTML = `
                <td>${escapeHTML(service.id)}</td>
                <td>${escapeHTML(service.name)}</td>
                <td>₹${escapeHTML(service.price)}</td>
                <td>${escapeHTML(service.providerName || "Not assigned")}</td>
                <td>${service.active ? "Active" : "Inactive"}</td>
                <td>
                    <button class="action-btn edit-btn"
                        data-action="toggle-service"
                        data-id="${escapeHTML(service.id)}"
                        data-active="${service.active}">
                        ${service.active ? "Deactivate" : "Activate"}
                    </button>

                    <button class="action-btn delete-btn"
                        data-action="delete-service"
                        data-id="${escapeHTML(service.id)}">
                        Delete
                    </button>
                </td>
            `;

            tbody.appendChild(row);
        });

    } catch (error) {
        console.error("Services loading error:", error);
        alert("Unable to load services.");
    }
}

// Toggle service availability
async function toggleService(id, currentStatus) {
    const newStatus = !currentStatus;

    try {
        await apiRequest(
            `/services/${id}/availability?active=${newStatus}`,
            { method: "PUT" }
        );

        alert("Service availability updated.");

        await loadServices();
        await loadDashboardStats();

    } catch (error) {
        console.error("Service update error:", error);
        alert("Unable to update service: " + error.message);
    }
}

// Delete service
async function deleteService(id) {
    if (!confirm("Are you sure you want to delete this service?")) return;

    try {
        await apiRequest(`/services/${id}`, {
            method: "DELETE"
        });

        alert("Service deleted successfully.");

        await loadServices();
        await loadDashboardStats();

    } catch (error) {
        console.error("Service deletion error:", error);
        alert("Unable to delete service: " + error.message);
    }
}

// ==========================================
// 10. BOOKING MANAGEMENT
// ==========================================

async function loadBookings() {
    try {
        const bookings = await apiRequest("/bookings");
        const tbody = document.getElementById("bookingsTableBody");

        tbody.innerHTML = "";

        bookings.forEach(booking => {
            let actions = "";

            if (booking.status === "PENDING") {
                actions = `
                    <button class="action-btn approve-btn"
                        data-action="update-booking"
                        data-id="${escapeHTML(booking.bookingId)}"
                        data-status="ACCEPTED">
                        Accept
                    </button>

                    <button class="action-btn reject-btn"
                        data-action="update-booking"
                        data-id="${escapeHTML(booking.bookingId)}"
                        data-status="REJECTED">
                        Reject
                    </button>
                `;

            } else if (booking.status === "ACCEPTED") {
                actions = `
                    <button class="action-btn approve-btn"
                        data-action="update-booking"
                        data-id="${escapeHTML(booking.bookingId)}"
                        data-status="COMPLETED">
                        Complete
                    </button>
                `;

            } else {
                actions = "No actions";
            }

            const row = document.createElement("tr");

            row.innerHTML = `
                <td>${escapeHTML(booking.bookingId)}</td>
                <td>${escapeHTML(booking.customerName)}</td>
                <td>${escapeHTML(booking.serviceName)}</td>
                <td>${escapeHTML(booking.bookingDate)}</td>
                <td>${escapeHTML(booking.bookingTime)}</td>
                <td>${escapeHTML(booking.status)}</td>
                <td>${actions}</td>
            `;

            tbody.appendChild(row);
        });

    } catch (error) {
        console.error("Bookings loading error:", error);
        alert("Unable to load bookings.");
    }
}

// Update booking status
async function updateBookingStatus(id, status) {
    if (!confirm(`Change booking status to ${status}?`)) return;

    try {
        await apiRequest(
            `/bookings/${id}/status?status=${status}`,
            { method: "PUT" }
        );

        alert("Booking status updated successfully.");

        await loadBookings();
        await loadDashboardStats();

    } catch (error) {
        console.error("Booking update error:", error);
        alert("Unable to update booking: " + error.message);
    }
}

// ==========================================
// 11. NAVIGATION
// ==========================================

document.querySelectorAll(".nav-link").forEach(link => {
    link.addEventListener("click", event => {
        event.preventDefault();

        const sectionName = link.dataset.section;

        document.querySelectorAll(".nav-link").forEach(item => {
            item.classList.remove("active");
        });

        document.querySelectorAll(".content-section").forEach(section => {
            section.classList.remove("active");
        });

        link.classList.add("active");

        document.getElementById(sectionName).classList.add("active");

        document.getElementById("pageTitle").textContent =
            link.textContent.trim();

        if (sectionName === "users") loadUsers();
        if (sectionName === "providers") loadProviders();
        if (sectionName === "services") loadServices();
        if (sectionName === "bookings") loadBookings();
    });
});

// ==========================================
// 12. TABLE BUTTON EVENTS
// ==========================================

document.addEventListener("click", event => {
    const button = event.target.closest("button[data-action]");

    if (!button) return;

    const id = button.dataset.id;
    const action = button.dataset.action;

    if (action === "change-role") {
        changeUserRole(id, button.dataset.role);
    }

    if (action === "delete-user") {
        deleteUser(id);
    }

    if (action === "toggle-service") {
        toggleService(id, button.dataset.active === "true");
    }

    if (action === "delete-service") {
        deleteService(id);
    }

    if (action === "update-booking") {
        updateBookingStatus(id, button.dataset.status);
    }
});

// ==========================================
// 13. LOGOUT
// ==========================================

document.getElementById("logoutBtn").addEventListener("click", () => {
    sessionStorage.removeItem("token");
    sessionStorage.removeItem("user");

    window.location.href = "index.html";
});

// ==========================================
// 14. INITIALIZE DASHBOARD
// ==========================================

loadAdminProfile();
loadDashboardStats();
