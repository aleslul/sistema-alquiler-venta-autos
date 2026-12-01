package com.becerra.alquilerventa.seguridad;

public final class Permisos {
    private Permisos() { }

    public static boolean permitido(String rol, String metodo, String ruta, String accion) {
        if (rol == null) return false;

        // El Administrador tiene acceso total
        if (rol.equalsIgnoreCase("Administrador")) {
            return true;
        }

        // Si es Operador o Asesor de Ventas, restringimos
        if (rol.equalsIgnoreCase("Operador_Alquiler") || rol.equalsIgnoreCase("Asesor_Ventas")) {
            return permitidoTrabajador(ruta, accion);
        }

        // Si es Cliente (Natural o Jurídico), solo acceso a páginas públicas/perfil
        return ruta.equals("/") || ruta.equals("/index.jsp") || ruta.startsWith("/catalogo");
    }

    private static boolean permitidoTrabajador(String ruta, String accion) {
        // Un trabajador normal NO debería poder eliminar ni crear sucursales o usuarios clave
        if (ruta.equals("/TestJPA.jsp")) {
            return false;
        }
        if (ruta.equals("/personas") || ruta.equals("/sucursales")) {
            return accion == null || accion.equals("listar"); // Solo lectura
        }
        return true; 
    }
}