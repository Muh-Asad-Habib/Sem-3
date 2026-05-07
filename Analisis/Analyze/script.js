// Konfigurasi
const API_URL = '/api/upload';
const SESSION_KEY = 'da_session';
const HISTORY_KEY = 'da_history';
const ACCOUNT_KEY = 'da_accounts';
const LOAD_PAYLOAD_KEY = 'da_load_payload';

// Helpers
const $ = (sel) => document.querySelector(sel);
const formatRupiah = (n) => new Intl.NumberFormat('id-ID', { style: 'currency', currency: 'IDR', minimumFractionDigits: 0 }).format(n);

function formatDateIndo(dateString) {
    try {
        const date = new Date(dateString);
        if (isNaN(date.getTime())) return dateString;
        return new Intl.DateTimeFormat('id-ID', {
            day: 'numeric', month: 'short', year: 'numeric',
            hour: '2-digit', minute: '2-digit', hour12: false
        }).format(date).replace('.', ':');
    } catch (e) { return '-'; }
}

// Auth Check
function checkAuthProtection() {
    const path = window.location.pathname;
    const session = localStorage.getItem(SESSION_KEY);
    if ((path.includes('analysis.html') || path.includes('history.html')) && !session) {
        sessionStorage.setItem('auth_message', 'Silakan login terlebih dahulu.');
        window.location.href = 'login.html';
        return false;
    }
    return true;
}
checkAuthProtection();

// Session Management
function getSession() { return localStorage.getItem(SESSION_KEY); }
function setSession(email) { localStorage.setItem(SESSION_KEY, email); updateAuthUI(); }
function clearSession() { localStorage.removeItem(SESSION_KEY); updateAuthUI(); }

function updateAuthUI() {
    const navAuth = document.getElementById('nav-auth');
    if (!navAuth) return;
    const session = getSession();
    if (session) {
        navAuth.textContent = "Logout";
        navAuth.style.background = "var(--danger-color)";
        navAuth.href = "#";
        navAuth.onclick = (e) => {
            e.preventDefault();
            if (confirm('Keluar dari aplikasi?')) {
                clearSession();
                window.location.href = 'home.html';
            }
        };
    } else {
        navAuth.textContent = "Login";
        navAuth.style.background = "";
        navAuth.href = "login.html";
        navAuth.onclick = null;
    }
}

// Chart Logic
let salesChart = null, detailChart = null, currentData = {};

function createChart(canvasId, type, labels, data, label, colorOpts, extraData = null) {
    const ctxEl = document.getElementById(canvasId);
    if (!ctxEl) return;
    const ctx = ctxEl.getContext('2d');

    if (canvasId === 'salesTrendChart' && salesChart) salesChart.destroy();
    if (canvasId === 'detailChart' && detailChart) detailChart.destroy();

    let bg = colorOpts.bg;
    if (type === 'line' || type === 'bar') {
        const gradient = ctx.createLinearGradient(0, 0, 0, 400);
        gradient.addColorStop(0, 'rgba(79, 70, 229, 0.5)');
        gradient.addColorStop(1, 'rgba(79, 70, 229, 0.0)');
        bg = gradient;
    }

    const chart = new Chart(ctx, {
        type: type,
        data: {
            labels: labels,
            datasets: [{
                label: label, data: data, backgroundColor: bg, borderColor: colorOpts.border,
                borderWidth: 2, tension: 0.4, fill: true
            }]
        },
        options: {
            maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: {
                y: { beginAtZero: true, ticks: { callback: v => formatRupiah(v).replace(',00', '').replace('Rp', '') } },
                x: { grid: { display: false } }
            }
        }
    });

    if (canvasId === 'salesTrendChart') salesChart = chart;
    if (canvasId === 'detailChart') detailChart = chart;
}

