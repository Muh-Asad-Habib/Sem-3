package ClassAndObject.BagunDatar;

public class ClassOperasiBangunDatar {
    double nilai1, luas, nilai2, volume, nilai3;
    String nama;

    public void luas_persegi(double n) {
        nama = "Persegi";
        nilai1 = n;
        luas = nilai1 * nilai1;
        volume = 0;
    }

    public void luas_sgtiga(double a, double t) {
        nama = "Segitiga";
        nilai1 = a;
        nilai2 = t;
        luas = 0.5 * nilai1 * nilai2;
        volume = 0;
    }

    public void persegi_panjang(double p, double l) {
        nama = "Persegi Panjang";
        nilai1 = p;
        nilai2 = l;
        luas = nilai1 * nilai2;
        volume = 0;
    }

    public void lingkaran(double jari) {
        nama = "Lingkaran";
        nilai1 = jari;
        luas = 3.14 * nilai1 * nilai1;
        volume = 0;
    }

    public void kubus(double k) {
        nama = "Kubus";
        nilai1 = k;
        luas = 6 * (nilai1 * nilai1);
        volume = nilai1 * nilai1 * nilai1;
    }

    public void balok(double p, double l, double t) {
        nama = "Balok";
        nilai1 = p;
        nilai2 = l;
        nilai3 = t;
        luas = 2 * ((nilai1 * nilai2) + (nilai1 * nilai3) + (nilai2 * nilai3));
        volume = nilai1 * nilai2 * nilai3;
    }

    public void tabung(double r, double t) {
        nama = "Tabung";
        nilai1 = r;
        nilai2 = t;
        luas = 2 * 3.14 * nilai1 * (nilai1 + nilai2);
        volume = 3.14 * (nilai1 * nilai1) * nilai2;
    }

    public void limas_persegi(double a, double t) {
        nama = "Limas Persegi";
        nilai1 = a;
        nilai2 = t;
        double miring = Math.sqrt((0.5 * nilai1 * 0.5 * nilai1) + (nilai2 * nilai2));

        luas = (nilai1 * nilai1) + (4 * (0.5 * nilai1 * miring));
        volume = (1.0/3.0) * (nilai1 * nilai1) * nilai2;
    }

    public void kerucut(double r, double t) {
        nama = "Kerucut";
        nilai1 = r;
        nilai2 = t;
        double s = Math.sqrt((nilai1 * nilai1) + (nilai2 * nilai2));

        luas = 3.14 * nilai1 * (nilai1 + s);
        volume = (1.0/3.0) * 3.14 * (nilai1 * nilai1) * nilai2;
    }

    public void tampil() {
        System.out.println("=========================");
        System.out.println(nama);
        System.out.println("Luas adalah " + luas);
        System.out.println("Volume adalah " + volume);
    }
}