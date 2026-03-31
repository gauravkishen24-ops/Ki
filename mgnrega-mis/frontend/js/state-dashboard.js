// MGNREGA MIS - State Dashboard JavaScript
const API_BASE = 'http://localhost:8080';

let workCategoryChart = null;
let paymentStatusChart = null;
let districtWorkChart = null;
let stompClient = null;
let currentState = '';

// ============================================================
// AUTH CHECK
// ============================================================
const user = JSON.parse(sessionStorage.getItem('user') || '{}');
const token = sessionStorage.getItem('token');

document.addEventListener('DOMContentLoaded', () => {
    const nav = document.getElementById('nav-username');
    if (nav) nav.textContent = user.fullName || user.username || 'Officer';

    const stateFilter = document.getElementById('state-filter');
    if (user.state && stateFilter) {
        for (const opt of stateFilter.options) {
            if (opt.value === user.state) { opt.selected = true; break; }
        }
        currentState = user.state;
    }

    initWebSocket();
    loadAllData();
    setInterval(loadAllData, 60000); // fallback poll every 60s
});

function applyStateFilter() {
    currentState = document.getElementById('state-filter').value;
    loadAllData();
}

function refreshAll() {
    loadAllData();
}

async function loadAllData() {
    await Promise.all([loadWorkStats(), loadGrievanceStats()]);
}

// ============================================================
// WORK STATS
// ============================================================
async function loadWorkStats() {
    try {
        const params = currentState ? `?state=${encodeURIComponent(currentState)}` : '';
        const res = await fetch(`${API_BASE}/api/dashboard/work-stats${params}`, {
            headers: token ? { Authorization: `Bearer ${token}` } : {}
        });
        if (!res.ok) return;
        const data = await res.json();
        renderWorkKPIs(data);
        renderFinancialKPIs(data);
        renderWorkCategoryChart(data.worksByCategory || {});
        renderWorkStatusPipeline(data.worksByStatus || {}, data.totalWorks);
        renderPaymentStatusChart(data);
        renderDistrictWorkTable(data.districtWorkStats || []);
        renderDistrictWorkChart(data.districtWorkStats || []);
        renderRecentWorksFeed(data.recentWorks || []);
        renderDelayedWorksTable(data.delayedWorks || []);
        renderSidebarAlerts(data);

        const lastUpdated = document.getElementById('last-updated-nav');
        if (lastUpdated) lastUpdated.textContent = `Updated: ${data.lastUpdated || new Date().toLocaleTimeString()}`;
    } catch (e) {
        console.error('Work stats load error:', e);
    }
}

function renderWorkKPIs(d) {
    setText('wkpi-total', (d.totalWorks || 0).toLocaleString());
    setText('wkpi-inprogress', (d.inProgressWorks || 0).toLocaleString());
    setText('wkpi-inprogress-pct', `${pct(d.inProgressWorks, d.totalWorks)}% of total`);
    setText('wkpi-completed', (d.completedWorks || 0).toLocaleString());
    setText('wkpi-completed-pct', `${pct(d.completedWorks, d.totalWorks)}% of total`);
    setText('wkpi-workers', (d.activeWorkers || 0).toLocaleString());
    setText('wkpi-mandays', `${((d.completedManDays || 0) / 1000).toFixed(1)}K`);
    setWidth('mandays-progress-bar', d.manDaysProgress || 0);
    setText('wkpi-women', (d.womenWorkers || 0).toLocaleString());
    setText('wkpi-women-pct', `${(d.womenPercentage || 0).toFixed(1)}% of workforce`);
}

function renderFinancialKPIs(d) {
    setText('fin-estimated', formatRupees(d.totalEstimatedCost || 0));
    setText('fin-expenditure', formatRupees(d.totalExpenditure || 0));
    setText('fin-util-pct', `${(d.financialUtilization || 0).toFixed(1)}%`);
    setWidth('fin-progress-bar', d.financialUtilization || 0);
    setText('pay-disbursed', formatRupees(d.totalDisbursed || 0));
    setText('pay-credited', (d.creditedPayments || 0).toLocaleString());
    setText('pay-pending', formatRupees(d.totalPending || 0));
    setText('pay-pending-count', (d.pendingPayments || 0).toLocaleString());
}

