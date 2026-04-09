module com.mycompany.keynest {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens com.mycompany.keynest to javafx.fxml;
    exports com.mycompany.keynest;
}