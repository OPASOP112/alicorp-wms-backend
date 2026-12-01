package com.alicorp.wms.service;

import com.alicorp.wms.mapper.BultoConsolidadoMapper;
import com.alicorp.wms.repository.BultoConsolidadoRepository;
import com.alicorp.wms.repository.DetalleOrdenRepository;
import com.alicorp.wms.repository.OrdenRepository;
import com.alicorp.wms.repository.UsuarioRepository;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

class BultoConsolidadoBarcodeTest {
    private final BultoConsolidadoService service = new BultoConsolidadoService(
            mock(BultoConsolidadoRepository.class),
            mock(OrdenRepository.class),
            mock(DetalleOrdenRepository.class),
            mock(UsuarioRepository.class),
            mock(BultoConsolidadoMapper.class),
            mock(LogAuditoriaService.class),
            mock(VerificacionConsolidacionService.class));

    @Test
    void generatedLabelKeepsThePackageCodeReadable() throws Exception {
        String packageCode = "BULK-ORD-0000000002";
        byte[] png = Base64.getDecoder().decode(service.generarCodigoBarrasBase64(packageCode));
        var image = ImageIO.read(new ByteArrayInputStream(png));

        assertNotNull(image);
        assertEquals(900, image.getWidth());
        assertEquals(220, image.getHeight());

        var bitmap = new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(image)));
        var result = new MultiFormatReader().decode(
                bitmap,
                Map.of(DecodeHintType.POSSIBLE_FORMATS, List.of(BarcodeFormat.CODE_128)));

        assertEquals(packageCode, result.getText());
    }
}
