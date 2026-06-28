package br.edu.ifba.entregas.servidor;

import java.io.File;
import java.io.FileInputStream;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;

import javax.crypto.Cipher;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import br.edu.ifba.entregas.servidor.impl.LeituraGps;
import br.edu.ifba.entregas.servidor.impl.Motocicleta;
import br.edu.ifba.entregas.servidor.impl.OperacoesImpl;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("motocicletas")
public class Rotas {

    private static OperacoesImpl operacoes = null;
    private static OperacoesImpl getOperacoes() {
        if (operacoes == null) { operacoes = new OperacoesImpl(); }
        return operacoes;
    }

    private static final String ALGORITMO_DE_ENCRIPTACAO = "RSA";
    
    private static final String CAMINHO_CHAVE_PRIVADA = "C:\\Users\\joaov\\OneDrive\\Área de Trabalho\\Faculdade\\6° semestre 2026.1\\Complexidade de algoritmos\\Trabalho de complexidade 2\\codigo 2\\servidor\\chave\\ch_privada.chv";

    private PrivateKey chave = null;

    // Complexidade: O(1). Carrega a chave privada para a memória.
    private PrivateKey getChavePrivada() throws Exception {
        if (chave == null) {
            File arquivo = new File(CAMINHO_CHAVE_PRIVADA);
            FileInputStream stream = new FileInputStream(arquivo);
            byte[] bytes = stream.readAllBytes();
            stream.close();

            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(bytes);
            KeyFactory kf = KeyFactory.getInstance(ALGORITMO_DE_ENCRIPTACAO);
            chave = kf.generatePrivate(spec);
        }
        return chave;
    }

    // Complexidade: O(K) onde K é o tamanho do texto criptografado. Faz o processo inverso do Cliente, usando a matemática da tempestade para ler o JSON.
    private String desencriptar(byte[] encriptado) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITMO_DE_ENCRIPTACAO);
        cipher.init(Cipher.DECRYPT_MODE, getChavePrivada());
        byte[] desencriptado = cipher.doFinal(encriptado);
        return new String(desencriptado);
    }

    @GET
    @Path("/")
    public Response getInformacoes() {
        return Response.ok("Serviço de Logística V2.0 (Otimizado e Criptografado)", MediaType.TEXT_PLAIN).build();
    }

    // Recebe apenas as leituras que passaram no "Limiar" da Moto
    @POST
    @Path("/leituras/{dados}")
    public Response gravarLeitura(@PathParam("dados") String dados) {
        try {
            byte[] bytesEncriptados = Base64.getUrlDecoder().decode(dados);
            String json = desencriptar(bytesEncriptados);

            ObjectMapper mapeador = new ObjectMapper();
            JsonNode dic = mapeador.readTree(json);

            Motocicleta moto = new Motocicleta(dic.get("id").asText());
            LeituraGps leitura = new LeituraGps(dic.get("distancia").asInt(), dic.get("tempo").asInt());

            getOperacoes().gravar(moto, leitura);

            return Response.ok().build();
        } catch (Exception e) {
            System.out.println("Erro ao processar leitura blindada: " + e.getMessage());
            return Response.serverError().build();
        }
    }

    @POST
    @Path("/alertas/{dados}")
    public Response receberAlerta(@PathParam("dados") String dados) {
        try {
            byte[] bytesEncriptados = Base64.getUrlDecoder().decode(dados);
            String json = desencriptar(bytesEncriptados);

            ObjectMapper mapeador = new ObjectMapper();
            JsonNode dic = mapeador.readTree(json);

            Motocicleta moto = new Motocicleta(dic.get("id").asText());
            int discrepancias = dic.get("discrepancias").asInt();

            getOperacoes().registrarLentidaoDetectadaPelaMoto(moto, discrepancias);

            return Response.ok().build();
        } catch (Exception e) {
            System.out.println("Erro ao processar alerta: " + e.getMessage());
            return Response.serverError().build();
        }
    }
}