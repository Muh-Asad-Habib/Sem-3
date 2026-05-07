// --- Impor Modul ---
const express = require('express');
const path = require('path');
const multer = require('multer');       // Untuk menangani upload file
const xlsx = require('xlsx');         // Untuk membaca file Excel
const csv = require('csv-parser');    // Untuk membaca file CSV
const { Readable } = require('stream'); // Diperlukan untuk mengubah buffer file CSV menjadi stream
const DataAnalyzer = require('./DataAnalyzer'); // Impor logika analisis data

// --- Inisialisasi Server ---
const app = express();
const port = 3000;
const upload = multer({ storage: multer.memoryStorage() }); // Simpan file di memori

// --- Middleware ---
// Sajikan file statis (HTML, CSS, JS) dari direktori saat ini
app.use(express.static(__dirname));

// --- Rute Utama (Endpoint) ---

// 1. Rute GET: Sajikan halaman web utama
app.get('/', (req, res) => {
    res.sendFile(path.join(__dirname, 'index.html'));
});

// 2. Rute POST: Terima dan proses file yang diunggah
app.post('/api/upload', upload.single('fileUpload'), async (req, res) => {
    if (!req.file) {
        return res.status(400).json({ error: 'File tidak ditemukan.' });
    }

    try {
        let dataJson;
        const fileName = req.file.originalname.toLowerCase();
        const fileBuffer = req.file.buffer;

        // Proses berdasarkan ekstensi file
        if (fileName.endsWith('.xlsx') || fileName.endsWith('.xls')) {
            // Proses file Excel
            const workbook = xlsx.read(fileBuffer, { type: 'buffer', cellDates: true });
            const sheetName = workbook.SheetNames[0];
            dataJson = xlsx.utils.sheet_to_json(workbook.Sheets[sheetName]);

        } else if (fileName.endsWith('.csv')) {
            // Proses file CSV
            dataJson = await new Promise((resolve, reject) => {
                const results = [];
                const stream = Readable.from(fileBuffer); // Buat stream dari buffer

                stream
                    .pipe(csv({
                        separator: ';', // Sesuaikan pemisah jika perlu (misal: ',')
                        mapHeaders: ({ header }) => header.trim(),
                        mapValues: ({ value }) => value.trim()
                    }))
                    .on('data', (data) => results.push(data))
                    .on('end', () => resolve(results))
                    .on('error', (error) => reject(error));
            });
        } else {
            throw new Error("Format file tidak didukung.");
        }

        // Panggil Analisis Data
        const analyzer = new DataAnalyzer(dataJson);
        const hasilSemuaAnalisis = analyzer.runAllAnalyses();

        // Kirim hasil kembali ke klien (browser)
        res.json({
            fileName: req.file.originalname,
            ...hasilSemuaAnalisis
        });

    } catch (error) {
        console.error(error);
        res.status(500).json({ error: error.message || 'Gagal memproses file.' });
    }
});

// --- Jalankan Server ---
app.listen(port, () => {
    console.log(`🚀 Server berjalan di http://localhost:${port}`);
});