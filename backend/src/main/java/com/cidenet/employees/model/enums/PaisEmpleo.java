package com.cidenet.employees.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Enumeration para el país de empleo.
 * Define los países disponibles y sus dominios de correo correspondientes.
 */
@Getter
@RequiredArgsConstructor
public enum PaisEmpleo {
    
    COLOMBIA("Colombia", "cidenet.com.co"),
    ESTADOS_UNIDOS("Estados Unidos", "cidenet.com.us");
    
    private final String displayName;
    private final String dominio;
}
