
const API_URL = "http://localhost:8080";

// ==========================================
// 1. AUTHENTICATION
// ==========================================

const token = sessionStorage.getItem("token");
const user = JSON.parse(sessionStorage.getItem("user") || "null");

if (!token || !user || user.role !== "CUSTOMER") {
    window.location.href = "index.html";
}

// ==========================================
// 2. DASHBOARD DATA
// ==========================================

let services = [];
let bookings = [];
let selectedServiceId = null;

// HTML element references
const welcomeName = document.getElementById("welcomeName");
const headerUserName = document.getElementById("headerUserName");
const userAvatar = document.getElementById("userAvatar");

const servicesGrid = document.getElementById("servicesGrid");
const recentBookingsBody = document.getElementById("recentBookingsBody");
const allBookingsBody = document.getElementById("allBookingsBody");

const bookingModal = document.getElementById("bookingModal");
const bookingForm = document.getElementById("bookingForm");
const bookingDate = document.getElementById("bookingDate");
const bookingTime = document.getElementById("bookingTime");

// ==========================================
// 3. DISPLAY CUSTOMER INFORMATION
// ==========================================

function displayUser() {
    welcomeName.textContent = user.name;
    headerUserName.textContent = user.name;

    userAvatar.textContent = user.name.charAt(0).toUpperCase();

    document.getElementById("profileAvatar").textContent =
        user.name.charAt(0).toUpperCase();

    document.getElementById("profileName").textContent = user.name;
    document.getElementById("profileEmail").textContent = user.email;
}

// ==========================================
// 4. COMMON API REQUEST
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
// 5. CHANGE PASSWORD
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
// 6. FORMAT DATE AND TIME
// ==========================================

function formatDate(date) {
    if (!date) return "-";

    return new Date(date + "T00:00:00").toLocaleDateString(
        "en-IN",
        {
            day: "2-digit",
            month: "short",
            year: "numeric"
        }
    );
}

function formatTime(time) {
    if (!time) return "-";

    const parts = time.split(":");
    const date = new Date();

    date.setHours(
        Number(parts[0]),
        Number(parts[1]),
        0
    );

    return date.toLocaleTimeString("en-IN", {
        hour: "2-digit",
        minute: "2-digit"
    });
}

// ==========================================
// 7. BOOKING STATUS
// ==========================================

function getStatusClass(status) {
    return "status-" + String(status).toLowerCase();
}

// ==========================================
// 8. LOAD CUSTOMER BOOKINGS
// ==========================================

async function loadBookings() {
    try {
        const data = await apiRequest("/bookings/my-bookings");

        bookings = Array.isArray(data) ? data : [];

        displayBookingStatistics();
        displayRecentBookings();
        displayAllBookings();

    } catch (error) {
        console.error("Booking loading error:", error);

        recentBookingsBody.innerHTML = `
            <tr>
                <td colspan="5" class="empty-message">
                    Unable to load bookings.
                </td>
            </tr>
        `;

        allBookingsBody.innerHTML = `
            <tr>
                <td colspan="7" class="empty-message">
                    Unable to load bookings.
                </td>
            </tr>
        `;
    }
}

// ==========================================
// 9. BOOKING STATISTICS
// ==========================================

function displayBookingStatistics() {
    document.getElementById("totalBookings").textContent =
        bookings.length;

    document.getElementById("pendingBookings").textContent =
        bookings.filter(b => b.status === "PENDING").length;

    document.getElementById("acceptedBookings").textContent =
        bookings.filter(b => b.status === "ACCEPTED").length;

    document.getElementById("completedBookings").textContent =
        bookings.filter(b => b.status === "COMPLETED").length;
}

// ==========================================
// 10. DISPLAY RECENT BOOKINGS
// ==========================================

function displayRecentBookings() {
    const recent = [...bookings]
        .sort((a, b) => b.bookingId - a.bookingId)
        .slice(0, 5);

    if (recent.length === 0) {
        recentBookingsBody.innerHTML = `
            <tr>
                <td colspan="5" class="empty-message">
                    You haven't made any bookings yet.
                </td>
            </tr>
        `;

        return;
    }

    recentBookingsBody.innerHTML = recent.map(booking => `
        <tr>
            <td>${escapeHTML(booking.serviceName)}</td>
            <td>${formatDate(booking.bookingDate)}</td>
            <td>${formatTime(booking.bookingTime)}</td>
            <td>₹${Number(booking.price).toFixed(2)}</td>
            <td>
                <span class="status ${getStatusClass(booking.status)}">
                    ${escapeHTML(booking.status)}
                </span>
            </td>
        </tr>
    `).join("");
}

// ==========================================
// 11. DISPLAY ALL BOOKINGS
// ==========================================

