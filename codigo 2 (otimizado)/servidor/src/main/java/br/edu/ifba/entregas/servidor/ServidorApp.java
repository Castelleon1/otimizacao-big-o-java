package br.edu.ifba.entregas.servidor;

import java.io.IOException;
import java.net.URI;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

public class ServidorApp {
    private static final String BASE_URL = "http://0.0.0.0:8080/";

    public static void main(String[] args) throws IOException {
        // Indica onde o Jersey deve procurar as Rotas web
        ResourceConfig configuracao = new ResourceConfig().packages("br.edu.ifba.entregas.servidor");
        
        HttpServer servidor = GrizzlyHttpServerFactory.createHttpServer(URI.create(BASE_URL), configuracao);
        
        System.out.println("Servidor Logístico OTIMIZADO  iniciado...");
        System.out.println("Aguardando conexões criptografadas das Motocicletas...");
        System.in.read();
        servidor.shutdown();
    }
}