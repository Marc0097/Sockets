package apache_vs_nginx;

import java.io.*;
import java.net.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ClienteSimulador {
    public static void main(String[] args) {
        // Usa 9091 para comprobar a Apache y 9092 para comprobar a Nginx asíncrono.
        int puerto = args.length > 0 ? Integer.parseInt(args[0]) : 9091;
        int numPeticiones = 1000;
        
        System.out.println("Generando Benchmark de " + numPeticiones + " peticiones al puerto " + puerto + "...");
        
        ExecutorService pool = Executors.newFixedThreadPool(200); // Pool masivo para tirar peticiones como metralla
        AtomicInteger exitosas = new AtomicInteger(0);
        long inicio = System.currentTimeMillis();
        
        for (int i = 0; i < numPeticiones; i++) {
            pool.execute(() -> {
                try (Socket socket = new Socket("localhost", puerto);
                     PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);
                     BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                     
                    salida.println("GET / HTTP/1.1");
                    
                    String respuesta = entrada.readLine();
                    if (respuesta != null && respuesta.contains("200 OK")) {
                        exitosas.incrementAndGet();
                        System.out.print("■"); // Feedback visual para ver la velocidad en vivo
                    }
                } catch (IOException e) {
                    // Timeout o saturacion de sockets del SSOO
                }
            });
        }
        
        pool.shutdown();
        try { pool.awaitTermination(60, TimeUnit.SECONDS); } catch (InterruptedException e) {}
        
        long tiempoTotal = System.currentTimeMillis() - inicio;
        System.out.println("\n\n--------------- RESULTADOS BENCHMARK ---------------");
        System.out.println("Peticiones enviadas:     " + numPeticiones);
        System.out.println("Peticiones completadas:  " + exitosas.get());
        System.out.println("Tiempo total demorado:   " + tiempoTotal + " ms");
        System.out.println("----------------------------------------------------");
    }
}
