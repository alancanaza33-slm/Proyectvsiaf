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
public class OficinaDTO {
    private Long id;
    private String codigoOficina;
    private String nombre;
    private String observacion;
    private String usuarioMod;
    private LocalDate fechaUltimaMod;
    private String estado;
    private Long unidadId;
}