module com.infiniteloopers.outpostmeridian {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.infiniteloopers.outpostmeridian to javafx.fxml;
    exports com.infiniteloopers.outpostmeridian;
}