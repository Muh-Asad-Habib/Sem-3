package ClassAndObject.BagunDatar;

public class ClassUtama {

    public static void main(String[] args) {
        ClassOperasiBangunDatar h_luas = new ClassOperasiBangunDatar();

        h_luas.luas_persegi(5);
        h_luas.tampil();
        h_luas.persegi_panjang(6, 3);
        h_luas.tampil();
        h_luas.luas_sgtiga(4, 7);
        h_luas.tampil();
        h_luas.lingkaran(8);
        h_luas.tampil();
        h_luas.kubus(8);
        h_luas.tampil();
        h_luas.balok(7, 4, 3);
        h_luas.tampil();
        h_luas.tabung(15, 20);
        h_luas.tampil();
        h_luas.limas_persegi(5, 7);
        h_luas.tampil();
        h_luas.kerucut(5, 15);
        h_luas.tampil();
    }
}