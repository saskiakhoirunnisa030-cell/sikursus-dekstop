package view;

public class KelasFrame extends CrudFrame {
    public KelasFrame() {
        super("Master Kelas", "kelas", "id_kelas",
                new Kolom("id_kursus", "Kursus").relasi("SELECT id_kursus, nama_kursus FROM kursus"),
                new Kolom("id_instruktur", "Instruktur").relasi("SELECT id_instruktur, nama FROM instruktur"),
                new Kolom("nama_kelas", "Nama Kelas"),
                new Kolom("tanggal_mulai", "Tanggal Mulai").tipe("tanggal"),
                new Kolom("kapasitas", "Kapasitas").tipe("bulat"));
    }
}
