package ClassAndObject.TV;
import java.util.Random;

public class ClassTV {
    int nilai_suara, nilai_terang;

    public void menu()
    {
        System.out.println("Menu Utama :");
        System.out.println("-----------------------");
        System.out.println("1. Ganti Channel");
        System.out.println("2. Tambah Suara");
        System.out.println("3. Kurang Suara");
        System.out.println("4. Tambah Kecerahan");
        System.out.println("5. Kurang Kecerahan");
        System.out.println("6. Lihat Daftar Channel");
        System.out.println("7. Input Source (HDMI/AV)");
        System.out.println("8. Ratio Gambar");
        System.out.println("9. Setting Nomor Channel Random");
    }

    public void ganti_channel(int c)
    {
        int channel = c;
        if (channel == 1)
            System.out.println("Channel Anda berganti ke TVRI");
        else if (channel == 2)
            System.out.println("Channel Anda berganti ke MnC/TPI");
        else if (channel == 3)
            System.out.println("Channel Anda berganti ke Indosiar");
        else if (channel == 4)
            System.out.println("Channel Anda berganti ke RCTI");
        else if (channel == 5)
            System.out.println("Channel Anda berganti ke SCTV");
        else if (channel == 6)
            System.out.println("Channel Anda berganti ke ANTV");
        else
            System.out.println("Channel Tidak Terdaftar");
    }

    public void tambah_suara(int s)
    {
        int suara = s;
        nilai_suara = nilai_suara+suara;
        if (nilai_suara>=100)
        {
            System.out.println("Suara Yang Ditambahkan Terlalu Keras");
        }
        else
        {
            System.out.println("Suara Sekarang bertambah "+suara+" sehingga menjadi "+nilai_suara);
        }
    }

    public void kurang_suara(int s)
    {
        int suara = s;
        nilai_suara = nilai_suara-suara;
        if(nilai_suara<=0)
        {
            System.out.println("Suara Terlalu Kecil");
        }
        else
        {
            System.out.println("Suara Sekarang berkurang "+suara+" sehingga menjadi "+nilai_suara);
        }
    }

    public void tambah_terang(int t)
    {
        int terang = t;
        nilai_terang = nilai_terang +terang ;
        if (nilai_terang >=100)
        {
            System.out.println("Gambar Terlalu Terang");
        }
        else
        {
            System.out.println("Gambar Sekarang bertambah Terang "+terang+" sehingga menjadi "+nilai_terang);
        }
    }

    public void kurang_terang(int t)
    {
        int terang = t;
        nilai_terang = nilai_terang-terang;
        if (nilai_terang<=0)
        {
            System.out.println("Gambar Terlalu Gelap");
        }
        else
        {
            System.out.println("Terang Sekarang berkurang "+terang+" sehingga menjadi "+nilai_terang);
        }
    }

    public void tampil_daftar_channel()
    {
        System.out.println("--- Daftar Channel TV ---");
        System.out.println("1. TVRI");
        System.out.println("2. MnC/TPI");
        System.out.println("3. Indosiar");
        System.out.println("4. RCTI");
        System.out.println("5. SCTV");
        System.out.println("6. ANTV");
    }

    public void ganti_input_source(int i)
    {
        if (i == 1)
            System.out.println("Input Source: TV Mode");
        else if (i == 2)
            System.out.println("Input Source: HDMI 1");
        else if (i == 3)
            System.out.println("Input Source: HDMI 2");
        else if (i == 4)
            System.out.println("Input Source: AV (Audio Video)");
        else
            System.out.println("Pilihan Input Source Salah");
    }

    public void ganti_ratio(int r)
    {
        if (r == 1)
            System.out.println("Ratio Gambar: 16:9 (Widescreen)");
        else if (r == 2)
            System.out.println("Ratio Gambar: 4:3 (Standard)");
        else if (r == 3)
            System.out.println("Ratio Gambar: Zoom Fit");
        else
            System.out.println("Pilihan Ratio Gambar Salah");
    }

    public void setting_channel_random()
    {
        Random acak = new Random();
        System.out.println("Mengacak nomor channel...");

        int nomor_acak = acak.nextInt(6) + 1;

        System.out.println("Nomor didapatkan: " + nomor_acak);
        ganti_channel(nomor_acak);
    }
}