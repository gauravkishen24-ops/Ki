/**
 * MGNREGA Grievance MIS - Live Dashboard
 * Real-time WebSocket + Chart.js dashboard
 */

const API = API_BASE || 'http://localhost:8080';

let trendChart, categoryChart, districtChart;
let stompClient = null;
let isConnected = false;
let dashboardData = null;

// ── Color Palette ────────────────────────────────────────────
const PALETTE = {
    green: 'rgba(26,71,42,0.85)',
    greenLight: 'rgba(45,106,79,0.7)',
    blue: 'rgba(13,110,253,0.8)',
    red: 'rgba(220,53,69,0.8)',
    orange: 'rgba(253,126,20,0.8)',
    yellow: 'rgba(255,193,7,0.8)',
    purple: 'rgba(111,66,193,0.8)',
    teal: 'rgba(32,201,151,0.8)',
    categoryColors: [
        '#2d6a4f','#40916c','#52b788','#74c69d','#95d5b2',
        '#b7e4c7','#0d6efd','#6610f2','#fd7e14','#dc3545',
        '#20c997','#0dcaf0','#6c757d','#343a40','#ffc107',
        '#198754','#e63946','#457b9d','#a8dadc','#f4a261'
    ]
};

const STATUS_COLORS = {
    SUBMITTED: '#6c757d', ACKNOWLEDGED: '#0dcaf0',
    UNDER_INVESTIGATION: '#0d6efd', PENDING_ACTION: '#fd7e14',
    RESOLVED: '#198754', ESCALATED: '#dc3545',
    CLOSED: '#343a40', REJECTED: '#e63946'
};

const PIPELINE_ORDER = [
    ['SUBMITTED', 'New Submissions', '#6c757d'],
    ['ACKNOWLEDGED', 'Acknowledged', '#0dcaf0'],
    ['UNDER_INVESTIGATION', 'Under Investigation', '#0d6efd'],
    ['PENDING_ACTION', 'Pending Action', '#fd7e14'],
    ['ESCALATED', 'Escalated', '#dc3545'],
    ['RESOLVED', 'Resolved', '#198754'],
    ['CLOSED', 'Closed', '#343a40'],
    ['REJECTED', 'Rejected', '#e63946'],
];

// ── Initialization ───────────────────────────────────────────
document.addEventListener('DOMContentLoaded', () => {
    initCharts();
    fetchAndRenderStats();
    connectWebSocket();

    // Refresh every 60 seconds as fallback
    setInterval(fetchAndRenderStats, 60000);
});

// ── Fetch Stats from REST ────────────────────────────────────
async function fetchAndRenderStats() {
    try {
        const token = sessionStorage.getItem('token');
        const res = await fetch(`${API}/api/dashboard/stats`, {
            headers: { 'Authorization': `Bearer ${token}` }
        });
        if (!res.ok) throw new Error('HTTP ' + res.status);
        const data = await res.json();
        dashboardData = data;
        renderDashboard(data);
    } catch (e) {
        console.error('Error fetching stats:', e);
        document.getElementById('last-updated').textContent = 'Connection error';
    }
}

function refreshDashboard() {
    fetchAndRenderStats();
    showToast('Dashboard refreshed', 'success');
}

// ── WebSocket Connection ─────────────────────────────────────
function connectWebSocket() {
    const wsUrl = `${API}/ws`;
    try {
        const socket = new SockJS(wsUrl);
        stompClient = StompJs.Client ? new StompJs.Client({ webSocketFactory: () => socket }) : Stomp.over(socket);

        if (stompClient.configure) {
            stompClient.configure({
                onConnect: onWsConnected,
                onDisconnect: onWsDisconnected,
                onStompError: onWsError,
                reconnectDelay: 5000
            });
            stompClient.activate();
        } else {
            // Fallback for older stomp.js
            stompClient.connect({}, onWsConnected, onWsError);
        }
    } catch (e) {
        console.warn('WebSocket unavailable, using polling only', e);
    }
}

function onWsConnected(frame) {
    isConnected = true;
    updateConnectionStatus(true);

    // Subscribe to live dashboard stats
    stompClient.subscribe('/topic/dashboard-stats', msg => {
        try {
            const data = JSON.parse(msg.body);
            dashboardData = data;
            renderDashboard(data);
        } catch (e) { console.error(e); }
    });

    // Subscribe to new grievances
    stompClient.subscribe('/topic/grievance-updates', msg => {
        try {
            const g = JSON.parse(msg.body);
            prependFeedItem(g, true);
            showToast(`New grievance: ${g.grievanceNumber} (${g.district})`, 'info');
            addSidebarAlert(g);
        } catch (e) { console.error(e); }
    });

    // Subscribe to SLA alerts
    stompClient.subscribe('/topic/sla-alerts', msg => {
        try {
            const g = JSON.parse(msg.body);
            showToast(`SLA BREACH: ${g.grievanceNumber} - ${g.daysOpen} days open!`, 'danger');
        } catch (e) { console.error(e); }
    });
}

