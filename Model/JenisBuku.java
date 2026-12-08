package Model;

public class JenisBuku {
    public static final String FMT = "| %-4s | %-25s | %-40s |%n";
    private int idJenis;
    private String namaJenis;
    private String keterangan;

    public JenisBuku(int idJenis, String namaJenis, String keterangan) {
        this.idJenis = idJenis;
        this.namaJenis = namaJenis;
        this.keterangan = keterangan;
    }

    public int getIdJenis() {
        return idJenis;
    }

    public void setIdJenis(int idJenis) {
        this.idJenis = idJenis;
    }

    public String getNamaJenis() {
        return namaJenis;
    }

    public void setNamaJenis(String namaJenis) {
        this.namaJenis = namaJenis;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    @Override
    public String toString() {
        return String.format(FMT, idJenis, namaJenis, keterangan);
    }
    
}
