package com.vsiaf.api.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OficinaDTO {
    private Long id;
    private String codigoOficina;
    private String nombre;
    private Long unidadId;
}