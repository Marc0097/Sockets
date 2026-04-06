package tickets.solucion2_hilos;

import java.io.*;
import java.net.*;

public class ServidorTicketsHilos {
    private static int ticketActual = 1;
    
    public static void main(String[] args) {
        int puerto = 6001;
        
        try (ServerSocket servidor = new ServerSocket(puerto)) {
            System.out.println("Servidor de Tickets (Hilos) iniciado en el puerto " + puerto);
            
            while (true) {
                // Acepta al cliente. No se bloquea si el cliente que se acaba de conectar no envia datos.
                Socket cliente = servidor.accept();
                System.out.println("Cliente conectado: " + cliente.getInetAddress());
                
                // Delega la atención a un nuevo hilo para que acepte otro cliente inmediatamente.
                new Thread(() -> manejarCliente(cliente)).start();
            }
        } catch (IOException e) {
            System.out.println("Error al iniciar el servidor: " + e.getMessage());
        }
    }
    
    private static void manejarCliente(Socket cliente) {
        try (BufferedReader entrada = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
             PrintWriter salida = new PrintWriter(cliente.getOutputStream(), true)) {
             
            // El bloqueo ocurre en este hilo en especifico, no en el proceso principal
            String peticion = entrada.readLine();
            System.out.println("Petición recibida: " + peticion);
            
            int miTicket = ticketActual++;
            salida.println("Tu ticket es: " + miTicket);
            System.out.println("Ticket " + miTicket + " asignado.");
            
        } catch (IOException e) {
            System.out.println("Error con el cliente: " + e.getMessage());
        } finally {
            try {
                cliente.close();
            } catch (IOException e) {
                // Ignorar excepcion en cierre
            }
        }
    }
}
