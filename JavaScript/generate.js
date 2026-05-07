// Panggil modul 'fs' (File System) bawaan Node.js untuk menangani file.
const fs = require('fs');

// --- Pengaturan Data ---
const NAMA_FILE_OUTPUT = 'transaksi_10000.csv';
const JUMLAH_BARIS = 10000;

// Daftar data untuk menghasilkan data yang lebih bervariasi
const ITEM_KATEGORI = {
    'Elektronik': ['TV LED 32 inch', 'Kulkas 2 Pintu', 'Mesin Cuci', 'AC 1 PK', 'Laptop Core i5', 'Smartphone', 'Headphone Bluetooth'],
    'Pakaian': ['Kemeja Lengan Panjang', 'Kaos Polos', 'Celana Jeans', 'Gaun Wanita', 'Jaket Bomber', 'Pakaian Anak'],
    'Makanan & Minuman': ['Beras 5kg', 'Minyak Goreng 2L', 'Gula Pasir 1kg', 'Kopi Sachet', 'Teh Celup', 'Susu UHT 1L', 'Mie Instan Dus'],
    'Kebutuhan Rumah Tangga': ['Deterjen 1kg', 'Sabun Mandi Cair', 'Shampoo', 'Pasta Gigi', 'Pembersih Lantai', 'Tissue Wajah'],
    'Olahraga': ['Sepatu Lari', 'Raket Badminton', 'Bola Basket', 'Matras Yoga', 'Dumbbell 2kg']
};
const NAMA_KASIR = ['Andi', 'Budi', 'Citra', 'Dewi', 'Eka', 'Fajar'];

// Mengambil daftar semua nama kategori
const daftarKategori = Object.keys(ITEM_KATEGORI);

// --- Fungsi untuk Menghasilkan Data Acak ---

// Fungsi untuk mendapatkan tanggal acak sepanjang tahun 2025
function getRandomDate() {
    const start = new Date(2025, 0, 1); // 1 Januari 2025
    const end = new Date(2025, 11, 31); // 31 Desember 2025
    const randomDate = new Date(start.getTime() + Math.random() * (end.getTime() - start.getTime()));
    return randomDate.toISOString().slice(0, 10); // Format YYYY-MM-DD
}

// --- Proses Utama ---

// Siapkan header untuk file CSV
let csvContent = 'ID;Tanggal;Harga;Nama Barang;Kategori Barang;Kasir\n';

// Lakukan perulangan untuk membuat setiap baris data
for (let i = 1; i <= JUMLAH_BARIS; i++) {
    // 1. Pilih Kategori & Nama Barang secara acak
    const kategori = daftarKategori[Math.floor(Math.random() * daftarKategori.length)];
    const daftarBarang = ITEM_KATEGORI[kategori];
    const namaBarang = daftarBarang[Math.floor(Math.random() * daftarBarang.length)];

    // 2. Hasilkan Harga acak (antara 20,000 - 3,000,000)
    const harga = Math.floor(Math.random() * 2980001) + 20000;

    // 3. Dapatkan Tanggal acak
    const tanggal = getRandomDate();

    // 4. Pilih Nama Kasir secara acak
    const kasir = NAMA_KASIR[Math.floor(Math.random() * NAMA_KASIR.length)];

    // 5. Gabungkan semua data menjadi satu baris CSV
    csvContent += `${i};${tanggal};${harga};"${namaBarang}";${kategori};${kasir}\n`;
}

// Tulis semua konten ke dalam file
try {
    fs.writeFileSync(NAMA_FILE_OUTPUT, csvContent, 'utf-8');
    console.log(`✅ File '${NAMA_FILE_OUTPUT}' berhasil dibuat dengan ${JUMLAH_BARIS} baris data.`);
} catch (err) {
    console.error(`❌ Gagal menulis file: ${err}`);
}