package com.example.citasmedicas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginService {

    // Enum para identificar quién se logueó
    public enum TipoUsuario {
        ADMINISTRADOR,
        CLIENTE,
        NO_ENCONTRADO
    }

    /**
     * Método principal para validar el ingreso.
     * Busca primero en la tabla de Administradores y luego en Clientes.
     * @param usuarioInput El nombre de usuario (Ej: SamRobles1234)
     * @param contrasena La contraseña
     * @return TipoUsuario (ADMINISTRADOR, CLIENTE o NO_ENCONTRADO)
     */
    public TipoUsuario autenticar(String usuarioInput, String contrasena) {

        // 1. Buscar en la tabla ADMINISTRADORES
        String sqlAdmin = "SELECT ID_ADMIN FROM ADMINISTRADORES WHERE USUARIO = ? AND CONTRASENA = ?";

        if (verificarCredenciales(sqlAdmin, usuarioInput, contrasena)) {
            return TipoUsuario.ADMINISTRADOR;
        }

        // 2. Buscar en la tabla CLIENTES
        String sqlCliente = "SELECT ID_CLIENTE FROM CLIENTES WHERE USUARIO = ? AND CONTRASENA = ?";

        if (verificarCredenciales(sqlCliente, usuarioInput, contrasena)) {
            return TipoUsuario.CLIENTE;
        }

        // 3. Si no está en ninguna
        return TipoUsuario.NO_ENCONTRADO;
    }

    /**
     * Método auxiliar que ejecuta la consulta SQL de forma segura.
     */
    private boolean verificarCredenciales(String sql, String userInput, String contrasena) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            // Obtenemos la conexión desde tu clase ConexionBD
            conn = conexion.getConnection();

            // Si la conexión falló (es nula), salimos para evitar errores
            if (conn == null) {
                System.out.println("LoginService: No se pudo conectar a la BD.");
                return false;
            }

            // Preparamos la consulta
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, userInput);  // Primer ? es el Usuario
            pstmt.setString(2, contrasena); // Segundo ? es la Contraseña

            // Ejecutamos
            rs = pstmt.executeQuery();

            // Si rs.next() es true, significa que encontró al usuario
            return rs.next();

        } catch (SQLException e) {
            System.err.println("Error SQL durante el login: " + e.getMessage());
            return false;
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        } finally {
            // IMPORTANTE: Cerrar todo siempre para no saturar la base de datos
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