function renderWorkCategoryChart(data) {
    const ctx = document.getElementById('workCategoryChart');
    if (!ctx) return;
    const labels = Object.keys(data).map(k => formatLabel(k));
    const values = Object.values(data);
    const colors = ['#1a472a','#2d6a4f','#40916c','#52b788','#74c69d','#95d5b2','#b7e4c7','#d8f3dc','#fd7e14','#dc3545','#6f42c1','#0d6efd'];

    if (workCategoryChart) workCategoryChart.destroy();
    workCategoryChart = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels,
            datasets: [{ data: values, backgroundColor: colors.slice(0, values.length), borderWidth: 2, borderColor: '#fff' }]
        },
        options: {
            responsive: true, maintainAspectRatio: true,
            plugins: { legend: { display: false }, tooltip: { callbacks: { label: (c) => ` ${c.label}: ${c.raw}` } } },
            cutout: '60%'
        }
    });

    // Custom legend
    const legendEl = document.getElementById('workCategoryLegend');
    if (legendEl) {
        legendEl.innerHTML = labels.map((l, i) =>
            `<div class="d-flex align-items-center gap-1 mb-1">
                <span style="width:8px;height:8px;background:${colors[i % colors.length]};border-radius:2px;flex-shrink:0;"></span>
                <span class="text-truncate" style="max-width:150px;">${l}</span>
                <span class="ms-auto fw-bold">${values[i]}</span>
            </div>`).join('');
    }
}

function renderWorkStatusPipeline(statusData, total) {
    const el = document.getElementById('work-status-pipeline');
    if (!el) return;
    const statuses = [
        { key: 'SANCTIONED', label: 'Sanctioned', color: '#0d6efd' },
        { key: 'IN_PROGRESS', label: 'In Progress', color: '#198754' },
        { key: 'COMPLETED', label: 'Completed', color: '#1a472a' },
        { key: 'SUSPENDED', label: 'Suspended', color: '#fd7e14' },
        { key: 'CANCELLED', label: 'Cancelled', color: '#dc3545' }
    ];
    el.innerHTML = statuses.map(s => {
        const count = statusData[s.key] || 0;
        const p = total > 0 ? (count / total * 100).toFixed(1) : 0;
        return `<div class="mb-3">
            <div class="d-flex justify-content-between small mb-1">
                <span class="fw-medium">${s.label}</span>
                <span><strong>${count}</strong> <span class="text-muted">(${p}%)</span></span>
            </div>
            <div class="progress" style="height:10px;border-radius:5px;">
                <div class="progress-bar" style="width:${p}%;background:${s.color};border-radius:5px;" title="${s.label}: ${count}"></div>
            </div>
        </div>`;
    }).join('');
}

function renderPaymentStatusChart(d) {
    const ctx = document.getElementById('paymentStatusChart');
    if (!ctx) return;
    const labels = ['Credited', 'Pending', 'Failed', 'Processed'];
    const values = [d.creditedPayments || 0, d.pendingPayments || 0, d.failedPayments || 0, d.processedPayments || 0];
    const colors = ['#198754', '#fd7e14', '#dc3545', '#0d6efd'];

    if (paymentStatusChart) paymentStatusChart.destroy();
    paymentStatusChart = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels,
            datasets: [{ data: values, backgroundColor: colors, borderWidth: 2, borderColor: '#fff' }]
        },
        options: {
            responsive: true, maintainAspectRatio: true,
            plugins: { legend: { display: false } },
            cutout: '60%'
        }
    });
    const legendEl = document.getElementById('paymentStatusLegend');
    if (legendEl) {
        const total = values.reduce((a, b) => a + b, 0);
        legendEl.innerHTML = labels.map((l, i) =>
            `<div class="d-flex align-items-center gap-1 mb-1">
                <span style="width:8px;height:8px;background:${colors[i]};border-radius:2px;flex-shrink:0;"></span>
                <span>${l}</span>
                <span class="ms-auto fw-bold">${values[i]} <span class="text-muted">(${total > 0 ? (values[i]/total*100).toFixed(0) : 0}%)</span></span>
            </div>`).join('');
    }
}