function generateTableHTML(title, dataObj, countObj, headerName) {
    if (!dataObj || Object.keys(dataObj).length === 0) return '';
    const entries = Object.entries(dataObj).sort(([, a], [, b]) => b - a);
    const maxVal = entries.length ? entries[0][1] : 1;

    const rows = entries.map(([k, v], i) => {
        const rank = i + 1;
        const pct = (v / maxVal) * 100;
        return `<tr><td style="width:50%"><div style="display:flex;align-items:center;margin-bottom:4px;"><span class="rank-badge rank-${rank}">${rank}</span> <b>${k}</b></div><div class="bar-container"><div class="bar-fill" style="width:${pct}%"></div></div></td><td style="text-align:center;">${(countObj && countObj[k]) || 0}</td><td style="text-align:right;font-weight:600;color:var(--primary-color)">${formatRupiah(v).replace(',00','')}</td></tr>`;
    }).join('');

    return `<div style="margin-bottom:20px;"><h4>${title}</h4><div class="table-wrapper"><table class="rich-table"><thead><tr><th>${headerName}</th><th style="text-align:center">Trx</th><th style="text-align:right">Total</th></tr></thead><tbody>${rows}</tbody></table></div></div>`;
}

function renderAnalysisResult(data) {
    currentData = data;
    const hasilArea = document.getElementById('hasil-area');
    document.querySelector('#upload-area').parentElement.style.display = 'none';
    hasilArea.style.display = 'block';

    $('#total-transaksi').textContent = data.totalTransactions;
    $('#total-penjualan').textContent = formatRupiah(data.totalSales);
    $('#nama-file').textContent = data.fileName;

    if (data.byMonth) createChart('salesTrendChart', 'line', Object.keys(data.byMonth), Object.values(data.byMonth), 'Tren', { bg: 'rgba(79,70,229,0.1)', border: '#4f46e5' });

    const render = (id, t, d, c, h) => { const el = document.getElementById(id); if(el) el.innerHTML = generateTableHTML(t, d, c, h); };
    render('by-category-container', 'Kategori', data.byCategory, data.byCategoryCount, 'Kategori');
    render('by-cashier-container', 'Kasir', data.byCashier, data.byCashierCount, 'Kasir');
    render('by-item-container', 'Produk', data.byItem, data.byItemCount, 'Produk');
    render('by-year-container', 'Tahunan', data.byYear, data.byYearCount, 'Tahun');
    render('by-month-container', 'Bulanan', data.byMonth, data.byMonthCount, 'Bulan');

    if(!document.getElementById('btn-reset')) {
        const btn = document.createElement('button');
        btn.id = 'btn-reset'; btn.className = 'btn-cta btn-secondary'; btn.innerHTML = '↺ Analisis File Lain'; btn.style.width = '100%'; btn.style.marginTop = '20px';
        btn.onclick = () => window.location.reload();
        hasilArea.prepend(btn);
    }
}

// --- HISTORY LOGIC ---
function renderHistoryList() {
    const historyList = document.getElementById('history-list');
    if (!historyList) return;

    const email = getSession();
    let allHistory = {};
    try { allHistory = JSON.parse(localStorage.getItem(HISTORY_KEY) || '{}'); } catch (e) { localStorage.removeItem(HISTORY_KEY); }

    const userHistory = (allHistory[email] || []).reverse();

    if (userHistory.length === 0) {
        historyList.innerHTML = `<div style="text-align:center; padding:50px 20px; color:var(--text-secondary);"><i data-lucide="history" style="width:48px;height:48px;opacity:0.5;margin-bottom:10px"></i><p>Belum ada riwayat analisis.</p><a href="analysis.html" style="color:var(--primary-color);text-decoration:none;font-size:0.9rem">Mulai Analisis Baru &rarr;</a></div>`;
    } else {
        historyList.innerHTML = userHistory.map((h, i) => `
            <div style="display:flex; justify-content:space-between; align-items:center; padding:15px; border-bottom:1px solid var(--border-color); gap:15px;">
                <div style="flex:1; min-width:0;">
                    <strong style="display:block; font-size:1rem; margin-bottom:4px; overflow:hidden; text-overflow:ellipsis; white-space:nowrap;">${h.payload.fileName}</strong>
                    <div style="font-size:0.8rem; color:var(--text-secondary); display:flex; align-items:center; gap:5px;"><i data-lucide="clock" style="width:12px"></i> ${formatDateIndo(h.ts)}</div>
                </div>
                <div style="text-align:right;">
                     <div style="font-weight:600; color:var(--primary-color); margin-bottom:5px;">${formatRupiah(h.payload.totalSales)}</div>
                     <button class="btn-cta btn-secondary" style="padding:6px 12px; font-size:0.8rem;" onclick='loadHistory(${i})'>Lihat</button>
                </div>
            </div>
        `).join('');
    }

    if (window.lucide) window.lucide.createIcons();
    window.loadHistory = (i) => { sessionStorage.setItem(LOAD_PAYLOAD_KEY, JSON.stringify(userHistory[i].payload)); window.location.href = 'analysis.html'; };
}

