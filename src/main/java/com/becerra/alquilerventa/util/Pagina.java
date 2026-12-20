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

    public List<T> getElementos() { return elementos; }
    public int getPaginaActual() { return paginaActual; }
    public int getTamanoPagina() { return tamanoPagina; }
    public long getTotalElementos() { return totalElementos; }
    public int getTotalPaginas() { return totalPaginas; }

    public boolean isVacia() { return elementos.isEmpty(); }
    public boolean isTieneAnterior() { return paginaActual > 1; }
    public boolean isTieneSiguiente() { return paginaActual < totalPaginas; }
    public int getPaginaAnterior() { return Math.max(1, paginaActual - 1); }
    public int getPaginaSiguiente() { return Math.min(totalPaginas, paginaActual + 1); }

    public long getDesde() {
        if (totalElementos == 0 || elementos.isEmpty()) return 0;
        return ((long) (paginaActual - 1) * tamanoPagina) + 1;
    }

    public long getHasta() {
        if (totalElementos == 0 || elementos.isEmpty()) return 0;
        return Math.min(totalElementos, getDesde() + elementos.size() - 1);
    }

    public List<Integer> getPaginasVisibles() {
        int inicio = Math.max(1, paginaActual - 2);
        int fin = Math.min(totalPaginas, inicio + 4);
        inicio = Math.max(1, fin - 4);
        List<Integer> nums = new ArrayList<>();
        for (int i = inicio; i <= fin; i++) {
            nums.add(i);
        }
        return nums;
    }
}