function displayAllBookings() {
    if (bookings.length === 0) {
        allBookingsBody.innerHTML = `
            <tr>
                <td colspan="7" class="empty-message">
                    No bookings found.
                </td>
            </tr>
        `;

        return;
    }

    allBookingsBody.innerHTML = bookings.map(booking => `
        <tr>
            <td>#${booking.bookingId}</td>

            <td>${escapeHTML(booking.serviceName)}</td>

            <td>${formatDate(booking.bookingDate)}</td>

            <td>${formatTime(booking.bookingTime)}</td>

            <td>₹${Number(booking.price).toFixed(2)}</td>

            <td>
                <span class="status ${getStatusClass(booking.status)}">
                    ${escapeHTML(booking.status)}
                </span>
            </td>

            <td>
                ${
                    booking.status === "PENDING"
                    ? `<button class="text-button cancel-booking"
                         data-id="${booking.bookingId}">
                         Cancel
                       </button>`
                    : "-"
                }
            </td>
        </tr>
    `).join("");
}

// ==========================================
// 12. HTML ESCAPING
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
// 13. LOAD AVAILABLE SERVICES
// ==========================================

async function loadServices() {
    try {
        const data = await apiRequest("/services");

        services = Array.isArray(data) ? data : [];

        displayServices();

    } catch (error) {
        console.error("Service loading error:", error);

        servicesGrid.innerHTML = `
            <p class="empty-message">
                Unable to load services. Please try again.
            </p>
        `;
    }
}

// ==========================================
// 14. DISPLAY SERVICES
// ==========================================

function displayServices() {
    if (services.length === 0) {
        servicesGrid.innerHTML = `
            <p class="empty-message">
                No services are currently available.
            </p>
        `;

        return;
    }

    servicesGrid.innerHTML = services.map(service => `
        <div class="service-card">

            <div class="service-icon">✦</div>

            <h3>${escapeHTML(service.name)}</h3>

            <p>
                Provider: ${escapeHTML(service.providerName || "Not specified")}
            </p>

            <div class="service-price">
                ₹${Number(service.price).toFixed(2)}
            </div>

            <button
                class="primary-button book-service"
                data-id="${service.id}">
                Book now →
            </button>

        </div>
    `).join("");
}

// ==========================================
// 15. OPEN BOOKING MODAL
// ==========================================

servicesGrid.addEventListener("click", event => {
    const button = event.target.closest(".book-service");

    if (!button) return;

    selectedServiceId = Number(button.dataset.id);

    const service = services.find(
        item => item.id === selectedServiceId
    );

    if (!service) return;

    document.getElementById("selectedServiceName").textContent =
        service.name + " — ₹" + Number(service.price).toFixed(2);

    const today = new Date();

    const year = today.getFullYear();
    const month = String(today.getMonth() + 1).padStart(2, "0");
    const day = String(today.getDate()).padStart(2, "0");

    bookingDate.min = `${year}-${month}-${day}`;

    bookingForm.reset();

    document.getElementById("bookingMessage").textContent = "";

    bookingModal.hidden = false;
});

// ==========================================
// 16. CLOSE BOOKING MODAL
// ==========================================

document.getElementById("closeModal").addEventListener("click", () => {
    bookingModal.hidden = true;
});

bookingModal.addEventListener("click", event => {
    if (event.target === bookingModal) {
        bookingModal.hidden = true;
    }
});

// ==========================================
// 17. CREATE BOOKING
// ==========================================

bookingForm.addEventListener("submit", async event => {
    event.preventDefault();

    const date = bookingDate.value;
    const time = bookingTime.value;

    if (!selectedServiceId || !date || !time) {
        return;
    }

    const button = document.getElementById("confirmBookingButton");

    button.disabled = true;
    button.textContent = "Booking...";

    try {
        await apiRequest("/bookings", {
            method: "POST",
            body: JSON.stringify({
                serviceId: selectedServiceId,
                bookingDate: date,
                bookingTime: time
            })
        });

        document.getElementById("bookingMessage").textContent =
            "Booking created successfully!";

        document.getElementById("bookingMessage").style.color =
            "#16834a";

        await loadBookings();

        setTimeout(() => {
            bookingModal.hidden = true;
        }, 1000);

    } catch (error) {
        document.getElementById("bookingMessage").textContent =
            error.message;

        document.getElementById("bookingMessage").style.color =
            "#d04444";

    } finally {
        button.disabled = false;
        button.textContent = "Confirm booking";
    }
});

// ==========================================
// 18. CANCEL BOOKING
// ==========================================

allBookingsBody.addEventListener("click", async event => {
    const button = event.target.closest(".cancel-booking");

    if (!button) return;

    const bookingId = button.dataset.id;

    const confirmed = confirm(
        "Are you sure you want to cancel this booking?"
    );

    if (!confirmed) return;

    button.disabled = true;

    try {
        await apiRequest(`/bookings/${bookingId}/cancel`, {
            method: "PUT"
        });

        await loadBookings();

    } catch (error) {
        alert(error.message);
        button.disabled = false;
    }
});

// ==========================================
// 19. DASHBOARD NAVIGATION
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
            "CUSTOMER PORTAL / " + sectionName.toUpperCase();
    });
});

// ==========================================
// 20. LOGOUT
// ==========================================

document.getElementById("logoutButton").addEventListener("click", () => {
    sessionStorage.removeItem("token");
    sessionStorage.removeItem("user");

    window.location.href = "index.html";
});

// ==========================================
// 21. INITIALIZE DASHBOARD
// ==========================================

displayUser();

loadServices();
loadBookings();
