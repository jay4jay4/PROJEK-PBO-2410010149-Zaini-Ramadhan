package crud;

import java.math.BigDecimal;
import java.sql.*;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 * Kelas koneksi + operasi CRUD untuk database 2410010149_kesehatan.
 * Tabel yang dipakai: pasien, obat, terapi.
 */
public class crud {

    private String username = "root";
    private String password = "";
    private String urlDatabase = "jdbc:mysql://localhost:3306/2410010149_kesehatan";
    public Connection koneksidb;

    public crud() {
        try {
            this.koneksidb = DriverManager.getConnection(this.urlDatabase, this.username, this.password);
            System.out.println("database terkoneksi");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal koneksi database:\n" + e.getMessage());
        }
    }

    public crud(String username, String password) {
        try {
            this.koneksidb = DriverManager.getConnection(this.urlDatabase, username, password);
            System.out.println("database terkoneksi");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal koneksi database:\n" + e.getMessage());
        }
    }

    // ===================== HELPER UMUM =====================

    /** Jalankan INSERT/UPDATE/DELETE dengan parameter. */
    private boolean jalankan(String sql, String pesanSukses, Object... param) {
        try (PreparedStatement ps = this.koneksidb.prepareStatement(sql)) {
            for (int i = 0; i < param.length; i++) {
                ps.setObject(i + 1, param[i]);
            }
            ps.executeUpdate();
            JOptionPane.showMessageDialog(null, pesanSukses);
            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
            return false;
        }
    }

    /** Ambil satu baris sebagai array String (null jika tidak ada). */
    private String[] ambilSatuBaris(String sql, int jumlahKolom, Object param) {
        try (PreparedStatement ps = this.koneksidb.prepareStatement(sql)) {
            ps.setObject(1, param);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String[] hasil = new String[jumlahKolom];
                for (int i = 0; i < jumlahKolom; i++) {
                    String v = rs.getString(i + 1);
                    hasil[i] = (v == null) ? "" : v;
                }
                return hasil;
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
        return null;
    }

    private boolean sudahAda(String sql, Object param) {
        try (PreparedStatement ps = this.koneksidb.prepareStatement(sql)) {
            ps.setObject(1, param);
            return ps.executeQuery().next();
        } catch (Exception e) {
            System.err.println(e.getMessage());
            return false;
        }
    }

    private static Object tanggal(String s) {
        if (s == null || s.trim().isEmpty()) return null;
        return java.sql.Date.valueOf(s.trim()); // format yyyy-MM-dd
    }

    private static Object kosongJadiNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }

