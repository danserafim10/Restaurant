module org.example.laandrei {
    requires javafx.controls;
    requires javafx.fxml;

    // JPA / Hibernate
    requires jakarta.persistence;
    requires org.hibernate.orm.core;
    requires java.naming;
    requires java.sql;

    // Gson for JSON
    requires com.google.gson;

    opens org.example.laandrei to javafx.fxml, org.hibernate.orm.core;
    opens org.example.laandrei.model to org.hibernate.orm.core;
    exports org.example.laandrei;
    exports org.example.laandrei.model;
}