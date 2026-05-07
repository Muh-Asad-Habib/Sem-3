// Inisialisasi ikon
lucide.createIcons();

// === Variabel Global & Elemen DOM ===
const uploadArea = document.getElementById('upload-area');
const fileInput = document.getElementById('file-input');
const statusEl = document.getElementById('status');
const hasilArea = document.getElementById('hasil-area');
const themeToggle = document.getElementById('theme-toggle');
const body = document.body;

// Instance Grafik (untuk dihancurkan/dibuat ulang)
let salesChart = null;
let detailChart = null;

// Cache data (menyimpan data terakhir dari server)
let currentData = {};

// === Utilitas ===

/** Format angka menjadi mata uang Rupiah (Rp) */
const formatRupiah = (angka) =>
    new Intl.NumberFormat('id-ID', {
        style: 'currency',
        currency: 'IDR',
        minimumFractionDigits: 0
    }).format(angka);

/** Mengambil nilai variabel CSS (untuk tema grafik) */
const varGet = (varName) => getComputedStyle(document.documentElement).getPropertyValue(varName).trim();

/** Konfigurasi default untuk semua grafik Chart.js */
const getChartOptions = (customTooltipCallbacks = {}) => {
    return {
        maintainAspectRatio: false, // Agar grafik responsif
        scales: {
            y: {
                beginAtZero: true,
                ticks: {
                    callback: v => formatRupiah(v), // Format sumbu Y
                    color: varGet('--chart-tick-color')
                },
                grid: { color: varGet('--chart-grid-color') }
            },
            x: {
                ticks: { color: varGet('--chart-tick-color') },
                grid: { color: varGet('--chart-grid-color') }
            }
        },
        plugins: {
            tooltip: {
                callbacks: {
                    // Format tooltip utama
                    label: ctx => `${ctx.dataset.label}: ${formatRupiah(ctx.parsed.y)}`,
                    // Tambahkan callback kustom (misal: untuk jumlah transaksi)
                    ...customTooltipCallbacks
                }
            },
            legend: {
                labels: { color: varGet('--text-primary') }
            }
        }
    };
};


// === Penanganan Tema (Light/Dark Mode) ===
themeToggle.addEventListener('click', () => {
    const currentTheme = body.getAttribute('data-theme');
    const newTheme = currentTheme === 'light' ? 'dark' : 'light';
    body.setAttribute('data-theme', newTheme);
    localStorage.setItem('theme', newTheme); // Simpan pilihan

    // Ganti ikon
    themeToggle.querySelector('.sun').style.display = newTheme === 'light' ? 'block' : 'none';
    themeToggle.querySelector('.moon').style.display = newTheme === 'light' ? 'none' : 'block';

    // Perbarui tema grafik yang ada
    updateAllChartsTheme();
});

// Inisialisasi tema saat halaman dimuat
(function () {
    const savedTheme = localStorage.getItem('theme') || 'light';
    body.setAttribute('data-theme', savedTheme);
    themeToggle.querySelector('.sun').style.display = savedTheme === 'light' ? 'block' : 'none';
    themeToggle.querySelector('.moon').style.display = savedTheme === 'light' ? 'none' : 'block';
})();

/** Menggambar ulang semua grafik saat tema berubah */
function updateAllChartsTheme() {
    if (salesChart && currentData.byMonth) {
        tampilkanGrafikTren(currentData.byMonth, currentData.byMonthCount);
    }
    if (detailChart) {
        // Panggil ulang event change untuk menggambar ulang grafik detail
        document.getElementById('detail-select-nama').dispatchEvent(new Event('change'));
    }
}


// === Logika Upload File ===
uploadArea.addEventListener('click', () => fileInput.click());
fileInput.addEventListener('change', () => { if (fileInput.files[0]) prosesFile(fileInput.files[0]); });

// Tambahkan listener untuk drag-and-drop
['dragenter', 'dragover', 'dragleave', 'drop'].forEach(eName =>
    uploadArea.addEventListener(eName, e => { e.preventDefault(); e.stopPropagation(); }, false)
);
uploadArea.addEventListener('dragenter', () => uploadArea.classList.add('dragover'));
uploadArea.addEventListener('dragleave', () => uploadArea.classList.remove('dragover'));
uploadArea.addEventListener('drop', e => {
    uploadArea.classList.remove('dragover');
    if (e.dataTransfer.files[0]) prosesFile(e.dataTransfer.files[0]);
});

