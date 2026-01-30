package com.cidenet.employees.model;

import com.cidenet.employees.model.enums.Area;
import com.cidenet.employees.model.enums.PaisEmpleo;
import com.cidenet.employees.model.enums.TipoIdentificacion;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidad JPA que representa un empleado de Cidenet S.A.S.
 * 
 * Contiene todas las validaciones y restricciones a nivel de base de datos
 * para garantizar la integridad de los datos.
 */
@Entity
@Table(name = "employees", 
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_tipo_numero_identificacion",
            columnNames = {"tipo_identificacion", "numero_identificacion"}
        ),
        @UniqueConstraint(
            name = "uk_correo_electronico",
            columnNames = {"correo_electronico"}
        )
    }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Primer apellido del empleado.
     * Solo caracteres A-Z mayúscula, sin acentos ni Ñ.
     * Máximo 20 caracteres. Requerido.
     */
    @Column(name = "primer_apellido", length = 20, nullable = false)
    private String primerApellido;

    /**
     * Segundo apellido del empleado.
     * Solo caracteres A-Z mayúscula, sin acentos ni Ñ.
     * Máximo 20 caracteres. Requerido.
     */
    @Column(name = "segundo_apellido", length = 20, nullable = false)
    private String segundoApellido;

    /**
     * Primer nombre del empleado.
     * Solo caracteres A-Z mayúscula, sin acentos ni Ñ.
     * Máximo 20 caracteres. Requerido.
     */
    @Column(name = "primer_nombre", length = 20, nullable = false)
    private String primerNombre;

    /**
     * Otros nombres del empleado.
     * Solo caracteres A-Z mayúscula y espacios, sin acentos ni Ñ.
     * Máximo 50 caracteres. Opcional.
     */
    @Column(name = "otros_nombres", length = 50)
    private String otrosNombres;

    /**
     * País para el cual el empleado prestará sus servicios.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "pais_empleo", length = 20, nullable = false)
    private PaisEmpleo paisEmpleo;

    /**
     * Tipo de identificación del empleado.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_identificacion", length = 30, nullable = false)
    private TipoIdentificacion tipoIdentificacion;

    /**
     * Número de identificación del empleado.
     * Alfanumérico: a-z, A-Z, 0-9, guión (-).
     * Máximo 20 caracteres. Único junto con tipo de identificación.
     */
    @Column(name = "numero_identificacion", length = 20, nullable = false)
    private String numeroIdentificacion;

    /**
     * Correo electrónico generado automáticamente.
     * Formato: primer_nombre.primer_apellido@dominio
     * Único en el sistema. Máximo 300 caracteres.
     */
    @Column(name = "correo_electronico", length = 300, nullable = false, unique = true)
    private String correoElectronico;

    /**
     * Fecha de ingreso del empleado.
     * No puede ser mayor a la fecha actual ni menor a un mes atrás.
     */
    @Column(name = "fecha_ingreso", nullable = false)
    private LocalDate fechaIngreso;

    /**
     * Área de la empresa para la cual fue contratado.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "area", length = 50, nullable = false)
    private Area area;

    /**
     * Estado del empleado. Siempre es "Activo" al registrar.
     */
    @Column(name = "estado", length = 10, nullable = false)
    @Builder.Default
    private String estado = "Activo";

    /**
     * Fecha y hora del registro inicial.
     * Se establece automáticamente al crear el empleado.
     */
    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    /**
     * Fecha y hora de la última edición.
     * Se actualiza automáticamente al modificar el empleado.
     */
    @Column(name = "fecha_edicion")
    private LocalDateTime fechaEdicion;

    /**
     * Establece la fecha de registro antes de persistir.
     */
    @PrePersist
    protected void onCreate() {
        this.fechaRegistro = LocalDateTime.now();
        if (this.estado == null) {
            this.estado = "Activo";
        }
    }

    /**
     * Establece la fecha de edición antes de actualizar.
     */
    @PreUpdate
    protected void onUpdate() {
        this.fechaEdicion = LocalDateTime.now();
    }
}
