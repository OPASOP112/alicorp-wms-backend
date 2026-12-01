package com.alicorp.wms.repository;
import com.alicorp.wms.entity.CargaBulto;
public interface CargaBultoRepository extends org.springframework.data.jpa.repository.JpaRepository<CargaBulto,Integer> {
java.util.List<CargaBulto> findByIdCamion(Integer idCamion);
}