/** Kirim file ke server dan tunggu respons JSON */
async function prosesFile(file) {
    const allowed = ['.csv', '.xlsx', '.xls'];
    const ext = file.name.slice(file.name.lastIndexOf('.')).toLowerCase();
    if (!allowed.includes(ext)) {
        tampilkanStatus('Hanya file .csv, .xlsx, atau .xls yang diperbolehkan!', 'error');
        return;
    }

    const formData = new FormData();
    formData.append('fileUpload', file);

    tampilkanStatus('', 'loading'); // Tampilkan spinner
    hasilArea.classList.remove('visible'); // Sembunyikan hasil lama

    try {
        // Kirim file ke endpoint /api/upload
        const response = await fetch('/api/upload', { method: 'POST', body: formData });

        if (!response.ok) {
            const errData = await response.json();
            throw new Error(errData.error || 'Gagal memproses file.');
        }

        const data = await response.json(); // Dapatkan hasil analisis
        tampilkanStatus(''); // Hapus spinner
        tampilkanHasil(data); // Tampilkan hasil ke dasbor

    } catch (error) {
        console.error(error);
        tampilkanStatus(error.message, 'error');
    }
}


// === Fungsi Tampilan (DOM) ===

/** Tampilkan status (loading spinner atau pesan error) */
function tampilkanStatus(msg, tipe) {
    if (tipe === 'loading') {
        statusEl.innerHTML = '<div class="spinner"></div><span>Memproses file...</span>';
    } else {
        statusEl.innerHTML = msg;
        statusEl.className = tipe === 'error' ? 'status-error' : '';
    }
}

/** Buat HTML untuk tabel ringkasan */
function generateTableHTML(title, salesData, countData, keyHeader) {
    if (!salesData || Object.keys(salesData).length === 0) {
        if(title) return `<details open><summary>${title}</summary><p style="padding:10px; color:var(--text-secondary);">Tidak ada data.</p></details>`;
        return '<p style="padding:10px; color:var(--text-secondary);">Tidak ada data.</p>';
    }

    let rows = '';
    let dataToIterate = [];

    // Tentukan cara mengurutkan tabel
    if (title) { // Untuk tabel ringkasan
        if (keyHeader === 'Bulan' || keyHeader === 'Tahun') {
            dataToIterate = Object.entries(salesData).sort(([a,],[b,]) => a.localeCompare(b)); // Urut kronologis
        } else {
            dataToIterate = Object.entries(salesData).sort(([,a],[,b]) => b-a); // Urut berdasarkan penjualan (terbanyak)
        }
    } else { // Untuk tabel detail (selalu urut kronologis)
        dataToIterate = Object.keys(salesData).sort().map(key => [key, salesData[key]]);
    }

    // Buat baris tabel
    for (const [key, val] of dataToIterate) {
        const count = (countData && countData[key]) ? countData[key] : 0;
        rows += `<tr><td>${key}</td><td>${count}</td><td>${formatRupiah(val || 0)}</td></tr>`;
    }

    const table = `
        <table>
            <thead>
                <tr>
                    <th>${keyHeader}</th>
                    <th>Jumlah Transaksi</th>
                    <th>Total Penjualan</th>
                </tr>
            </thead>
            <tbody>${rows}</tbody>
        </table>`;

    if (!title) return table; // Jika ini tabel detail, kembalikan tabelnya saja

    // Jika ini tabel ringkasan, bungkus dengan <details> dan <div> (untuk scroll)
    return `
    <details open>
        <summary>${title}</summary>
        <div class="table-wrapper">
            ${table}
        </div>
    </details>`;
}

