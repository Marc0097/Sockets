package apache_vs_nginx;

import java.io.*;
import java.net.*;

public class ServidorApacheTradiccional {
    public static void main(String[] args) {
        int puerto = 9091;
        
        try (ServerSocket servidor = new ServerSocket(puerto)) {
            System.out.println("Servidor Apache (Modelo Tradicional Bloqueante) en puerto " + puerto);
            System.out.println("Crea un hilo dedicado para cada conexión (costoso en RAM con miles de clientes).");
            
            while (true) {
                Socket cliente = servidor.accept();
                // Al crear un hilo por conexión, si mantenemos 10.000 clientes, tendremos 10.000 hilos del sistema operativo consumiendo MBs cada uno
                new Thread(() -> manejarCliente(cliente)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private static void manejarCliente(Socket cliente) {
        try (BufferedReader entrada = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
             PrintWriter salida = new PrintWriter(cliente.getOutputStream(), true)) {
             
            // Nos bloqueamos leyendo la petición que tarda lo que tarde el cliente en enviar
            String peticion = entrada.readLine();
            
            // Simular I/O pesada (leer de DB local o remoto) que bloquea ESTE hilo
            try { Thread.sleep(200); } catch (InterruptedException e) {}
            
            salida.println("HTTP/1.1 200 OK\r\n\r\nHola desde Apache (Hilo bloqueado de I/O)");
            
        } catch (IOException e) {
            // Ignorar
        } finally {
            try { cliente.close(); } catch (IOException e) {}
        }
    }
}
