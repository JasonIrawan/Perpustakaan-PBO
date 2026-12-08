import java.sql.*;
import java.util.Scanner;

public class App {
    // GANTI dengan URL database Anda (salin baris "static String url = ..." dari App.java lama)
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
                System.out.println("1. Data Buku");
                System.out.println("2. Data Jenis Buku");
                System.out.println("3. Data Mahasiswa");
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
                            tampilkanBuku(con);
                            break;
                        case 2:
                            tampilkanjenisBuku(con);
                            break;
                        case 3:
                            tampilkanMahasiswa(con);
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
            System.err.println("Akses database gagal: " + ex.getSQLState() + " - " + ex.getMessage());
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

    // =======================[ Tampil data ]=======================
    public static void tampilkanBuku(Connection con) throws SQLException {
        System.out.println("=============== TABEL BUKU ===============");
        System.out.println("| id_buku | judul_buku | pengarang | isbn | stok | id_jenis |");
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
                System.out.println(b);
            }
        }
    }

    public static void tampilkanjenisBuku(Connection con) throws SQLException {
        System.out.println("=============== TABEL JENIS BUKU ===============");
        System.out.println("| id_jenis_buku | nama_jenis_buku | keterangan |");
        try (PreparedStatement ps = con.prepareStatement("SELECT * FROM perpustakaan.jenis_buku ORDER BY id_jenis_buku");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                JenisBuku j = new JenisBuku(
                        rs.getInt("id_jenis_buku"),
                        rs.getString("nama_jenis_buku"),
                        rs.getString("keterangan"));
                System.out.println(j);
            }
        }
    }

    // Tabel mahasiswa tidak punya kolom kuota_pinjam, jadi sisa kuota dihitung
    // dari jumlah peminjaman yang masih berstatus 'Dipinjam'.
    public static void tampilkanMahasiswa(Connection con) throws SQLException {
        System.out.println("=============== TABEL MAHASISWA ===============");
        System.out.println("| id_mahasiswa | nim | nama_mahasiswa | jurusan | sisa_kuota |");
        String sql = "SELECT m.id_mahasiswa, m.nim, m.nama_mahasiswa, m.jurusan, "
                + "GREATEST(0, " + MAKS_PINJAM + " - COUNT(p.id_peminjaman)) AS kuota_pinjam "
                + "FROM perpustakaan.mahasiswa m "
                + "LEFT JOIN perpustakaan.peminjaman p ON p.id_mahasiswa = m.id_mahasiswa "
                + "AND p.status_peminjaman = 'Dipinjam' "
                + "GROUP BY m.id_mahasiswa, m.nim, m.nama_mahasiswa, m.jurusan "
                + "ORDER BY m.id_mahasiswa";
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Mahasiswa m = new Mahasiswa(
                        rs.getInt("id_mahasiswa"),
                        rs.getString("nim"),
                        rs.getString("nama_mahasiswa"),
                        rs.getString("jurusan"),
                        rs.getInt("kuota_pinjam"));
                System.out.println(m);
            }
        }
    }

    public static void tampilkanRiwayat(Connection con) throws SQLException {
        System.out.println("=============== RIWAYAT PEMINJAMAN ===============");
        System.out.println("| id | mahasiswa | buku | tgl pinjam | batas kembali | status | terlambat | denda |");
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
                System.out.printf("| %d | %s | %s | %s | %s | %s | %d hari | Rp%,.0f |%n",
                        rs.getInt("id_peminjaman"),
                        rs.getString("nama_mahasiswa"),
                        rs.getString("judul_buku"),
                        rs.getDate("tanggal_peminjaman"),
                        rs.getDate("tanggal_pengembalian"),
                        rs.getString("status_peminjaman"),
                        rs.getInt("terlambat"),
                        rs.getDouble("denda"));
            }
        }
    }

    // =======================[ Peminjaman ]=======================
    public static void pinjamBuku(Connection con, Scanner input) throws SQLException {
        System.out.print("NIM mahasiswa : ");
        String nim = input.nextLine().trim();
        System.out.print("ID buku       : ");
        int idBuku = bacaAngka(input);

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
        System.out.print("ID peminjaman : ");
        int idPeminjaman = bacaAngka(input);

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

    // Menjalankan UPDATE dengan satu parameter id
    static void jalankanUpdate(Connection con, String sql, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
