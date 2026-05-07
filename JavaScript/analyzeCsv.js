const fs = require('fs');

const csvFile = 'transaksi.csv';

// STRUKTUR DATA
const salesByCategory = {};
let totalSales = 0;

let fileContent;
try {
    fileContent = fs.readFileSync(csvFile, 'utf-8');
} catch (err) {
    console.error('Error saat membaca file:', err.message);
    return;
}

// Ubah string raksasa itu menjadi array per baris
const allLines = fileContent.split('\n');

// PERULANGAN INTI
// Kita sekarang melakukan loop pada array 'allLines' yang ada di memori.
// Lewati header dengan .slice(1)
for (const line of allLines.slice(1)) {
    // Lewati baris kosong yang mungkin ada di akhir file
    if (!line) continue;

    const data = line.split(';');

    if (data.length >= 3) {
        const category = data[1].trim();
        const price = parseFloat(data[2].trim());

        if (!isNaN(price)) {
            totalSales += price;
            salesByCategory[category] = (salesByCategory[category] || 0) + price;
        }
    }
}

// Cetak hasilnya
console.log('Hasil Analisis Transaksi');
console.log('---------------------------------');
console.log(`Total Penjualan Keseluruhan: ${formatRupiah(totalSales)}`);
console.log('---------------------------------');
console.log('Total Per Kategori:');

for (const category in salesByCategory) {
    console.log(`- ${category}: ${formatRupiah(salesByCategory[category])}`);
}

// Fungsi format mata uang
function formatRupiah(number) {
    return new Intl.NumberFormat('id-ID', {
        style: 'currency',
        currency: 'IDR',
        minimumFractionDigits: 2
    }).format(number);
}