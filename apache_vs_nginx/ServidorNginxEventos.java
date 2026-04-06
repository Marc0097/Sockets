package apache_vs_nginx;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.util.Iterator;
import java.util.Set;

public class ServidorNginxEventos {
    public static void main(String[] args) {
        int puerto = 9092;
        
        try {
            // El selector permite multiplexar y escuchar eventos (readable, acceptable...) asíncronamente en miles de canales
            Selector selector = Selector.open();
            ServerSocketChannel serverSocket = ServerSocketChannel.open();
            
            serverSocket.bind(new InetSocketAddress(puerto));
            // Fundamental: configurar el socket como No-Bloqueante
            serverSocket.configureBlocking(false);
            
            // Registramos el servidor web que quiere saber solo de operaciones Accept (nuevos clientes)
            serverSocket.register(selector, SelectionKey.OP_ACCEPT);
            
            System.out.println("Servidor Nginx (Modelo Event-Driven/NIO) en puerto " + puerto);
            System.out.println("Un único hilo asíncrono gestiona cientos de miles de conexiones usando el OS API (epoll/kqueue).");
            
            while (true) {
                // select() bloquea eficientemente hasta que haya 1 OM MAS eventos listos en algun descriptor
                selector.select();
                
                Set<SelectionKey> clavesSeleccionadas = selector.selectedKeys();
                Iterator<SelectionKey> iterador = clavesSeleccionadas.iterator();
                
                while (iterador.hasNext()) {
                    SelectionKey clave = iterador.next();
                    iterador.remove();
                    
                    if (clave.isAcceptable()) {
                        // Evento 1: Alguien ha hecho connect(), lo aceptamos instantaneamente
                        ServerSocketChannel server = (ServerSocketChannel) clave.channel();
                        SocketChannel cliente = server.accept();
                        cliente.configureBlocking(false); // No-Bloqueante igual que el principal
                        // Lo queremos leer
                        cliente.register(selector, SelectionKey.OP_READ);
                    } else if (clave.isReadable()) {
                        // Evento 2: Hay un paquete en red listo para un canal (sin esperar)
                        SocketChannel cliente = (SocketChannel) clave.channel();
                        ByteBuffer buffer = ByteBuffer.allocate(1024);
                        int bytesLeidos = cliente.read(buffer);
                        
                        if (bytesLeidos == -1) {
                            cliente.close();
                        } else {
                            // Simulamos procesamiento asincrono ultra rapido
                            String respuesta = "HTTP/1.1 200 OK\r\n\r\nHola desde Nginx (Event-Driven Cero Bloqueo)";
                            ByteBuffer bufferRespuesta = ByteBuffer.wrap(respuesta.getBytes());
                            cliente.write(bufferRespuesta);
                            cliente.close();
                        }
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
