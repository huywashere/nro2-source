package nro.models.utils;

public final class GamePasswordInteropTest {
    private static final String PASSWORD = "CompatPass123!";
    private static final String LEGACY_WEB =
            "pbkdf2$120000$ABEiM0RVZneImaq7zN3u_w$POvoZOiqdzMPmjBHX22vdQ0gzfY69SGaJ9RKqdkMmV4";
    private static final String CANONICAL =
            "pbkdf2-sha256$210000$ABEiM0RVZneImaq7zN3u/w==$zjGAU09WXLYR3UxbxmuYyu6CXuTN4Itkx9szSuSsEzs=";

    public static void main(String[] args) {
        check(GamePassword.verify(LEGACY_WEB, PASSWORD), "PHP legacy hash");
        check(GamePassword.verify(CANONICAL, PASSWORD), "PHP canonical hash");
        check(GamePassword.verify(PASSWORD, PASSWORD), "legacy plain password");
        check(!GamePassword.verify(LEGACY_WEB, "wrong"), "wrong password");
        check(!GamePassword.verify(CANONICAL, "wrong"), "wrong canonical password");
        check(GamePassword.verify(GamePassword.hash(PASSWORD), PASSWORD), "Java hash");
        System.out.println("Password compatibility OK");
    }

    private static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
    }
}
