const API_URL = '/api/auth';

// Show alert
function showAlert(message, type = 'error') {
    const alert = document.getElementById('alert');
    if (!alert) return;

    alert.textContent = message;
    alert.className = `alert ${type}`;
    alert.style.display = 'block';
}

// LOGIN
async function handleLogin(event) {
    event.preventDefault();

    const formData = new FormData(event.target);
    const data = Object.fromEntries(formData.entries());

    const response = await fetch('/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data),
        credentials: 'include'
    });

    if (response.ok) {
        window.location.href = "/dashboard.html";
    } else {
        showAlert("Invalid credentials");
    }
}
// REGISTER
async function handleRegister(event) {
    event.preventDefault();

    const formData = new FormData(event.target);
    const data = Object.fromEntries(formData.entries());

    try {
        const response = await fetch(`${API_URL}/register`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)

        });

        if (response.ok) {
            showAlert("Registration successful! Redirecting...", "success");
            setTimeout(() => {
                window.location.href = "login.html";
            }, 1500);
        } else {
            showAlert("Registration failed");
        }

    } catch (error) {
        showAlert("Registration error");
    }
}

// CHECK SESSION (Dashboard)
async function checkSession() {
    try {
        const response = await fetch(`${API_URL}/me`, {
            credentials: 'include'
        });

        if (!response.ok) {
            window.location.href = "login.html";
            return;
        }

        const user = await response.json();

        const userNameEl = document.getElementById("userName");
        const roleBadgeEl = document.getElementById("roleBadge");

        if (userNameEl) userNameEl.textContent = user.fullName;
        if (roleBadgeEl) roleBadgeEl.textContent = user.role;

    } catch (error) {
        console.error("Session check error:", error);
        window.location.href = "login.html";
    }
}

// LOGOUT
async function logout() {
    await fetch(`${API_URL}/logout`, {
        method: 'POST',
        credentials: 'include'
    });

    window.location.href = "login.html";
}

// Attach listeners
document.addEventListener("DOMContentLoaded", () => {

    const loginForm = document.getElementById("loginForm");
    if (loginForm) {
        loginForm.addEventListener("submit", handleLogin);
    }

    const registerForm = document.getElementById("registerForm");
    if (registerForm) {
        registerForm.addEventListener("submit", handleRegister);
    }

    if (window.location.pathname.includes("dashboard")) {
        checkSession();
    }
});
