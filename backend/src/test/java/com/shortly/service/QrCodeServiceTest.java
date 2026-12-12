package com.shortly.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

class QrCodeServiceTest {

    private final QrCodeService service = new QrCodeService();

    @Test
    void generatesPngQrCode() throws Exception {
        byte[] png = service.generate("https://shortly.test/abc123", 300, 300);

        assertTrue(png.length > 0);
        assertEquals((byte) 137, png[0]);
        assertEquals(300, ImageIO.read(new ByteArrayInputStream(png)).getWidth());
    }
}
