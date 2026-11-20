package com.vsiaf.api.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActivoFijoDTO {
    private Long id;
    private String codigo;
    private String descripcion;
    private LocalDate fechaIncorporacion;
    private BigDecimal costoInicial;
    private BigDecimal ufvInicial;
    private String estado; // BUENO, REGULAR, MALO, BAJA
    private String observaciones;
    private LocalDate fechaBaja;
    private String motivoBaja;
    private Long unidadId;
    private Long grupoContableId;
    private Long auxiliarId;
    private Long oficinaId;
    private Long responsableId;
}