/** Tampilkan semua hasil analisis ke dasbor */
function tampilkanHasil(data) {
    currentData = data; // Simpan data di cache global

    // 1. Isi KPI
    document.getElementById('total-transaksi').textContent = data.totalTransactions || 0;
    document.getElementById('total-penjualan').textContent = formatRupiah(data.totalSales || 0);
    document.getElementById('nama-file').textContent = data.fileName;

    // 2. Gambar Grafik Utama
    if (data.byMonth) {
        tampilkanGrafikTren(data.byMonth, data.byMonthCount);
    }

    // 3. Isi Tabel Ringkasan
    document.getElementById('by-category-container').innerHTML = generateTableHTML('Penjualan per Kategori', data.byCategory, data.byCategoryCount, 'Kategori');
    document.getElementById('by-cashier-container').innerHTML = generateTableHTML('Penjualan per Kasir', data.byCashier, data.byCashierCount, 'Kasir');
    document.getElementById('by-item-container').innerHTML = generateTableHTML('Penjualan per Barang', data.byItem, data.byItemCount, 'Barang');
    document.getElementById('by-month-container').innerHTML = generateTableHTML('Penjualan per Bulan', data.byMonth, data.byMonthCount, 'Bulan');
    document.getElementById('by-year-container').innerHTML = generateTableHTML('Penjualan per Tahun', data.byYear, data.byYearCount, 'Tahun');

    // 4. Reset area detail (drill-down)
    document.getElementById('detail-select').value = '';
    document.getElementById('detail-container').innerHTML = '';
    if (detailChart) detailChart.destroy();
    document.getElementById('detail-select-jenis').value = '';
    document.getElementById('detail-select-nama').innerHTML = '<option value="">-- Pilih Nama --</option>';
    document.getElementById('detail-select-nama-container').style.display = 'none';

    // Tampilkan seluruh area hasil
    hasilArea.classList.add('visible');
    lucide.createIcons(); // Perbarui ikon
}


// === Fungsi Grafik (Terpusat) ===

/**
 * [OPTIMASI] Fungsi terpusat untuk membuat/memperbarui grafik.
 * Menggabungkan logika `tampilkanGrafikTren` dan `tampilkanGrafikDetail`.
 */
function createChart(chartInstance, contextId, type, data, countData, title, datasetLabel, color) {
    const ctx = document.getElementById(contextId).getContext('2d');
    if (chartInstance) chartInstance.destroy(); // Hapus grafik lama

    // Callback kustom untuk tooltip (menampilkan jumlah transaksi)
    const customTooltipCallbacks = {
        afterLabel: function(ctx) {
            const label = ctx.label;
            const count = (countData && countData[label]) ? countData[label] : 0;
            return `Total Transaksi: ${count}`;
        }
    };

    // Tentukan warna berdasarkan tipe grafik (line atau bar)
    const backgroundColor = type === 'line' ? color.bgLine : color.bgBar;
    const borderColor = type === 'line' ? color.borderLine : color.borderBar;

    // Buat instansi Chart.js baru
    return new Chart(ctx, {
        type: type,
        data: {
            labels: Object.keys(data),
            datasets: [{
                label: datasetLabel || title,
                data: Object.values(data),
                backgroundColor: backgroundColor,
                borderColor: borderColor,
                borderWidth: type === 'line' ? 2 : 1,
                pointBackgroundColor: borderColor,
                tension: 0.3 // Untuk grafik garis yang melengkung
            }]
        },
        options: getChartOptions(customTooltipCallbacks) // Gunakan opsi default
    });
}

/** Fungsi spesifik untuk menggambar grafik tren utama (line) */
function tampilkanGrafikTren(dataBulanan, dataBulananCount) {
    salesChart = createChart(
        salesChart,
        'salesTrendChart',
        'line',
        dataBulanan,
        dataBulananCount,
        'Tren Penjualan Bulanan',
        'Total Penjualan',
        {
            bgLine: 'rgba(74,108,247,0.2)',
            borderLine: 'rgba(74,108,247,1)',
            bgBar: '', borderBar: '' // tidak terpakai
        }
    );
}


// === Logika Detail (Drill-Down) ===

