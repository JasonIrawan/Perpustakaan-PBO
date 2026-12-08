import java.sql.SQLException;
import java.util.Scanner;

/** Pembantu input dan pesan error: validasi, konfirmasi y/n, dan pesan database yang ramah.
 *  Semua method static, jadi dipakai langsung: Input.teksWajib(...), Input.konfirmasi(...), dst. */
public class Input {

    // =======================[ Teks ]=======================

    /** Minta teks sampai tidak kosong. Mengembalikan null jika pengguna mengetik "batal". */
    public static String teksWajib(Scanner in, String label) {
        while (true) {
            System.out.print(label);
            String s = in.nextLine().trim();
            if (s.equalsIgnoreCase("batal")) return null;
            if (!s.isEmpty()) return s;
            System.out.println("  Isian tidak boleh kosong. (ketik 'batal' untuk membatalkan)");
        }
    }

    /** Untuk menu ubah: Enter saja = pertahankan nilai lama. */
    public static String teksOpsional(Scanner in, String label, String nilaiLama) {
        System.out.print(label + " [" + nilaiLama + "]: ");
        String s = in.nextLine().trim();
        return s.isEmpty() ? nilaiLama : s;
    }

    // =======================[ Angka ]=======================

    /** Minta angka bulat dalam rentang min..max. Mengembalikan null jika pengguna mengetik "batal". */
    public static Integer angka(Scanner in, String label, int min, int max) {
        while (true) {
            System.out.print(label);
            String s = in.nextLine().trim();
            if (s.equalsIgnoreCase("batal")) return null;
            try {
                int n = Integer.parseInt(s);
                if (n >= min && n <= max) return n;
                if (max == Integer.MAX_VALUE) {
                    System.out.println("  Angka minimal " + min + ".");
                } else {
                    System.out.println("  Angka harus antara " + min + " dan " + max + ".");
                }
            } catch (NumberFormatException e) {
                System.out.println("  Masukkan angka yang valid. (ketik 'batal' untuk membatalkan)");
            }
        }
    }

    /** Untuk menu ubah: Enter saja = pertahankan nilai lama. */
    public static int angkaOpsional(Scanner in, String label, int nilaiLama, int min, int max) {
        while (true) {
            System.out.print(label + " [" + nilaiLama + "]: ");
            String s = in.nextLine().trim();
            if (s.isEmpty()) return nilaiLama;
            try {
                int n = Integer.parseInt(s);
                if (n >= min && n <= max) return n;
                System.out.println("  Angka di luar rentang yang diizinkan.");
            } catch (NumberFormatException e) {
                System.out.println("  Masukkan angka yang valid.");
            }
        }
    }

    // =======================[ Konfirmasi ]=======================

    /** Tanya y/n; mengulang sampai jawabannya jelas. Dipakai sebelum menghapus data. */
    public static boolean konfirmasi(Scanner in, String pertanyaan) {
        while (true) {
            System.out.print(pertanyaan + " (y/n): ");
            String s = in.nextLine().trim().toLowerCase();
            if (s.equals("y") || s.equals("ya")) return true;
            if (s.equals("n") || s.equals("t") || s.equals("tidak")) return false;
            System.out.println("  Jawab dengan y atau n.");
        }
    }

    // =======================[ Pesan error ]=======================

    /** Mengubah SQLException menjadi kalimat yang dimengerti pengguna. */
    public static String pesanError(SQLException ex) {
        String state = ex.getSQLState() == null ? "" : ex.getSQLState();
        String msg = ex.getMessage() == null ? "" : ex.getMessage();

        if (state.equals("23503")) {   // foreign key
            if (msg.contains("update or delete")) {
                return "Data tidak bisa dihapus karena masih dipakai data lain "
                        + "(mis. buku yang pernah dipinjam atau mahasiswa yang punya riwayat).";
            }
            return "Data yang dirujuk tidak ditemukan (periksa ID jenis, buku, atau mahasiswa).";
        }
        if (state.equals("23505")) {
            return "Data sudah ada: nilai yang harus unik (mis. NIM atau ISBN) sudah dipakai.";
        }
        if (state.equals("23502")) {
            return "Ada isian wajib yang masih kosong.";
        }
        if (state.equals("23514")) {
            return "Nilai tidak memenuhi aturan tabel (mis. stok tidak boleh negatif).";
        }
        if (state.equals("22001")) {
            return "Teks terlalu panjang untuk kolom ini.";
        }
        if (state.equals("22003") || state.equals("22P02")) {
            return "Format atau ukuran angka tidak valid.";
        }
        if (state.startsWith("08")) {
            return "Koneksi ke database terputus atau tidak bisa dihubungi. Periksa internet dan URL database.";
        }
        if (state.equals("42703") || state.equals("42P01")) {
            return "Nama kolom/tabel di kode tidak cocok dengan database: " + msg;
        }
        return "Kesalahan database (" + state + "): " + msg;
    }
}

