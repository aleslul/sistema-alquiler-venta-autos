package com.becerra.alquilerventa.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.Properties;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Servicio reutilizable para subir y eliminar imágenes en Cloudinary mediante su REST API.
 * No requiere SDK externo (usa HttpClient de Java 17) y permite organizar archivos por subcarpeta
 * (por ejemplo: "vehiculos", "incidencias", "inspecciones").
 */
public class CloudinaryService {

    private static final String ARCHIVO_CONFIG = "cloudinary.properties";
    private static final String CLOUDINARY_UPLOAD_SEGMENT = "/image/upload/";
    private static final String TRANSFORMACION_TARJETA = "f_auto,q_auto,w_640,c_limit/";
    private static final Pattern PATRON_SECURE_URL = Pattern.compile("\"secure_url\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern PATRON_PUBLIC_ID  = Pattern.compile("\"public_id\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern PATRON_ERROR_MSG  = Pattern.compile("\"message\"\\s*:\\s*\"([^\"]+)\"");

    private final HttpClient httpClient;
    private final String cloudName;
    private final String apiKey;
    private final String apiSecret;
    private final String carpetaBase;

    public record ResultadoSubida(String url, String publicId) {}

    public CloudinaryService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();

        Properties props = cargarProperties();
        this.cloudName   = resolverValor("CLOUDINARY_CLOUD_NAME", props.getProperty("cloudinary.cloud_name"));
        this.apiKey      = resolverValor("CLOUDINARY_API_KEY", props.getProperty("cloudinary.api_key"));
        this.apiSecret   = resolverValor("CLOUDINARY_API_SECRET", props.getProperty("cloudinary.api_secret"));

