package com.alicorp.wms.repository;
import com.alicorp.wms.entity.ParadaReparto;
import com.alicorp.wms.dto.ParadaRepartoResponseDTO;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
import java.time.LocalDate;
public interface ParadaRepartoRepository extends JpaRepository<ParadaReparto,Integer> {
 List<ParadaReparto> findByIdRutaOrderBySecuenciaAsc(Integer idRuta);
 @Query("select new com.alicorp.wms.dto.ParadaRepartoResponseDTO(p.idOrden,p.idRuta,p.secuencia,r.fechaRuta,r.camion.idCamion,r.camion.placa,o.numeroOrden,o.cliente.razonSocial,o.cliente.direccion,o.estado) from ParadaReparto p,RutaEntrega r,Orden o where r.idRuta=p.idRuta and o.idOrden=p.idOrden  and p.idRuta=:id order by p.secuencia")
 List<ParadaRepartoResponseDTO> forRoute(@Param("id") Integer id);
 @Query("select new com.alicorp.wms.dto.ParadaRepartoResponseDTO(p.idOrden,p.idRuta,p.secuencia,r.fechaRuta,r.camion.idCamion,r.camion.placa,o.numeroOrden,o.cliente.razonSocial,o.cliente.direccion,o.estado) from ParadaReparto p,RutaEntrega r,Orden o where r.idRuta=p.idRuta and o.idOrden=p.idOrden  and (o.estado in ('Camión Asignado','Despachado','En Tránsito') or r.fechaRuta>=:today)  and r.repartidor.idUsuario=:id order by r.fechaRuta,r.idRuta,p.secuencia")
 List<ParadaRepartoResponseDTO> forDriver(@Param("id") Integer id,@Param("today") LocalDate today);
 @Query("select new com.alicorp.wms.dto.ParadaRepartoResponseDTO(p.idOrden,p.idRuta,p.secuencia,r.fechaRuta,r.camion.idCamion,r.camion.placa,o.numeroOrden,o.cliente.razonSocial,o.cliente.direccion,o.estado) from ParadaReparto p,RutaEntrega r,Orden o where r.idRuta=p.idRuta and o.idOrden=p.idOrden  and (o.estado in ('Camión Asignado','Despachado','En Tránsito') or r.fechaRuta>=:today)  order by r.fechaRuta,r.idRuta,p.secuencia")
 List<ParadaRepartoResponseDTO> forManagers(@Param("today") LocalDate today);
}
