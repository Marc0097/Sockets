package chat;

import java.io.*;
import java.net.*;

public class ServidorChat {
    public static void main(String[] args) {
        int puerto = 5000;
        try (ServerSocket servidor = new ServerSocket(puerto)) {
            System.out.println("Servidor de chat iniciado en el puerto " + puerto);
            System.out.println("Esperando cliente...");
            
            try (Socket cliente = servidor.accept();
                 BufferedReader entrada = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
                 PrintWriter salida = new PrintWriter(cliente.getOutputStream(), true);
                 BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in))) {
                 
                System.out.println("Cliente conectado desde: " + cliente.getInetAddress());
                
                // Hilo para escuchar mensajes continuos del cliente
                Thread hiloLectura = new Thread(() -> {
                    try {
                        String mensajeCliente;
                        while ((mensajeCliente = entrada.readLine()) != null) {
                            if (mensajeCliente.equalsIgnoreCase("salir")) {
                                System.out.println("El cliente ha cerrado la conexión.");
                                break;
                            }
                            System.out.println("Cliente: " + mensajeCliente);
                        }
                    } catch (IOException e) {
                        System.out.println("Conexión con lectura finalizada.");
                    }
                });
                hiloLectura.start();
                
                // Bucle de escritura hacia el cliente
                String mensajeServidor;
                while ((mensajeServidor = teclado.readLine()) != null) {
                    salida.println(mensajeServidor);
                    if (mensajeServidor.equalsIgnoreCase("salir")) {
                        System.out.println("Cerrando el servidor...");
                        break;
                    }
                }
                
                // Cierre ordenado
                cliente.close();
                System.exit(0);
                
            } catch (IOException e) {
                System.out.println("Error de conexión con el cliente: " + e.getMessage());
            }
        } catch (IOException e) {
            System.out.println("Error al iniciar el servidor en el puerto " + puerto + ": " + e.getMessage());
        }
    }
}
