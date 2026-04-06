package tickets.solucion1_basico;

import java.io.*;
import java.net.*;

public class ClienteTickets {
    public static void main(String[] args) {
        String host = "localhost";
        int puerto = 6002; // Opcion de cambiar al puerto 6001 o 6002 segun el servidor
        
        try (Socket socket = new Socket(host, puerto);
             BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter salida = new PrintWriter(socket.getOutputStream(), true)) {
             
            System.out.println("Conectado al servidor de tickets en " + host + ":" + puerto);
            
            // Simular petición
            salida.println("Dame ticket");
            System.out.println("Petición enviada.");
            
            // Leer respuesta
            String respuesta = entrada.readLine();
            System.out.println("Respuesta del servidor: " + respuesta);
            
        } catch (IOException e) {
            System.out.println("Error conectando al servidor: " + e.getMessage());
        }
    }
}