        String base = resolverValor("CLOUDINARY_BASE_FOLDER", props.getProperty("cloudinary.base_folder"));
        this.carpetaBase = (base == null || base.isBlank()) ? "alquilerventa" : base.trim();
    }

    public boolean estaConfigurado() {
        return esValido(cloudName) && esValido(apiKey) && esValido(apiSecret);
    }

    /**
     * Si la URL pertenece a Cloudinary ({@code /image/upload/}), devuelve una variante
     * optimizada para tarjetas ({@code /image/upload/f_auto,q_auto,w_640,c_limit/}).
     * Si la URL es nula, vacía, externa o ya contiene la transformación, la devuelve sin cambios.
     */
    public static String urlOptimizadaTarjeta(String url) {
        if (url == null || url.isBlank()) {
            return url;
        }
        if (!url.contains("cloudinary.com")) {
            return url;
        }
        int idx = url.indexOf(CLOUDINARY_UPLOAD_SEGMENT);
        if (idx < 0) {
            return url;
        }
        String prefijo = url.substring(0, idx + CLOUDINARY_UPLOAD_SEGMENT.length());
        String resto = url.substring(idx + CLOUDINARY_UPLOAD_SEGMENT.length());
        int barra = resto.indexOf('/');
        String primerSegmento = (barra >= 0 ? resto.substring(0, barra) : resto).toLowerCase();
        if (resto.startsWith(TRANSFORMACION_TARJETA)
                || primerSegmento.contains("f_auto")
                || primerSegmento.contains("f_webp")
                || resto.startsWith("q_auto,")
                || resto.startsWith("w_")) {
            return url;
        }
        return prefijo + TRANSFORMACION_TARJETA + resto;
    }

    /**
     * Sube una imagen a Cloudinary dentro de "{carpetaBase}/{subcarpeta}".
     */
    public ResultadoSubida subirImagen(byte[] bytes, String nombreArchivo, String contentType, String subcarpeta)
            throws IOException {
        if (!estaConfigurado()) {
            throw new IOException(
                "Cloudinary no está configurado. Completa src/main/resources/cloudinary.properties " +
                "(o las variables de entorno CLOUDINARY_CLOUD_NAME, CLOUDINARY_API_KEY y CLOUDINARY_API_SECRET)."
            );
        }

        String folder = construirCarpeta(subcarpeta);
        String timestamp = String.valueOf(Instant.now().getEpochSecond());
        String firma = sha1Hex("folder=" + folder + "&timestamp=" + timestamp + apiSecret);

        String boundary = "----AgyCloudinaryBoundary" + UUID.randomUUID().toString().replace("-", "");
        byte[] cuerpo = construirMultipart(boundary, bytes, nombreArchivo, contentType, folder, timestamp, firma);

        String endpoint = "https://api.cloudinary.com/v1_1/" + cloudName + "/image/upload";
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(cuerpo))
                .build();

        HttpResponse<String> res = enviar(req);
        if (res.statusCode() < 200 || res.statusCode() >= 300) {
            throw new IOException("Cloudinary rechazó la subida (HTTP " + res.statusCode() + "): " + extraerError(res.body()));
        }

        String secureUrl = extraerJsonString(PATRON_SECURE_URL, res.body());
        String publicId  = extraerJsonString(PATRON_PUBLIC_ID, res.body());
        if (secureUrl == null || secureUrl.isBlank()) {
            throw new IOException("No se pudo obtener la URL devuelta por Cloudinary.");
        }
        return new ResultadoSubida(secureUrl, publicId);
    }

    /**
     * Elimina una imagen en Cloudinary por su public_id. Si no está configurado o falla,
     * devuelve false sin interrumpir el flujo principal.
     */
    public boolean eliminarImagen(String publicId) {
        if (publicId == null || publicId.isBlank() || !estaConfigurado()) {
            return false;
        }
        try {
            String timestamp = String.valueOf(Instant.now().getEpochSecond());
            String firma = sha1Hex("public_id=" + publicId + "&timestamp=" + timestamp + apiSecret);

            String form = "public_id=" + urlEnc(publicId)
                    + "&api_key=" + urlEnc(apiKey)
                    + "&timestamp=" + urlEnc(timestamp)
                    + "&signature=" + urlEnc(firma);

            String endpoint = "https://api.cloudinary.com/v1_1/" + cloudName + "/image/destroy";
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .timeout(Duration.ofSeconds(20))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(form, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> res = enviar(req);
            return res.statusCode() >= 200 && res.statusCode() < 300;
        } catch (IOException e) {
            return false;
        }
    }

    // ===================== MÉTODOS DE APOYO =====================

    private HttpResponse<String> enviar(HttpRequest req) throws IOException {
        try {
            return httpClient.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("La conexión con Cloudinary fue interrumpida.", e);
        }
    }

    private byte[] construirMultipart(String boundary, byte[] archivo, String nombreArchivo,
                                      String contentType, String folder, String timestamp, String firma)
            throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        agregarCampo(out, boundary, "api_key", apiKey);
        agregarCampo(out, boundary, "folder", folder);
        agregarCampo(out, boundary, "timestamp", timestamp);
        agregarCampo(out, boundary, "signature", firma);

        String nombreSeguro = (nombreArchivo == null || nombreArchivo.isBlank()) ? "imagen.jpg" : nombreArchivo.replace("\"", "");
        String mime = (contentType == null || contentType.isBlank()) ? "application/octet-stream" : contentType;

        escribir(out, "--" + boundary + "\r\n");
        escribir(out, "Content-Disposition: form-data; name=\"file\"; filename=\"" + nombreSeguro + "\"\r\n");
        escribir(out, "Content-Type: " + mime + "\r\n\r\n");
        out.write(archivo);
        escribir(out, "\r\n--" + boundary + "--\r\n");
        return out.toByteArray();
    }

    private void agregarCampo(ByteArrayOutputStream out, String boundary, String nombre, String valor)
            throws IOException {
        escribir(out, "--" + boundary + "\r\n");
        escribir(out, "Content-Disposition: form-data; name=\"" + nombre + "\"\r\n\r\n");
        escribir(out, valor + "\r\n");
    }

    private void escribir(ByteArrayOutputStream out, String texto) throws IOException {
        out.write(texto.getBytes(StandardCharsets.UTF_8));
    }

    private String construirCarpeta(String subcarpeta) {
        if (subcarpeta == null || subcarpeta.isBlank()) {
            return carpetaBase;
        }
        String limpia = subcarpeta.trim().replaceAll("^/+|/+$", "");
        return carpetaBase + "/" + limpia;
    }

    private Properties cargarProperties() {
        Properties props = new Properties();
        try (InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream(ARCHIVO_CONFIG)) {
            if (is != null) {
                props.load(is);
            }
        } catch (IOException ignored) {
            // Si no existe cloudinary.properties, se usarán las variables de entorno si están definidas
        }
        return props;
    }

    private String resolverValor(String envVar, String propVal) {
        String env = System.getenv(envVar);
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        return propVal == null ? "" : propVal.trim();
    }

    private boolean esValido(String valor) {
        return valor != null && !valor.isBlank() && !valor.startsWith("TU_");
    }

    private String sha1Hex(String entrada) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] digest = md.digest(entrada.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-1 no disponible en esta JVM", e);
        }
    }

    private String extraerJsonString(Pattern patron, String json) {
        if (json == null) return null;
        Matcher m = patron.matcher(json);
        if (!m.find()) return null;
        return m.group(1).replace("\\/", "/");
    }

    private String extraerError(String json) {
        String msg = extraerJsonString(PATRON_ERROR_MSG, json);
        return (msg != null && !msg.isBlank()) ? msg : "Revise las credenciales de Cloudinary.";
    }

    private String urlEnc(String v) {
        return URLEncoder.encode(v, StandardCharsets.UTF_8);
    }
}