function onWsDisconnected() {
    isConnected = false;
    updateConnectionStatus(false);
}

function onWsError(err) {
    isConnected = false;
    updateConnectionStatus(false);
}

function updateConnectionStatus(connected) {
    const indicator = document.getElementById('live-indicator');
    if (indicator) {
        if (connected) {
            indicator.className = 'badge bg-success pulse-badge';
            indicator.innerHTML = '<i class="bi bi-circle-fill me-1" style="font-size:0.5rem;"></i>LIVE';
        } else {
            indicator.className = 'badge bg-warning text-dark';
            indicator.innerHTML = '<i class="bi bi-circle me-1" style="font-size:0.5rem;"></i>POLLING';
        }
    }
}

// ── Render Dashboard ─────────────────────────────────────────
function renderDashboard(d) {
    if (!d) return;

    // KPIs
    animateNumber('kpi-total', d.totalGrievances);
    const pending = d.submitted + d.acknowledged + d.underInvestigation + d.pendingAction;
    animateNumber('kpi-pending', pending);
    animateNumber('kpi-resolved', d.resolved + d.closed);
    animateNumber('kpi-escalated', d.escalated);
    animateNumber('kpi-sla', d.slaBreached);
    setEl('kpi-rate', d.resolutionRate.toFixed(1) + '%');
    setEl('kpi-avg-days', d.avgResolutionDays ? d.avgResolutionDays.toFixed(1) : 'N/A');
    animateNumber('kpi-investigating', d.underInvestigation);

    // Scheme vs Work
    animateNumber('kpi-scheme', d.schemeRelated);
    animateNumber('kpi-work', d.workRelated);
    const total = d.totalGrievances || 1;
    const schemePct = Math.round(d.schemeRelated / total * 100);
    const workPct = 100 - schemePct;
    setEl('kpi-scheme-pct', schemePct + '%');
    setEl('kpi-work-pct', workPct + '%');
    setWidth('progress-scheme', schemePct);
    setWidth('progress-work', workPct);

    // Priority
    animateNumber('kpi-critical', d.critical);
    animateNumber('kpi-high', d.high);
    animateNumber('kpi-medium', d.medium);
    animateNumber('kpi-low', d.low);
    setWidth('pb-critical', Math.round(d.critical / total * 100));
    setWidth('pb-high', Math.round(d.high / total * 100));
    setWidth('pb-medium', Math.round(d.medium / total * 100));
    setWidth('pb-low', Math.round(d.low / total * 100));

    // Charts
    updateTrendChart(d.dailyTrend || []);
    updateCategoryChart(d.categoryBreakdown || {});
    updateDistrictChart(d.districtStats || []);
    renderStatusPipeline(d.statusBreakdown || {}, d.totalGrievances);

    // Recent feed
    renderRecentFeed(d.recentGrievances || []);

    // SLA Alerts
    renderSlaAlerts(d.slaBreachedGrievances || []);

    // District table
    renderDistrictTable(d.districtStats || []);

    // Last updated
    setEl('last-updated', 'Updated: ' + (d.lastUpdated || new Date().toLocaleTimeString()));
}

