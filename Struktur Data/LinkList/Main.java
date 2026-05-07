package LinkList;

public class Main {
    public static void main(String[] args) {
        Operasi rantai = new Operasi();
        System.out.println("Sisipkan Data Pada Linked List");
        rantai.sisip(5);
        rantai.tampil();
        rantai.sisip(9);
        rantai.tampil();
        rantai.sisip(26);
        rantai.tampil();
        System.out.println("Sisipkan Data Pada Linked List di Depan");
        rantai.sisip_depan(7);
        rantai.tampil();
        System.out.println("Sisipkan Data Pada Linked List di Tengah");
        rantai.sisip_tengah(13, 2);
        rantai.tampil();
        System.out.println("Hapus Data Pada Linked List");
        rantai.hapus(3);
        rantai.tampil();
    }
}