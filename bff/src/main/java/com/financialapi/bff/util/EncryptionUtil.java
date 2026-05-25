package com.financialapi.bff.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * UTILIDAD: EncryptionUtil
 * 
 * Encripta/Desencripta el codigoUnico usando AES-256
 * 
 * ¿Por qué encriptar?
 * - El codigoUnico es sensible (identificador del cliente)
 * - La API NO expone IDs internos de BD
 * - Añade una capa de seguridad
 * 
 * ¿Por qué AES-256?
 * - Estándar militar
 * - Rápido y seguro
 * - Ampliamente soportado
 * 
 * IMPORTANTE: En producción, la clave debe:
 * - Estar en variables de entorno (no en código)
 * - Ser muy larga (32+ caracteres)
 * - Ser almacenada de forma segura
 */
@Component
public class EncryptionUtil {

    private static final Logger log = LoggerFactory.getLogger(EncryptionUtil.class);

    @Value("${app.encryption.key}")
    private String encryptionKey;

    private static final String ALGORITHM = "AES/ECB/PKCS5Padding";

    /**
     * Encriptar texto
     * 
     * Proceso:
     * 1. Convertir la clave a bytes (truncar a 32 si es necesario)
     * 2. Crear cipher en modo ENCRYPT
     * 3. Encriptar los bytes del texto
     * 4. Codificar en Base64 para transportar
     * 
     * @param texto Texto a encriptar (ej: "CLIENTE123")
     * @return Texto encriptado en Base64
     */
    public String encrypt(String texto) {
        try {
            log.debug("Encrypting text");

            // Preparar la clave (primeros 32 bytes = 256 bits)
            byte[] keyBytes = encryptionKey.getBytes(StandardCharsets.UTF_8);
            byte[] key = new byte[32];
            System.arraycopy(keyBytes, 0, key, 0, Math.min(keyBytes.length, 32));

            // Crear cipher AES
            SecretKeySpec secretKey = new SecretKeySpec(key, 0, key.length, "AES");
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);

            // Encriptar
            byte[] encryptedBytes = cipher.doFinal(texto.getBytes(StandardCharsets.UTF_8));

            // Usar Base64 URL-safe para evitar '/' y '+' en el path de la URL
            return Base64.getUrlEncoder().withoutPadding().encodeToString(encryptedBytes);
        } catch (Exception e) {
            log.error("Error encrypting text: {}", e.getMessage());
            throw new RuntimeException("Encryption error", e);
        }
    }

    /**
     * Desencriptar texto
     * 
     * Proceso inverso al encrypt():
     * 1. Decodificar de Base64
     * 2. Desencriptar con la clave
     * 
     * @param textoEncriptado Texto encriptado en Base64
     * @return Texto desencriptado
     */
    public String decrypt(String textoEncriptado) {
        try {
            log.debug("Decrypting text");

            // Preparar la clave
            byte[] keyBytes = encryptionKey.getBytes(StandardCharsets.UTF_8);
            byte[] key = new byte[32];
            System.arraycopy(keyBytes, 0, key, 0, Math.min(keyBytes.length, 32));

            // Decodificar de Base64 URL-safe. Si falla, intentar Base64 estándar por compatibilidad.
            byte[] decodedBytes;
            try {
                decodedBytes = Base64.getUrlDecoder().decode(textoEncriptado);
            } catch (IllegalArgumentException e) {
                decodedBytes = Base64.getDecoder().decode(textoEncriptado);
            }

            // Desencriptar
            SecretKeySpec secretKey = new SecretKeySpec(key, 0, key.length, "AES");
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKey);

            byte[] decryptedBytes = cipher.doFinal(decodedBytes);
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("Error decrypting text: {}", e.getMessage());
            throw new RuntimeException("Decryption error", e);
        }
    }
}
