public class operasi {
    node kepala;

    public void tambah_depan(int data) {
        node nodebaru = new node();
        nodebaru.data = data;
        nodebaru.next = null;

        if (kepala == null) {
            kepala = nodebaru;
        } else {
            nodebaru.next = kepala;
            kepala = nodebaru;
        }
    }

    public void tambah_belakang(int data) {
        node nodebaru = new node();
        nodebaru.data = data;
        nodebaru.next = null;

        if (kepala == null) {
            kepala = nodebaru;
        } else {
            node nodebantuan = kepala;
            while (nodebantuan.next != null) {
                nodebantuan = nodebantuan.next;
            }
            nodebantuan.next = nodebaru;
        }
    }

    public void tambah_tengah(int posisi, int data) {
        node nodebaru = new node();
        nodebaru.data = data;
        nodebaru.next = null;

        if (posisi == 0) {
            tambah_depan(data);
        } else {
            node nodebantuan = kepala;
            for (int i = 0; i < posisi - 1; i++) {
                nodebantuan = nodebantuan.next;
            }
            nodebaru.next = nodebantuan.next;
            nodebantuan.next = nodebaru;
        }
    }

    public void tampil() {
        node nodebantuan = kepala;
        while (nodebantuan != null) {
            System.out.print(nodebantuan.data + " ");
            nodebantuan = nodebantuan.next;
        }
        System.out.println();
    }
}