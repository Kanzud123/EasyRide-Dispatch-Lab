package easyride.auth;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import easyride.domain.Checks;

public final class Pbkdf2PasswordHasher implements PasswordHasher {
    public static final int ITERATIONS = 600_000;
    private final SecureRandom random = new SecureRandom();
    public PasswordDigest hash(char[] password) {
        byte[] salt = new byte[16]; random.nextBytes(salt);
        byte[] value = derive(password, salt, ITERATIONS);
        try { return new PasswordDigest(Base64.getEncoder().encodeToString(salt), Base64.getEncoder().encodeToString(value), ITERATIONS); }
        finally { Arrays.fill(value, (byte) 0); }
    }
    public boolean matches(char[] password, PasswordDigest digest) {
        Checks.require(digest.iterations() >= 100_000 && digest.iterations() <= 1_000_000, "Unsupported password record.");
        byte[] salt = Base64.getDecoder().decode(digest.saltBase64());
        byte[] expected = Base64.getDecoder().decode(digest.hashBase64());
        Checks.require(salt.length == 16 && expected.length == 32, "Invalid password record.");
        byte[] actual = derive(password, salt, digest.iterations());
        try { return MessageDigest.isEqual(expected, actual); }
        finally { Arrays.fill(actual, (byte) 0); Arrays.fill(expected, (byte) 0); }
    }
    private byte[] derive(char[] password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, 256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (GeneralSecurityException ex) { throw new IllegalStateException("Password verification is unavailable.", ex); }
        finally { spec.clearPassword(); }
    }
}
