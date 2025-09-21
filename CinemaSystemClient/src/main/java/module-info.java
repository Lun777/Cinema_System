module com.example.cinemasystemclient {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;
    requires fontawesomefx;
//    requires kernel;
//    requires layout;
    opens com.example.cinemasystemclient.utility to com.google.gson;
    opens com.example.cinemasystemclient.schemas to com.google.gson;
    opens com.example.cinemasystemclient.controllers to javafx.fxml;
    opens com.example.cinemasystemclient.controllers.CRUD to javafx.fxml;
    opens com.example.cinemasystemclient to javafx.fxml;
    exports com.example.cinemasystemclient.enums;
    exports com.example.cinemasystemclient.controllers;
    exports com.example.cinemasystemclient;
}