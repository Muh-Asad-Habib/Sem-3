class DataAnalyzer {
    constructor(data) {
        this.data = data;
    }

    /**
     * Helper: Temukan nama kolom (header) berdasarkan daftar kemungkinan alias.
     * Contoh: 'total', 'Total', 'TOTAL PENJUALAN' -> 'total penjualan'
     */
    findHeader(headers, aliases) {
        for (const header of headers) {
            const h = header.toLowerCase().trim();
            if (aliases.includes(h)) return header;
        }
        return null;
    }

    /**
     * Helper: Kelompokkan data berdasarkan kunci (groupKey) dan jumlahkan (sumKey).
     */
    groupAndSumBy(groupKey, sumKey) {
        const result = {};
        for (const row of this.data) {
            const group = row[groupKey];
            const value = parseFloat(row[sumKey]);
            if (group && !isNaN(value)) {
                result[group] = (result[group] || 0) + value;
            }
        }
        return result;
    }

    /**
     * Helper: Kelompokkan data berdasarkan kunci (groupKey) dan hitung jumlah baris/transaksi.
     */
    groupAndCountBy(groupKey) {
        const result = {};
        for (const row of this.data) {
            const group = row[groupKey];
            if (group) result[group] = (result[group] || 0) + 1;
        }
        return result;
    }

    /**
     * Helper: Analisis data berdasarkan waktu (bulanan/tahunan) untuk total keseluruhan.
     */
    analyzeByTime(period, dateKey, sumKey, operation = 'sum', filterFn = null) {
        const result = {};
        for (const row of this.data) {
            if (filterFn && !filterFn(row)) continue;

            let dateVal = row[dateKey];
            let date;

            // Konversi tanggal (termasuk format angka serial Excel)
            if (typeof dateVal === 'number') {
                date = new Date(Date.UTC(1899, 11, 30 + dateVal));
            } else {
                date = new Date(dateVal);
            }

            const value = parseFloat(row[sumKey]);
            if (isNaN(date.getTime()) || (operation === 'sum' && isNaN(value))) continue;

            const year = date.getUTCFullYear();
            const month = (date.getUTCMonth() + 1).toString().padStart(2, '0');
            const key = period === 'monthly' ? `${year}-${month}` : year.toString();

            // Lakukan operasi 'sum' (jumlahkan nilai) atau 'count' (hitung transaksi)
            if (operation === 'count') {
                result[key] = (result[key] || 0) + 1;
            } else {
                result[key] = (result[key] || 0) + value;
            }
        }
        // Urutkan hasil berdasarkan kunci (misal: 2024-01, 2024-02)
        return Object.fromEntries(Object.entries(result).sort());
    }

    /**
     * Fungsi Utama: Menjalankan semua analisis.
     * VERSI OPTIMAL: Hanya melakukan satu kali loop penuh untuk semua analisis detail.
     */
    runAllAnalyses() {
        if (!this.data || this.data.length === 0) {
            throw new Error("File tidak berisi data atau format tidak terbaca.");
        }

        const headers = Object.keys(this.data[0]);
        const results = {};

        // 1. Identifikasi Header Kolom Utama
        const salesHeader = this.findHeader(headers, ['harga', 'sales', 'total', 'price', 'total penjualan', 'nominal']);
        const dateHeader = this.findHeader(headers, ['tanggal', 'date', 'waktu transaksi', 'tgl']);
        const categoryHeader = this.findHeader(headers, ['kategori barang', 'kategori', 'jenis barang', 'category']);
        const cashierHeader = this.findHeader(headers, ['kasir', 'nama kasir', 'cashier']);
        const itemHeader = this.findHeader(headers, ['nama barang', 'produk', 'item name', 'item']);

        if (!salesHeader) throw new Error("Kolom 'Harga' atau 'Total Penjualan' tidak ditemukan.");
        if (!dateHeader) throw new Error("Kolom 'Tanggal' transaksi tidak ditemukan.");

        // 2. Hitung Total Keseluruhan
        results.totalTransactions = this.data.length;
        results.totalSales = this.data.reduce((sum, row) => {
            const v = parseFloat(row[salesHeader]);
            return !isNaN(v) ? sum + v : sum;
        }, 0);

        // 3. Analisis Waktu Total (Untuk Grafik Utama)
        results.byMonth = this.analyzeByTime('monthly', dateHeader, salesHeader, 'sum');
        results.byMonthCount = this.analyzeByTime('monthly', dateHeader, salesHeader, 'count');
        results.byYear = this.analyzeByTime('yearly', dateHeader, salesHeader, 'sum');
        results.byYearCount = this.analyzeByTime('yearly', dateHeader, salesHeader, 'count');

        // 4. Agregasi Umum (Untuk Tabel Ringkasan)
        if (categoryHeader) {
            results.byCategory = this.groupAndSumBy(categoryHeader, salesHeader);
            results.byCategoryCount = this.groupAndCountBy(categoryHeader);
        }
        if (cashierHeader) {
            results.byCashier = this.groupAndSumBy(cashierHeader, salesHeader);
            results.byCashierCount = this.groupAndCountBy(cashierHeader);
        }
        if (itemHeader) {
            results.byItem = this.groupAndSumBy(itemHeader, salesHeader);
            results.byItemCount = this.groupAndCountBy(itemHeader);
        }

        // 5. [OPTIMASI] Inisialisasi Objek Hasil Detail
        // Buat struktur data untuk menampung hasil rinci SEBELUM looping.
        if (cashierHeader) {
            results.byCashierMonth = {}; results.byCashierYear = {};
            results.byCashierMonthCount = {}; results.byCashierYearCount = {};
            for (const kasir of Object.keys(results.byCashier)) {
                results.byCashierMonth[kasir] = {}; results.byCashierYear[kasir] = {};
                results.byCashierMonthCount[kasir] = {}; results.byCashierYearCount[kasir] = {};
            }
        }
        if (categoryHeader) {
            results.byCategoryMonth = {}; results.byCategoryYear = {};
            results.byCategoryMonthCount = {}; results.byCategoryYearCount = {};
            for (const kategori of Object.keys(results.byCategory)) {
                results.byCategoryMonth[kategori] = {}; results.byCategoryYear[kategori] = {};
                results.byCategoryMonthCount[kategori] = {}; results.byCategoryYearCount[kategori] = {};
            }
        }
        if (itemHeader) {
            results.byItemMonth = {}; results.byItemYear = {};
            results.byItemMonthCount = {}; results.byItemYearCount = {};
            for (const barang of Object.keys(results.byItem)) {
                results.byItemMonth[barang] = {}; results.byItemYear[barang] = {};
                results.byItemMonthCount[barang] = {}; results.byItemYearCount[barang] = {};
            }
        }

        // 6. [OPTIMASI] Looping Tunggal untuk SEMUA Analisis Detail
        // Loop seluruh data satu kali saja, dan distribusikan hasilnya
        // ke objek-objek yang sudah disiapkan di langkah 5.
        for (const row of this.data) {
            let dateVal = row[dateHeader];
            let date;
            if (typeof dateVal === 'number') {
                date = new Date(Date.UTC(1899, 11, 30 + dateVal));
            } else {
                date = new Date(dateVal);
            }

            const value = parseFloat(row[salesHeader]);
            if (isNaN(date.getTime()) || isNaN(value)) continue; // Skip baris tidak valid

            const yearKey = date.getUTCFullYear().toString();
            const monthKey = (date.getUTCMonth() + 1).toString().padStart(2, '0');
            const fullMonthKey = `${yearKey}-${monthKey}`;

            // Proses Kasir
            if (cashierHeader) {
                const kasir = row[cashierHeader];
                if (kasir && results.byCashierMonth[kasir]) {
                    results.byCashierMonth[kasir][fullMonthKey] = (results.byCashierMonth[kasir][fullMonthKey] || 0) + value;
                    results.byCashierYear[kasir][yearKey] = (results.byCashierYear[kasir][yearKey] || 0) + value;
                    results.byCashierMonthCount[kasir][fullMonthKey] = (results.byCashierMonthCount[kasir][fullMonthKey] || 0) + 1;
                    results.byCashierYearCount[kasir][yearKey] = (results.byCashierYearCount[kasir][yearKey] || 0) + 1;
                }
            }

            // Proses Kategori
            if (categoryHeader) {
                const kategori = row[categoryHeader];
                if (kategori && results.byCategoryMonth[kategori]) {
                    results.byCategoryMonth[kategori][fullMonthKey] = (results.byCategoryMonth[kategori][fullMonthKey] || 0) + value;
                    results.byCategoryYear[kategori][yearKey] = (results.byCategoryYear[kategori][yearKey] || 0) + value;
                    results.byCategoryMonthCount[kategori][fullMonthKey] = (results.byCategoryMonthCount[kategori][fullMonthKey] || 0) + 1;
                    results.byCategoryYearCount[kategori][yearKey] = (results.byCategoryYearCount[kategori][yearKey] || 0) + 1;
                }
            }

            // Proses Barang
            if (itemHeader) {
                const barang = row[itemHeader];
                if (barang && results.byItemMonth[barang]) {
                    results.byItemMonth[barang][fullMonthKey] = (results.byItemMonth[barang][fullMonthKey] || 0) + value;
                    results.byItemYear[barang][yearKey] = (results.byItemYear[barang][yearKey] || 0) + value;
                    results.byItemMonthCount[barang][fullMonthKey] = (results.byItemMonthCount[barang][fullMonthKey] || 0) + 1;
                    results.byItemYearCount[barang][yearKey] = (results.byItemYearCount[barang][yearKey] || 0) + 1;
                }
            }
        }

        // 7. [OPTIMASI] Urutkan Kunci Objek Hasil Detail
        // Fungsi helper untuk mengurutkan kunci (misal: 2024-01, 2024-02)
        const sortObject = (obj) => {
            if (!obj) return;
            for (const key in obj) {
                obj[key] = Object.fromEntries(Object.entries(obj[key]).sort());
            }
        };

        sortObject(results.byCashierMonth);
        sortObject(results.byCashierYear);
        sortObject(results.byCashierMonthCount);
        sortObject(results.byCashierYearCount);
        sortObject(results.byCategoryMonth);
        sortObject(results.byCategoryYear);
        sortObject(results.byCategoryMonthCount);
        sortObject(results.byCategoryYearCount);
        sortObject(results.byItemMonth);
        sortObject(results.byItemYear);
        sortObject(results.byItemMonthCount);
        sortObject(results.byItemYearCount);

        // 8. Kembalikan hasil akhir
        return results;
    }
}

// Ekspor kelas agar bisa digunakan oleh server.js
module.exports = DataAnalyzer;