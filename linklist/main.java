public class main {
    public static void main(String args[]) {
        operasi rantai = new operasi();
        rantai.tambah_depan(8);
        rantai.tambah_belakang(2);
        rantai.tambah_depan(3);
        rantai.tambah_belakang(1);
        rantai.tambah_tengah(4, 9);
        rantai.tampil();
    }
}