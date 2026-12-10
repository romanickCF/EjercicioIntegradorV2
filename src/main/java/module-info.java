module org.example.ejerciciointegrador {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;
    requires java.naming;
    requires static lombok;
    requires org.hibernate.orm.core;
    requires jakarta.persistence;

    opens org.example.ejerciciointegrador to javafx.fxml;
    opens org.example.ejerciciointegrador.controllers to javafx.fxml;
    opens org.example.ejerciciointegrador.models to org.hibernate.orm.core;
    exports org.example.ejerciciointegrador;
}