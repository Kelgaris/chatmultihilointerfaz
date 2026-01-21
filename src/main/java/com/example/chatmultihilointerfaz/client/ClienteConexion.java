package com.example.chatmultihilointerfaz.client;

import java.io.*;
import java.net.Socket;

public class ClienteConexion {

    // Declaramos el socket, Buffer y PrintWriter para la salida
    private Socket socket;
    private BufferedReader entrada;
    private PrintWriter salida;

    // Metodo para conectar los clientes a nuestro servidor.
    public void conectar(String host, int puerto) throws IOException {
        // Conexion socket
        socket = new Socket(host, puerto);
        // Entrada de mensajes.
        entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        // Salida de los mensajes de los clientes/usuarios.
        salida = new PrintWriter(socket.getOutputStream(), true);
    }

    // Metodo para enviar cada uno de los mensajes.
    public void enviarMensaje(String mensaje) {
        salida.println(mensaje);
    }

    // Metodo que usamos para leer los mensajes en el chat desde la salida del cliente como entrada.
    public String leerMensaje() throws IOException {
        return entrada.readLine();
    }

    public void cerrarConexion(){
        try{
            if(salida != null) salida.close();
            if(entrada != null) entrada.close();
            if(socket != null && !socket.isClosed()) socket.close();
        }catch(IOException e){
            System.err.println("Error cerrando la sesión del chat: " + e);
        }
    }
}
