package com.cidenet.employees.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Enumeration para las áreas de la empresa.
 */
@Getter
@RequiredArgsConstructor
public enum Area {
    
    ADMINISTRACION("Administración"),
    FINANCIERA("Financiera"),
    COMPRAS("Compras"),
    INFRAESTRUCTURA("Infraestructura"),
    OPERACION("Operación"),
    TALENTO_HUMANO("Talento Humano"),
    SERVICIOS_VARIOS("Servicios Varios");
    
    private final String displayName;
}
