package com.vsiaf.api.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "activos_fijos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActivoFijo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String codigo;

    @Column(length = 40)
    private String codigoAdi;

    @Column(nullable = false, length = 250)
    private String descripcion;

    @Column(nullable = false)
    private LocalDate fechaIncorporacion;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal costoInicial;

    @Column(precision = 14, scale = 2)
    private BigDecimal depAcumuladaInicial;

    @Column(precision = 12, scale = 5)
    private BigDecimal ufvInicial;

    @Column(nullable = false, length = 20)
    private String estado; // BUENO, REGULAR, MALO

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String estadoRegistro = "ELABORADO"; // ELABORADO, APROBADO, BAJA

    @Column(nullable = false)
    @Builder.Default
    private Boolean depreciar = true;

    @Column(nullable = false)
    @Builder.Default
    private Boolean actualizar = true;

    @Column(length = 60)
    private String organismoFinanciador;

    @Column(length = 60)
    private String rube;

    @Column(length = 80)
    private String nroConvenio;

    @Column(length = 300)
    private String observaciones;

    private LocalDate fechaBaja;

    @Column(length = 120)
    private String disposicionRespaldo;

    @Column(length = 250)
    private String motivoBaja;

    @Column(length = 60)
    private String usuarioMod;

    private LocalDate fechaUltimaMod;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unidad_id", nullable = false)
    private Unidad unidad;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grupo_contable_id", nullable = false)
    private GrupoContable grupoContable;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "auxiliar_id", nullable = false)
    private Auxiliar auxiliar;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "oficina_id", nullable = false)
    private Oficina oficina;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_id", nullable = false)
    private Responsable responsable;
}