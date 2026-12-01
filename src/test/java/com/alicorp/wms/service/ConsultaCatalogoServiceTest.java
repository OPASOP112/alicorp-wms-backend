package com.alicorp.wms.service;
import com.alicorp.wms.entity.*;
import com.alicorp.wms.dto.*;
import com.alicorp.wms.repository.*;
import com.alicorp.wms.mapper.*;
import com.alicorp.wms.exception.BusinessException;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
class ConsultaCatalogoServiceTest {
 final ClienteRepository clients=mock(ClienteRepository.class);final ProductoRepository products=mock(ProductoRepository.class);final UsuarioRepository users=mock(UsuarioRepository.class);final CamionRepository trucks=mock(CamionRepository.class);final ClienteMapper clientMapper=mock(ClienteMapper.class);
 final ConsultaCatalogoService service=new ConsultaCatalogoService(clients,products,users,trucks,clientMapper,mock(ProductoMapper.class),mock(UsuarioMapper.class),mock(CamionMapper.class),mock(InventarioRepository.class));
 @Test void rejectsInvalidPageBounds(){for(int size:new int[]{0,-1,101})assertThrows(BusinessException.class,()->ConsultaCatalogoService.page(0,size,"idCliente"));assertThrows(BusinessException.class,()->ConsultaCatalogoService.page(-1,15,"idCliente"));}
 @Test void rejectsExcessiveSearch(){assertThrows(BusinessException.class,()->ConsultaCatalogoService.search("x".repeat(101),"nombre"));}
 @Test void databaseReceivesPageAndStableOrderWithoutLoadingAllRows(){var client=Cliente.builder().idCliente(31).build();when(clients.findAll(org.mockito.ArgumentMatchers.<Specification<Cliente>>any(),any(Pageable.class))).thenReturn(new PageImpl<>(List.of(client),PageRequest.of(2,15),50));var dto=new ClienteResponseDTO();dto.setIdCliente(31);when(clientMapper.toDto(client)).thenReturn(dto);var result=service.clientes("PRUEBA",2,15);assertEquals(50L,result.getTotalRegistros());assertEquals(4,result.getTotalPaginas());assertEquals(31,result.getContenido().get(0).getIdCliente());var page=org.mockito.ArgumentCaptor.forClass(Pageable.class);verify(clients).findAll(org.mockito.ArgumentMatchers.<Specification<Cliente>>any(),page.capture());assertEquals(2,page.getValue().getPageNumber());assertEquals(Sort.by("idCliente").ascending(),page.getValue().getSort());verify(clients,never()).findAll();}
 @Test void searchEscapesSqlLikeWildcards(){jakarta.persistence.criteria.Root<Producto> root=mock(jakarta.persistence.criteria.Root.class);var cb=mock(jakarta.persistence.criteria.CriteriaBuilder.class);jakarta.persistence.criteria.Path<String> name=mock(jakarta.persistence.criteria.Path.class);when(root.<String>get("nombre")).thenReturn(name);when(cb.lower(name)).thenReturn(name);ConsultaCatalogoService.<Producto>search("50%_", "nombre").toPredicate(root,null,cb);verify(cb).like(name,"%50\\%\\_%",'\\');}
}
