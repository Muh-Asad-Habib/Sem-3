const fs = require('fs');
const csv = require('csv-parser');

// === Konfigurasi ===
const csvFile = 'transaksiTes.csv';

// === Struktur Data ===
const salesByCategory = {};
const countByCategory = {};
const salesByMonth = {};
let totalSales = 0;
let totalTransactions = 0;

// === Fungsi bantu ===
function formatRupiah(number) {
    return new Intl.NumberFormat('id-ID', {
        style: 'currency',
        currency: 'IDR',
        minimumFractionDigits: 2
    }).format(number);
}

function getMonthName(dateStr) {
    const monthNames = [
        'Januari', 'Februari', 'Maret', 'April', 'Mei', 'Juni',
        'Juli', 'Agustus', 'September', 'Oktober', 'November', 'Desember'
    ];
    const d = new Date(dateStr);
    return monthNames[d.getMonth()] + ' ' + d.getFullYear();
}

// === Streaming baca CSV (skalabel untuk file besar) ===
fs.createReadStream(csvFile)
    .pipe(csv({ separator: ';' }))
    .on('data', (row) => {
        try {
            const category = (row['Kategori'] || row['Category'] || 'Tidak Diketahui').trim();
            const price = parseFloat(row['Harga'] || row['Price'] || '0');
            const date = row['Tanggal'] || row['Date'];

            if (!isNaN(price)) {
                totalSales += price;
                totalTransactions++;

                // Total per kategori
                salesByCategory[category] = (salesByCategory[category] || 0) + price;
                countByCategory[category] = (countByCategory[category] || 0) + 1;

                // Total per bulan
                if (date) {
                    const monthKey = getMonthName(date);
                    salesByMonth[monthKey] = (salesByMonth[monthKey] || 0) + price;
                }
            }
        } catch (err) {
            console.error('❌ Error parsing row:', err.message);
        }
    })
    .on('end', () => {
        console.log('======================================');
        console.log('📊 HASIL ANALISIS TRANSAKSI');
        console.log('======================================');
        console.log(`Total Transaksi: ${totalTransactions}`);
        console.log(`Total Penjualan Keseluruhan: ${formatRupiah(totalSales)}\n`);

        console.log('💸 Total & Rata-rata Penjualan per Kategori:');
        for (const cat in salesByCategory) {
            const avg = salesByCategory[cat] / countByCategory[cat];
            console.log(`- ${cat}: ${formatRupiah(salesByCategory[cat])} (${countByCategory[cat]} transaksi, rata-rata ${formatRupiah(avg)})`);
        }

        // Kategori dengan penjualan tertinggi
        const topCategory = Object.entries(salesByCategory)
            .sort((a, b) => b[1] - a[1])[0];
        console.log(`\n🏆 Kategori Penjualan Tertinggi: ${topCategory[0]} (${formatRupiah(topCategory[1])})`);

        // Penjualan per bulan
        console.log('\n📅 Total Penjualan per Bulan:');
        for (const month in salesByMonth) {
            console.log(`- ${month}: ${formatRupiah(salesByMonth[month])}`);
        }

        console.log('======================================');
    })
    .on('error', (err) => {
        console.error('❌ Gagal membaca file CSV:', err.message);
    });
