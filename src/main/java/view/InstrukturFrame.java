package view;

public class InstrukturFrame extends CrudFrame {
    public InstrukturFrame() {
        super("Master Instruktur", "instruktur", "id_instruktur",
                new Kolom("nama", "Nama"),
                new Kolom("jenis_kelamin", "Jenis Kelamin (L/P)").pilihan("L", "P"),
                new Kolom("keahlian", "Bidang Keahlian"),
                new Kolom("no_hp", "No. HP").opsional(),
                new Kolom("email", "Email").opsional(),
                new Kolom("status", "Status").pilihan("Aktif", "Tidak Aktif"),
                new Kolom("catatan", "Catatan").tipe("area").opsional());
    }
}
