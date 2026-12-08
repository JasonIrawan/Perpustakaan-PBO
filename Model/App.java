import java.sql.*;
import java.util.Scanner;

public class App {
    static String url = "jdbc:postgresql://pgsql-dbas-jkt1-006.sumobase.my.id:6432/db6c78b45dc098e018?user=uIc5dgICS2yNG52Og.jkt1_006&password=d6f48a618753914c03af736a";

    static final int LAMA_PINJAM_HARI = 7;
    static final int DENDA_PER_HARI = 1000;
    static final int MAKS_PINJAM = 3;   // batas buku yang boleh dipinjam bersamaan per mahasiswa

    public static void main(String[] args) {
        // Cek driver PostgreSQL sudah ada di proyek
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Driver PostgreSQL belum ditambahkan ke proyek.");
            return;
        }

        Scanner input = new Scanner(System.in);

        try (Connection con = DriverManager.getConnection(url)) {
            System.out.println("Koneksi database berhasil!\n");
            int pilihan;

            do {
                // ===== Tampilan menu =====
                System.out.println("==================================");
                System.out.println("      SISTEM INFORMASI PERPUSTAKAAN ");
                System.out.println("==================================");
                System.out.println("1. Kelola Buku");
                System.out.println("2. Kelola Jenis Buku");
                System.out.println("3. Kelola Mahasiswa");
                System.out.println("4. Peminjaman Buku");
                System.out.println("5. Pengembalian Buku");
                System.out.println("6. Riwayat Peminjaman");
                System.out.println("0. Keluar");
                System.out.println("----------------------------------");
                System.out.print("Pilih menu : ");
                pilihan = bacaAngka(input);
                System.out.println();

                // ===== Proses pilihan =====
                try {
                    switch (pilihan) {
                        case 1:
                            Kelola.menuBuku(con, input);
                            break;
                        case 2:
                            Kelola.menuJenisBuku(con, input);
                            break;
                        case 3:
                            Kelola.menuMahasiswa(con, input);
                            break;
                        case 4:
                            pinjamBuku(con, input);
                            break;
                        case 5:
                            kembalikanBuku(con, input);
                            break;
                        case 6:
                            tampilkanRiwayat(con);
                            break;
                        case 0:
                            System.out.println("Terima kasih, program selesai.");
                            break;
                        default:
                            System.out.println("Pilihan tidak valid, coba lagi.");
                    }
                } catch (SQLException ex) {
                    // getMessage() menampilkan penyebab sebenarnya (nama kolom/tabel yang salah, dll.)
                    System.out.println("Kesalahan database: " + ex.getMessage());
                }
                System.out.println();

            } while (pilihan != 0);

        } catch (SQLException ex) {
        System.out.println("Gagal: " + Input.pesanError(ex));
        }

