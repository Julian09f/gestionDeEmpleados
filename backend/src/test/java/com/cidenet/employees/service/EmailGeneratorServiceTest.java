package com.cidenet.employees.service;

import com.cidenet.employees.model.enums.PaisEmpleo;
import com.cidenet.employees.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias para el servicio de generación de correos electrónicos.
 */
@ExtendWith(MockitoExtension.class)
class EmailGeneratorServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmailGeneratorService emailGeneratorService;

    @BeforeEach
    void setUp() {
        // Setup se hace con las anotaciones de Mockito
    }

    @Test
    @DisplayName("Debe generar email básico cuando no hay duplicados")
    void shouldGenerateBasicEmail_WhenNoDuplicates() {
        // Given
        when(employeeRepository.findEmailsByBaseEmail(anyString(), any()))
                .thenReturn(Collections.emptyList());

        // When
        String email = emailGeneratorService.generateEmail(
                "JUAN", "PEREZ", PaisEmpleo.COLOMBIA, null);

        // Then
        assertEquals("juan.perez@cidenet.com.co", email);
    }

    @Test
    @DisplayName("Debe generar email con dominio US para Estados Unidos")
    void shouldGenerateUSEmail_WhenCountryIsUS() {
        // Given
        when(employeeRepository.findEmailsByBaseEmail(anyString(), any()))
                .thenReturn(Collections.emptyList());

        // When
        String email = emailGeneratorService.generateEmail(
                "JOHN", "DOE", PaisEmpleo.ESTADOS_UNIDOS, null);

        // Then
        assertEquals("john.doe@cidenet.com.us", email);
    }

    @Test
    @DisplayName("Debe generar email con secuencia cuando existe duplicado")
    void shouldGenerateSequentialEmail_WhenDuplicateExists() {
        // Given
        List<String> existingEmails = Arrays.asList("juan.perez@cidenet.com.co");
        when(employeeRepository.findEmailsByBaseEmail(anyString(), any()))
                .thenReturn(existingEmails);

        // When
        String email = emailGeneratorService.generateEmail(
                "JUAN", "PEREZ", PaisEmpleo.COLOMBIA, null);

        // Then
        assertEquals("juan.perez.1@cidenet.com.co", email);
    }

    @Test
    @DisplayName("Debe encontrar el siguiente número secuencial disponible")
    void shouldFindNextAvailableSequence() {
        // Given
        List<String> existingEmails = Arrays.asList(
                "juan.perez@cidenet.com.co",
                "juan.perez.1@cidenet.com.co",
                "juan.perez.2@cidenet.com.co"
        );
        when(employeeRepository.findEmailsByBaseEmail(anyString(), any()))
                .thenReturn(existingEmails);

        // When
        String email = emailGeneratorService.generateEmail(
                "JUAN", "PEREZ", PaisEmpleo.COLOMBIA, null);

        // Then
        assertEquals("juan.perez.3@cidenet.com.co", email);
    }

    @Test
    @DisplayName("Debe usar número intermedio disponible en secuencia")
    void shouldUseIntermediateSequenceNumber() {
        // Given - existe .1 y .3, pero no .2
        List<String> existingEmails = Arrays.asList(
                "juan.perez@cidenet.com.co",
                "juan.perez.1@cidenet.com.co",
                "juan.perez.3@cidenet.com.co"
        );
        when(employeeRepository.findEmailsByBaseEmail(anyString(), any()))
                .thenReturn(existingEmails);

        // When
        String email = emailGeneratorService.generateEmail(
                "JUAN", "PEREZ", PaisEmpleo.COLOMBIA, null);

        // Then
        assertEquals("juan.perez.2@cidenet.com.co", email);
    }

    @Test
    @DisplayName("Debe manejar apellido compuesto (DE LA CALLE -> delacalle)")
    void shouldHandleCompoundLastName() {
        // Given
        when(employeeRepository.findEmailsByBaseEmail(anyString(), any()))
                .thenReturn(Collections.emptyList());

        // When
        String email = emailGeneratorService.generateEmail(
                "JUAN", "DE LA CALLE", PaisEmpleo.COLOMBIA, null);

        // Then
        assertEquals("juan.delacalle@cidenet.com.co", email);
    }

    @Test
    @DisplayName("Debe manejar apellido compuesto con duplicado")
    void shouldHandleCompoundLastNameWithDuplicate() {
        // Given
        List<String> existingEmails = Arrays.asList("juan.delacalle@cidenet.com.co");
        when(employeeRepository.findEmailsByBaseEmail(anyString(), any()))
                .thenReturn(existingEmails);

        // When
        String email = emailGeneratorService.generateEmail(
                "JUAN", "DE LA CALLE", PaisEmpleo.COLOMBIA, null);

        // Then
        assertEquals("juan.delacalle.1@cidenet.com.co", email);
    }

    @Test
    @DisplayName("Debe validar formato de email correcto")
    void shouldValidateCorrectEmailFormat() {
        assertTrue(emailGeneratorService.isValidEmailFormat("juan.perez@cidenet.com.co"));
        assertTrue(emailGeneratorService.isValidEmailFormat("juan.perez.1@cidenet.com.us"));
    }

    @Test
    @DisplayName("Debe rechazar formato de email incorrecto")
    void shouldRejectInvalidEmailFormat() {
        assertFalse(emailGeneratorService.isValidEmailFormat(null));
        assertFalse(emailGeneratorService.isValidEmailFormat(""));
        assertFalse(emailGeneratorService.isValidEmailFormat("invalidemail"));
    }

    @Test
    @DisplayName("Debe rechazar email demasiado largo")
    void shouldRejectTooLongEmail() {
        String longEmail = "a".repeat(301);
        assertFalse(emailGeneratorService.isValidEmailFormat(longEmail));
    }
}
