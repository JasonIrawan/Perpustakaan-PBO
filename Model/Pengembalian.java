import java.util.Date;

public class Pengembalian {

    // Data Pengembalian
    private int idPengembalian;
    private Date tanggalKembali;
    private int keterlambatan;
    private int idPeminjaman;

    // Constructor
    public Pengembalian(int idPengembalian, Date tanggalKembali,
                        int keterlambatan, int idPeminjaman) {

        this.idPengembalian = idPengembalian;
        this.tanggalKembali = tanggalKembali;
        this.keterlambatan = keterlambatan;
        this.idPeminjaman = idPeminjaman;
    }

    public int hitungDenda() {
    if (keterlambatan > 3) {
        return 1000;
    }
    return 0;
}

    // Getter
    public int getIdPengembalian() {
        return idPengembalian;
    }

    public Date getTanggalKembali() {
        return tanggalKembali;
    }

    public int getKeterlambatan() {
        return keterlambatan;
    }

    public int getIdPeminjaman() {
        return idPeminjaman;
    }

    // Setter
    public void setKeterlambatan(int keterlambatan) {
        this.keterlambatan = keterlambatan;
    }

    @Override
    public String toString() {
        return "ID Pengembalian : " + idPengembalian +
               "\nTanggal Kembali : " + tanggalKembali +
               "\nKeterlambatan : " + keterlambatan + " hari" +
               "\nID Peminjaman : " + idPeminjaman;
    }
}