function renderDistrictWorkTable(districts) {
    const tbody = document.getElementById('work-district-tbody');
    if (!tbody) return;
    if (!districts.length) { tbody.innerHTML = '<tr><td colspan="7" class="text-center py-3 text-muted">No data</td></tr>'; return; }
    tbody.innerHTML = districts.map(d => {
        const cp = d.totalWorks > 0 ? (d.completedWorks / d.totalWorks * 100).toFixed(0) : 0;
        return `<tr>
            <td class="fw-medium">${d.district}</td>
            <td class="text-center">${d.totalWorks}</td>
            <td class="text-center"><span class="badge" style="background:#0d6efd20;color:#0d6efd;">${d.inProgressWorks}</span></td>
            <td class="text-center"><span class="badge" style="background:#19875420;color:#198754;">${d.completedWorks}</span></td>
            <td class="text-center">${(d.totalWorkers || 0).toLocaleString()}</td>
            <td>
                <div class="d-flex align-items-center gap-2">
                    <div class="progress flex-grow-1" style="height:6px;min-width:60px;">
                        <div class="progress-bar bg-success" style="width:${d.avgPhysicalProgress || 0}%"></div>
                    </div>
                    <span class="small text-muted">${(d.avgPhysicalProgress || 0).toFixed(0)}%</span>
                </div>
            </td>
            <td class="text-end small">${formatRupees(d.expenditure || 0)}</td>
        </tr>`;
    }).join('');
}

function renderDistrictWorkChart(districts) {
    const ctx = document.getElementById('districtWorkChart');
    if (!ctx || !districts.length) return;
    const top = districts.slice(0, 12);
    if (districtWorkChart) districtWorkChart.destroy();
    districtWorkChart = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: top.map(d => d.district),
            datasets: [
                { label: 'In Progress', data: top.map(d => d.inProgressWorks), backgroundColor: '#0d6efd99' },
                { label: 'Completed', data: top.map(d => d.completedWorks), backgroundColor: '#19875499' },
                { label: 'Workers Engaged', data: top.map(d => d.totalWorkers), backgroundColor: '#fd7e1499', yAxisID: 'y2' }
            ]
        },
        options: {
            responsive: true, maintainAspectRatio: true,
            plugins: { legend: { position: 'top' } },
            scales: {
                x: { grid: { display: false } },
                y: { beginAtZero: true, title: { display: true, text: 'No. of Works' } },
                y2: { beginAtZero: true, position: 'right', title: { display: true, text: 'Workers' }, grid: { display: false } }
            }
        }
    });
}

function renderRecentWorksFeed(works) {
    const el = document.getElementById('recent-works-feed');
    if (!el) return;
    if (!works.length) { el.innerHTML = '<div class="text-center py-3 text-muted small">No recent works</div>'; return; }
    el.innerHTML = works.map(w => {
        const statusColor = { IN_PROGRESS: '#0d6efd', COMPLETED: '#198754', SANCTIONED: '#6c757d', SUSPENDED: '#fd7e14', CANCELLED: '#dc3545' }[w.status] || '#6c757d';
        const progressColor = w.physicalProgress >= 75 ? '#198754' : w.physicalProgress >= 40 ? '#fd7e14' : '#0d6efd';
        return `<div class="d-flex gap-2 p-3 border-bottom" style="font-size:0.82rem;">
            <div class="flex-shrink-0 text-center" style="width:36px;">
                <div class="rounded-2 d-flex align-items-center justify-content-center" style="width:36px;height:36px;background:${statusColor}20;">
                    <i class="bi bi-hammer" style="color:${statusColor};"></i>
                </div>
            </div>
            <div class="flex-grow-1 min-width-0">
                <div class="fw-medium text-truncate" title="${w.workName}">${w.workName}</div>
                <div class="text-muted d-flex gap-3 flex-wrap" style="font-size:0.72rem;">
                    <span><i class="bi bi-geo-alt me-1"></i>${w.district}, ${w.block}</span>
                    <span><i class="bi bi-people me-1"></i>${w.workersEngaged || 0} workers</span>
                    <span><span class="badge rounded-pill" style="background:${statusColor}20;color:${statusColor};font-size:0.65rem;">${w.status}</span></span>
                </div>
                <div class="mt-1">
                    <div class="progress" style="height:4px;border-radius:2px;">
                        <div class="progress-bar" style="width:${w.physicalProgress || 0}%;background:${progressColor};"></div>
                    </div>
                    <div class="text-muted mt-1" style="font-size:0.68rem;">${formatLabel(w.category)} • ${(w.physicalProgress || 0).toFixed(0)}% complete</div>
                </div>
            </div>
        </div>`;
    }).join('');
}

