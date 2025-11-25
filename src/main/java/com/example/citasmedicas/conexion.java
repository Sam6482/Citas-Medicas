package com.example.citasmedicas;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class conexion {

    private static final String UBICACION_WALLET = "C:\\Users\\deku0\\IdeaProjects\\Proyecto_Integrador\\src\\Wallet";
    private static final String JDBC_URL = "jdbc:oracle:thin:@sistemadecitasmedicas_high"; // Usa el alias de tu tnsnames.ora
    private static final String USER = "ADMIN";
    private static final String PASS = "ds9zvbywiAcWwLq";

    static {
        System.setProperty("oracle.net.tns_admin", UBICACION_WALLET);
    }

    public static Connection getConnection() throws SQLException, ClassNotFoundException {
        Class.forName("oracle.jdbc.OracleDriver");
        return DriverManager.getConnection(JDBC_URL, USER, PASS);
    }

}
