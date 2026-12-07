package com.vsiaf.api.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponsableDTO {
    private Long id;
    private String codigoResponsable;
    private String ci;
    private String expedido;
    private String nombreCompleto;
    private String cargo;
    private String observacion;
    private String usuarioMod;
    private LocalDate fechaUltimaMod;
    private String estado;
    private Long oficinaId;
}