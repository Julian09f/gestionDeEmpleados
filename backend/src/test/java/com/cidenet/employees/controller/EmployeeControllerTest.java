package com.cidenet.employees.controller;

import com.cidenet.employees.dto.EmployeeRequest;
import com.cidenet.employees.dto.EmployeeResponse;
import com.cidenet.employees.dto.PageResponse;
import com.cidenet.employees.model.enums.Area;
import com.cidenet.employees.model.enums.PaisEmpleo;
import com.cidenet.employees.model.enums.TipoIdentificacion;
import com.cidenet.employees.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de integración para el controlador de empleados.
 */
@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmployeeService employeeService;

    private EmployeeRequest validRequest;
    private EmployeeResponse sampleResponse;

    @BeforeEach
    void setUp() {
        validRequest = EmployeeRequest.builder()
                .primerApellido("PEREZ")
                .segundoApellido("MONTOYA")
                .primerNombre("JUAN")
                .otrosNombres("CARLOS")
                .paisEmpleo(PaisEmpleo.COLOMBIA)
                .tipoIdentificacion(TipoIdentificacion.CEDULA_CIUDADANIA)
                .numeroIdentificacion("123456789")
                .fechaIngreso(LocalDate.now())
                .area(Area.ADMINISTRACION)
                .build();

        sampleResponse = EmployeeResponse.builder()
                .id(1L)
                .primerApellido("PEREZ")
                .segundoApellido("MONTOYA")
                .primerNombre("JUAN")
                .otrosNombres("CARLOS")
                .paisEmpleo(PaisEmpleo.COLOMBIA)
                .paisEmpleoDisplay("Colombia")
                .tipoIdentificacion(TipoIdentificacion.CEDULA_CIUDADANIA)
                .tipoIdentificacionDisplay("Cédula de Ciudadanía")
                .numeroIdentificacion("123456789")
                .correoElectronico("juan.perez@cidenet.com.co")
                .fechaIngreso(LocalDate.now())
                .area(Area.ADMINISTRACION)
                .areaDisplay("Administración")
                .estado("Activo")
                .fechaRegistro(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("POST /api/employees - Debe crear empleado con datos válidos")
    void shouldCreateEmployee_WhenValidData() throws Exception {
        when(employeeService.createEmployee(any(EmployeeRequest.class)))
                .thenReturn(sampleResponse);

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.primerNombre").value("JUAN"))
                .andExpect(jsonPath("$.correoElectronico").value("juan.perez@cidenet.com.co"));
    }

    @Test
    @DisplayName("POST /api/employees - Debe rechazar cuando primer nombre tiene caracteres inválidos")
    void shouldRejectEmployee_WhenInvalidFirstName() throws Exception {
        validRequest.setPrimerNombre("juan"); // minúsculas no permitidas

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").isArray());
    }

    @Test
    @DisplayName("POST /api/employees - Debe rechazar cuando falta campo requerido")
    void shouldRejectEmployee_WhenMissingRequired() throws Exception {
        validRequest.setPrimerNombre(null);

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/employees - Debe listar empleados con paginación")
    void shouldListEmployees_WithPagination() throws Exception {
        PageResponse<EmployeeResponse> pageResponse = PageResponse.<EmployeeResponse>builder()
                .content(Collections.singletonList(sampleResponse))
                .pageNumber(0)
                .pageSize(10)
                .totalElements(1)
                .totalPages(1)
                .first(true)
                .last(true)
                .build();

        when(employeeService.listEmployees(any(), any(), any(), any(), any(), 
                any(), any(), any(), any(), anyInt(), anyInt()))
                .thenReturn(pageResponse);

        mockMvc.perform(get("/api/employees")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.pageSize").value(10));
    }

    @Test
    @DisplayName("GET /api/employees/{id} - Debe obtener empleado por ID")
    void shouldGetEmployeeById() throws Exception {
        when(employeeService.getEmployeeById(1L)).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.primerNombre").value("JUAN"));
    }

    @Test
    @DisplayName("PUT /api/employees/{id} - Debe actualizar empleado")
    void shouldUpdateEmployee() throws Exception {
        when(employeeService.updateEmployee(eq(1L), any(EmployeeRequest.class)))
                .thenReturn(sampleResponse);

        mockMvc.perform(put("/api/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("DELETE /api/employees/{id} - Debe eliminar empleado")
    void shouldDeleteEmployee() throws Exception {
        mockMvc.perform(delete("/api/employees/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("GET /api/employees/options - Debe obtener opciones de formulario")
    void shouldGetFormOptions() throws Exception {
        mockMvc.perform(get("/api/employees/options"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paises").isArray())
                .andExpect(jsonPath("$.tiposIdentificacion").isArray())
                .andExpect(jsonPath("$.areas").isArray());
    }
}
