package com.example.chatmultihilointerfaz.client;

import javafx.application.Platform;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.*;
import javafx.stage.Stage;

public class ChatController {

    @FXML
    private ListView<Mensaje> listaMensajes;

    @FXML
    private TextField campoMensaje;

    @FXML
    private Button botonSalir;

    private ClienteConexion conexion;
    private ObservableList<Mensaje> mensajes;
    private String nombreUsuario;


    @FXML
    public void initialize() {
        mensajes = FXCollections.observableArrayList();
        listaMensajes.setItems(mensajes);

        configurarCeldaMensajes();
        pedirNombreUsuario();
        iniciarConexion();
        escucharMensajes();
    }


    private void configurarCeldaMensajes() {
        listaMensajes.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Mensaje msg, boolean empty) {
                super.updateItem(msg, empty);

                if (empty || msg == null) {
                    setGraphic(null);
                    return;
                }

                Label texto = new Label(
                        msg.getContenido()
                );
                texto.setWrapText(true);
                texto.setPadding(new Insets(8));

                HBox contenedor = new HBox(texto);
                contenedor.setPadding(new Insets(5));

                if (msg.esPropio()) {
                    contenedor.setAlignment(Pos.CENTER_RIGHT);
                    texto.setStyle("""
                            -fx-background-color: #DCF8C6;
                            -fx-background-radius: 10;
                            """);
                } else {
                    contenedor.setAlignment(Pos.CENTER_LEFT);
                    texto.setStyle("""
                            -fx-background-color: #FFFFFF;
                            -fx-background-radius: 10;
                            """);
                }

                setGraphic(contenedor);
            }
        });
    }

    private void pedirNombreUsuario() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Chat grupal");
        dialog.setHeaderText("Introduce tu nombre");
        nombreUsuario = dialog.showAndWait().orElse("Usuario");
    }


    private void iniciarConexion() {
        try {
            conexion = new ClienteConexion();
            conexion.conectar("localhost", 8080);

            conexion.enviarMensaje(nombreUsuario);
        } catch (Exception e) {
            mostrarError("No se pudo conectar al servidor");
        }
    }


    private void escucharMensajes() {
        Thread listener = new Thread(() -> {
            try {
                String mensaje;
                while ((mensaje = conexion.leerMensaje()) != null) {

                    final String mensajeFinal = mensaje;

                    Platform.runLater(() ->
                            mensajes.add(new Mensaje(
                                    "Otro",
                                    mensajeFinal,
                                    false
                            ))
                    );
                }
            } catch (Exception e) {
                System.out.println("Servidor desconectado");
            }
        });
        listener.setDaemon(true);
        listener.start();
    }

    @FXML
    private void enviarMensaje() {
        String texto = campoMensaje.getText();

        if (!texto.isEmpty()) {
            conexion.enviarMensaje(texto);
            mensajes.add(new Mensaje(nombreUsuario, texto, true));
            campoMensaje.clear();
        }
    }

    private void mostrarError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg);
        alert.showAndWait();
    }

    @FXML
    private void salir() {
        try {

            if (conexion != null) {
                conexion.enviarMensaje(nombreUsuario + "Ha salido del chat.");
                conexion.cerrarConexion();
            }

            mensajes.clear();
            listaMensajes.getItems().clear();

            Stage stage = (Stage) botonSalir.getScene().getWindow();
            stage.close();

        } catch (Exception e) {
            System.err.println("Error al desconectar: " + e.getMessage());
        }
    }
}
