package com.vsiaf.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OficinaDTO {
    private Long id;
    private String codigoOficina;
    private String nombre;
    private String observacion;
    private String estado;
    private Long unidadId;
}