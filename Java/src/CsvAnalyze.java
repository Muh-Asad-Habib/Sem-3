import java.nio.file.Files;
import java.nio.file.Paths;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CsvAnalyze {

    public static void main(String[] args) {
        String csvFile = "transaksi.csv";

        // STRUKTUR DATA (HashMap)
        Map<String, Double> salesByCategory = new HashMap<>();
        double totalSales = 0.0;


        List<String> allLines = new ArrayList<>();
        try {
            allLines = Files.readAllLines(Paths.get(csvFile));
        } catch (IOException e) {
            System.err.println("Error saat membaca file: " + e.getMessage());
            return;
        }

        // PERULANGAN INTI
        // Kita sekarang melakukan loop pada List yang ada di memori, bukan pada file.
        // Lewati header (baris pertama, index 0) dengan memulai loop dari i = 1
        for (int i = 1; i < allLines.size(); i++) {
            String line = allLines.get(i);
            String[] data = line.split(";");

            if (data.length >= 3) {
                try {
                    String category = data[1].trim();
                    double price = Double.parseDouble(data[2].trim());

                    totalSales += price;
                    salesByCategory.put(category, salesByCategory.getOrDefault(category, 0.0) + price);

                } catch (NumberFormatException e) {
                    System.err.println("Format angka salah di baris: " + line);
                }
            }
        }

        // Cetak hasilnya
        System.out.println("Hasil Analisis Transaksi");
        System.out.println("---------------------------------");
        System.out.printf("Total Penjualan Keseluruhan: Rp %,.2f\n", totalSales);
        System.out.println("---------------------------------");
        System.out.println("Total Per Kategori:");

        for (Map.Entry<String, Double> entry : salesByCategory.entrySet()) {
            System.out.printf("- %s: Rp %,.2f\n", entry.getKey(), entry.getValue());
        }
    }
}