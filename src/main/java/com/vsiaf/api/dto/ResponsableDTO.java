package com.vsiaf.api.dto;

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
    private String estado;
    private Long oficinaId;
}