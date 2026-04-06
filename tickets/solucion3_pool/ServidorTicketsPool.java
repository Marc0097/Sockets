package tickets.solucion3_pool;

import java.io.*;
import java.net.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServidorTicketsPool {
    private static int ticketActual = 1;
    
    public static void main(String[] args) {
        int puerto = 6002;
        // Creamos un pool de longitud fija en este caso de 10 hilos (backpressure)
        ExecutorService pool = Executors.newFixedThreadPool(10);
        
        try (ServerSocket servidor = new ServerSocket(puerto)) {
            System.out.println("Servidor de Tickets (Pool 10 hilos) iniciado en el puerto " + puerto);
            
            while (true) {
                Socket cliente = servidor.accept();
                System.out.println("Cliente conectado: " + cliente.getInetAddress());
                
                // Asignamos la tarea al pool. Si hay 10 en ejecucion, espera a que uno termine.
                pool.execute(() -> manejarCliente(cliente));
            }
        } catch (IOException e) {
            System.out.println("Error al iniciar el servidor: " + e.getMessage());
        } finally {
            pool.shutdown();
        }
    }
    
    private static void manejarCliente(Socket cliente) {
        try (BufferedReader entrada = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
             PrintWriter salida = new PrintWriter(cliente.getOutputStream(), true)) {
             
            String peticion = entrada.readLine();
            System.out.println("Petición recibida por pool: " + peticion);
            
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
