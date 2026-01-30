package com.cidenet.employees.dto;

import com.cidenet.employees.model.enums.Area;
import com.cidenet.employees.model.enums.PaisEmpleo;
import com.cidenet.employees.model.enums.TipoIdentificacion;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO para recibir datos de creación/actualización de empleado.
 * Contiene todas las validaciones según los requisitos del negocio.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeRequest {

    /**
     * Primer apellido: Solo A-Z mayúscula, sin acentos ni Ñ.
     */
    @NotBlank(message = "El primer apellido es requerido")
    @Size(max = 20, message = "El primer apellido no puede exceder 20 caracteres")
    @Pattern(regexp = "^[A-Z]+$", message = "El primer apellido solo permite letras A-Z mayúscula, sin acentos ni Ñ")
    private String primerApellido;

    /**
     * Segundo apellido: Solo A-Z mayúscula, sin acentos ni Ñ.
     */
    @NotBlank(message = "El segundo apellido es requerido")
    @Size(max = 20, message = "El segundo apellido no puede exceder 20 caracteres")
    @Pattern(regexp = "^[A-Z]+$", message = "El segundo apellido solo permite letras A-Z mayúscula, sin acentos ni Ñ")
    private String segundoApellido;

    /**
     * Primer nombre: Solo A-Z mayúscula, sin acentos ni Ñ.
     */
    @NotBlank(message = "El primer nombre es requerido")
    @Size(max = 20, message = "El primer nombre no puede exceder 20 caracteres")
    @Pattern(regexp = "^[A-Z]+$", message = "El primer nombre solo permite letras A-Z mayúscula, sin acentos ni Ñ")
    private String primerNombre;

    /**
     * Otros nombres: Solo A-Z mayúscula y espacios, sin acentos ni Ñ. Opcional.
     */
    @Size(max = 50, message = "Otros nombres no puede exceder 50 caracteres")
    @Pattern(regexp = "^[A-Z ]*$", message = "Otros nombres solo permite letras A-Z mayúscula y espacios, sin acentos ni Ñ")
    private String otrosNombres;

    /**
     * País del empleo: Colombia o Estados Unidos.
     */
    @NotNull(message = "El país del empleo es requerido")
    private PaisEmpleo paisEmpleo;

    /**
     * Tipo de identificación.
     */
    @NotNull(message = "El tipo de identificación es requerido")
    private TipoIdentificacion tipoIdentificacion;

    /**
     * Número de identificación: alfanumérico (a-z, A-Z, 0-9, -).
     */
    @NotBlank(message = "El número de identificación es requerido")
    @Size(max = 20, message = "El número de identificación no puede exceder 20 caracteres")
    @Pattern(regexp = "^[a-zA-Z0-9-]+$", message = "El número de identificación solo permite caracteres alfanuméricos y guión")
    private String numeroIdentificacion;

    /**
     * Fecha de ingreso: no mayor a hoy, no menor a un mes atrás.
     */
    @NotNull(message = "La fecha de ingreso es requerida")
    private LocalDate fechaIngreso;

    /**
     * Área de la empresa.
     */
    @NotNull(message = "El área es requerida")
    private Area area;
}
