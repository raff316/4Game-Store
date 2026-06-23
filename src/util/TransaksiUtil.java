package util;

import java.awt.Component;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.swing.JOptionPane;
import koneksi.Koneksi;

/**
 * Proses pembelian game: insert ke tabel transactions DAN tabel library.
 * Dipakai bersama oleh GameUser.java dan DashboardUser.java supaya
 * logic-nya tidak ditulis dua kali.
 */
public class TransaksiUtil {

    public static void beliGame(Component parent, int idUser, int idGame, double harga) {

        if (!Session.isLoggedIn()) {
            JOptionPane.showMessageDialog(parent, "Silakan login terlebih dahulu.");
            return;
        }

        if (idGame == 0) {
            return; // tidak ada game di slot ini
        }

        int pilihan = JOptionPane.showConfirmDialog(
            parent,
            "Beli game ini seharga Rp " + String.format("%,.0f", harga) + "?",
            "Konfirmasi Pembelian",
            JOptionPane.YES_NO_OPTION
        );

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        Connection conn = Koneksi.getKoneksi();

        try {

            // Cek apakah game ini sudah ada di library user (jangan dobel beli)
            String cekSql = "SELECT * FROM library WHERE id_user=? AND id_game=?";
            PreparedStatement psCek = conn.prepareStatement(cekSql);
            psCek.setInt(1, idUser);
            psCek.setInt(2, idGame);

            ResultSet rsCek = psCek.executeQuery();

            if (rsCek.next()) {
                JOptionPane.showMessageDialog(parent, "Game ini sudah ada di Library kamu!");
                return;
            }

            conn.setAutoCommit(false);

            // 1. Insert ke transactions
            String sqlTransaksi =
                "INSERT INTO transactions(id_user, tanggal_transaksi, metode_bayar, total_harga) "
                + "VALUES (?, CURDATE(), ?, ?)";

            PreparedStatement psTransaksi = conn.prepareStatement(
                sqlTransaksi, Statement.RETURN_GENERATED_KEYS
            );
            psTransaksi.setInt(1, idUser);
            psTransaksi.setString(2, "Saldo Steam");
            psTransaksi.setDouble(3, harga);
            psTransaksi.executeUpdate();

            int idTransaksi = 0;
            ResultSet keys = psTransaksi.getGeneratedKeys();
            if (keys.next()) {
                idTransaksi = keys.getInt(1);
            }

            // 2. Insert ke library
            String sqlLibrary =
                "INSERT INTO library(id_transaksi, id_user, id_game, jam_main, status_install) "
                + "VALUES (?, ?, ?, 0, ?)";

            PreparedStatement psLibrary = conn.prepareStatement(sqlLibrary);
            psLibrary.setInt(1, idTransaksi);
            psLibrary.setInt(2, idUser);
            psLibrary.setInt(3, idGame);
            psLibrary.setString(4, "Belum Diinstall");
            psLibrary.executeUpdate();

            conn.commit();
            conn.setAutoCommit(true);

            JOptionPane.showMessageDialog(parent, "Pembelian berhasil! Game sudah masuk ke Library kamu.");

        } catch (Exception e) {

            try {
                conn.rollback();
                conn.setAutoCommit(true);
            } catch (Exception ex) {
                // diamkan, koneksi sudah bermasalah
            }

            JOptionPane.showMessageDialog(parent, "Pembelian gagal: " + e.getMessage());
        }
    }
}