// ── Charts ───────────────────────────────────────────────────
function initCharts() {
    Chart.defaults.font.family = "'Segoe UI', Arial, sans-serif";
    Chart.defaults.font.size = 11;

    // Trend Chart
    const trendCtx = document.getElementById('trendChart').getContext('2d');
    trendChart = new Chart(trendCtx, {
        type: 'line',
        data: { labels: [], datasets: [
            {
                label: 'Submitted',
                data: [],
                borderColor: PALETTE.green,
                backgroundColor: 'rgba(26,71,42,0.08)',
                tension: 0.4,
                fill: true,
                pointRadius: 3,
                pointBackgroundColor: PALETTE.green,
                borderWidth: 2
            },
            {
                label: 'Resolved',
                data: [],
                borderColor: PALETTE.blue,
                backgroundColor: 'rgba(13,110,253,0.06)',
                tension: 0.4,
                fill: true,
                pointRadius: 3,
                pointBackgroundColor: PALETTE.blue,
                borderWidth: 2
            }
        ]},
        options: {
            responsive: true,
            maintainAspectRatio: true,
            interaction: { mode: 'index', intersect: false },
            plugins: {
                legend: { position: 'top', labels: { usePointStyle: true, padding: 15 } },
                tooltip: { backgroundColor: 'rgba(0,0,0,0.8)', padding: 10 }
            },
            scales: {
                x: {
                    grid: { display: false },
                    ticks: {
                        maxTicksLimit: 10,
                        callback: (val, i, ticks) => {
                            const label = trendChart.data.labels[i];
                            if (!label) return '';
                            const date = new Date(label);
                            return date.toLocaleDateString('en-IN', { day: 'numeric', month: 'short' });
                        }
                    }
                },
                y: {
                    beginAtZero: true,
                    grid: { color: 'rgba(0,0,0,0.04)' },
                    ticks: { precision: 0 }
                }
            }
        }
    });

    // Category Donut
    const catCtx = document.getElementById('categoryChart').getContext('2d');
    categoryChart = new Chart(catCtx, {
        type: 'doughnut',
        data: { labels: [], datasets: [{
            data: [],
            backgroundColor: PALETTE.categoryColors,
            borderWidth: 2,
            borderColor: '#fff'
        }]},
        options: {
            responsive: true,
            maintainAspectRatio: true,
            cutout: '60%',
            plugins: {
                legend: { display: false },
                tooltip: {
                    callbacks: {
                        label: ctx => ` ${ctx.label.replace(/_/g,' ')}: ${ctx.raw} (${Math.round(ctx.parsed / ctx.dataset.data.reduce((a,b)=>a+b,0)*100)}%)`
                    }
                }
            }
        }
    });

    // District Bar Chart
    const distCtx = document.getElementById('districtChart').getContext('2d');
    districtChart = new Chart(distCtx, {
        type: 'bar',
        data: { labels: [], datasets: [
            { label: 'Pending', data: [], backgroundColor: 'rgba(253,126,20,0.8)', borderRadius: 4 },
            { label: 'Resolved', data: [], backgroundColor: 'rgba(25,135,84,0.8)', borderRadius: 4 },
            { label: 'Escalated', data: [], backgroundColor: 'rgba(220,53,69,0.8)', borderRadius: 4 }
        ]},
        options: {
            responsive: true,
            maintainAspectRatio: true,
            interaction: { mode: 'index' },
            plugins: { legend: { position: 'bottom', labels: { usePointStyle: true } } },
            scales: {
                x: { stacked: true, grid: { display: false } },
                y: { stacked: true, beginAtZero: true, ticks: { precision: 0 } }
            }
        }
    });
}

function updateTrendChart(trend) {
    if (!trendChart || !trend.length) return;
    trendChart.data.labels = trend.map(t => t.date);
    trendChart.data.datasets[0].data = trend.map(t => t.submitted);
    trendChart.data.datasets[1].data = trend.map(t => t.resolved);
    trendChart.update('active');
}

function updateCategoryChart(catBreakdown) {
    if (!categoryChart) return;
    const entries = Object.entries(catBreakdown).sort((a,b) => b[1]-a[1]);
    categoryChart.data.labels = entries.map(e => e[0]);
    categoryChart.data.datasets[0].data = entries.map(e => e[1]);
    categoryChart.update('active');

    // Custom legend
    const legend = document.getElementById('category-legend');
    if (legend) {
        const total = entries.reduce((s, e) => s + e[1], 0);
        legend.innerHTML = entries.slice(0, 8).map((e, i) => `
            <div class="d-flex justify-content-between align-items-center mb-1">
                <div class="d-flex align-items-center gap-1">
                    <div style="width:8px;height:8px;border-radius:50%;background:${PALETTE.categoryColors[i]};flex-shrink:0;"></div>
                    <span style="font-size:0.65rem;">${e[0].replace(/_/g,' ')}</span>
                </div>
                <span style="font-size:0.65rem;" class="fw-bold">${e[1]} (${Math.round(e[1]/total*100)}%)</span>
            </div>
        `).join('');
    }
}

function updateDistrictChart(distStats) {
    if (!districtChart || !distStats.length) return;
    const top = distStats.slice(0, 8);
    districtChart.data.labels = top.map(d => d.district);
    districtChart.data.datasets[0].data = top.map(d => d.pending);
    districtChart.data.datasets[1].data = top.map(d => d.resolved);
    districtChart.data.datasets[2].data = top.map(d => d.escalated);
    districtChart.update('active');
}

