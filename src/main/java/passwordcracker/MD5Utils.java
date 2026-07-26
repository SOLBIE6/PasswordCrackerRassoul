package passwordcracker;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;


public final class MD5Utils {

    private MD5Utils() {
    }

    
    public static String md5(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] hashBytes = digest.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            // MD5 est toujours disponible sur une JVM standard, ceci ne devrait jamais arriver
            throw new RuntimeException("Algorithme MD5 non disponible", e);
        }
    }
}
