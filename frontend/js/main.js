// ==========================================
// WebVoteHub - Online Voting System Frontend JS
// Premium Version with JWT Auth & Enhanced UX
// ==========================================

const API_BASE = 'http://localhost:8080/api';

// --- Utility Functions ---

/**
 * Enhanced fetch with JWT and error handling
 */
async function fetchAPI(endpoint, options = {}) {
    const token = localStorage.getItem('jwt_token');
    const headers = {
        'Content-Type': 'application/x-www-form-urlencoded',
        ...options.headers
    };

    if (token) {
        headers['Authorization'] = `Bearer ${token}`;
    }

    try {
        const response = await fetch(`${API_BASE}${endpoint}`, { ...options, headers });
        
        if (response.status === 401 || response.status === 403) {
            if (!window.location.pathname.endsWith('login.html') && !window.location.pathname.endsWith('index.html')) {
                showToast('Session expired. Please login again.', 'error');
                logout();
            }
        }

        const data = await response.json();
        return { ok: response.ok, status: response.status, data };
    } catch (err) {
        console.error(`Fetch error [${endpoint}]:`, err);
        return { ok: false, error: err };
    }
}

/**
 * Premium Toast Notifications
 */
function showToast(message, type = 'info') {
    let container = document.getElementById('toast-container');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toast-container';
        document.body.appendChild(container);
    }

    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    
    // Icon selection
    let icon = '🔔';
    if (type === 'success') icon = '✅';
    if (type === 'error') icon = '❌';
    if (type === 'warning') icon = '⚠️';

    toast.innerHTML = `<span>${icon}</span> <span>${message}</span>`;
    container.appendChild(toast);

    setTimeout(() => {
        toast.style.opacity = '0';
        toast.style.transform = 'translateX(100%)';
        setTimeout(() => toast.remove(), 300);
    }, 4000);
}

function logout() {
    localStorage.clear();
    window.location.href = 'login.html';
}

// --- Main Logic ---

