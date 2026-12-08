import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

/** Menu kelola data master (CRUD): Buku, Jenis Buku, dan Mahasiswa.
 *  Memakai Input (validasi, konfirmasi, pesan error) dan method tampil dari App. */
public class Kelola {

    private static final int MAKS = Integer.MAX_VALUE;
    private static final int MAKS_STOK = 100000;

    private static void batal() {
        System.out.println("Dibatalkan.");
    }

    // =====================================================================
    // BUKU
    // =====================================================================
    public static void menuBuku(Connection con, Scanner in) {
        int p;
        do {
            System.out.println("------------- KELOLA BUKU -------------");
            System.out.println("1. Lihat semua buku");
            System.out.println("2. Cari buku");
            System.out.println("3. Tambah buku");
            System.out.println("4. Ubah buku");
            System.out.println("5. Hapus buku");
            System.out.println("0. Kembali");
            System.out.print("Pilih : ");
            p = App.bacaAngka(in);
            System.out.println();
            try {
                switch (p) {
                    case 1: App.tampilkanBuku(con); break;
                    case 2: cariBuku(con, in); break;
                    case 3: tambahBuku(con, in); break;
                    case 4: ubahBuku(con, in); break;
                    case 5: hapusData(con, in, "buku", "id_buku", "judul_buku", "buku"); break;
                    case 0: break;
                    default: System.out.println("Pilihan tidak valid.");
                }
            } catch (SQLException ex) {
                System.out.println("Gagal: " + Input.pesanError(ex));
            }
            System.out.println();
        } while (p != 0);
    }

    private static final String FMT_BUKU = "| %-4s | %-40s | %-25s | %-20s | %-5s | %-6s |%n";

    private static void cetakHeaderBuku() {
        String header = String.format(FMT_BUKU, "ID", "Judul", "Pengarang", "ISBN", "Stok", "Jenis");
        System.out.print(header);
        System.out.println("-".repeat(header.stripTrailing().length()));
    }