        input.close();
    }

    // Baca angka dari satu baris input; -1 jika bukan angka
    static int bacaAngka(Scanner input) {
        try {
            return Integer.parseInt(input.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // Memotong teks panjang supaya tabel tetap rapi
    static String potong(String teks, int maks) {
    if (teks == null) return "";
    return teks.length() <= maks ? teks : teks.substring(0, maks - 3) + "...";
    }

// ... jalankan DELETE; kalau gagal, error 23503 otomatis jadi
// "Data tidak bisa dihapus karena masih dipakai data lain ..."

    // =======================[ Tampil data ]=======================
    public static void tampilkanBuku(Connection con) throws SQLException {
    // Satu format untuk header DAN isi baris
    String fmt = "| %-4s | %-40s | %-25s | %-20s | %-5s | %-6s |%n";

    System.out.println("========================= TABEL BUKU =========================");
    System.out.printf(fmt, "ID", "Judul", "Pengarang", "ISBN", "Stok", "Jenis");
    System.out.println("-".repeat(119));
    try (PreparedStatement ps = con.prepareStatement("SELECT * FROM perpustakaan.buku ORDER BY id_buku");
         ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            Buku b = new Buku(
                    rs.getInt("id_buku"),
                    rs.getString("judul_buku"),
                    rs.getString("pengarang"),
                    rs.getString("isbn"),
                    rs.getInt("stok"),
                    rs.getInt("id_jenis"));
            System.out.printf(fmt,
                    b.getIdBuku(), potong(b.getJudulBuku(), 40), potong(b.getPengarang(), 25),
                    b.getIsbn(), b.getStok(), b.getidJenis());
            }
        }
    }

    public static void tampilkanjenisBuku(Connection con) throws SQLException {
    // Satu format untuk header DAN isi baris
    String fmt = "| %-4s | %-15s | %-60s |%n";

    System.out.println("=============== TABEL JENIS BUKU ===============");
    System.out.printf(fmt, "ID", "Nama Jenis", "Keterangan");
    System.out.println("-".repeat(72));
    try (PreparedStatement ps = con.prepareStatement("SELECT * FROM perpustakaan.jenis_buku ORDER BY id_jenis_buku");
         ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            JenisBuku j = new JenisBuku(
                    rs.getInt("id_jenis_buku"),
                    rs.getString("nama_jenis_buku"),
                    rs.getString("keterangan"));
            System.out.printf(fmt,
                    j.getIdJenis(), j.getNamaJenis(), potong(j.getKeterangan(), 60));
            }
        }
    }

    // Tabel mahasiswa tidak punya kolom kuota_pinjam, jadi sisa kuota dihitung
    // dari jumlah peminjaman yang masih berstatus 'Dipinjam'.
    public static void tampilkanMahasiswa(Connection con) throws SQLException {
        // Satu format untuk header DAN isi baris
        String fmt= "| %-15s | %-15s | %-35s | %-25s | %-10s |%n";

        System.out.println("=============== TABEL MAHASISWA ===============");
        System.out.printf(fmt, "id_mahasiswa", "nim", "nama_mahasiswa", "jurusan", "sisa_kuota");
        System.out.println("-".repeat(116));
        String sql = "SELECT m.id_mahasiswa, m.nim, m.nama_mahasiswa, m.jurusan, "
                + "GREATEST(0, " + MAKS_PINJAM + " - COUNT(p.id_peminjaman)) AS kuota_pinjam "
                + "FROM perpustakaan.mahasiswa m "
                + "LEFT JOIN perpustakaan.peminjaman p ON p.id_mahasiswa = m.id_mahasiswa "
                + "AND p.status_peminjaman = 'Dipinjam' "
                + "GROUP BY m.id_mahasiswa, m.nim, m.nama_mahasiswa, m.jurusan "
                + "ORDER BY m.id_mahasiswa";
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                System.out.printf(fmt,
                        rs.getInt("id_mahasiswa"),
                        rs.getString("nim"),
                        potong(rs.getString("nama_mahasiswa"), 35),
                        potong(rs.getString("jurusan"), 25),
                        rs.getInt("kuota_pinjam"));
            }
        }
    }

    public static void tampilkanRiwayat(Connection con) throws SQLException {
    // Satu format untuk header DAN isi baris
    String fmt = "| %-4s | %-35s | %-40s | %-12s | %-13s | %-13s | %-9s | %-10s |%n";

    System.out.println("=============== RIWAYAT PEMINJAMAN ===============");
    String header = String.format(fmt, "id", "mahasiswa", "buku", "tgl pinjam",
            "batas kembali", "status", "terlambat", "denda");
    System.out.print(header);
    System.out.println("-".repeat(header.stripTrailing().length()));   // garis otomatis

    String sql = "SELECT p.id_peminjaman, m.nama_mahasiswa, b.judul_buku, p.tanggal_peminjaman, "
            + "p.tanggal_pengembalian, p.status_peminjaman, "
            + "COALESCE(g.keterlambatan, 0) AS terlambat, COALESCE(g.denda, 0) AS denda "
            + "FROM perpustakaan.peminjaman p "
            + "JOIN perpustakaan.mahasiswa m ON m.id_mahasiswa = p.id_mahasiswa "
            + "JOIN perpustakaan.buku b ON b.id_buku = p.id_buku "
            + "LEFT JOIN perpustakaan.pengembalian g ON g.id_peminjaman = p.id_peminjaman "
            + "ORDER BY p.id_peminjaman";
    try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            System.out.printf(fmt,
                    rs.getInt("id_peminjaman"),
                    potong(rs.getString("nama_mahasiswa"), 35),
                    potong(rs.getString("judul_buku"), 40),
                    rs.getDate("tanggal_peminjaman"),
                    rs.getDate("tanggal_pengembalian"),
                    rs.getString("status_peminjaman"),
                    rs.getInt("terlambat") + " hari",
                    String.format("Rp%,.0f", rs.getDouble("denda")));
            }
        }
    }

    // =======================[ Peminjaman ]=======================
    public static void pinjamBuku(Connection con, Scanner input) throws SQLException {
    String nim = Input.teksWajib(input, "NIM mahasiswa (ketik 'batal' untuk keluar): ");
    if (nim == null) { System.out.println("Dibatalkan."); return; }
    Integer idBuku = Input.angka(input, "ID buku : ", 1, Integer.MAX_VALUE);
    if (idBuku == null) { System.out.println("Dibatalkan."); return; }

        con.setAutoCommit(false);
        try {
            // 1. Cek mahasiswa
            int idMahasiswa;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT id_mahasiswa FROM perpustakaan.mahasiswa WHERE nim = ? FOR UPDATE")) {
                ps.setString(1, nim);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("Gagal: mahasiswa dengan NIM " + nim + " tidak ditemukan.");
                        con.rollback();
                        return;
                    }
                    idMahasiswa = rs.getInt("id_mahasiswa");
                }
            }

            // 2. Cek jumlah buku yang sedang dipinjam
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT COUNT(*) FROM perpustakaan.peminjaman WHERE id_mahasiswa = ? AND status_peminjaman = 'Dipinjam'")) {
                ps.setInt(1, idMahasiswa);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    if (rs.getInt(1) >= MAKS_PINJAM) {
                        System.out.println("Gagal: mahasiswa sudah meminjam " + MAKS_PINJAM + " buku (batas maksimal).");
                        con.rollback();
                        return;
                    }
                }
            }

            // 3. Cek buku dan stok
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT stok FROM perpustakaan.buku WHERE id_buku = ? FOR UPDATE")) {
                ps.setInt(1, idBuku);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("Gagal: buku dengan ID " + idBuku + " tidak ditemukan.");
                        con.rollback();
                        return;
                    }
                    if (rs.getInt("stok") <= 0) {
                        System.out.println("Gagal: stok buku habis.");
                        con.rollback();
                        return;
                    }
                }
            }

            // 4. Catat peminjaman (tanggal_pengembalian di tabel ini = batas tanggal kembali)
            java.time.LocalDate hariIni = java.time.LocalDate.now();
            int idPeminjaman;
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO perpustakaan.peminjaman "
                    + "(id_mahasiswa, id_buku, tanggal_peminjaman, tanggal_pengembalian, status_peminjaman) "
                    + "VALUES (?, ?, ?, ?, 'Dipinjam') RETURNING id_peminjaman")) {
                ps.setInt(1, idMahasiswa);
                ps.setInt(2, idBuku);
                ps.setDate(3, Date.valueOf(hariIni));
                ps.setDate(4, Date.valueOf(hariIni.plusDays(LAMA_PINJAM_HARI)));
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    idPeminjaman = rs.getInt(1);
                }
            }

            // 5. Stok buku -1
            jalankanUpdate(con, "UPDATE perpustakaan.buku SET stok = stok - 1 WHERE id_buku = ?", idBuku);

            con.commit();
            System.out.println("Peminjaman berhasil. ID peminjaman: " + idPeminjaman
                    + ", batas kembali: " + hariIni.plusDays(LAMA_PINJAM_HARI));
        } catch (SQLException ex) {
            con.rollback();
            throw ex;
        } finally {
            con.setAutoCommit(true);
        }
    }

    // =======================[ Pengembalian ]=======================
    public static void kembalikanBuku(Connection con, Scanner input) throws SQLException {
    Integer idPeminjaman = Input.angka(input, "ID peminjaman (ketik 'batal' untuk keluar): ", 1, Integer.MAX_VALUE);
    if (idPeminjaman == null) { System.out.println("Dibatalkan."); return; }

        con.setAutoCommit(false);
        try {
            int idBuku;
            java.time.LocalDate batas;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT id_buku, tanggal_pengembalian, status_peminjaman "
                    + "FROM perpustakaan.peminjaman WHERE id_peminjaman = ? FOR UPDATE")) {
                ps.setInt(1, idPeminjaman);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("Gagal: peminjaman dengan ID " + idPeminjaman + " tidak ditemukan.");
                        con.rollback();
                        return;
                    }
                    if (!"Dipinjam".equals(rs.getString("status_peminjaman"))) {
                        System.out.println("Gagal: buku pada peminjaman ini sudah dikembalikan.");
                        con.rollback();
                        return;
                    }
                    idBuku = rs.getInt("id_buku");
                    batas = rs.getDate("tanggal_pengembalian").toLocalDate();
                }
            }

            // Hitung keterlambatan dan denda
            java.time.LocalDate hariIni = java.time.LocalDate.now();
            int terlambat = (int) Math.max(0, java.time.temporal.ChronoUnit.DAYS.between(batas, hariIni));
            double denda = terlambat * DENDA_PER_HARI;

            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO perpustakaan.pengembalian "
                    + "(id_peminjaman, tanggal_kembali, keterlambatan, denda) VALUES (?, ?, ?, ?)")) {
                ps.setInt(1, idPeminjaman);
                ps.setDate(2, Date.valueOf(hariIni));
                ps.setInt(3, terlambat);
                ps.setDouble(4, denda);
                ps.executeUpdate();
            }

            jalankanUpdate(con, "UPDATE perpustakaan.peminjaman SET status_peminjaman = 'Dikembalikan' WHERE id_peminjaman = ?",
                    idPeminjaman);
            jalankanUpdate(con, "UPDATE perpustakaan.buku SET stok = stok + 1 WHERE id_buku = ?", idBuku);

            con.commit();
            System.out.println("Pengembalian berhasil.");
            System.out.println("Terlambat: " + terlambat + " hari, denda: Rp" + String.format("%,.0f", denda));
        } catch (SQLException ex) {
            con.rollback();
            throw ex;
        } finally {
            con.setAutoCommit(true);
        }
    }

    public static void hapusBuku(Connection con, Scanner input) throws SQLException {
    Integer id = Input.angka(input, "ID buku yang dihapus (ketik 'batal' untuk keluar): ", 1, Integer.MAX_VALUE);
    if (id == null) { System.out.println("Dibatalkan."); return; }

    // Cek dulu bukunya ada, supaya judulnya bisa ditampilkan di pertanyaan konfirmasi
    String judul;
    try (PreparedStatement ps = con.prepareStatement(
            "SELECT judul_buku FROM perpustakaan.buku WHERE id_buku = ?")) {
        ps.setInt(1, id);
        try (ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) {
                System.out.println("Buku dengan ID " + id + " tidak ditemukan.");
                return;
            }
            judul = rs.getString("judul_buku");
        }
    }

    if (!Input.konfirmasi(input, "Yakin hapus buku \"" + judul + "\"?")) {
        System.out.println("Dibatalkan.");
        return;
    }

    try (PreparedStatement ps = con.prepareStatement(
            "DELETE FROM perpustakaan.buku WHERE id_buku = ?")) {
        ps.setInt(1, id);
        ps.executeUpdate();
        System.out.println("Buku berhasil dihapus.");
    }
    }

    // Menjalankan UPDATE dengan satu parameter id
    static void jalankanUpdate(Connection con, String sql, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}