document.addEventListener('DOMContentLoaded', () => {
    console.log('🚀 WebVoteHub Premium Initialized.');

    // --- Authentication Guard ---
    const publicPages = ['index.html', 'login.html', 'signup.html', 'candidate.html'];
    const currentPage = window.location.pathname.split('/').pop() || 'index.html';
    
    if (!publicPages.includes(currentPage)) {
        const token = localStorage.getItem('jwt_token');
        if (!token) {
            window.location.href = 'login.html';
            return;
        }

        // Role check
        const role = localStorage.getItem('user_role');
        if (currentPage === 'admin.html' && role !== 'admin') {
            showToast('Access Denied: Admins Only', 'error');
            window.location.href = 'voter.html';
        }
    }

    // --- Login Form ---
    const loginForm = document.getElementById('loginForm');
    if (loginForm) {
        loginForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const formData = new FormData(loginForm);
            const params = new URLSearchParams(formData);
            
            // Try admin login first if it looks like one, or just hit specific endpoint
            // Logic: In our backend, we have separate endpoints for voter and admin login
            // but we can also use a unified one if we want. For now, let's detect field name.
            const isVoter = document.querySelector('.role-tab[data-role="voter"]').classList.contains('active');
            const endpoint = isVoter ? '/voter/login' : '/admin/login';

            const { ok, data } = await fetchAPI(endpoint, {
                method: 'POST',
                body: params
            });

            if (ok) {
                localStorage.setItem('jwt_token', data.token);
                localStorage.setItem('user_role', data.role);
                localStorage.setItem('username', data.username);
                if (data.role === 'voter') {
                    localStorage.setItem('voter_db_id', data.dbId);
                    localStorage.setItem('full_name', data.fullName);
                    window.location.href = 'voter.html';
                } else {
                    window.location.href = 'admin.html';
                }
            } else {
                showToast(data.message || 'Login failed', 'error');
            }
        });
    }

    // --- Signup Form ---
    const signupForm = document.getElementById('signupForm');
    if (signupForm) {
        signupForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const formData = new FormData(signupForm);
            const params = new URLSearchParams(formData);

            const { ok, data } = await fetchAPI('/voter/register', {
                method: 'POST',
                body: params
            });

            if (ok) {
                showToast('Registration successful! Please login.', 'success');
                setTimeout(() => window.location.href = 'login.html', 2000);
            } else {
                showToast(data.message || 'Registration failed', 'error');
            }
        });
    }

    // --- Admin: Load Dashboard Stats ---
    if (window.location.pathname.endsWith('admin.html')) {
        loadAdminDashboard();
    }

    async function loadAdminDashboard() {
        const { ok, data } = await fetchAPI('/admin/dashboard');
        if (ok) {
            const totalVotersEl = document.getElementById('totalVoters');
            const totalCandEl = document.getElementById('totalCandidates');
            const totalVotesEl = document.getElementById('totalVotes');
            if (totalVotersEl) totalVotersEl.textContent = data.totalVoters;
            if (totalCandEl) totalCandEl.textContent = data.totalCandidates;
            if (totalVotesEl) totalVotesEl.textContent = data.totalVotes;
        }
    }

    // --- Admin: Settings ---
    const settingsForm = document.getElementById('settingsForm');
    if (settingsForm) {
        loadSettings();
        settingsForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const formData = new FormData(settingsForm);
            const params = new URLSearchParams(formData);

            const { ok, data } = await fetchAPI('/admin/settings', {
                method: 'POST',
                body: params
            });

            if (ok) showToast(data.message, 'success');
            else showToast('Failed to update settings', 'error');
        });
    }

    async function loadSettings() {
        const { ok, data } = await fetchAPI('/settings/time'); // This matches our public endpoint
        if (ok && data) {
            const startInput = document.getElementById('startTime');
            const endInput = document.getElementById('endTime');
            if (startInput && data.startTime) startInput.value = data.startTime.substring(0, 16);
            if (endInput && data.endTime) endInput.value = data.endTime.substring(0, 16);
        }
    }

    // --- Candidates: Shared List ---
    const candidateList = document.getElementById('candidateList');
    const voteCandidateList = document.getElementById('voteCandidateList');

    if (candidateList || voteCandidateList) {
        loadCandidates();
    }

    async function loadCandidates() {
        const { ok, data: candidates } = await fetchAPI('/candidates');
        if (ok && candidates) {
            const list = candidateList || voteCandidateList;
            list.innerHTML = '';
            
            candidates.forEach(c => {
                const colors = ['#eef2ff', '#fdf2f8', '#f0fdf4', '#fffbeb'];
                const textColors = ['#6366f1', '#ec4899', '#10b981', '#f59e0b'];
                const idx = c.id % colors.length;
                
                const card = document.createElement('div');
                card.className = 'card fade-in-up';
                card.innerHTML = `
                    <div style="height:120px; background:${colors[idx]}; border-radius:12px; margin-bottom:1.5rem; display:flex; align-items:center; justify-content:center; color:${textColors[idx]}; font-weight:800; font-size:3rem; font-family:'Outfit';">
                        ${c.fullName.charAt(0)}
                    </div>
                    <h3 style="font-size: 1.25rem; margin-bottom: 0.25rem;">${c.fullName}</h3>
                    <p style="color: var(--secondary); font-weight: 700; font-size: 0.9rem; text-transform: uppercase; letter-spacing: 0.5px;">${c.position}</p>
                    <p style="margin-top: 1rem; color: var(--text-muted); font-size: 0.95rem;">${c.description || 'No description provided.'}</p>
                    ${voteCandidateList ? `<button class="btn btn-primary" style="width: 100%; margin-top: 1.5rem;" onclick="castVote(${c.id})">Cast Your Vote</button>` : ''}
                `;
                list.appendChild(card);
            });
        }
    }

    // --- Admin: Manage Candidates ---
    const manageCandidatesBtn = document.getElementById('manageCandidatesBtn');
    if (manageCandidatesBtn) {
        manageCandidatesBtn.addEventListener('click', loadCandidatesAdmin);
    }

    async function loadCandidatesAdmin() {
        const { ok, data: candidates } = await fetchAPI('/candidates');
        const container = document.getElementById('candidateManagementSection');
        const tbody = document.getElementById('candidatesTableBody');

        if (ok && candidates) {
            tbody.innerHTML = '';
            candidates.forEach(c => {
                const tr = document.createElement('tr');
                tr.style.borderBottom = '1px solid #f1f5f9';
                tr.innerHTML = `
                    <td style="padding: 1rem;">${c.id}</td>
                    <td style="padding: 1rem; font-weight: 600;">${c.fullName}</td>
                    <td style="padding: 1rem;">${c.position}</td>
                    <td style="padding: 1rem;">
                        <button class="btn" style="padding: 0.5rem 1rem; color: #ef4444; font-size: 0.8rem;" onclick="deleteCandidate(${c.id})">Remove</button>
                    </td>
                `;
                tbody.appendChild(tr);
            });
            container.style.display = 'block';
            container.scrollIntoView({ behavior: 'smooth' });
        }
    }

    window.deleteCandidate = async (id) => {
        if (confirm('Are you sure you want to remove this candidate?')) {
            const { ok, data } = await fetchAPI(`/candidates/${id}`, { method: 'DELETE' });
            if (ok) {
                showToast(data.message, 'success');
                loadCandidatesAdmin();
                loadAdminDashboard();
            } else {
                showToast('Failed to delete candidate', 'error');
            }
        }
    };

    // --- Admin: Results (Chart.js) ---
    const viewResultsBtn = document.getElementById('viewResultsBtn');
    let resultsChart = null;

    if (viewResultsBtn) {
        viewResultsBtn.addEventListener('click', async () => {
            const { ok, data } = await fetchAPI('/admin/results');
            if (ok && data.length > 0) {
                const section = document.getElementById('resultsSection');
                section.style.display = 'block';
                section.scrollIntoView({ behavior: 'smooth' });

                const ctx = document.getElementById('resultsChart').getContext('2d');
                if (resultsChart) resultsChart.destroy();

                resultsChart = new Chart(ctx, {
                    type: 'doughnut',
                    data: {
                        labels: data.map(r => r.candidateName),
                        datasets: [{
                            data: data.map(r => r.voteCount),
                            backgroundColor: ['#6366f1', '#ec4899', '#10b981', '#f59e0b', '#8b5cf6'],
                            borderWidth: 4,
                            borderColor: '#ffffff'
                        }]
                    },
                    options: {
                        cutout: '70%',
                        plugins: {
                            legend: { position: 'bottom', labels: { usePointStyle: true, padding: 20 } }
                        }
                    }
                });
            } else {
                showToast('No votes recorded yet.', 'warning');
            }
        });
    }

    // --- Voter Status ---
    const electionStatusEl = document.getElementById('electionStatus');
    if (electionStatusEl) {
        updateElectionStatus();
    }

    async function updateElectionStatus() {
        const { ok, data: settings } = await fetchAPI('/settings/time');
        if (ok && settings) {
            const now = new Date();
            let msg = '🟢 Voting is Live';
            let type = 'success';

            if (settings.startTime && now < new Date(settings.startTime)) {
                msg = `⏳ Starts ${new Date(settings.startTime).toLocaleString()}`;
                type = 'warning';
            } else if (settings.endTime && now > new Date(settings.endTime)) {
                msg = `🔴 Voting Ended ${new Date(settings.endTime).toLocaleString()}`;
                type = 'error';
            }

            electionStatusEl.textContent = msg;
            electionStatusEl.className = `status-badge badge-${type}`;
        }
    }
});

// Global for voting
async function castVote(candidateId) {
    const voterDbId = localStorage.getItem('voter_db_id');
    if (!voterDbId) {
        showToast('Session error. Please re-login.', 'error');
        return;
    }

    if (confirm('Confirm your vote? This action cannot be undone.')) {
        const params = new URLSearchParams();
        params.append('voterDbId', voterDbId);
        params.append('candidateId', candidateId);

        const { ok, data } = await fetchAPI('/voter/vote', {
            method: 'POST',
            body: params
        });

        if (ok) {
            showToast('Vote cast successfully!', 'success');
            // Refresh
            setTimeout(() => window.location.reload(), 2000);
        } else {
            showToast(data.message || 'Failed to cast vote', 'error');
        }
    }
}
