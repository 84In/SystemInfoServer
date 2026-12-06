package vn.com.stapimex.server.net;


import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

public class HmacPacketSigner {

    private static final String ALGORITHM = "HmacSHA256";

    private HmacPacketSigner() {
    }

    public static String signHmacSha256(String data, String secret) {
        if (data == null || secret == null || secret.isBlank()) {
            throw new IllegalArgumentException("Dữ liệu ký và khóa bí mật không được rỗng");
        }
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            SecretKeySpec keySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), ALGORITHM);
            mac.init(keySpec);
            byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(raw);
        } catch (Exception ex) {
            throw new IllegalStateException("Lỗi tạo chữ ký HMAC-SHA256", ex);
        }
    }

    public static boolean verifyHmacSha256(String data, String secret, String signatureHex) {
        if (signatureHex == null || signatureHex.isBlank()) {
            return false;
        }
        try {
            String expectedHex = signHmacSha256(data, secret);
            byte[] expectedBytes = expectedHex.toLowerCase().getBytes(StandardCharsets.UTF_8);
            byte[] actualBytes = signatureHex.trim().toLowerCase().getBytes(StandardCharsets.UTF_8);
            return MessageDigest.isEqual(expectedBytes, actualBytes);
        } catch (Exception ex) {
            return false;
        }
    }
}
