module isi.groupe1.chatisi {

    requires javafx.controls;
    requires javafx.fxml;

    requires java.sql;
    requires java.persistence;

    requires static lombok;

    requires org.hibernate.orm.core;

    opens isi.groupe1.chatisi to javafx.fxml;
    opens isi.groupe1.chatisi.controller to javafx.fxml;

    // 🔥 TRÈS IMPORTANT POUR HIBERNATE
    opens isi.groupe1.chatisi.model to org.hibernate.orm.core;

    exports isi.groupe1.chatisi;
}