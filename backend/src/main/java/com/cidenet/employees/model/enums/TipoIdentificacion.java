package com.cidenet.employees.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Enumeration para los tipos de identificación permitidos.
 */
@Getter
@RequiredArgsConstructor
public enum TipoIdentificacion {
    
    CEDULA_CIUDADANIA("Cédula de Ciudadanía"),
    CEDULA_EXTRANJERIA("Cédula de Extranjería"),
    PASAPORTE("Pasaporte"),
    PERMISO_ESPECIAL("Permiso Especial");
    
    private final String displayName;
}
