module com.infiniteloopers.outpostmeridian {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;


    opens com.infiniteloopers.outpostmeridian.ui to javafx.fxml;
    exports com.infiniteloopers.outpostmeridian.ui;
}