    private static void cariBuku(Connection con, Scanner in) throws SQLException {
        String kata = Input.teksWajib(in, "Kata kunci judul/pengarang (ketik 'batal' untuk keluar): ");
        if (kata == null) { batal(); return; }

        String sql = "SELECT * FROM perpustakaan.buku WHERE judul_buku ILIKE ? OR pengarang ILIKE ? ORDER BY id_buku";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + kata + "%");
            ps.setString(2, "%" + kata + "%");
            try (ResultSet rs = ps.executeQuery()) {
                boolean ada = false;
                while (rs.next()) {
                    if (!ada) { cetakHeaderBuku(); ada = true; }
                    System.out.printf(FMT_BUKU,
                            rs.getInt("id_buku"),
                            App.potong(rs.getString("judul_buku"), 40),
                            App.potong(rs.getString("pengarang"), 25),
                            rs.getString("isbn"),
                            rs.getInt("stok"),
                            rs.getInt("id_jenis"));
                }
                if (!ada) {
                    System.out.println("Tidak ada buku yang cocok dengan \"" + kata + "\".");
                }
            }
        }
    }

    private static void tambahBuku(Connection con, Scanner in) throws SQLException {
        System.out.println("== Tambah Buku (ketik 'batal' untuk membatalkan) ==");
        String judul = Input.teksWajib(in, "Judul     : ");
        if (judul == null) { batal(); return; }
        String pengarang = Input.teksWajib(in, "Pengarang : ");
        if (pengarang == null) { batal(); return; }
        String isbn = Input.teksWajib(in, "ISBN      : ");
        if (isbn == null) { batal(); return; }
        Integer stok = Input.angka(in, "Stok      : ", 0, MAKS_STOK);
        if (stok == null) { batal(); return; }

        System.out.println();
        App.tampilkanjenisBuku(con);
        Integer idJenis = Input.angka(in, "ID jenis  : ", 1, MAKS);
        if (idJenis == null) { batal(); return; }

        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO perpustakaan.buku (judul_buku, pengarang, isbn, stok, id_jenis) "
                + "VALUES (?, ?, ?, ?, ?) RETURNING id_buku")) {
            ps.setString(1, judul);
            ps.setString(2, pengarang);
            ps.setString(3, isbn);
            ps.setInt(4, stok);
            ps.setInt(5, idJenis);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                System.out.println("Buku berhasil ditambahkan dengan ID " + rs.getInt(1) + ".");
            }
        }
    }

    private static void ubahBuku(Connection con, Scanner in) throws SQLException {
        Integer id = Input.angka(in, "ID buku yang diubah (ketik 'batal' untuk keluar): ", 1, MAKS);
        if (id == null) { batal(); return; }

        String judul = null;
        String pengarang = null;
        String isbn = null;
        int stok = 0;
        int idJenis = 0;
        try (PreparedStatement ps = con.prepareStatement("SELECT * FROM perpustakaan.buku WHERE id_buku = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Buku dengan ID " + id + " tidak ditemukan.");
                    return;
                }
                judul = rs.getString("judul_buku");
                pengarang = rs.getString("pengarang");
                isbn = rs.getString("isbn");
                stok = rs.getInt("stok");
                idJenis = rs.getInt("id_jenis");
            }
        }

        System.out.println("Tekan Enter pada isian untuk mempertahankan nilai lama.");
        judul = Input.teksOpsional(in, "Judul     ", judul);
        pengarang = Input.teksOpsional(in, "Pengarang ", pengarang);
        isbn = Input.teksOpsional(in, "ISBN      ", isbn);
        stok = Input.angkaOpsional(in, "Stok      ", stok, 0, MAKS_STOK);
        idJenis = Input.angkaOpsional(in, "ID jenis  ", idJenis, 1, MAKS);

        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE perpustakaan.buku SET judul_buku = ?, pengarang = ?, isbn = ?, stok = ?, id_jenis = ? "
                + "WHERE id_buku = ?")) {
            ps.setString(1, judul);
            ps.setString(2, pengarang);
            ps.setString(3, isbn);
            ps.setInt(4, stok);
            ps.setInt(5, idJenis);
            ps.setInt(6, id);
            ps.executeUpdate();
            System.out.println("Data buku berhasil diubah.");
        }
    }

    // =====================================================================
    // JENIS BUKU
    // =====================================================================
    public static void menuJenisBuku(Connection con, Scanner in) {
        int p;
        do {
            System.out.println("---------- KELOLA JENIS BUKU ----------");
            System.out.println("1. Lihat semua jenis buku");
            System.out.println("2. Tambah jenis buku");
            System.out.println("3. Ubah jenis buku");
            System.out.println("4. Hapus jenis buku");
            System.out.println("0. Kembali");
            System.out.print("Pilih : ");
            p = App.bacaAngka(in);
            System.out.println();
            try {
                switch (p) {
                    case 1: App.tampilkanjenisBuku(con); break;
                    case 2: tambahJenis(con, in); break;
                    case 3: ubahJenis(con, in); break;
                    case 4: hapusData(con, in, "jenis_buku", "id_jenis_buku", "nama_jenis_buku", "jenis buku"); break;
                    case 0: break;
                    default: System.out.println("Pilihan tidak valid.");
                }
            } catch (SQLException ex) {
                System.out.println("Gagal: " + Input.pesanError(ex));
            }
            System.out.println();
        } while (p != 0);
    }

    private static void tambahJenis(Connection con, Scanner in) throws SQLException {
        System.out.println("== Tambah Jenis Buku (ketik 'batal' untuk membatalkan) ==");
        String nama = Input.teksWajib(in, "Nama jenis  : ");
        if (nama == null) { batal(); return; }
        System.out.print("Keterangan (boleh kosong): ");
        String ket = in.nextLine().trim();

        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO perpustakaan.jenis_buku (nama_jenis_buku, keterangan) VALUES (?, ?) "
                + "RETURNING id_jenis_buku")) {
            ps.setString(1, nama);
            ps.setString(2, ket.isEmpty() ? null : ket);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                System.out.println("Jenis buku berhasil ditambahkan dengan ID " + rs.getInt(1) + ".");
            }
        }
    }

    private static void ubahJenis(Connection con, Scanner in) throws SQLException {
        Integer id = Input.angka(in, "ID jenis buku yang diubah (ketik 'batal' untuk keluar): ", 1, MAKS);
        if (id == null) { batal(); return; }

        String nama = null;
        String ket = "";
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT nama_jenis_buku, keterangan FROM perpustakaan.jenis_buku WHERE id_jenis_buku = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Jenis buku dengan ID " + id + " tidak ditemukan.");
                    return;
                }
                nama = rs.getString("nama_jenis_buku");
                String k = rs.getString("keterangan");
                ket = (k == null) ? "" : k;
            }
        }

        System.out.println("Tekan Enter pada isian untuk mempertahankan nilai lama.");
        nama = teksOpsionalPanjang(in, "Nama jenis ", nama);
        ket = teksOpsionalPanjang(in, "Keterangan ", ket);

        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE perpustakaan.jenis_buku SET nama_jenis_buku = ?, keterangan = ? WHERE id_jenis_buku = ?")) {
            ps.setString(1, nama);
            ps.setString(2, ket.isEmpty() ? null : ket);
            ps.setInt(3, id);
            ps.executeUpdate();
            System.out.println("Data jenis buku berhasil diubah.");
        }
    }

    /** Seperti Input.teksOpsional, tetapi nilai lama hanya DITAMPILKAN terpotong di prompt;
     *  jika pengguna menekan Enter, nilai lama yang UTUH yang dikembalikan. */
    private static String teksOpsionalPanjang(Scanner in, String label, String nilaiLama) {
        System.out.print(label + " [" + App.potong(nilaiLama, 40) + "]: ");
        String s = in.nextLine().trim();
        return s.isEmpty() ? nilaiLama : s;
    }

    // =====================================================================
    // MAHASISWA
    // =====================================================================
    public static void menuMahasiswa(Connection con, Scanner in) {
        int p;
        do {
            System.out.println("---------- KELOLA MAHASISWA ----------");
            System.out.println("1. Lihat semua mahasiswa");
            System.out.println("2. Cari mahasiswa");
            System.out.println("3. Tambah mahasiswa");
            System.out.println("4. Ubah mahasiswa");
            System.out.println("5. Hapus mahasiswa");
            System.out.println("0. Kembali");
            System.out.print("Pilih : ");
            p = App.bacaAngka(in);
            System.out.println();
            try {
                switch (p) {
                    case 1: App.tampilkanMahasiswa(con); break;
                    case 2: cariMahasiswa(con, in); break;
                    case 3: tambahMahasiswa(con, in); break;
                    case 4: ubahMahasiswa(con, in); break;
                    case 5: hapusData(con, in, "mahasiswa", "id_mahasiswa", "nama_mahasiswa", "mahasiswa"); break;
                    case 0: break;
                    default: System.out.println("Pilihan tidak valid.");
                }
            } catch (SQLException ex) {
                System.out.println("Gagal: " + Input.pesanError(ex));
            }
            System.out.println();
        } while (p != 0);
    }

    private static final String FMT_MHS = "| %-4s | %-14s | %-30s | %-25s |%n";

    private static void cariMahasiswa(Connection con, Scanner in) throws SQLException {
        String kata = Input.teksWajib(in, "Kata kunci NIM/nama (ketik 'batal' untuk keluar): ");
        if (kata == null) { batal(); return; }

        String sql = "SELECT * FROM perpustakaan.mahasiswa WHERE nim ILIKE ? OR nama_mahasiswa ILIKE ? "
                + "ORDER BY id_mahasiswa";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + kata + "%");
            ps.setString(2, "%" + kata + "%");
            try (ResultSet rs = ps.executeQuery()) {
                boolean ada = false;
                while (rs.next()) {
                    if (!ada) {
                        String header = String.format(FMT_MHS, "ID", "NIM", "Nama", "Jurusan");
                        System.out.print(header);
                        System.out.println("-".repeat(header.stripTrailing().length()));
                        ada = true;
                    }
                    System.out.printf(FMT_MHS,
                            rs.getInt("id_mahasiswa"),
                            rs.getString("nim"),
                            App.potong(rs.getString("nama_mahasiswa"), 30),
                            App.potong(rs.getString("jurusan"), 25));
                }
                if (!ada) {
                    System.out.println("Tidak ada mahasiswa yang cocok dengan \"" + kata + "\".");
                }
            }
        }
    }

    /** True jika NIM sudah dipakai mahasiswa lain (kecualiId = id yang sedang diubah, 0 saat tambah). */
    private static boolean nimSudahAda(Connection con, String nim, int kecualiId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT 1 FROM perpustakaan.mahasiswa WHERE nim = ? AND id_mahasiswa <> ?")) {
            ps.setString(1, nim);
            ps.setInt(2, kecualiId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static void tambahMahasiswa(Connection con, Scanner in) throws SQLException {
        System.out.println("== Tambah Mahasiswa (ketik 'batal' untuk membatalkan) ==");
        String nim = Input.teksWajib(in, "NIM     : ");
        if (nim == null) { batal(); return; }
        if (nimSudahAda(con, nim, 0)) {
            System.out.println("Gagal: NIM " + nim + " sudah terdaftar.");
            return;
        }
        String nama = Input.teksWajib(in, "Nama    : ");
        if (nama == null) { batal(); return; }
        String jurusan = Input.teksWajib(in, "Jurusan : ");
        if (jurusan == null) { batal(); return; }

        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO perpustakaan.mahasiswa (nim, nama_mahasiswa, jurusan) VALUES (?, ?, ?) "
                + "RETURNING id_mahasiswa")) {
            ps.setString(1, nim);
            ps.setString(2, nama);
            ps.setString(3, jurusan);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                System.out.println("Mahasiswa berhasil ditambahkan dengan ID " + rs.getInt(1) + ".");
            }
        }
    }

    private static void ubahMahasiswa(Connection con, Scanner in) throws SQLException {
        Integer id = Input.angka(in, "ID mahasiswa yang diubah (ketik 'batal' untuk keluar): ", 1, MAKS);
        if (id == null) { batal(); return; }

        String nim = null;
        String nama = null;
        String jurusan = null;
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT nim, nama_mahasiswa, jurusan FROM perpustakaan.mahasiswa WHERE id_mahasiswa = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Mahasiswa dengan ID " + id + " tidak ditemukan.");
                    return;
                }
                nim = rs.getString("nim");
                nama = rs.getString("nama_mahasiswa");
                jurusan = rs.getString("jurusan");
            }
        }

        System.out.println("Tekan Enter pada isian untuk mempertahankan nilai lama.");
        String nimBaru = Input.teksOpsional(in, "NIM     ", nim);
        if (!nimBaru.equals(nim) && nimSudahAda(con, nimBaru, id)) {
            System.out.println("Gagal: NIM " + nimBaru + " sudah dipakai mahasiswa lain.");
            return;
        }
        nama = Input.teksOpsional(in, "Nama    ", nama);
        jurusan = Input.teksOpsional(in, "Jurusan ", jurusan);

        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE perpustakaan.mahasiswa SET nim = ?, nama_mahasiswa = ?, jurusan = ? WHERE id_mahasiswa = ?")) {
            ps.setString(1, nimBaru);
            ps.setString(2, nama);
            ps.setString(3, jurusan);
            ps.setInt(4, id);
            ps.executeUpdate();
            System.out.println("Data mahasiswa berhasil diubah.");
        }
    }

    // =====================================================================
    // HAPUS (dipakai ketiga tabel)
    // =====================================================================
    /** Nama tabel/kolom berasal dari kode (bukan input pengguna), jadi aman disambung ke SQL. */
    private static void hapusData(Connection con, Scanner in, String tabel, String kolomId,
                                  String kolomNama, String label) throws SQLException {
        Integer id = Input.angka(in, "ID " + label + " yang dihapus (ketik 'batal' untuk keluar): ", 1, MAKS);
        if (id == null) { batal(); return; }

        String nama = null;
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT " + kolomNama + " FROM perpustakaan." + tabel + " WHERE " + kolomId + " = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Data " + label + " dengan ID " + id + " tidak ditemukan.");
                    return;
                }
                nama = rs.getString(1);
            }
        }

        if (!Input.konfirmasi(in, "Yakin hapus " + label + " \"" + nama + "\"?")) {
            batal();
            return;
        }

        // Jika data masih dipakai tabel lain, database menolak (kode 23503) dan
        // Input.pesanError() menampilkan penjelasannya.
        try (PreparedStatement ps = con.prepareStatement(
                "DELETE FROM perpustakaan." + tabel + " WHERE " + kolomId + " = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            System.out.println("Data " + label + " berhasil dihapus.");
        }
    }
}
