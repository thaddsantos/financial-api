package com.financialapi.bff.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TEST: EncryptionUtilTest
 * 
 * Verifica que la encriptación AES-256 funcione correctamente
 * 
 * Casos de prueba:
 * 1. Encriptar un código único válido
 * 2. Desencriptar el código encriptado (round-trip)
 * 3. Verificar que encriptaciones repetidas producen el mismo resultado
 * 4. Manejar null correctamente
 */
@SpringBootTest
@TestPropertySource(properties = {
    "app.encryption.key=tu_clave_aes_32_caracteres_minimo1234"
})
@DisplayName("Tests para EncryptionUtil - AES-256")
class EncryptionUtilTest {

    @Autowired
    private EncryptionUtil encryptionUtil;

    private static final String TEST_CODIGO_UNICO = "CLI001";

    @Test
    @DisplayName("Debe encriptar un código único válido")
    void testEncriptarCodigoUnico() {
        // Arrange & Act
        String encriptado = encryptionUtil.encrypt(TEST_CODIGO_UNICO);

        // Assert
        assertNotNull(encriptado, "El texto encriptado no debe ser null");
        assertNotEquals("", encriptado, "El texto encriptado no debe estar vacío");
        assertNotEquals(TEST_CODIGO_UNICO, encriptado, "El encriptado debe ser diferente al original");
    }

    @Test
    @DisplayName("Debe desencriptar correctamente (round-trip)")
    void testDesencriptarCodigoUnico() {
        // Arrange
        String encriptado = encryptionUtil.encrypt(TEST_CODIGO_UNICO);

        // Act
        String desencriptado = encryptionUtil.decrypt(encriptado);

        // Assert
        assertEquals(TEST_CODIGO_UNICO, desencriptado, 
            "El desencriptado debe coincidir con el original");
    }

    @Test
    @DisplayName("Encriptaciones repetidas del mismo código producen mismo resultado")
    void testEncriptacionesDeterminísticas() {
        // Arrange & Act
        String encriptado1 = encryptionUtil.encrypt(TEST_CODIGO_UNICO);
        String encriptado2 = encryptionUtil.encrypt(TEST_CODIGO_UNICO);

        // Assert
        assertEquals(encriptado1, encriptado2, 
            "ECB debe producir encriptaciones determinísticas");
    }

    @Test
    @DisplayName("Debe encriptar diferentes códigos a diferentes valores")
    void testEncriptacionesDistintas() {
        // Arrange & Act
        String encriptado1 = encryptionUtil.encrypt("CLI001");
        String encriptado2 = encryptionUtil.encrypt("CLI002");

        // Assert
        assertNotEquals(encriptado1, encriptado2, 
            "Códigos diferentes deben producir encriptados diferentes");
    }

    @Test
    @DisplayName("Debe lanzar excepción al encriptar null")
    void testEncriptarNull() {
        // Assert
        assertThrows(Exception.class, () -> {
            encryptionUtil.encrypt(null);
        }, "Debe lanzar excepción");
    }

    @Test
    @DisplayName("Debe lanzar excepción al desencriptar texto corrupto")
    void testDesencriptarCorrupto() {
        // Arrange
        String textoCorrompido = "XXXXXX====";

        // Act & Assert
        assertThrows(Exception.class, () -> {
            encryptionUtil.decrypt(textoCorrompido);
        }, "Debe fallar con base64 corrupto");
    }

    @Test
    @DisplayName("Debe manejar strings con caracteres especiales")
    void testEncriptarCaracteresEspeciales() {
        // Arrange
        String codigoEspecial = "CLI-001-ÑÉÜ";

        // Act
        String encriptado = encryptionUtil.encrypt(codigoEspecial);
        String desencriptado = encryptionUtil.decrypt(encriptado);

        // Assert
        assertEquals(codigoEspecial, desencriptado, 
            "Debe manejar correctamente caracteres especiales");
    }
}
