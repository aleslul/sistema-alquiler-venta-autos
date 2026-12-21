package com.becerra.alquilerventa.util;

public class IdInvalidoException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public IdInvalidoException(String mensaje) {
        super(mensaje);
    }

    public IdInvalidoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
