package service;

/**
 * Service autentikasi — hardcoded user list.
 * Menyimpan session (siapa yang login & role-nya).
 */
public class LoginService {

    // Format: { email, password, role }
    private static final String[][] USERS = {
        { "fauziah@user.id", "1234", "pasien" },
        { "user@user.id",    "1234", "pasien" },
        { "adminuser@12",    "admin", "admin"  }
    };

    private static String currentUser;
    private static String currentRole;

    /**
     * Coba login. Return true kalau berhasil.
     */
    public static boolean login(String email, String password) {
        if (email == null || password == null) return false;

        String emailTrimmed = email.trim().toLowerCase();
        String passTrimmed  = password.trim();

        for (int i = 0; i < USERS.length; i++) {
            if (USERS[i][0].equals(emailTrimmed)
                    && USERS[i][1].equals(passTrimmed)) {
                currentUser = USERS[i][0];
                currentRole = USERS[i][2];
                return true;
            }
        }
        return false;
    }

    public static String getCurrentUser() {
        return currentUser;
    }

    public static String getCurrentRole() {
        return currentRole;
    }

    public static boolean isAdmin() {
        return "admin".equals(currentRole);
    }

    public static boolean isPasien() {
        return "pasien".equals(currentRole);
    }

    /**
     * Hapus session — kembali ke login.
     */
    public static void logout() {
        currentUser = null;
        currentRole = null;
    }
}
