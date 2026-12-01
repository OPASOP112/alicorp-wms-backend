package com.alicorp.wms.entity;
@jakarta.persistence.Entity @jakarta.persistence.Table(name="carga_bulto")
@lombok.Data @lombok.Builder @lombok.NoArgsConstructor @lombok.AllArgsConstructor
public class CargaBulto { @jakarta.persistence.Id @jakarta.persistence.Column(name="id_bulto") private Integer idBulto;
 @jakarta.persistence.Column(name="id_camion",nullable=false) private Integer idCamion;
 @jakarta.persistence.Column(name="id_usuario",nullable=false) private Integer idUsuario;
 @jakarta.persistence.Column(name="fecha_carga",nullable=false) private java.time.LocalDateTime fechaCarga; }
