package com.vsiaf.api.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResponsableDTO {
    private Long id;
    private String ci;
    private String nombreCompleto;
    private String cargo;
    private String estado;
    private Long oficinaId;
}