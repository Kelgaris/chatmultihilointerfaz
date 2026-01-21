package com.example.chatmultihilointerfaz.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ChatApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                ChatApplication.class.getResource("/com/example/chatmultihilointerfaz/hello-view.fxml")
        );

        stage.setTitle("Chat Multihilo");
        stage.setScene(new Scene(loader.load(), 400, 600));
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
