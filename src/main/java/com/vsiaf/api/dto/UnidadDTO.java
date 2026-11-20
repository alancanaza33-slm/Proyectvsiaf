package com.vsiaf.api.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UnidadDTO {
    private Long id;
    private String codigoEntidad;
    private String nombreEntidad;
    private String sigla;
    private String ciudad;
    private Integer gestionActual;
}