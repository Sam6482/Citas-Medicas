package com.example.citasmedicas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class RegistroService {

    // Método para guardar un nuevo cliente en la base de datos
    public boolean registrarCliente(String usuario, String nombreCompleto, String correo, String contrasena) {

        // La consulta SQL para insertar
        String sql = "INSERT INTO CLIENTES (NOMBRE_COMPLETO, USUARIO, CORREO, CONTRASENA) VALUES (?, ?, ?, ?)";

        // Usamos ConexionBD (Asegúrate de haber renombrado el archivo a ConexionBD)
        try (Connection conn = conexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (conn == null) return false;

            pstmt.setString(1, nombreCompleto);
            pstmt.setString(2, usuario);
            pstmt.setString(3, correo);
            pstmt.setString(4, contrasena);

            int filasAfectadas = pstmt.executeUpdate();
            return filasAfectadas > 0; // Devuelve true si guardó correctamente

        } catch (SQLException e) {
            System.err.println("Error al registrar: " + e.getMessage());
            return false;
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean actualizarContrasena(String correo, String nuevaContrasena) {
        String sql = "UPDATE CLIENTES SET CONTRASENA = ? WHERE CORREO = ?";

        try (Connection conn = conexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (conn == null) return false;

            pstmt.setString(1, nuevaContrasena);
            pstmt.setString(2, correo); // Usamos el correo para saber a quién cambiarle la clave

            int filas = pstmt.executeUpdate();
            return filas > 0; // Devuelve true si encontró el correo y cambió la clave

        } catch (SQLException e) {
            System.err.println("Error al actualizar contraseña: " + e.getMessage());
            return false;
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
}