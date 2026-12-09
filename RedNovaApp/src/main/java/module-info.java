module com.rednova.rednovaapp {
    requires javafx.controls;
    requires javafx.graphics;
    requires java.sql;

    opens com.rednova.model to javafx.base;
    exports com.rednova.rednovaapp;
}