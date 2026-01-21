module com.example.chatmultihilointerfaz {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.chatmultihilointerfaz to javafx.fxml;
    exports com.example.chatmultihilointerfaz;
    exports com.example.chatmultihilointerfaz.client;
    opens com.example.chatmultihilointerfaz.client to javafx.fxml;
}