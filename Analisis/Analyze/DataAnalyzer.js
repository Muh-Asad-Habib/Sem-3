class DataAnalyzer {
    constructor(data) {
        this.data = data;
    }

    /** Mencari header kolom yang cocok dari alias yang diberikan */
    findHeader(headers, aliases) {
        for (const header of headers) {
            if (aliases.includes(header.toLowerCase().trim())) return header;
        }
        return null;
    }

    /** Grouping data dan menjumlahkan value-nya */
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

    /** Grouping data dan menghitung jumlah transaksi */
    groupAndCountBy(groupKey) {
        const result = {};
        for (const row of this.data) {
            const group = row[groupKey];
            if (group) result[group] = (result[group] || 0) + 1;
        }
        return result;
    }

    /** Analisis Time-Series (Bulanan/Tahunan) */
    analyzeByTime(period, dateKey, sumKey, operation = 'sum') {
        const result = {};
        for (const row of this.data) {
            let dateVal = row[dateKey];
            let date = typeof dateVal === 'number'
                ? new Date(Date.UTC(1899, 11, 30 + dateVal)) // Excel Serial Date
                : new Date(dateVal);

            const value = parseFloat(row[sumKey]);
            if (isNaN(date.getTime()) || (operation === 'sum' && isNaN(value))) continue;

            const year = date.getUTCFullYear();
            const month = (date.getUTCMonth() + 1).toString().padStart(2, '0');
            const key = period === 'monthly' ? `${year}-${month}` : year.toString();

            if (operation === 'count') {
                result[key] = (result[key] || 0) + 1;
            } else {
                result[key] = (result[key] || 0) + value;
            }
        }
        return Object.fromEntries(Object.entries(result).sort());
    }

    /** Fungsi Utama: Menjalankan semua analisis */
    runAllAnalyses() {
        if (!this.data || this.data.length === 0) {
            throw new Error("File tidak berisi data atau format tidak terbaca.");
        }

        const headers = Object.keys(this.data[0]);
        const results = {};

        // 1. Mapping Header
        const salesHeader = this.findHeader(headers, ['harga', 'sales', 'total', 'price', 'total penjualan', 'nominal']);
        const dateHeader = this.findHeader(headers, ['tanggal', 'date', 'waktu transaksi', 'tgl']);
        const categoryHeader = this.findHeader(headers, ['kategori barang', 'kategori', 'jenis barang', 'category']);
        const cashierHeader = this.findHeader(headers, ['kasir', 'nama kasir', 'cashier']);
        const itemHeader = this.findHeader(headers, ['nama barang', 'produk', 'item name', 'item']);

        if (!salesHeader) throw new Error("Kolom 'Harga' atau 'Total Penjualan' tidak ditemukan.");
        if (!dateHeader) throw new Error("Kolom 'Tanggal' transaksi tidak ditemukan.");

        // 2. Analisis Global (Total & Tren)
        results.totalTransactions = this.data.length;
        results.totalSales = this.data.reduce((sum, row) => {
            const v = parseFloat(row[salesHeader]);
            return !isNaN(v) ? sum + v : sum;
        }, 0);

        results.byMonth = this.analyzeByTime('monthly', dateHeader, salesHeader, 'sum');
        results.byMonthCount = this.analyzeByTime('monthly', dateHeader, salesHeader, 'count');
        results.byYear = this.analyzeByTime('yearly', dateHeader, salesHeader, 'sum');
        results.byYearCount = this.analyzeByTime('yearly', dateHeader, salesHeader, 'count');

        // 3. Analisis Kategori/Kasir/Item (General)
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

        // 4. Analisis Detail (Deep Dive) - Single Loop Optimization
        // Inisialisasi struktur data
        const keysToCheck = [
            { header: cashierHeader, type: 'Cashier' },
            { header: categoryHeader, type: 'Category' },
            { header: itemHeader, type: 'Item' }
        ];

        keysToCheck.forEach(({ type }) => {
            results[`by${type}Month`] = {};
            results[`by${type}Year`] = {};
        });

        // Loop Data
        for (const row of this.data) {
            let dateVal = row[dateHeader];
            let date = typeof dateVal === 'number'
                ? new Date(Date.UTC(1899, 11, 30 + dateVal))
                : new Date(dateVal);

            const value = parseFloat(row[salesHeader]);
            if (isNaN(date.getTime()) || isNaN(value)) continue;

            const yearKey = date.getUTCFullYear().toString();
            const monthKey = `${yearKey}-${(date.getUTCMonth() + 1).toString().padStart(2, '0')}`;

            keysToCheck.forEach(({ header, type }) => {
                if (header) {
                    const group = row[header];
                    if (group) {
                        // Init object jika belum ada
                        if (!results[`by${type}Month`][group]) results[`by${type}Month`][group] = {};
                        if (!results[`by${type}Year`][group]) results[`by${type}Year`][group] = {};

                        // Add values
                        results[`by${type}Month`][group][monthKey] = (results[`by${type}Month`][group][monthKey] || 0) + value;
                        results[`by${type}Year`][group][yearKey] = (results[`by${type}Year`][group][yearKey] || 0) + value;
                    }
                }
            });
        }

        // Helper sorting object keys
        const sortNested = (obj) => {
            if(!obj) return;
            for(const k in obj) obj[k] = Object.fromEntries(Object.entries(obj[k]).sort());
        };

        keysToCheck.forEach(({ type }) => {
            sortNested(results[`by${type}Month`]);
            sortNested(results[`by${type}Year`]);
        });

        return results;
    }
}

module.exports = DataAnalyzer;