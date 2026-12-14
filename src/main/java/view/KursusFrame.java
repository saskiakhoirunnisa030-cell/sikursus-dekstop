package view;

public class KursusFrame extends CrudFrame {
    public KursusFrame() {
        super("Master Kursus", "kursus", "id_kursus",
                new Kolom("kode_kursus", "Kode"),
                new Kolom("nama_kursus", "Nama Kursus"),
                new Kolom("level", "Level").pilihan("BASIC", "INTERMEDIATE", "ADVANCED"),
                new Kolom("biaya", "Biaya").tipe("angka"));
    }
}
