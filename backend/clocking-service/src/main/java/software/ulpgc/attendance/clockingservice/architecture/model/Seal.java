package software.ulpgc.attendance.clockingservice.architecture.model;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.regex.Pattern;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME;

public record Seal(String hash) {
    private static final Pattern SHA_256 = Pattern.compile("[0-9a-f]{64}");

    public Seal {
        if (hash == null || !SHA_256.matcher(hash).matches()) throw new IllegalArgumentException("Invalid seal: " + hash);
    }

    public static Seal initial() {
        return new Seal("0".repeat(64));
    }

    public Seal next(String id, Clocking clocking) {
        return new Seal(sha256(String.join("|", hash, id, clocking.employee(), clocking.time().format(ISO_LOCAL_DATE_TIME),
                clocking.type().name(), clocking.origin().name())));
    }

    private static String sha256(String text) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text.getBytes(UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}
