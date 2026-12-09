package easyride.auth;

/** Encoded verifier only. A raw password is never part of a stored account. */
public record PasswordDigest(String saltBase64, String hashBase64, int iterations) {}
