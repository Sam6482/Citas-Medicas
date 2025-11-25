module com.example.citasmedicas {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;

    // --- ESTAS SON LAS LÍNEAS QUE TE FALTAN ---
    requires java.sql;      // Permite usar Connection, ResultSet, etc.
    requires java.naming;
    requires java.mail;   // Necesario a veces para conectar con Oracle
    // ------------------------------------------

    opens com.example.citasmedicas to javafx.fxml;
    exports com.example.citasmedicas;

    // Agregamos esto para que el paquete 'model' sea accesible si crece el proyecto
}