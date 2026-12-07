module com.example.fitness_app_demo1 {
    requires javafx.controls;
    requires javafx.fxml;

    requires java.desktop;

    requires java.sql;
    requires org.junit.jupiter.api;

    opens com.example.fitness_app_demo1 to javafx.fxml, org.junit.platform.commons;
    exports com.example.fitness_app_demo1;
}