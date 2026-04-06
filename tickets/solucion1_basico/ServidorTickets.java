package tickets.solucion1_basico;

import java.io.*;
import java.net.*;

public class ServidorTickets {
    public static void main(String[] args) {
        int puerto = 6000;
        int ticketActual = 1;
        
        try (ServerSocket servidor = new ServerSocket(puerto)) {
            System.out.println("Servidor de Tickets (Iterativo) iniciado en el puerto " + puerto);
            
            while (true) {
                System.out.println("Esperando cliente...");
                // accept() bloquea hasta que un cliente se conecte
                try (Socket cliente = servidor.accept();
                     BufferedReader entrada = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
                     PrintWriter salida = new PrintWriter(cliente.getOutputStream(), true)) {
                     
                    System.out.println("Cliente conectado: " + cliente.getInetAddress());
                    
                    // readLine() bloquea hasta que el cliente envíe algo.
                    // Si nos conectamos por telnet y no enviamos nada, el servidor se queda bloqueado aquí.
                    // Esto evita que otros clientes puedan conectarse y ser atendidos.
                    String peticion = entrada.readLine();
                    System.out.println("Petición recibida: " + peticion);
                    
                    int miTicket = ticketActual++;
                    
                    salida.println("Tu ticket es: " + miTicket);
                    System.out.println("Ticket " + miTicket + " asignado.");
                } catch (IOException e) {
                    System.out.println("Error con el cliente: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Error al iniciar el servidor: " + e.getMessage());
        }
    }
}
