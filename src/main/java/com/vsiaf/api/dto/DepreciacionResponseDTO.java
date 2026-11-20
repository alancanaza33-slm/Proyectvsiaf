package com.vsiaf.api.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepreciacionResponseDTO {
    private Long activoId;
    private String codigo;
    private String descripcion;
    private String grupoContable;
    private LocalDate fechaIncorporacion;
    private long aniosTranscurridos;
    private Integer vidaUtilAnios;
    private BigDecimal costoInicial;
    private BigDecimal ufvInicial;
    private BigDecimal ufvActual;
    private BigDecimal valorActualizadoUfv;
    private BigDecimal depreciacionAcumulada;
    private BigDecimal valorNetoEnLibros;
}