package com.becerra.alquilerventa.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Properties;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class IdCodec {

    public static final String ENTIDAD_PERSONA = "persona";
    public static final String ENTIDAD_CLIENTE = "cliente";
    public static final String ENTIDAD_RESERVA_ALQUILER = "reserva_alquiler";
    public static final String ENTIDAD_RESERVA_VENTA = "reserva_venta";
    public static final String ENTIDAD_VEHICULO = "vehiculo";
    public static final String ENTIDAD_COMPROBANTE_ALQUILER = "comprobante_alquiler";
    public static final String ENTIDAD_COMPROBANTE_VENTA = "comprobante_venta";

    private static final String ALGORITMO = "AES/GCM/NoPadding";
    private static final int TAMANO_IV = 12;
    private static final int TAG_BITS = 128;
    private static final int TAMANO_INT = Integer.BYTES;
    private static final int LONGITUD_TOTAL = TAMANO_IV + TAMANO_INT + (TAG_BITS / 8);

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final SecretKey CLAVE = cargarClave();

    private IdCodec() {}

    private static SecretKey cargarClave() {
        Properties cfg = new Properties();
        try (InputStream in = IdCodec.class.getClassLoader().getResourceAsStream("jwt.properties")) {
            if (in == null) {
                throw new IllegalStateException("No se encontró jwt.properties en el classpath.");
            }
            cfg.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer jwt.properties.", e);
        }

        String secreto = cfg.getProperty("id.secret");
        if (secreto == null || secreto.isBlank()) {
            throw new IllegalStateException("Falta la propiedad id.secret en jwt.properties.");
        }

        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(secreto.trim().getBytes(StandardCharsets.UTF_8));
            return new SecretKeySpec(hash, "AES");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible.", e);
        }
    }

    public static String encode(String entidad, int id) {
        validarEntidad(entidad);
        if (id <= 0) {
            throw new IllegalArgumentException("El identificador debe ser positivo.");
        }

        try {
            byte[] iv = new byte[TAMANO_IV];
            RANDOM.nextBytes(iv);

            byte[] plano = ByteBuffer.allocate(TAMANO_INT).putInt(id).array();

            Cipher cipher = Cipher.getInstance(ALGORITMO);
            cipher.init(Cipher.ENCRYPT_MODE, CLAVE, new GCMParameterSpec(TAG_BITS, iv));
            cipher.updateAAD(entidad.trim().getBytes(StandardCharsets.UTF_8));
            byte[] cifrado = cipher.doFinal(plano);

            byte[] combinado = new byte[TAMANO_IV + cifrado.length];
            System.arraycopy(iv, 0, combinado, 0, TAMANO_IV);
            System.arraycopy(cifrado, 0, combinado, TAMANO_IV, cifrado.length);

            return Base64.getUrlEncoder().withoutPadding().encodeToString(combinado);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo cifrar el identificador.", e);
        }
    }

    public static int decode(String entidad, String token) {
        validarEntidad(entidad);
        if (token == null || token.isBlank()) {
            throw new IdInvalidoException("Token de identificador vacío.");
        }

        try {
            String limpio = token.trim();
            byte[] combinado = Base64.getUrlDecoder().decode(limpio);
            if (combinado.length != LONGITUD_TOTAL
                    || !Base64.getUrlEncoder().withoutPadding().encodeToString(combinado).equals(limpio)) {
                throw new IdInvalidoException("Formato o longitud de token inválida.");
            }

            byte[] iv = new byte[TAMANO_IV];
            byte[] cifrado = new byte[combinado.length - TAMANO_IV];
            System.arraycopy(combinado, 0, iv, 0, TAMANO_IV);
            System.arraycopy(combinado, TAMANO_IV, cifrado, 0, cifrado.length);

            Cipher cipher = Cipher.getInstance(ALGORITMO);
            cipher.init(Cipher.DECRYPT_MODE, CLAVE, new GCMParameterSpec(TAG_BITS, iv));
            cipher.updateAAD(entidad.trim().getBytes(StandardCharsets.UTF_8));
            byte[] plano = cipher.doFinal(cifrado);

            if (plano.length != TAMANO_INT) {
                throw new IdInvalidoException("Contenido de token inválido.");
            }

            int id = ByteBuffer.wrap(plano).getInt();
            if (id <= 0) {
                throw new IdInvalidoException("Identificador fuera de rango.");
            }
            return id;
        } catch (IdInvalidoException e) {
            throw e;
        } catch (IllegalArgumentException | GeneralSecurityException e) {
            throw new IdInvalidoException("El identificador proporcionado no es válido.", e);
        }
    }

    private static void validarEntidad(String entidad) {
        if (entidad == null || entidad.isBlank()) {
            throw new IllegalArgumentException("El nombre de la entidad es obligatorio.");
        }
    }
}
