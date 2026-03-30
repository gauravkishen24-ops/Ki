/**
 * MGNREGA MIS - Auth utility
 * Checks session token and populates nav with user info
 */

const API_BASE = 'http://localhost:8080';

(function initAuth() {
    const token = sessionStorage.getItem('token');
    const userJson = sessionStorage.getItem('user');

    // Pages that don't require login
    const publicPages = ['index.html', 'grievance-submit.html', 'grievance-track.html'];
    const currentPage = window.location.pathname.split('/').pop();

    if (!token && !publicPages.includes(currentPage)) {
        window.location.href = 'index.html';
        return;
    }

    if (userJson) {
        const user = JSON.parse(userJson);
        const navUsername = document.getElementById('nav-username');
        const navUser = document.getElementById('nav-user');
        if (navUsername) navUsername.textContent = user.fullName || user.username;
        if (navUser) navUser.textContent = user.fullName + ' (' + user.role + ')';
    }
})();

function authHeaders() {
    const token = sessionStorage.getItem('token');
    return {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
    };
}

function getCurrentUser() {
    const u = sessionStorage.getItem('user');
    return u ? JSON.parse(u) : null;
}
