package com.example.citasmedicas;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CitasService {

    // --------------------------------------------------------------------------------
    // MÉTODOS GENERALES (Para todos)
    // --------------------------------------------------------------------------------

    // 1. Obtener ID del cliente por usuario (Auxiliar)
    public int obtenerIdCliente(String usuario) {
        String sql = "SELECT ID_CLIENTE FROM CLIENTES WHERE USUARIO = ?";
        try (Connection conn = conexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (conn == null) return -1;
            pstmt.setString(1, usuario);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("ID_CLIENTE");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        return -1;
    }

    // 2. Verificar si ya existe una cita en ese horario (Evitar duplicados)
    public boolean existeCita(String servicio, LocalDate fecha, String hora) {
        String sql = "SELECT COUNT(*) FROM CITAS WHERE TIPO_SERVICIO = ? AND FECHA = ? AND HORA = ?";
        try (Connection conn = conexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (conn == null) return false;
            pstmt.setString(1, servicio);
            pstmt.setDate(2, Date.valueOf(fecha));
            pstmt.setString(3, hora);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        return false;
    }

    // 3. Obtener días ocupados de un mes (Para pintar el calendario)
    public List<Integer> obtenerDiasOcupados(String usuario, int mes, int anio) {
        List<Integer> diasOcupados = new ArrayList<>();
        int idCliente = obtenerIdCliente(usuario);
        String sql = "SELECT EXTRACT(DAY FROM FECHA) as DIA FROM CITAS " +
                "WHERE ID_CLIENTE = ? AND EXTRACT(MONTH FROM FECHA) = ? AND EXTRACT(YEAR FROM FECHA) = ?";
        try (Connection conn = conexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (conn == null) return diasOcupados;
            pstmt.setInt(1, idCliente);
            pstmt.setInt(2, mes);
            pstmt.setInt(3, anio);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                diasOcupados.add(rs.getInt("DIA"));
            }
        } catch (SQLException e) { e.printStackTrace(); } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        return diasOcupados;
    }

    // --------------------------------------------------------------------------------
    // MÉTODOS PARA CLIENTES
    // --------------------------------------------------------------------------------

    // 4. Agendar Cita (INSERT)
    public boolean agendarCita(String usuario, String servicio, LocalDate fecha, String hora) {
        int idCliente = obtenerIdCliente(usuario);
        if (idCliente == -1) return false;

        String sql = "INSERT INTO CITAS (ID_CLIENTE, TIPO_SERVICIO, FECHA, HORA) VALUES (?, ?, ?, ?)";
        try (Connection conn = conexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (conn == null) return false;
            pstmt.setInt(1, idCliente);
            pstmt.setString(2, servicio);
            pstmt.setDate(3, Date.valueOf(fecha));
            pstmt.setString(4, hora);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    // 5. Obtener Mis Citas (Solo del usuario actual)
    public List<Cita> obtenerCitasUsuario(String usuario) {
        List<Cita> lista = new ArrayList<>();
        int idCliente = obtenerIdCliente(usuario);
        if (idCliente == -1) return lista;

        String sql = "SELECT * FROM CITAS WHERE ID_CLIENTE = ? ORDER BY FECHA DESC";
        try (Connection conn = conexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (conn == null) return lista;
            pstmt.setInt(1, idCliente);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                lista.add(new Cita(
                        rs.getInt("ID_CITA"),
                        rs.getString("TIPO_SERVICIO"),
                        rs.getDate("FECHA").toLocalDate(),
                        rs.getString("HORA"),
                        "Confirmada",
                        usuario // El paciente es el usuario actual
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        return lista;
    }

    // --------------------------------------------------------------------------------
    // MÉTODOS PARA ADMINISTRADORES (NUEVOS)
    // --------------------------------------------------------------------------------

    // 6. Obtener TODAS las citas (Con JOIN para saber el nombre del paciente)
    public List<Cita> obtenerTodasLasCitasAdmin() {
        List<Cita> lista = new ArrayList<>();
        String sql = "SELECT C.*, CL.USUARIO as PACIENTE FROM CITAS C " +
                "JOIN CLIENTES CL ON C.ID_CLIENTE = CL.ID_CLIENTE " +
                "ORDER BY C.FECHA DESC";

        try (Connection conn = conexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (conn == null) return lista;

            while (rs.next()) {
                lista.add(new Cita(
                        rs.getInt("ID_CITA"),
                        rs.getString("TIPO_SERVICIO"),
                        rs.getDate("FECHA").toLocalDate(),
                        rs.getString("HORA"),
                        "Confirmada",
                        rs.getString("PACIENTE") // Nombre real del paciente dueño de la cita
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        return lista;
    }

    // 7. Obtener lista de TODOS los pacientes (Para llenar el ComboBox)
    public List<String> obtenerTodosLosPacientes() {
        List<String> pacientes = new ArrayList<>();
        String sql = "SELECT USUARIO FROM CLIENTES ORDER BY USUARIO ASC";
        try (Connection conn = conexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (conn == null) return pacientes;
            while (rs.next()) {
                pacientes.add(rs.getString("USUARIO"));
            }
        } catch (SQLException e) { e.printStackTrace(); } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        return pacientes;
    }

    // --------------------------------------------------------------------------------
    // MÉTODOS DE GESTIÓN (Editar/Eliminar)
    // --------------------------------------------------------------------------------

    // 8. Eliminar Cita
    public boolean eliminarCita(int idCita) {
        String sql = "DELETE FROM CITAS WHERE ID_CITA = ?";
        try (Connection conn = conexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (conn == null) return false;
            pstmt.setInt(1, idCita);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    // 9. Actualizar Cita
    public boolean actualizarCita(int idCita, String servicio, LocalDate fecha, String hora) {
        String sql = "UPDATE CITAS SET TIPO_SERVICIO = ?, FECHA = ?, HORA = ? WHERE ID_CITA = ?";
        try (Connection conn = conexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (conn == null) return false;
            pstmt.setString(1, servicio);
            pstmt.setDate(2, Date.valueOf(fecha));
            pstmt.setString(3, hora);
            pstmt.setInt(4, idCita);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
}