package com.example.citasmedicas;

import java.util.Properties;
import java.util.Random;
import javax.mail.*;
import javax.mail.internet.*;

public class EmailService {

    // --- CONFIGURACIÓN ---
    // Para Gmail, necesitas una "Contraseña de Aplicación" (No tu contraseña normal)
    // Si usas Outlook/Hotmail es más directo.
    private static final String REMITENTE = "elsamrobles9@gmail.com";
    private static final String PASSWORD = "rxfv ruse sqkz sfwz";

    // Generar un código de 4 dígitos aleatorio
    public String generarCodigo() {
        Random rand = new Random();
        int codigo = 1000 + rand.nextInt(9000); // Entre 1000 y 9999
        return String.valueOf(codigo);
    }

    public boolean enviarCorreo(String destinatario, String codigo) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com"); // O smtp.live.com para Outlook
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(REMITENTE, PASSWORD);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(REMITENTE));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario));
            message.setSubject("Recuperación de Cuenta - Citas Médicas");
            message.setText("Hola,\n\nTu código de recuperación es: " + codigo + "\n\nNo lo compartas con nadie.");

            Transport.send(message);
            System.out.println("Correo enviado exitosamente.");
            return true;

        } catch (MessagingException e) {
            e.printStackTrace();
            return false;
        }
    }
}