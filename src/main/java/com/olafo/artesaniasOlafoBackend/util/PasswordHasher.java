package com.olafo.artesaniasOlafoBackend.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Cifrado de contraseñas con PBKDF2-HMAC-SHA256 y sal aleatoria, usando solo la
 * librería
 * estándar de Java (aún no se usa Spring Security). Formato guardado en
 * password_hash:
 * pbkdf2_sha256$iteraciones$sal$hash (todo en Base64). Nunca se guarda la
 * contraseña en claro.
 */
public final class PasswordHasher {

    private static final int ITERACIONES = 120_000;
    private static final int BITS_HASH = 256;
    private static final int BYTES_SAL = 16;
    private static final String PREFIJO = "pbkdf2_sha256";

    private PasswordHasher() {
    }

    public static String hash(String contrasena) {
        byte[] sal = new byte[BYTES_SAL];
        new SecureRandom().nextBytes(sal);
        byte[] hash = derivar(contrasena, sal, ITERACIONES);
        return PREFIJO + "$" + ITERACIONES + "$" + Base64.getEncoder().encodeToString(sal)
                + "$" + Base64.getEncoder().encodeToString(hash);
    }

    /**
     * Comprueba una contraseña contra un hash guardado (se usará al implementar el
     * inicio de sesión).
     */
    public static boolean verificar(String contrasena, String guardado) {
        if (contrasena == null || guardado == null) {
            return false;
        }
        String[] partes = guardado.split("\\$");
        if (partes.length != 4 || !PREFIJO.equals(partes[0])) {
            return false;
        }
        try {
            byte[] esperado = Base64.getDecoder().decode(partes[3]);
            byte[] calculado = derivar(contrasena, Base64.getDecoder().decode(partes[2]),
                    Integer.parseInt(partes[1]));
            return MessageDigest.isEqual(esperado, calculado);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] derivar(String contrasena, byte[] sal, int iteraciones) {
        try {
            PBEKeySpec spec = new PBEKeySpec(contrasena.toCharArray(), sal, iteraciones, BITS_HASH);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo cifrar la contraseña", e);
        }
    }
}
