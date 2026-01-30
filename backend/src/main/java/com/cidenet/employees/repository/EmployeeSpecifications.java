package com.cidenet.employees.repository;

import com.cidenet.employees.model.Employee;
import com.cidenet.employees.model.enums.PaisEmpleo;
import com.cidenet.employees.model.enums.TipoIdentificacion;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

/**
 * Especificaciones JPA para construir consultas dinámicas de empleados.
 * Permite filtrar por múltiples campos de manera flexible.
 */
public class EmployeeSpecifications {

    private EmployeeSpecifications() {
        // Utility class
    }

    /**
     * Filtro por primer nombre (contiene, case insensitive).
     */
    public static Specification<Employee> primerNombreContains(String primerNombre) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(primerNombre)) return null;
            return cb.like(cb.lower(root.get("primerNombre")), 
                    "%" + primerNombre.toLowerCase() + "%");
        };
    }

    /**
     * Filtro por otros nombres (contiene, case insensitive).
     */
    public static Specification<Employee> otrosNombresContains(String otrosNombres) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(otrosNombres)) return null;
            return cb.like(cb.lower(root.get("otrosNombres")), 
                    "%" + otrosNombres.toLowerCase() + "%");
        };
    }

    /**
     * Filtro por primer apellido (contiene, case insensitive).
     */
    public static Specification<Employee> primerApellidoContains(String primerApellido) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(primerApellido)) return null;
            return cb.like(cb.lower(root.get("primerApellido")), 
                    "%" + primerApellido.toLowerCase() + "%");
        };
    }

    /**
     * Filtro por segundo apellido (contiene, case insensitive).
     */
    public static Specification<Employee> segundoApellidoContains(String segundoApellido) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(segundoApellido)) return null;
            return cb.like(cb.lower(root.get("segundoApellido")), 
                    "%" + segundoApellido.toLowerCase() + "%");
        };
    }

    /**
     * Filtro por tipo de identificación.
     */
    public static Specification<Employee> tipoIdentificacionEquals(TipoIdentificacion tipo) {
        return (root, query, cb) -> {
            if (tipo == null) return null;
            return cb.equal(root.get("tipoIdentificacion"), tipo);
        };
    }

    /**
     * Filtro por número de identificación (contiene).
     */
    public static Specification<Employee> numeroIdentificacionContains(String numeroIdentificacion) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(numeroIdentificacion)) return null;
            return cb.like(cb.lower(root.get("numeroIdentificacion")), 
                    "%" + numeroIdentificacion.toLowerCase() + "%");
        };
    }

    /**
     * Filtro por país de empleo.
     */
    public static Specification<Employee> paisEmpleoEquals(PaisEmpleo pais) {
        return (root, query, cb) -> {
            if (pais == null) return null;
            return cb.equal(root.get("paisEmpleo"), pais);
        };
    }

    /**
     * Filtro por correo electrónico (contiene, case insensitive).
     */
    public static Specification<Employee> correoElectronicoContains(String correo) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(correo)) return null;
            return cb.like(cb.lower(root.get("correoElectronico")), 
                    "%" + correo.toLowerCase() + "%");
        };
    }

    /**
     * Filtro por estado.
     */
    public static Specification<Employee> estadoEquals(String estado) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(estado)) return null;
            return cb.equal(root.get("estado"), estado);
        };
    }
}
