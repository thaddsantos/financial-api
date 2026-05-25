package com.financialapi.bff.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TEST: JwtUtilTest
 * 
 * Verifica que la generación y validación de JWT funcione correctamente
 * 
 * Casos de prueba:
 * 1. Generar JWT válido
 * 2. Extraer username del JWT
 * 3. Validar JWT válido
 * 4. Rechazar JWT inválido/expirado
 */
@SpringBootTest
@TestPropertySource(properties = {
    "app.security.jwt.secret=tu_clave_secreta_super_segura_minimo_32_caracteres_aqui1234",
    "app.security.jwt.expiration=86400000"
})
@DisplayName("Tests para JwtUtil - Autenticación")
class JwtUtilTest {

    @Autowired
    private JwtUtil jwtUtil;

    private static final String USERNAME_TEST = "usuario@ejemplo.com";

    @Test
    @DisplayName("Debe generar JWT válido para un usuario")
    void testGenerarTokenValido() {
        // Act
        String token = jwtUtil.generateToken(USERNAME_TEST);

        // Assert
        assertNotNull(token, "El token no debe ser null");
        assertNotEquals("", token, "El token no debe estar vacío");
        // JWT tiene 3 partes separadas por puntos: header.payload.signature
        assertTrue(token.split("\\.").length == 3, "JWT debe tener 3 partes");
    }

    @Test
    @DisplayName("Debe extraer username correctamente del JWT")
    void testExtraerUsernameDelToken() {
        // Arrange
        String token = jwtUtil.generateToken(USERNAME_TEST);

        // Act
        String usernameExtraído = jwtUtil.getUsernameFromToken(token);

        // Assert
        assertEquals(USERNAME_TEST, usernameExtraído, 
            "El username extraído debe coincidir con el original");
    }

    @Test
    @DisplayName("Debe validar JWT válido")
    void testValidarTokenValido() {
        // Arrange
        String token = jwtUtil.generateToken(USERNAME_TEST);

        // Act
        boolean esValido = jwtUtil.validateToken(token);

        // Assert
        assertTrue(esValido, "JWT válido debe pasar validación");
    }

    @Test
    @DisplayName("Debe rechazar JWT inválido/corrupto")
    void testRechazarTokenInvalido() {
        // Arrange
        String tokenCorrupto = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.invalixxxxxx.corrupto";

        // Act
        boolean esValido = jwtUtil.validateToken(tokenCorrupto);

        // Assert
        assertFalse(esValido, "JWT corrupto debe fallar validación");
    }

    @Test
    @DisplayName("Debe rechazar JWT con username null")
    void testExtraerUsernameDeTokenInvalido() {
        // Arrange
        String tokenCorrupto = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.invalixxxxxx.corrupto";

        // Act
        String username = jwtUtil.getUsernameFromToken(tokenCorrupto);

        // Assert
        assertNull(username, "Username debe ser null si JWT es inválido");
    }

    @Test
    @DisplayName("Tokens diferentes para usuarios diferentes")
    void testTokenesDiferentes() {
        // Arrange & Act
        String token1 = jwtUtil.generateToken("usuario1@ejemplo.com");
        String token2 = jwtUtil.generateToken("usuario2@ejemplo.com");

        // Assert
        assertNotEquals(token1, token2, "Usuarios diferentes deben tener tokens diferentes");
    }

    @Test
    @DisplayName("JWT de un usuario no debe deserializarse con otra clave")
    void testTokenNoCompatibleConOtraClave() {
        // Arrange
        String token = jwtUtil.generateToken(USERNAME_TEST);

        // Si modificamos el token, debe fallar la validación
        String tokenModificado = token.substring(0, token.length() - 5) + "xxxxx";

        // Act
        boolean esValido = jwtUtil.validateToken(tokenModificado);

        // Assert
        assertFalse(esValido, "Token modificado debe fallar validación");
    }
}
