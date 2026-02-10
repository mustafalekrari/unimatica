module com.unimatic.unimastock {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;
    requires kernel;
    requires layout;
    requires MaterialFX;
    requires org.apache.pdfbox;
    requires java.desktop;
    requires com.google.gson;
    
    opens com.unimatic.unimastock to javafx.fxml;
    opens com.unimatic.unimastock.controller to javafx.fxml;
    opens com.unimatic.unimastock.model to javafx.base, com.google.gson;
    
    exports com.unimatic.unimastock;
    exports com.unimatic.unimastock.controller;
    exports com.unimatic.unimastock.model;
}
