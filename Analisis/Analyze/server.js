const express = require('express');
const path = require('path');
const multer = require('multer');
const xlsx = require('xlsx');
const csv = require('csv-parser');
const { Readable } = require('stream');
const DataAnalyzer = require('./DataAnalyzer');

const app = express();
const port = process.env.PORT || 3000;

// Konfigurasi Multer (In-Memory Storage)
const upload = multer({ storage: multer.memoryStorage() });

// Middleware Static Files
app.use(express.static(__dirname));

// Route: Homepage
app.get('/', (req, res) => {
    res.sendFile(path.join(__dirname, 'home.html'));
});

// Route: API Upload & Process
app.post('/api/upload', upload.single('fileUpload'), async (req, res) => {
    if (!req.file) {
        return res.status(400).json({ error: 'File tidak ditemukan.' });
    }

    try {
        const originalName = req.file.originalname || 'unknown';
        const buffer = req.file.buffer;
        const nameLower = originalName.toLowerCase();

        let dataJson;

        // Parsing Data (Excel atau CSV)
        if (nameLower.endsWith('.xlsx') || nameLower.endsWith('.xls')) {
            const workbook = xlsx.read(buffer, { type: 'buffer', cellDates: true });
            const sheetName = workbook.SheetNames[0];
            dataJson = xlsx.utils.sheet_to_json(workbook.Sheets[sheetName], { defval: null });

        } else if (nameLower.endsWith('.csv')) {
            dataJson = await new Promise((resolve, reject) => {
                const results = [];
                const stream = Readable.from(buffer);
                stream.pipe(csv({
                    mapHeaders: ({ header }) => header.trim(),
                    mapValues: ({ value }) => (value ? value.trim() : value)
                }))
                    .on('data', (data) => results.push(data))
                    .on('end', () => resolve(results))
                    .on('error', (err) => reject(err));
            });

        } else {
            return res.status(400).json({ error: 'Format file tidak didukung. Gunakan .xlsx atau .csv' });
        }

        // Jalankan Analisis
        const analyzer = new DataAnalyzer(dataJson);
        let hasil = analyzer.runAllAnalyses();

        // Handle jika function bersifat async di masa depan
        if (hasil && typeof hasil.then === 'function') hasil = await hasil;

        // Kirim Respons Sukses
        return res.json({
            fileName: originalName,
            ...hasil
        });

    } catch (err) {
        console.error(err);
        return res.status(500).json({ error: err.message || 'Gagal memproses file.' });
    }
});

// Start Server
app.listen(port, () => {
    console.log(`🚀 Server berjalan di http://localhost:${port}`);
});