package util;

/**
 * Menyimpan data user yang sedang login (sesi aktif aplikasi).
 * Dipakai oleh semua form supaya tahu siapa user yang login,
 * misalnya untuk menyimpan transaksi/library milik user yang tepat.
 *
 * Cara pakai:
 *   Session.login(idUser, username, role);   // dipanggil saat login berhasil
 *   Session.getIdUser();                     // dipakai di form lain
 *   Session.logout();                        // dipanggil saat logout
 */
public class Session {

    private static int idUser = 0;
    private static String username = "";
    private static String role = "";

    public static void login(int id, String user, String userRole) {
        idUser = id;
        username = user;
        role = userRole;
    }

    public static void logout() {
        idUser = 0;
        username = "";
        role = "";
    }

    public static boolean isLoggedIn() {
        return idUser > 0;
    }

    public static int getIdUser() {
        return idUser;
    }

    public static String getUsername() {
        return username;
    }

    public static String getRole() {
        return role;
    }
}
