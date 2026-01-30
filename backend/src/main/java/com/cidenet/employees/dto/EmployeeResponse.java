package com.cidenet.employees.dto;

import com.cidenet.employees.model.Employee;
import com.cidenet.employees.model.enums.Area;
import com.cidenet.employees.model.enums.PaisEmpleo;
import com.cidenet.employees.model.enums.TipoIdentificacion;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO para respuestas con datos de empleado.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeResponse {

    private Long id;
    private String primerApellido;
    private String segundoApellido;
    private String primerNombre;
    private String otrosNombres;
    private PaisEmpleo paisEmpleo;
    private String paisEmpleoDisplay;
    private TipoIdentificacion tipoIdentificacion;
    private String tipoIdentificacionDisplay;
    private String numeroIdentificacion;
    private String correoElectronico;
    private LocalDate fechaIngreso;
    private Area area;
    private String areaDisplay;
    private String estado;
    
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
    private LocalDateTime fechaRegistro;
    
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
    private LocalDateTime fechaEdicion;

    /**
     * Convierte una entidad Employee a EmployeeResponse.
     */
    public static EmployeeResponse fromEntity(Employee employee) {
        return EmployeeResponse.builder()
                .id(employee.getId())
                .primerApellido(employee.getPrimerApellido())
                .segundoApellido(employee.getSegundoApellido())
                .primerNombre(employee.getPrimerNombre())
                .otrosNombres(employee.getOtrosNombres())
                .paisEmpleo(employee.getPaisEmpleo())
                .paisEmpleoDisplay(employee.getPaisEmpleo().getDisplayName())
                .tipoIdentificacion(employee.getTipoIdentificacion())
                .tipoIdentificacionDisplay(employee.getTipoIdentificacion().getDisplayName())
                .numeroIdentificacion(employee.getNumeroIdentificacion())
                .correoElectronico(employee.getCorreoElectronico())
                .fechaIngreso(employee.getFechaIngreso())
                .area(employee.getArea())
                .areaDisplay(employee.getArea().getDisplayName())
                .estado(employee.getEstado())
                .fechaRegistro(employee.getFechaRegistro())
                .fechaEdicion(employee.getFechaEdicion())
                .build();
    }
}
