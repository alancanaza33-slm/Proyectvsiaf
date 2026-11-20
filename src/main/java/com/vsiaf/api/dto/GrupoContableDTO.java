package com.vsiaf.api.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GrupoContableDTO {
    private Long id;
    private String codigoGrupo;
    private String nombre;
    private Integer vidaUtilAnios;
    private BigDecimal porcentajeDepreciacion;
}