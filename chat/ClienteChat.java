package chat;

import java.io.*;
import java.net.*;

public class ClienteChat {
    public static void main(String[] args) {
        String host = "localhost";
        int puerto = 5000;
        
        try (Socket socket = new Socket(host, puerto);
             BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in))) {
             
            System.out.println("Conectado al servidor de chat en " + host + ":" + puerto);
            System.out.println("Escribe tus mensajes. Escribe 'salir' para finalizar.");
            
            // Hilo para escuchar mensajes continuos del servidor
            Thread hiloLectura = new Thread(() -> {
                try {
                    String mensajeServidor;
                    while ((mensajeServidor = entrada.readLine()) != null) {
                        if (mensajeServidor.equalsIgnoreCase("salir")) {
                            System.out.println("El servidor ha cerrado la conexión.");
                            System.exit(0);
                        }
                        System.out.println("Servidor: " + mensajeServidor);
                    }
                } catch (IOException e) {
                    System.out.println("Conexión finalizada.");
                }
            });
            hiloLectura.start();
            
            // Bucle de escritura hacia el servidor
            String mensajeCliente;
            while ((mensajeCliente = teclado.readLine()) != null) {
                salida.println(mensajeCliente);
                if (mensajeCliente.equalsIgnoreCase("salir")) {
                    System.out.println("Saliendo del chat...");
                    break;
                }
            }
            
        } catch (IOException e) {
            System.out.println("Error conectando al servidor: " + e.getMessage());
        }
    }
}
