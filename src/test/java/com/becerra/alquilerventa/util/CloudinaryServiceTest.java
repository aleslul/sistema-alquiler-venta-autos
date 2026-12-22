package com.becerra.alquilerventa.util;

import org.junit.Test;

import static org.junit.Assert.*;

public class CloudinaryServiceTest {

    @Test
    public void optimizaUrlDeCloudinaryParaTarjetas() {
        String original = "https://res.cloudinary.com/demo/image/upload/v1700000000/alquilerventa/vehiculos/auto1.jpg";
        String esperada = "https://res.cloudinary.com/demo/image/upload/f_auto,q_auto,w_640,c_limit/v1700000000/alquilerventa/vehiculos/auto1.jpg";
        assertEquals(esperada, CloudinaryService.urlOptimizadaTarjeta(original));
    }

    @Test
    public void noDuplicaTransformacionSiYaExiste() {
        String yaOptimizada = "https://res.cloudinary.com/demo/image/upload/f_auto,q_auto,w_640,c_limit/v1700000000/auto1.jpg";
        assertEquals(yaOptimizada, CloudinaryService.urlOptimizadaTarjeta(yaOptimizada));

        String otraTransformacion = "https://res.cloudinary.com/demo/image/upload/f_auto,q_auto:good/v1700000000/auto1.jpg";
        assertEquals(otraTransformacion, CloudinaryService.urlOptimizadaTarjeta(otraTransformacion));

        String yaWebp = "https://res.cloudinary.com/demo/image/upload/f_webp,q_auto/v1700000000/auto1.webp";
        assertEquals(yaWebp, CloudinaryService.urlOptimizadaTarjeta(yaWebp));

        String soloWebp = "https://res.cloudinary.com/demo/image/upload/q_auto,f_webp/v1700000000/auto1.webp";
        assertEquals(soloWebp, CloudinaryService.urlOptimizadaTarjeta(soloWebp));
    }

    @Test
    public void respetaUrlsExternasOVacias() {
        assertNull(CloudinaryService.urlOptimizadaTarjeta(null));
        assertEquals("", CloudinaryService.urlOptimizadaTarjeta(""));
        String externa = "https://cdn.ejemplo.com/image/upload/auto.jpg";
        assertEquals(externa, CloudinaryService.urlOptimizadaTarjeta(externa));
    }
}
