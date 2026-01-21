package com.example.chatmultihilointerfaz.server;
import com.example.chatmultihilointerfaz.server.ManejadorClienteMultihilo;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class EchoServerMultihilo {
    // Puerto
    private static final int PUERTO = 8080;
    // Numero Máximos de hilos.
    private static final int MAX_CLIENTES = 10;
    // Datos Atomicos para el numero MAximos para evitar problemas con las acciones.
    private static final AtomicInteger clientesConectados = new AtomicInteger(0);
    // Lista de Clientes Atomica que se inicializa a 0.
    private static final List<ManejadorClienteMultihilo> clientes = new CopyOnWriteArrayList<>();

    // Eliminamos el cliente de la lista, por lo que el hilo esta libre.
    public static void eliminarCliente(ManejadorClienteMultihilo cliente){
        clientes.remove(cliente);
    }

    // Metodo Broadcast para que el mensaje enviado se envie a todos los clientes conectados.
    public static void broadcast(String mensaje, ManejadorClienteMultihilo origen){
        // Bucle para todos los clientes.
        for(ManejadorClienteMultihilo cliente : clientes){
            // Menos el cliente origen (El que manda el mensaje)
            if(cliente != origen && cliente.getSala().equals(origen.getSala())){
                cliente.enviarMensaje(mensaje);
            }
        }
    }

    public static void main(String[] args) {
        // Creamos el pool de hilos equivalente al maximo de clientes = 10
        ExecutorService pool = Executors.newFixedThreadPool(MAX_CLIENTES);

        // MEnsajes de inicio de Servidor
        System.out.println("Servidor MultiHilo iniciado en puerto " + PUERTO);
        System.out.println("Pool de Hilos: " + MAX_CLIENTES);
        System.out.println("--- CHAT GRUPAL INICIADO ---");

        //
        try(ServerSocket serverSocket = new ServerSocket(PUERTO)){

            while(true){
                // Inicializamos el socket del cliente al "aceptarlo" desde el servidor.
                Socket clienteSocket = serverSocket.accept();
                // Recogemos el cliente conectado (Recordemos que es atomico y esto es un metodo de AtomicInteger)
                int numCliente = clientesConectados.incrementAndGet();

                // Creamos el manejador para ese cliente.
                ManejadorClienteMultihilo manejador = new ManejadorClienteMultihilo(clienteSocket, numCliente);
                // Añadimos a la lista el manejador/cliente.
                clientes.add(manejador);
                // Lo ejecutamos.
                pool.execute(manejador);

                // Mostramos un mensaje de conecxion
                System.out.println("✅ Usuario #" + numCliente + " conectado al chat");
                clienteSocket.getInetAddress();

            }

        }catch (IOException e){
            // Capturamos los errores
            System.err.println("Error en el servidor: " + e.getMessage());
        }finally {
            // Iniciamos el apagado del pool
            // No se aceptan nuevas tareas.
            // El servidor espera a terminar las actuales.
            pool.shutdown();
        }
    }
}

