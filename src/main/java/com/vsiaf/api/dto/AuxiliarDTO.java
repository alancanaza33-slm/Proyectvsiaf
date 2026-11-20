package com.vsiaf.api.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuxiliarDTO {
    private Long id;
    private String codigoAuxiliar;
    private String nombre;
    private Long grupoContableId;
}