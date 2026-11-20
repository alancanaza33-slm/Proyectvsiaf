package com.vsiaf.api.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AsignacionDTO {
    private Long oficinaId;
    private Long responsableId;
    private String observaciones;
}