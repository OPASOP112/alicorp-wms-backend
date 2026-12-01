package com.alicorp.wms.entity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="sesion_revocada") @Data @NoArgsConstructor @AllArgsConstructor
public class SesionRevocada {
 @Id @Column(length=64,nullable=false,columnDefinition="char(64)") private String huella;
 @Column(name="expira_en",nullable=false) private Long expiraEn;
}
