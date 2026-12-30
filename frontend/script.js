
const authForm = document.getElementById("authForm");

const formTitle = document.getElementById("formTitle");
const formSubtitle = document.getElementById("formSubtitle");

const nameGroup = document.getElementById("nameGroup");
const phoneGroup = document.getElementById("phoneGroup");

const nameInput = document.getElementById("name");
const phoneInput = document.getElementById("phone");
const emailInput = document.getElementById("email");
const passwordInput = document.getElementById("password");

const submitButton = document.getElementById("submitButton");
const switchButton = document.getElementById("switchButton");
const switchText = document.getElementById("switchText");

const formMessage = document.getElementById("formMessage");
const togglePassword = document.getElementById("togglePassword");

let isRegisterMode = false;

const API_URL = "http://localhost:8080";

// Switch between login and registration
switchButton.addEventListener("click", () => {

    isRegisterMode = !isRegisterMode;

    nameGroup.hidden = !isRegisterMode;
    phoneGroup.hidden = !isRegisterMode;

    nameInput.required = isRegisterMode;
    phoneInput.required = isRegisterMode;

    formMessage.textContent = "";
    formMessage.style.color = "#d04444";

    authForm.reset();

    if (isRegisterMode) {
        formTitle.textContent = "Create an account";
        formSubtitle.textContent = "Enter your details to get started.";

        submitButton.innerHTML = 'Create account <span>→</span>';

        switchText.textContent = "Already have an account?";
        switchButton.textContent = "Sign in";

    } else {
        formTitle.textContent = "Welcome back";
        formSubtitle.textContent = "Enter your details to access your account.";

        submitButton.innerHTML = 'Sign in <span>→</span>';

        switchText.textContent = "Don't have an account?";
        switchButton.textContent = "Create account";
    }
});

// Show or hide password
togglePassword.addEventListener("click", () => {

    if (passwordInput.type === "password") {
        passwordInput.type = "text";
        togglePassword.textContent = "Hide";
    } else {
        passwordInput.type = "password";
        togglePassword.textContent = "Show";
    }
});

// Display messages
function showMessage(message, success = false) {

    formMessage.textContent = message;

    formMessage.style.color = success
        ? "#16834a"
        : "#d04444";
}

// Handle form submission
authForm.addEventListener("submit", async (event) => {

    event.preventDefault();

    const email = emailInput.value.trim();
    const password = passwordInput.value;

    let endpoint;
    let requestBody;

    if (isRegisterMode) {

        const name = nameInput.value.trim();
        const phone = phoneInput.value.trim();

        const passwordPattern =
            /^(?=.*[A-Z])(?=.*[a-z])(?=.*\d)(?=.*[@#$%^&+=!]).{8,}$/;

        if (!passwordPattern.test(password)) {
            showMessage(
                "Password needs 8+ characters, uppercase, lowercase, number and special character."
            );
            return;
        }

        if (!/^\d{10}$/.test(phone)) {
            showMessage("Enter a valid 10-digit phone number.");
            return;
        }

        endpoint = "/auth/register";

        requestBody = {
            name: name,
            email: email,
            password: password,
            phone: phone
        };

    } else {

        endpoint = "/auth/login";

        requestBody = {
            email: email,
            password: password
        };
    }

    submitButton.disabled = true;
    submitButton.textContent = "Please wait...";
    showMessage("");

    try {

        const response = await fetch(API_URL + endpoint, {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify(requestBody)
        });

        const responseText = await response.text();

        let data = {};

        try {
            data = responseText ? JSON.parse(responseText) : {};
        } catch {
            data = {};
        }

        if (!response.ok) {

            throw new Error(
                data.message ||
                data.error ||
                (response.status === 401
                    ? "Invalid email or password."
                    : "Request failed. Please check your details.")
            );
        }

        if (isRegisterMode) {

            showMessage(
                "Account created successfully! Please sign in.",
                true
            );

            // Switch back to login
            isRegisterMode = true;
            switchButton.click();

        } else {

            // Save login information for this browser session
            sessionStorage.setItem("token", data.token);

            sessionStorage.setItem("user", JSON.stringify({
                id: data.id,
                name: data.name,
                email: data.email,
                role: data.role
            }));

            showMessage(
                "Welcome, " + data.name + "! Login successful.",
                true
            );

            if (data.role === "CUSTOMER") {
                window.location.href = "customer-dashboard.html";
            } else if (data.role === "PROVIDER") {
                window.location.href = "provider-dashboard.html";
            } else if (data.role === "ADMIN") {
               window.location.href = "admin-dashboard.html";
            } else {
              showMessage("Unknown user role.");
            }
        }

    } catch (error) {

        console.error("Authentication error:", error);

        showMessage(
            error.message || "Unable to connect to the server."
        );

    } finally {

        submitButton.disabled = false;

        submitButton.innerHTML = isRegisterMode
            ? 'Create account <span>→</span>'
            : 'Sign in <span>→</span>';
    }
});
