// generate-transaksi.js
const fs = require('fs');
const categories = ['Elektronik', 'Pakaian', 'Makanan', 'Perabotan', 'Olahraga', 'Kecantikan'];

let csv = 'ID;Kategori;Harga;Tanggal\n';

for (let i = 1; i <= 10000; i++) {
    const category = categories[Math.floor(Math.random() * categories.length)];
    const price = Math.floor(Math.random() * 3000000) + 20000;
    const date = new Date(2025, Math.floor(Math.random() * 9), Math.floor(Math.random() * 28) + 1)
        .toISOString()
        .slice(0, 10);
    csv += `${i};${category};${price};${date}\n`;
}

fs.writeFileSync('transaksiTes.csv', csv);
console.log('✅ File transaksiTes.csv berhasil dibuat dengan 10.000 baris data.');