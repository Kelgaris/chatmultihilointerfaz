package com.example.chatmultihilointerfaz.server;
import com.example.chatmultihilointerfaz.client.ClienteConexion;

import java.io.*;
import java.net.*;
import java.util.concurrent.*;
/**
 * ManejadorClienteMultihilo
 * ------------------------
 * Clase que implementa Runnable para manejar la comunicación con un
 * único cliente en un hilo separado. Este patrón permite que el servidor
 * acepte múltiples clientes y atienda cada uno concurrentemente.
 *
 * Responsabilidades:
 * - Leer mensajes enviados por el cliente a través del socket.
 * - Responder con un mensaje "ECHO" para cada línea recibida.
 * - Detectar la palabra especial "salir" para terminar la conexión.
 * - Gestionar correctamente los recursos (streams y socket).
 */
public class ManejadorClienteMultihilo implements Runnable {
    // Socket para comunicarse con el cliente asignado a este manejador
    private final Socket socket;
    // Identificador simple del cliente (usado solo para logs/amigabilidad)
    private final int numeroCliente;
    private PrintWriter salida;
    private String nombreUsuario;
    private String sala = "general";
    /**
     * Constructor
     * @param socket Socket ya conectado al cliente
     * @param numeroCliente Número identificador del cliente (para logs)
     */
    public ManejadorClienteMultihilo(Socket socket, int numeroCliente) {
        this.socket = socket;
        this.numeroCliente = numeroCliente;
    }
    /**
     * Punto de entrada del hilo: gestiona la comunicación con el cliente.
     *
     * Implementación clave:
     * - Usamos try-with-resources para asegurar el cierre de los streams
     *   (BufferedReader y PrintWriter). El socket se cierra en el finally
     *   porque cerrar los streams no siempre cierra el socket en todas las
     *   implementaciones o si ocurre una excepción antes de crear los streams.
     * - PrintWriter se crea con autoflush=true para que cada println se envíe
     *   inmediatamente sin necesidad de llamar a flush() explícitamente.
     */
    @Override
    public void run() {
        try (
                // Flujo de entrada: lee líneas de texto desde el cliente
                BufferedReader entrada = new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                );
        ) {
            // Tuve que sacar la salida fuera para que el metodo de enviar mensaje funcione correctamente.
            salida = new PrintWriter(socket.getOutputStream(), true);
            nombreUsuario = entrada.readLine();
            String comandoSala = entrada.readLine();

            if(comandoSala.startsWith("/crear ") || comandoSala.startsWith("/unir ")){
                sala = comandoSala.split(" ",2)[1];
            }

            salida.println("Te has unido al chat " + sala);

            // Mensaje de bienvenida personalizado]
            salida.println("¡Bienvenido al chat: " + nombreUsuario + "!");
            String mensaje;
            // Bucle de lectura: procesa cada línea enviada por el cliente
            while ((mensaje = entrada.readLine()) != null) {

                if(entrada.readLine().equals("/kick " + nombreUsuario)){
                    System.out.println(nombreUsuario + " Ha sido expulsado del chat.");
                }

                // Log en consola del servidor (útil para depuración)
                System.out.println( nombreUsuario + " : " + mensaje);

                //Llamamos al broadcast del servidor.
                EchoServerMultihilo.broadcast(nombreUsuario + ": " + mensaje, this);

            }
        } catch (IOException e) {
            // Informar errores de E/S relacionados con este cliente
            System.err.println("Error con cliente #" + numeroCliente + ": " +
                    e.getMessage());
        } finally {
            //Eliminamos al cliente del chat grupal.
            EchoServerMultihilo.eliminarCliente(this);
            // En el finally cerramos el socket para liberar el descriptor de
            // fichero aunque los streams ya hayan sido cerrados arriba.
            try {
                socket.close();
                System.out.println("❌ Cliente #" + numeroCliente + " desconectado");
            } catch (IOException e) {
                // Si falla el cierre, mostramos la traza para depuración
                e.printStackTrace();
            }
        }
    }

    public void enviarMensaje(String mensaje){
        try{
            salida.println(mensaje);
        }catch (Exception e){
            System.err.println("Error enviado a cliente #" + numeroCliente);
        }
    }

    public String getSala(){
        return sala;
    }
}