    /** Buat model tabel dari query (judul kolom = alias SQL). Model tidak bisa diedit. */
    public DefaultTableModel tampil(String sql) {
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        try (Statement st = this.koneksidb.createStatement()) {
            ResultSet rs = st.executeQuery(sql);
            ResultSetMetaData md = rs.getMetaData();
            int n = md.getColumnCount();
            for (int i = 1; i <= n; i++) {
                model.addColumn(md.getColumnLabel(i));
            }
            while (rs.next()) {
                Object[] baris = new Object[n];
                for (int i = 1; i <= n; i++) {
                    baris[i - 1] = rs.getString(i);
                }
                model.addRow(baris);
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
        return model;
    }

    // ===================== PASIEN =====================
    // kolom: no_kartu, nama, tgl_lahir, jk, pekerjaan, tlp, alamat

    public String[] cariPasien(String noKartu) {
        return ambilSatuBaris("SELECT no_kartu,nama,tgl_lahir,jk,pekerjaan,tlp,alamat FROM pasien WHERE no_kartu=?", 7, noKartu);
    }

    /** @return true jika berhasil disimpan; false jika duplikat / gagal. */
    public boolean simpanPasien(String noKartu, String nama, String tglLahir, String jk,
                                String pekerjaan, String tlp, String alamat) {
        if (sudahAda("SELECT 1 FROM pasien WHERE no_kartu=?", noKartu)) {
            JOptionPane.showMessageDialog(null, "No. kartu sudah terdaftar (data duplikasi)");
            return false;
        }
        try {
            return jalankan("INSERT INTO pasien (no_kartu,nama,tgl_lahir,jk,pekerjaan,tlp,alamat) VALUES (?,?,?,?,?,?,?)",
                    "Data pasien berhasil disimpan",
                    noKartu, nama, tanggal(tglLahir), jk, kosongJadiNull(pekerjaan), kosongJadiNull(tlp), kosongJadiNull(alamat));
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(null, "Format tanggal lahir harus yyyy-MM-dd (contoh 2000-01-31)");
            return false;
        }
    }

    public boolean ubahPasien(String noKartu, String nama, String tglLahir, String jk,
                              String pekerjaan, String tlp, String alamat) {
        try {
            return jalankan("UPDATE pasien SET nama=?, tgl_lahir=?, jk=?, pekerjaan=?, tlp=?, alamat=? WHERE no_kartu=?",
                    "Data pasien berhasil diubah",
                    nama, tanggal(tglLahir), jk, kosongJadiNull(pekerjaan), kosongJadiNull(tlp), kosongJadiNull(alamat), noKartu);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(null, "Format tanggal lahir harus yyyy-MM-dd (contoh 2000-01-31)");
            return false;
        }
    }

    public boolean hapusPasien(String noKartu) {
        return jalankan("DELETE FROM pasien WHERE no_kartu=?", "Data pasien berhasil dihapus", noKartu);
    }

    // ===================== OBAT =====================
    // kolom: kode_obat, kode_rak, nama, harga, stok, min_stok, satuan, keterangan

    public String[] cariObat(String kodeObat) {
        return ambilSatuBaris("SELECT kode_obat,kode_rak,nama,harga,stok,min_stok,satuan,keterangan FROM obat WHERE kode_obat=?", 8, kodeObat);
    }

    public boolean simpanObat(String kodeObat, String kodeRak, String nama, String harga,
                              int stok, int minStok, String satuan, String keterangan) {
        if (sudahAda("SELECT 1 FROM obat WHERE kode_obat=?", kodeObat)) {
            JOptionPane.showMessageDialog(null, "Kode obat sudah terdaftar (data duplikasi)");
            return false;
        }
        try {
            return jalankan("INSERT INTO obat (kode_obat,kode_rak,nama,harga,stok,min_stok,satuan,keterangan) VALUES (?,?,?,?,?,?,?,?)",
                    "Data obat berhasil disimpan",
                    kodeObat, kosongJadiNull(kodeRak), nama, new BigDecimal(harga), stok, minStok,
                    kosongJadiNull(satuan), kosongJadiNull(keterangan));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Harga harus berupa angka");
            return false;
        }
    }

    public boolean ubahObat(String kodeObat, String kodeRak, String nama, String harga,
                            int stok, int minStok, String satuan, String keterangan) {
        try {
            return jalankan("UPDATE obat SET kode_rak=?, nama=?, harga=?, stok=?, min_stok=?, satuan=?, keterangan=? WHERE kode_obat=?",
                    "Data obat berhasil diubah",
                    kosongJadiNull(kodeRak), nama, new BigDecimal(harga), stok, minStok,
                    kosongJadiNull(satuan), kosongJadiNull(keterangan), kodeObat);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Harga harus berupa angka");
            return false;
        }
    }

    public boolean hapusObat(String kodeObat) {
        return jalankan("DELETE FROM obat WHERE kode_obat=?", "Data obat berhasil dihapus", kodeObat);
    }

    // ===================== TERAPI =====================
    // kolom: id (auto increment), nama, tarif, keterangan

    public String[] cariTerapi(String id) {
        return ambilSatuBaris("SELECT id,nama,tarif,keterangan FROM terapi WHERE id=?", 4, id);
    }

    public boolean simpanTerapi(String nama, String tarif, String keterangan) {
        try {
            return jalankan("INSERT INTO terapi (nama,tarif,keterangan) VALUES (?,?,?)",
                    "Data terapi berhasil disimpan",
                    nama, new BigDecimal(tarif), kosongJadiNull(keterangan));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Tarif harus berupa angka");
            return false;
        }
    }

    public boolean ubahTerapi(String id, String nama, String tarif, String keterangan) {
        try {
            return jalankan("UPDATE terapi SET nama=?, tarif=?, keterangan=? WHERE id=?",
                    "Data terapi berhasil diubah",
                    nama, new BigDecimal(tarif), kosongJadiNull(keterangan), Integer.valueOf(id));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Tarif harus berupa angka");
            return false;
        }
    }

    public boolean hapusTerapi(String id) {
        return jalankan("DELETE FROM terapi WHERE id=?", "Data terapi berhasil dihapus", Integer.valueOf(id));
    }
}
