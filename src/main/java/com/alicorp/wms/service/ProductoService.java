package com.alicorp.wms.service;

import com.alicorp.wms.dto.ProductoDTO;
import com.alicorp.wms.dto.ProductoResponseDTO;
import com.alicorp.wms.entity.Inventario;
import com.alicorp.wms.entity.Producto;
import com.alicorp.wms.exception.BusinessException;
import com.alicorp.wms.exception.ResourceNotFoundException;
import com.alicorp.wms.mapper.ProductoMapper;
import com.alicorp.wms.repository.InventarioRepository;
import com.alicorp.wms.repository.ProductoRepository;
import com.alicorp.wms.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final InventarioRepository inventarioRepository;
    private final ProductoMapper productoMapper;
    private final LogAuditoriaService logAuditoriaService;

    @Transactional
    public ProductoResponseDTO crearProducto(ProductoDTO dto, String ip, String dispositivo) {
        if (productoRepository.existsByCodigoGtin(dto.getCodigoGtin())) {
            throw new BusinessException("Ya existe un producto con el GTIN: " + dto.getCodigoGtin());
        }

        Producto producto = new Producto();
        if (dto.getStockDisponible() != null && dto.getStockDisponible() < 0) throw new BusinessException("El stock inicial no puede ser negativo");
        BeanUtils.copyProperties(dto, producto, "idProducto");
        producto = productoRepository.save(producto);

        Inventario inventario = new Inventario();
        inventario.setProducto(producto);
        inventario.setStockDisponible(dto.getStockDisponible() != null ? dto.getStockDisponible() : 0);
        inventario.setStockReservado(0);
        inventario.setUbicacionPasillo(dto.getUbicacionPasillo());
        inventario.setUbicacionEstante(dto.getUbicacionEstante());
        inventario.setUbicacionNivel(dto.getUbicacionNivel());
        inventario = inventarioRepository.save(inventario);

        Integer authUserId = SecurityUtils.getCurrentUserId().orElse(null);
        logAuditoriaService.registrar(authUserId, "CREAR_PRODUCTO", "producto", producto.getIdProducto(),
                null, "Activo", ip, dispositivo, "Producto registrado: " + producto.getNombre());

        ProductoResponseDTO responseDTO = productoMapper.toDto(producto, inventario);
        int stockDispInit = inventario.getStockDisponible() != null ? inventario.getStockDisponible() : 0;
        int stockResInit = inventario.getStockReservado() != null ? inventario.getStockReservado() : 0;
        responseDTO.setStockFisico(stockDispInit + stockResInit);
        responseDTO.setEstadoStock(calcularEstadoStock(inventario.getStockDisponible(), producto.getStockMinimo()));
        return responseDTO;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponseDTO> listarTodos() {
        return productoRepository.findAll().stream().map(prod -> {
            Inventario inv = inventarioRepository.findByProductoIdProducto(prod.getIdProducto()).orElse(null);
            ProductoResponseDTO dto = productoMapper.toDto(prod, inv);
            int stockDisp = inv != null && inv.getStockDisponible() != null ? inv.getStockDisponible() : 0;
            int stockRes = inv != null && inv.getStockReservado() != null ? inv.getStockReservado() : 0;
            int stockMin = prod.getStockMinimo() != null ? prod.getStockMinimo() : 0;
            dto.setStockFisico(stockDisp + stockRes);
            dto.setEstadoStock(calcularEstadoStock(stockDisp, stockMin));
            return dto;
        }).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProductoResponseDTO obtenerPorId(Long id) {
        Producto prod = productoRepository.findById(id.intValue())
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con ID: " + id));
        Inventario inv = inventarioRepository.findByProductoIdProducto(prod.getIdProducto()).orElse(null);
        ProductoResponseDTO dto = productoMapper.toDto(prod, inv);
        int stockDisp = inv != null && inv.getStockDisponible() != null ? inv.getStockDisponible() : 0;
        int stockRes = inv != null && inv.getStockReservado() != null ? inv.getStockReservado() : 0;
        int stockMin = prod.getStockMinimo() != null ? prod.getStockMinimo() : 0;
        dto.setStockFisico(stockDisp + stockRes);
        dto.setEstadoStock(calcularEstadoStock(stockDisp, stockMin));
        return dto;
    }

    public static String calcularEstadoStock(int stockDisponible, int stockMinimo) {
        if (stockDisponible == 0) {
            return "SIN_STOCK";
        }
        if (stockDisponible < stockMinimo) {
            return "BAJO_STOCK";
        }
        return "DISPONIBLE";
    }
}