// ── Status Pipeline ──────────────────────────────────────────
function renderStatusPipeline(statusBreakdown, total) {
    const container = document.getElementById('status-pipeline');
    if (!container) return;
    const maxVal = Math.max(1, ...Object.values(statusBreakdown));

    container.innerHTML = PIPELINE_ORDER.map(([status, label, color]) => {
        const count = statusBreakdown[status] || 0;
        const pct = Math.round(count / maxVal * 100);
        return `
            <div class="pipeline-item">
                <div class="pipeline-label">${label}</div>
                <div class="pipeline-bar-wrap">
                    <div class="pipeline-bar" style="width:${Math.max(pct,2)}%;background:${color};">
                        ${count > 0 ? count : ''}
                    </div>
                </div>
                <div class="pipeline-count">${count}</div>
            </div>
        `;
    }).join('');
}

// ── Recent Feed ──────────────────────────────────────────────
function renderRecentFeed(grievances) {
    const container = document.getElementById('recent-feed');
    if (!container) return;
    if (!grievances.length) {
        container.innerHTML = '<div class="text-center py-4 text-muted small">No recent grievances</div>';
        return;
    }

    container.innerHTML = grievances.map(g => `
        <div class="feed-item ${g.slaBreached ? 'border-start border-danger border-3' : ''}">
            <div class="d-flex justify-content-between align-items-start">
                <div class="flex-grow-1 me-2">
                    <div class="d-flex align-items-center gap-2 flex-wrap">
                        <span class="fw-bold text-success" style="font-size:0.75rem;">${g.grievanceNumber}</span>
                        <span class="badge ${g.grievanceType === 'SCHEME_RELATED' ? 'bg-success' : 'bg-warning text-dark'}" style="font-size:0.55rem;">
                            ${g.grievanceType === 'SCHEME_RELATED' ? 'SCHEME' : 'WORK'}
                        </span>
                        <span class="badge" style="background:${STATUS_COLORS[g.status] || '#6c757d'};font-size:0.55rem;">
                            ${(g.status||'').replace(/_/g,' ')}
                        </span>
                        ${g.slaBreached ? '<span class="badge bg-danger" style="font-size:0.55rem;">SLA</span>' : ''}
                        ${g.escalated ? '<span class="badge bg-danger" style="font-size:0.55rem;">ESCALATED</span>' : ''}
                    </div>
                    <div class="text-dark small mt-1">${g.complainantName} &bull; ${g.district}</div>
                    <div class="text-muted" style="font-size:0.7rem;">${(g.description||'').substring(0,80)}...</div>
                </div>
                <div class="text-end flex-shrink-0">
                    <div class="badge bg-light text-dark border" style="font-size:0.6rem;">${g.priority}</div>
                    <div class="text-muted mt-1" style="font-size:0.65rem;">${g.daysOpen}d ago</div>
                </div>
            </div>
        </div>
    `).join('');
}

function prependFeedItem(g, isNew) {
    const container = document.getElementById('recent-feed');
    if (!container) return;
    const div = document.createElement('div');
    div.className = 'feed-item feed-new';
    div.innerHTML = `
        <div class="d-flex align-items-center gap-2">
            <span class="badge bg-success pulse-badge">NEW</span>
            <span class="fw-bold text-success" style="font-size:0.75rem;">${g.grievanceNumber}</span>
            <span class="text-dark small">${g.complainantName} &bull; ${g.district}</span>
        </div>
    `;
    container.insertBefore(div, container.firstChild);
    setTimeout(() => div.classList.remove('feed-new'), 5000);
}

// ── SLA Alerts Feed ──────────────────────────────────────────
function renderSlaAlerts(slaList) {
    const container = document.getElementById('sla-alerts-feed');
    if (!container) return;
    if (!slaList.length) {
        container.innerHTML = `
            <div class="text-center py-5 text-success">
                <i class="bi bi-check-circle-fill fs-2 mb-2 d-block"></i>
                <div class="small fw-bold">No SLA breaches!</div>
                <div class="text-muted small">All grievances within deadline</div>
            </div>`;
        return;
    }

    container.innerHTML = slaList.map(g => `
        <div class="feed-item border-start border-danger border-3">
            <div class="d-flex justify-content-between align-items-start">
                <div>
                    <div class="fw-bold text-danger" style="font-size:0.75rem;">${g.grievanceNumber}</div>
                    <div class="text-muted small">${g.district || ''}</div>
                    <div class="mt-1">
                        <span class="badge bg-danger" style="font-size:0.6rem;">SLA BREACHED</span>
                        <span class="badge bg-${g.priority === 'CRITICAL' ? 'danger' : 'warning'} ${g.priority !== 'CRITICAL' ? 'text-dark' : ''} ms-1" style="font-size:0.6rem;">${g.priority}</span>
                    </div>
                </div>
                <div class="text-end">
                    <div class="fw-bold text-danger small">${g.daysOpen}d</div>
                    <div class="text-muted" style="font-size:0.65rem;">open</div>
                </div>
            </div>
        </div>
    `).join('');
}

