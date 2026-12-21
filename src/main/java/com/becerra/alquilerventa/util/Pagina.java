package com.becerra.alquilerventa.util;

import java.util.ArrayList;
import java.util.List;

public record Pagina<T>(
        List<T> elementos,
        int paginaActual,
        int tamanoPagina,
        long totalElementos,
        int totalPaginas
) {
    public static <T> Pagina<T> of(List<T> elementos, int paginaActual, int tamanoPagina, long totalElementos) {
        int tam = Math.max(1, tamanoPagina);
        int totalPags = totalElementos <= 0 ? 1 : (int) Math.ceil((double) totalElementos / tam);
        int actual = Math.max(1, Math.min(paginaActual, totalPags));
        return new Pagina<>(elementos == null ? List.of() : List.copyOf(elementos), actual, tam, Math.max(0, totalElementos), totalPags);
    }

    // Accesores estilo record (requeridos por RecordELResolver en Jakarta EL 5 / Tomcat 10.1)
    public boolean vacia() { return elementos.isEmpty(); }
    public boolean tieneAnterior() { return paginaActual > 1; }
    public boolean tieneSiguiente() { return paginaActual < totalPaginas; }
    public int paginaAnterior() { return Math.max(1, paginaActual - 1); }
    public int paginaSiguiente() { return Math.min(totalPaginas, paginaActual + 1); }

    public long desde() {
        if (totalElementos == 0 || elementos.isEmpty()) return 0;
        return ((long) (paginaActual - 1) * tamanoPagina) + 1;
    }

    public long hasta() {
        if (totalElementos == 0 || elementos.isEmpty()) return 0;
        return Math.min(totalElementos, desde() + elementos.size() - 1);
    }

    public List<Integer> paginasVisibles() {
        int inicio = Math.max(1, paginaActual - 2);
        int fin = Math.min(totalPaginas, inicio + 4);
        inicio = Math.max(1, fin - 4);
        List<Integer> nums = new ArrayList<>();
        for (int i = inicio; i <= fin; i++) {
            nums.add(i);
        }
        return nums;
    }

    // Accesores JavaBean de respaldo
    public List<T> getElementos() { return elementos; }
    public int getPaginaActual() { return paginaActual; }
    public int getTamanoPagina() { return tamanoPagina; }
    public long getTotalElementos() { return totalElementos; }
    public int getTotalPaginas() { return totalPaginas; }
    public boolean isVacia() { return vacia(); }
    public boolean isTieneAnterior() { return tieneAnterior(); }
    public boolean isTieneSiguiente() { return tieneSiguiente(); }
    public int getPaginaAnterior() { return paginaAnterior(); }
    public int getPaginaSiguiente() { return paginaSiguiente(); }
    public long getDesde() { return desde(); }
    public long getHasta() { return hasta(); }
    public List<Integer> getPaginasVisibles() { return paginasVisibles(); }
}
