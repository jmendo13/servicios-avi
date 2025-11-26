
package utils;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

import javax.crypto.Cipher;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Security;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public class PasswordEncryptor {

    private static PublicKey publicKey;

    static {
        try {
            Security.addProvider(new BouncyCastleProvider());
         //   String publicKeyPemPath = System.getProperty("user.dir") + "/src/test/resources/public_key.pem";
            String publicKeyPemPath = System.getProperty("user.dir") + "/src/test/resources/uat/public_key.pem";
            byte[] keyBytes = PemUtils.readPublicKey(publicKeyPemPath);
            X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            publicKey = keyFactory.generatePublic(spec);
        } catch (Exception e) {
            throw new RuntimeException("Error cargando la llave pública", e);
        }
    }

    public static String encrypt(String pinClaro) {
        try {
            Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding", "BC");
            cipher.init(Cipher.ENCRYPT_MODE, publicKey);
            byte[] encryptedBytes = cipher.doFinal(pinClaro.getBytes());
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            throw new RuntimeException("Error encriptando el PIN", e);
        }
    }
}