// ── District Table ───────────────────────────────────────────
function renderDistrictTable(distStats) {
    const tbody = document.getElementById('district-tbody');
    if (!tbody || !distStats.length) return;

    tbody.innerHTML = distStats.map(d => {
        const resRate = d.total > 0 ? Math.round(d.resolved / d.total * 100) : 0;
        const barColor = resRate >= 70 ? 'bg-success' : resRate >= 40 ? 'bg-warning' : 'bg-danger';
        return `
            <tr>
                <td class="fw-bold">${d.district}</td>
                <td class="text-center fw-bold">${d.total}</td>
                <td class="text-center text-warning fw-bold">${d.pending}</td>
                <td class="text-center text-success fw-bold">${d.resolved}</td>
                <td class="text-center ${d.escalated > 0 ? 'text-danger fw-bold' : 'text-muted'}">${d.escalated}</td>
                <td style="min-width:120px;">
                    <div class="d-flex align-items-center gap-2">
                        <div class="progress flex-grow-1" style="height:6px;">
                            <div class="progress-bar ${barColor}" style="width:${resRate}%"></div>
                        </div>
                        <span class="small fw-bold ${resRate >= 70 ? 'text-success' : resRate >= 40 ? 'text-warning' : 'text-danger'}">${resRate}%</span>
                    </div>
                </td>
            </tr>
        `;
    }).join('');
}

// ── Sidebar Alerts ───────────────────────────────────────────
function addSidebarAlert(g) {
    const container = document.getElementById('sidebar-alerts');
    if (!container) return;
    const noAlert = container.querySelector('.text-white-50');
    if (noAlert) container.innerHTML = '';

    const div = document.createElement('div');
    div.className = 'alert-item';
    div.innerHTML = `<i class="bi bi-bell-fill text-warning me-1"></i>${g.grievanceNumber}<br>${g.district}`;
    container.insertBefore(div, container.firstChild);

    // Keep max 5 alerts
    while (container.children.length > 5) {
        container.removeChild(container.lastChild);
    }
}

// ── Toast Notifications ──────────────────────────────────────
function showToast(message, type = 'info') {
    const container = document.getElementById('toast-container');
    if (!container) return;

    const bgClass = { info: 'bg-info', success: 'bg-success', danger: 'bg-danger', warning: 'bg-warning' }[type] || 'bg-secondary';
    const icon = { info: 'bell', success: 'check-circle', danger: 'exclamation-triangle', warning: 'clock-history' }[type] || 'bell';

    const id = 'toast-' + Date.now();
    const toastEl = document.createElement('div');
    toastEl.id = id;
    toastEl.className = `toast align-items-center text-white ${bgClass} border-0`;
    toastEl.setAttribute('role', 'alert');
    toastEl.setAttribute('data-bs-delay', '4000');
    toastEl.innerHTML = `
        <div class="d-flex">
            <div class="toast-body d-flex align-items-center gap-2">
                <i class="bi bi-${icon}"></i>
                <span>${message}</span>
            </div>
            <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
        </div>`;

    container.appendChild(toastEl);
    const toast = new bootstrap.Toast(toastEl);
    toast.show();
    toastEl.addEventListener('hidden.bs.toast', () => toastEl.remove());
}

// ── Utility helpers ──────────────────────────────────────────
function setEl(id, val) {
    const el = document.getElementById(id);
    if (el) el.textContent = val;
}

function setWidth(id, pct) {
    const el = document.getElementById(id);
    if (el) el.style.width = Math.max(0, Math.min(100, pct)) + '%';
}

function animateNumber(id, target) {
    const el = document.getElementById(id);
    if (!el) return;
    const current = parseInt(el.textContent) || 0;
    if (current === target) return;

    el.classList.add('kpi-animate');
    el.textContent = target;
    setTimeout(() => el.classList.remove('kpi-animate'), 400);
}