// --- ADMIN DASHBOARD LOGIC (DITAMBAHKAN KEMBALI) ---
function renderAdminDashboard() {
    const accContainer = document.getElementById('admin-accounts');
    const histContainer = document.getElementById('admin-history');
    if (!accContainer || !histContainer) return;

    // Load Accounts
    const accounts = JSON.parse(localStorage.getItem(ACCOUNT_KEY) || '{}');
    const accEntries = Object.entries(accounts);

    if (accEntries.length === 0) {
        accContainer.innerHTML = '<p style="text-align:center;padding:20px;color:var(--text-secondary)">Belum ada user terdaftar.</p>';
    } else {
        accContainer.innerHTML = `
        <table class="rich-table"><thead><tr><th style="width:50px">No</th><th>Email</th><th>Nama</th><th>Pass</th></tr></thead><tbody>
        ${accEntries.map(([e, d], i) => `<tr><td>${i + 1}</td><td><strong>${e}</strong></td><td>${d.name}</td><td style="font-family:monospace">******</td></tr>`).join('')}
        </tbody></table>`;
    }

    // Load All History
    const allHistory = JSON.parse(localStorage.getItem(HISTORY_KEY) || '{}');
    let histRows = '', no = 1;
    Object.entries(allHistory).forEach(([email, histories]) => {
        histories.forEach(h => {
            histRows += `<tr><td>${no++}</td><td><strong>${email}</strong></td><td>${h.payload.fileName}</td><td>${formatDateIndo(h.ts)}</td><td style="text-align:right;color:var(--primary-color);font-weight:600">${formatRupiah(h.payload.totalSales)}</td></tr>`;
        });
    });

    if (histRows === '') {
        histContainer.innerHTML = '<p style="text-align:center;padding:20px;color:var(--text-secondary)">Belum ada history.</p>';
    } else {
        histContainer.innerHTML = `<table class="rich-table"><thead><tr><th style="width:50px">No</th><th>User</th><th>File</th><th>Waktu</th><th style="text-align:right">Total</th></tr></thead><tbody>${histRows}</tbody></table>`;
    }
}