function renderDelayedWorksTable(works) {
    const tbody = document.getElementById('delayed-works-tbody');
    if (!tbody) return;
    if (!works.length) { tbody.innerHTML = '<tr><td colspan="7" class="text-center py-3 text-success"><i class="bi bi-check-circle me-2"></i>No delayed works</td></tr>'; return; }
    tbody.innerHTML = works.map(w => `<tr>
        <td><code style="font-size:0.75rem;">${w.workCode}</code></td>
        <td class="text-truncate" style="max-width:180px;" title="${w.workName}">${w.workName}</td>
        <td>${w.district || ''} / ${w.block || ''}</td>
        <td><span class="badge bg-secondary">${formatLabel(w.category)}</span></td>
        <td><span class="text-danger fw-medium">${w.expectedCompletionDate || '--'}</span></td>
        <td>
            <div class="d-flex align-items-center gap-1">
                <div class="progress flex-grow-1" style="height:6px;min-width:50px;">
                    <div class="progress-bar bg-warning" style="width:${w.physicalProgress || 0}%"></div>
                </div>
                <span class="small">${(w.physicalProgress || 0).toFixed(0)}%</span>
            </div>
        </td>
        <td class="text-muted small">${w.officerInCharge || '--'}</td>
    </tr>`).join('');
}

function renderSidebarAlerts(d) {
    const el = document.getElementById('sidebar-alerts');
    if (!el) return;
    const alerts = [];
    if ((d.suspendedWorks || 0) > 0) alerts.push(`<div class="text-warning mb-1"><i class="bi bi-pause-circle me-1"></i>${d.suspendedWorks} suspended works</div>`);
    if ((d.failedPayments || 0) > 0) alerts.push(`<div class="text-danger mb-1"><i class="bi bi-x-circle me-1"></i>${d.failedPayments} failed payments</div>`);
    if ((d.pendingPayments || 0) > 5) alerts.push(`<div class="text-warning mb-1"><i class="bi bi-hourglass me-1"></i>${d.pendingPayments} pending FTOs</div>`);
    if (!alerts.length) alerts.push('<div class="text-success mb-1"><i class="bi bi-check-circle me-1"></i>All clear</div>');
    el.innerHTML = alerts.join('');
}

// ============================================================
// GRIEVANCE STATS
// ============================================================
async function loadGrievanceStats() {
    try {
        const res = await fetch(`${API_BASE}/api/dashboard/stats`, {
            headers: token ? { Authorization: `Bearer ${token}` } : {}
        });
        if (!res.ok) return;
        const data = await res.json();
        renderGrievanceKPIs(data);
        renderGrievanceDistrictTable(data.districtStats || []);
        renderGrievanceAlertsFeed(data.slaBreachedGrievances || [], data.recentGrievances || []);
    } catch (e) {
        console.error('Grievance stats load error:', e);
    }
}

function renderGrievanceKPIs(d) {
    setText('gkpi-total', (d.totalGrievances || 0).toLocaleString());
    setText('gkpi-escalated', (d.escalated || 0).toLocaleString());
    setText('gkpi-sla', (d.slaBreached || 0).toLocaleString());
    setText('gkpi-resolved', ((d.resolved || 0) + (d.closed || 0)).toLocaleString());
    setText('gkpi-pending', ((d.submitted || 0) + (d.acknowledged || 0) + (d.underInvestigation || 0) + (d.pendingAction || 0)).toLocaleString());
    setText('gkpi-rate', `${(d.resolutionRate || 0).toFixed(1)}%`);
}

