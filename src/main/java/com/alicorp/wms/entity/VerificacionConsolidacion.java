package com.alicorp.wms.entity;
@jakarta.persistence.Entity @jakarta.persistence.Table(name="verificacion_consolidacion")
@lombok.Data @lombok.Builder @lombok.NoArgsConstructor @lombok.AllArgsConstructor
public class VerificacionConsolidacion { @jakarta.persistence.Id @jakarta.persistence.GeneratedValue(strategy=jakarta.persistence.GenerationType.IDENTITY) @jakarta.persistence.Column(name="id_verificacion") private Integer idVerificacion;
 @jakarta.persistence.Column(name="id_orden",nullable=false) private Integer idOrden;
 @jakarta.persistence.Column(name="id_producto",nullable=false) private Integer idProducto;
 @jakarta.persistence.Column(name="cantidad_verificada",nullable=false) private Integer cantidadVerificada;
 @jakarta.persistence.Column(name="id_usuario",nullable=false) private Integer idUsuario;
 @jakarta.persistence.Column(name="fecha_verificacion",nullable=false) private java.time.LocalDateTime fechaVerificacion; }