// --- MAIN EVENT LISTENER ---
document.addEventListener('DOMContentLoaded', () => {
    if (window.lucide) window.lucide.createIcons();
    updateAuthUI();

    // Jalankan Fungsi Halaman
    if (document.getElementById('history-list')) renderHistoryList();
    if (document.getElementById('admin-accounts')) renderAdminDashboard();

    // Mobile Menu
    const menuBtn = document.getElementById('mobile-menu-btn');
    const nav = document.querySelector('nav');
    if (menuBtn && nav) {
        menuBtn.addEventListener('click', () => {
            nav.classList.toggle('active');
            if (window.lucide) {
                const iconName = nav.classList.contains('active') ? 'x' : 'menu';
                menuBtn.innerHTML = `<i data-lucide="${iconName}"></i>`;
                window.lucide.createIcons();
            }
        });
    }

    // Theme Toggle
    const themeBtn = document.getElementById('theme-toggle');
    if (themeBtn) {
        const theme = localStorage.getItem('theme') || 'light';
        document.body.setAttribute('data-theme', theme);
        themeBtn.onclick = () => {
            const newTheme = document.body.getAttribute('data-theme') === 'light' ? 'dark' : 'light';
            document.body.setAttribute('data-theme', newTheme);
            localStorage.setItem('theme', newTheme);
        };
    }

    // Auth & Upload
    const btnLogin = document.getElementById('btn-login');
    if (btnLogin) {
        btnLogin.addEventListener('click', () => {
            const e = $('#login-email').value, p = $('#login-password').value;
            const acc = JSON.parse(localStorage.getItem(ACCOUNT_KEY) || '{}');

            // Login Logic
            if (acc[e] && acc[e].password === p) {
                setSession(e); window.location.href = 'analysis.html';
            } else if (e === 'admin@demo.com' && p === 'admin') {
                // Backdoor Admin Demo
                setSession(e); window.location.href = 'admin.html';
            } else {
                $('#login-msg').textContent = 'Email atau password salah';
            }
        });
    }

    const btnReg = document.getElementById('btn-register');
    if(btnReg) btnReg.addEventListener('click', () => {
        const n=$('#reg-name').value, e=$('#reg-email').value, p=$('#reg-pass').value;
        if(n && e && p) {
            const acc = JSON.parse(localStorage.getItem(ACCOUNT_KEY) || '{}');
            if(acc[e]) return $('#register-msg').textContent = 'Email sudah terdaftar';

            acc[e] = { name:n, password:p };
            localStorage.setItem(ACCOUNT_KEY, JSON.stringify(acc));
            alert('Berhasil daftar, silakan login.'); window.location.href = 'login.html';
        } else $('#register-msg').textContent = 'Mohon lengkapi data';
    });

    const uploadArea = document.getElementById('upload-area');
    if (uploadArea) {
        const payload = sessionStorage.getItem(LOAD_PAYLOAD_KEY);
        if (payload) { sessionStorage.removeItem(LOAD_PAYLOAD_KEY); renderAnalysisResult(JSON.parse(payload)); }

        const inp = document.getElementById('file-input');
        uploadArea.addEventListener('click', () => inp.click());
        inp.addEventListener('change', () => { if(inp.files[0]) handleUpload(inp.files[0]); });
        uploadArea.addEventListener('dragover', (e) => { e.preventDefault(); uploadArea.style.borderColor = 'var(--primary-color)'; });
        uploadArea.addEventListener('drop', (e) => { e.preventDefault(); if(e.dataTransfer.files[0]) handleUpload(e.dataTransfer.files[0]); });

        // --- INTERAKSI GRAFIK DETAIL (RESTORED) ---
        const jSel = document.getElementById('detail-select-jenis');
        const nSel = document.getElementById('detail-select-nama');

        if(jSel && nSel) {
            jSel.addEventListener('change', () => {
                const j = jSel.value;
                nSel.innerHTML = '<option value="">-- Pilih --</option>';
                if(j && currentData[j]) {
                    $('#detail-select-nama-container').style.display='block';
                    // Populate dropdown kedua
                    Object.keys(currentData[j]).sort().forEach(k => {
                        const opt = document.createElement('option');
                        opt.value = k; opt.textContent = k;
                        nSel.appendChild(opt);
                    });
                } else {
                    $('#detail-select-nama-container').style.display='none';
                }
            });

            nSel.addEventListener('change', () => {
                const j = jSel.value;
                const n = nSel.value;
                if(j && n && currentData[j+'Month'] && currentData[j+'Month'][n]) {
                    const d = currentData[j+'Month'][n];
                    createChart('detailChart', 'bar', Object.keys(d), Object.values(d), `Detail ${n}`, { bg: 'rgba(14, 165, 233, 0.7)', border: '#0ea5e9' });
                }
            });
        }
    }
});

async function handleUpload(file) {
    const st = document.getElementById('status');
    st.innerHTML = '<div class="spinner" style="margin:0 auto;width:24px;height:24px;border:3px solid #e2e8f0;border-top-color:#4f46e5;border-radius:50%;animation:spin 1s linear infinite"></div><p style="text-align:center;margin-top:10px">Sedang Menganalisis...</p>';
    if(!document.getElementById('style-spin')) {
        const s = document.createElement('style'); s.id='style-spin';
        s.innerHTML = '@keyframes spin { to { transform: rotate(360deg); } }';
        document.head.appendChild(s);
    }

    const fd = new FormData(); fd.append('fileUpload', file);
    try {
        const res = await fetch(API_URL, { method: 'POST', body: fd });
        if (!res.ok) throw new Error('Gagal');
        const data = await res.json();
        st.innerHTML = '';
        renderAnalysisResult(data);

        const email = getSession();
        if (email) {
            const all = JSON.parse(localStorage.getItem(HISTORY_KEY) || '{}');
            all[email] = all[email] || [];
            all[email].push({ ts: new Date().toISOString(), payload: data });
            localStorage.setItem(HISTORY_KEY, JSON.stringify(all));
        }
    } catch (e) { st.innerHTML = `<p style="color:red;text-align:center">Error: ${e.message}</p>`; }
}