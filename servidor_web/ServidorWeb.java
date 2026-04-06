package servidor_web;

import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServidorWeb {
    private static int puerto = 9090;
    private static String directorioBase = "htdocs";
    
    public static void main(String[] args) {
        cargarConfiguracion();
        
        ExecutorService pool = Executors.newFixedThreadPool(100);
        
        try (ServerSocket servidor = new ServerSocket(puerto)) {
            System.out.println("✅ Servidor Web Java iniciado en HTTP://localhost:" + puerto + "/");
            System.out.println("Sirviendo archivos desde carpeta: " + directorioBase + "/");
            
            while (true) {
                Socket cliente = servidor.accept();
                pool.execute(() -> manejarPeticionHTTP(cliente));
            }
        } catch (IOException e) {
            System.out.println("❌ Error fatal en el servidor web: " + e.getMessage());
        } finally {
            pool.shutdown();
        }
    }
    
    private static void cargarConfiguracion() {
        // Intenta cargar el properties. Puede estar en la raiz CWD o dentro de servidor_web.
        File config = new File("servidor_web/config.properties");
        if (!config.exists()) {
            config = new File("config.properties");
        }
        
        if (config.exists()) {
            try (FileInputStream fis = new FileInputStream(config)) {
                Properties props = new Properties();
                props.load(fis);
                puerto = Integer.parseInt(props.getProperty("puerto", "9090"));
                directorioBase = props.getProperty("directorioBase", "htdocs");
                System.out.println("Configuración cargada (Puerto: " + puerto + ", Dir: " + directorioBase + ")");
            } catch (IOException | NumberFormatException e) {
                System.out.println("Error leyendo config. Usando defaults.");
            }
        } else {
            System.out.println("Archivo config.properties no encontrado. Usando defaults.");
        }
    }
    
    private static void manejarPeticionHTTP(Socket cliente) {
        try (InputStream in = cliente.getInputStream();
             OutputStream out = cliente.getOutputStream();
             BufferedReader lectorHttp = new BufferedReader(new InputStreamReader(in));
             PrintWriter salidaCabeceras = new PrintWriter(out, true)) {
             
            // Parsear primera linea (ej. "GET /index.html HTTP/1.1")
            String lineaPeticion = lectorHttp.readLine();
            if (lineaPeticion == null || lineaPeticion.isEmpty()) return;
            
            String logCliente = cliente.getInetAddress().toString();
            System.out.println("[ACCESS LOG] " + logCliente + " -> " + lineaPeticion);
            
            // Consumir resto de cabeceras HTTP que envia el navegador
            String headerLinea;
            while ((headerLinea = lectorHttp.readLine()) != null && !headerLinea.isEmpty()) {}
            
            String[] partes = lineaPeticion.split(" ");
            if (partes.length >= 2 && partes[0].equals("GET")) {
                String recurso = partes[1];
                if (recurso.equals("/")) {
                    recurso = "/index.html"; // Por defecto carga el index
                }
                
                // Resolver ruta de archivo real
                File archivo = new File("servidor_web/" + directorioBase + recurso);
                if (!archivo.exists()) { // Fallback de CWD
                    archivo = new File(directorioBase + recurso);
                }
                
                if (archivo.exists() && !archivo.isDirectory()) {
                    byte[] contenido = Files.readAllBytes(archivo.toPath());
                    
                    // Respondemos cabeceras HTTP de Ok
                    salidaCabeceras.print("HTTP/1.1 200 OK\r\n");
                    salidaCabeceras.print("Content-Length: " + contenido.length + "\r\n");
                    // Opcionalmente parsear MIME tipo, por defecto text/html basta para index
                    if (recurso.endsWith(".html")) salidaCabeceras.print("Content-Type: text/html\r\n");
                    else if (recurso.endsWith(".css")) salidaCabeceras.print("Content-Type: text/css\r\n");
                    else salidaCabeceras.print("Content-Type: application/octet-stream\r\n");
                    
                    salidaCabeceras.print("Connection: close\r\n");
                    salidaCabeceras.print("\r\n");
                    salidaCabeceras.flush();
                    
                    // Enviamos body
                    out.write(contenido);
                    out.flush();
                } else {
                    // Respondemos HTTP 404
                    String html404 = "<html><body><h1>Error 404</h1><p>Archivo " + recurso + " no encontrado</p></body></html>";
                    salidaCabeceras.print("HTTP/1.1 404 Not Found\r\n");
                    salidaCabeceras.print("Content-Length: " + html404.length() + "\r\n");
                    salidaCabeceras.print("Content-Type: text/html\r\n");
                    salidaCabeceras.print("Connection: close\r\n");
                    salidaCabeceras.print("\r\n");
                    salidaCabeceras.print(html404);
                    salidaCabeceras.flush();
                    System.out.println("❌ " + recurso + " (404 Not Found)");
                }
            } else {
                 // Respuesta para POST, PUT, etc. (No soportado)
                 String respuesta501 = "HTTP/1.1 501 Not Implemented\r\nConnection: close\r\n\r\n";
                 salidaCabeceras.print(respuesta501);
                 salidaCabeceras.flush();
            }
            
        } catch (IOException e) {
            // Cliente cerro conexion de forma abrupta
        } finally {
            try { cliente.close(); } catch (IOException e) {}
        }
    }
}
