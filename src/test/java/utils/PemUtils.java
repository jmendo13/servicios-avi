
package utils;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.Base64;

public class PemUtils {
    public static byte[] readPublicKey(String filePath) throws Exception {
        StringBuilder pemContent = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith("-----")) { // Ignora encabezados y pies
                    pemContent.append(line.trim());
                }
            }
        }
        return Base64.getDecoder().decode(pemContent.toString());
    }
}
