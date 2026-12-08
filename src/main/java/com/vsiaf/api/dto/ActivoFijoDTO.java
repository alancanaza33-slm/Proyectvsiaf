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
    private String codigoAdi;
    private String descripcion;
    private LocalDate fechaIncorporacion;
    private BigDecimal costoInicial;
    private BigDecimal depAcumuladaInicial;
    private BigDecimal ufvInicial;
    private String estado; // BUENO, REGULAR, MALO
    private String estadoRegistro; // ELABORADO, APROBADO, BAJA
    private Boolean depreciar;
    private Boolean actualizar;
    private String organismoFinanciador;
    private String rube;
    private String nroConvenio;
    private String observaciones;
    private LocalDate fechaBaja;
    private String disposicionRespaldo;
    private String motivoBaja;
    private String usuarioMod;
    private LocalDate fechaUltimaMod;
    private Long unidadId;
    private Long grupoContableId;
    private Long auxiliarId;
    private Long oficinaId;
    private Long responsableId;
}