/** 1. Logika untuk DETAIL TABEL */
document.getElementById('detail-select').addEventListener('change', e => {
    const jenis = e.target.value; // 'byCashier', 'byCategory', dll.
    const cont = document.getElementById('detail-container');
    cont.innerHTML = '';

    if (!jenis || !currentData[jenis]) {
        cont.innerHTML = '<p style="color:var(--text-secondary); padding: 10px;">Silakan pilih kategori untuk melihat detail.</p>';
        return;
    }

    const salesData = currentData[jenis];
    let list = '';

    // Loop untuk setiap nama (misal: setiap kasir)
    for (const nama of Object.keys(salesData).sort()) {
        // Ambil data bulanan & tahunan untuk 'nama' tsb
        const dataBulanan = (currentData[jenis + 'Month'] && currentData[jenis + 'Month'][nama]) || {};
        const dataTahunan = (currentData[jenis + 'Year'] && currentData[jenis + 'Year'][nama]) || {};
        const countBulanan = (currentData[jenis + 'MonthCount'] && currentData[jenis + 'MonthCount'][nama]) || {};
        const countTahunan = (currentData[jenis + 'YearCount'] && currentData[jenis + 'YearCount'][nama]) || {};

        // Buat tabel untuk data bulanan & tahunan
        const tabelBulanan = generateTableHTML(null, dataBulanan, countBulanan, 'Bulan');
        const tabelTahunan = generateTableHTML(null, dataTahunan, countTahunan, 'Tahun');

        // Gabungkan dalam elemen <details>
        list += `
        <details>
            <summary>${nama}</summary>
            <h3>Penjualan per Bulan</h3>
            ${tabelBulanan}
            <h3>Penjualan per Tahun</h3>
            ${tabelTahunan}
        </details>`;
    }
    cont.innerHTML = list;
});


/** 2. Logika untuk DETAIL GRAFIK INTERAKTIF */
const detailJenisSelect = document.getElementById('detail-select-jenis');
const detailNamaSelect = document.getElementById('detail-select-nama');
const detailNamaContainer = document.getElementById('detail-select-nama-container');

// Listener untuk dropdown pertama (Jenis)
detailJenisSelect.addEventListener('change', (e) => {
    const jenis = e.target.value;
    detailNamaSelect.value = '';
    if (!jenis || !currentData[jenis]) {
        detailNamaContainer.style.display = 'none';
        if (detailChart) detailChart.destroy();
        return;
    }

    const dataGroup = currentData[jenis]; // Ambil data ringkasan (misal: semua kasir)
    if (!dataGroup) return;

    // Isi dropdown kedua (Nama) dengan daftar nama dari data ringkasan
    const names = Object.keys(dataGroup).sort();
    detailNamaSelect.innerHTML = '<option value="">-- Pilih Nama --</option>';
    names.forEach(name => {
        detailNamaSelect.innerHTML += `<option value="${name}">${name}</option>`;
    });

    detailNamaContainer.style.display = 'block'; // Tampilkan dropdown kedua
    if (detailChart) detailChart.destroy(); // Hapus grafik lama
});

// Listener untuk dropdown kedua (Nama)
detailNamaSelect.addEventListener('change', (e) => {
    const nama = e.target.value; // Nama spesifik (misal: 'Andi')
    const jenis = detailJenisSelect.value; // Jenis (misal: 'byCashier')

    if (!nama || !jenis) {
        if (detailChart) detailChart.destroy();
        return;
    }

    // Ambil data bulanan untuk nama & jenis yang dipilih
    const dataKey = `${jenis}Month`;
    const dataToShow = (currentData[dataKey] && currentData[dataKey][nama]) || {};
    const countKey = `${jenis}MonthCount`;
    const countDataToShow = (currentData[countKey] && currentData[countKey][nama]) || {};

    // Gambar grafik detail (bar) menggunakan fungsi terpusat
    detailChart = createChart(
        detailChart,
        'detailChart',
        'bar',
        dataToShow,
        countDataToShow,
        `Tren Penjualan Bulanan - ${nama}`, // title
        `Penjualan - ${nama}`, // datasetLabel
        {
            bgLine: '', borderLine: '', // tidak terpakai
            bgBar: 'rgba(19, 194, 150, 0.7)',
            borderBar: 'rgba(19, 194, 150, 1)'
        }
    );
});