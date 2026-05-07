// server.js
const express = require('express');
const path = require('path');
const multer = require('multer');

const app = express();
const port = 3001;

// Konfigurasi Multer untuk menyimpan file di memori, bukan di disk.
// Ini lebih cepat untuk file yang tidak perlu disimpan permanen.
const upload = multer({ storage: multer.memoryStorage() });

// Analisis menggunakan 'for...of' loop
function analisisDenganForLoop(csvString) {
    const hasil = { salesByCategory: {}, totalSales: 0 };
    const semuaBaris = csvString.split('\n'); // Pecah teks menjadi array per baris

    // 'for...of' sangat ideal untuk mengulang setiap item dalam sebuah array.
    // Kita lewati baris header dengan .slice(1)
    for (const baris of semuaBaris.slice(1)) {
        if (!baris) continue; // Lewati baris kosong
        const data = baris.split(';');
        if (data.length < 3) continue;

        const kategori = data[1].trim();
        const harga = parseFloat(data[2].trim());

        if (!isNaN(harga)) {
            hasil.totalSales += harga;
            hasil.salesByCategory[kategori] = (hasil.salesByCategory[kategori] || 0) + harga;
        }
    }
    return hasil;
}

// Analisis menggunakan 'while' loop
function analisisDenganWhileLoop(csvString) {
    const hasil = { salesByCategory: {}, totalSales: 0 };
    const semuaBaris = csvString.split('\n');

    let i = 1; // Mulai dari indeks 1 untuk melewati header
    while (i < semuaBaris.length) {
        const baris = semuaBaris[i];

        if (baris) { // Hanya proses jika baris tidak kosong
            const data = baris.split(';');
            if (data.length >= 3) {
                const kategori = data[1].trim();
                const harga = parseFloat(data[2].trim());

                if (!isNaN(harga)) {
                    hasil.totalSales += harga;
                    hasil.salesByCategory[kategori] = (hasil.salesByCategory[kategori] || 0) + harga;
                }
            }
        }
        i++; // PENTING! Jangan lupa increment counter agar loop tidak berjalan selamanya.
    }
    return hasil;
}

// Analisis menggunakan 'do-while' loop---
function analisisDenganDoWhileLoop(csvString) {
    const hasil = { salesByCategory: {}, totalSales: 0 };
    const semuaBaris = csvString.split('\n');

    // Cek dulu apakah ada data selain header
    if (semuaBaris.length <= 1) {
        return hasil; // Kembalikan hasil kosong jika tidak ada data
    }

    let i = 1; // Mulai dari indeks 1
    do {
        const baris = semuaBaris[i];

        if (baris) {
            const data = baris.split(';');
            if (data.length >= 3) {
                const kategori = data[1].trim();
                const harga = parseFloat(data[2].trim());

                if (!isNaN(harga)) {
                    hasil.totalSales += harga;
                    hasil.salesByCategory[kategori] = (hasil.salesByCategory[kategori] || 0) + harga;
                }
            }
        }
        i++;
    } while (i < semuaBaris.length); // Kondisi diperiksa di akhir

    return hasil;
}

// Endpoint utama untuk menyajikan halaman web (frontend)
app.get('/', (req, res) => {
    res.sendFile(path.join(__dirname, 'index.html'));
});

// Endpoint untuk menerima file upload
// 'upload.single('fileCsv')' -> 'fileCsv' harus sama dengan nama field di form HTML
app.post('/api/upload', upload.single('fileCsv'), (req, res) => {
    // Jika tidak ada file yang diunggah, kirim error
    if (!req.file) {
        return res.status(400).json({ error: 'File tidak ditemukan.' });
    }

    // Ubah file dari buffer (data biner) menjadi string
    const kontenFile = req.file.buffer.toString('utf-8');

    // Di sini kita akan menggunakan fungsi dengan 'for' loop sebagai metode utama.
    // Anda bisa menggantinya dengan analisisDenganWhileLoop() atau analisisDenganDoWhileLoop() untuk mencoba yang lain.
    const hasilAnalisis = analisisDenganForLoop(kontenFile);
    // const hasilAnalisis = analisisDenganWhileLoop(kontenFile); // Coba ganti ke ini
    // const hasilAnalisis = analisisDenganDoWhileLoop(kontenFile); // Atau ini

    // Kirim hasil analisis kembali ke browser
    res.json({
        fileName: req.file.originalname,
        ...hasilAnalisis // Gabungkan hasil analisis ke dalam response JSON
    });
});

app.listen(port, () => {
    console.log(`🚀 Server berjalan di http://localhost:${port}`);
});