function renderGrievanceDistrictTable(districts) {
    const tbody = document.getElementById('grievance-district-tbody');
    if (!tbody) return;
    if (!districts.length) { tbody.innerHTML = '<tr><td colspan="6" class="text-center py-3 text-muted">No data</td></tr>'; return; }
    tbody.innerHTML = districts.map(d => {
        const resRate = d.total > 0 ? (d.resolved / d.total * 100).toFixed(0) : 0;
        const barColor = resRate >= 70 ? '#198754' : resRate >= 40 ? '#fd7e14' : '#dc3545';
        return `<tr>
            <td class="fw-medium">${d.district}</td>
            <td class="text-center">${d.total}</td>
            <td class="text-center"><span class="badge" style="background:#0d6efd20;color:#0d6efd;">${d.pending}</span></td>
            <td class="text-center"><span class="badge" style="background:#19875420;color:#198754;">${d.resolved}</span></td>
            <td class="text-center"><span class="badge" style="background:#dc354520;color:#dc3545;">${d.escalated}</span></td>
            <td>
                <div class="d-flex align-items-center gap-2">
                    <div class="progress flex-grow-1" style="height:6px;min-width:60px;">
                        <div class="progress-bar" style="width:${resRate}%;background:${barColor};"></div>
                    </div>
                    <span class="small text-muted">${resRate}%</span>
                </div>
            </td>
        </tr>`;
    }).join('');
}

function renderGrievanceAlertsFeed(slaBreached, recent) {
    const el = document.getElementById('grievance-alerts-feed');
    if (!el) return;
    const items = [...slaBreached.slice(0, 5), ...recent.filter(g => g.escalated).slice(0, 3)];
    if (!items.length) { el.innerHTML = '<div class="text-center py-3 text-success small"><i class="bi bi-check-circle me-2"></i>No critical alerts</div>'; return; }
    el.innerHTML = items.map(g => {
        const priColor = { CRITICAL: '#dc3545', HIGH: '#fd7e14', MEDIUM: '#0d6efd', LOW: '#198754' }[g.priority] || '#6c757d';
        const icon = g.slaBreached ? 'bi-clock-history' : 'bi-exclamation-triangle';
        return `<div class="alert-item ${g.priority === 'HIGH' || g.priority === 'CRITICAL' ? '' : 'warning'}">
            <div class="d-flex justify-content-between align-items-start">
                <div>
                    <div class="fw-medium" style="font-size:0.8rem;"><i class="bi ${icon} me-1" style="color:${priColor};"></i>${g.grievanceNumber}</div>
                    <div class="text-muted" style="font-size:0.72rem;">${g.complainantName || ''} • ${g.district || ''}</div>
                    <div style="font-size:0.72rem;">${g.description ? g.description.substring(0, 80) + '...' : ''}</div>
                </div>
                <span class="badge ms-2 flex-shrink-0" style="background:${priColor}20;color:${priColor};font-size:0.65rem;">${g.priority}</span>
            </div>
        </div>`;
    }).join('');
}

// ============================================================
// WEBSOCKET
// ============================================================
function initWebSocket() {
    try {
        const socket = new SockJS(`${API_BASE}/ws`);
        stompClient = new StompJs.Client({ webSocketFactory: () => socket });
        stompClient.onConnect = () => {
            console.log('WebSocket connected');
            stompClient.subscribe('/topic/dashboard', (msg) => {
                try {
                    const data = JSON.parse(msg.body);
                    if (data.works) renderWorkKPIs(data.works);
                    if (data.grievances) renderGrievanceKPIs(data.grievances);
                    const nav = document.getElementById('last-updated-nav');
                    if (nav) nav.textContent = `Updated: ${new Date().toLocaleTimeString()}`;
                } catch(e) { console.error('WS parse error', e); }
            });
        };
        stompClient.onStompError = () => console.log('STOMP error - using polling');
        stompClient.activate();
    } catch(e) { console.log('WebSocket not available - using polling'); }
}

// ============================================================
// UTILITIES
// ============================================================
function setText(id, val) {
    const el = document.getElementById(id);
    if (el) el.textContent = val;
}

function setWidth(id, pctVal) {
    const el = document.getElementById(id);
    if (el) el.style.width = Math.min(100, Math.max(0, pctVal)) + '%';
}

function pct(part, total) {
    if (!total) return 0;
    return (part / total * 100).toFixed(0);
}

function formatRupees(amount) {
    if (amount >= 10000000) return `₹${(amount / 10000000).toFixed(2)} Cr`;
    if (amount >= 100000) return `₹${(amount / 100000).toFixed(2)} L`;
    if (amount >= 1000) return `₹${(amount / 1000).toFixed(1)}K`;
    return `₹${Math.round(amount).toLocaleString()}`;
}

function formatLabel(str) {
    if (!str) return '';
    return str.replace(/_/g, ' ').toLowerCase().replace(/\b\w/g, c => c.toUpperCase());
}
