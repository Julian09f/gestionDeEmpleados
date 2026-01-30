package com.cidenet.employees.dto;

import com.cidenet.employees.model.enums.Area;
import com.cidenet.employees.model.enums.PaisEmpleo;
import com.cidenet.employees.model.enums.TipoIdentificacion;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * DTO para enviar las opciones de los selectores al frontend.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OptionsResponse {

    private List<EnumOption> paises;
    private List<EnumOption> tiposIdentificacion;
    private List<EnumOption> areas;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EnumOption {
        private String value;
        private String label;
    }
}
