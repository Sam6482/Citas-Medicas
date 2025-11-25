package com.example.citasmedicas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PerfilService {

    // Clase interna para transportar los datos del usuario de forma ordenada
    public static class DatosUsuario {
        public String nombreCompleto;
        public String correo;
        public String telefono; // Asumiendo que tienes este campo o lo agregaremos
        public String usuario;

        public DatosUsuario(String nombre, String correo, String telefono, String usuario) {
            this.nombreCompleto = nombre;
            this.correo = correo;
            this.telefono = telefono;
            this.usuario = usuario;
        }
    }

    // 1. Obtener datos del usuario
    public DatosUsuario obtenerDatosUsuario(String usuario) {
        // NOTA: Si tu tabla no tiene TELEFONO, tendrás que agregarlo en SQL o quitarlo de aquí.
        // Por ahora asumiré que solo traemos lo que tenemos.
        String sql = "SELECT NOMBRE_COMPLETO, CORREO FROM CLIENTES WHERE USUARIO = ?";

        try (Connection conn = conexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (conn == null) return null;

            pstmt.setString(1, usuario);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new DatosUsuario(
                        rs.getString("NOMBRE_COMPLETO"),
                        rs.getString("CORREO"),
                        "555-1234", // Teléfono simulado por ahora si no está en BD
                        usuario
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    // 2. Cambiar contraseña (reutilizando lógica segura)
    public boolean cambiarContrasena(String usuario, String nuevaPass) {
        String sql = "UPDATE CLIENTES SET CONTRASENA = ? WHERE USUARIO = ?";
        try (Connection conn = conexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (conn == null) return false;

            pstmt.setString(1, nuevaPass);
            pstmt.setString(2, usuario);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
}