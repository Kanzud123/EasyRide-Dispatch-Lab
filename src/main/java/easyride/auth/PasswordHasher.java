package easyride.auth;

public interface PasswordHasher {
    PasswordDigest hash(char[] password);
    boolean matches(char[] password, PasswordDigest digest);
}
