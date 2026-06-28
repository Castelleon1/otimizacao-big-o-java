package br.edu.ifba.entregas.servidor;

import java.util.Base64;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import br.edu.ifba.entregas.servidor.impl.LeituraGps;
import br.edu.ifba.entregas.servidor.impl.Motocicleta;
import br.edu.ifba.entregas.servidor.impl.OperacoesImpl;
import br.edu.ifba.entregas.servidor.operacoes.Operacoes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("motocicletas")
public class Rotas {

    private static Operacoes<Motocicleta, LeituraGps> operacoes = null;
    private static Operacoes<Motocicleta, LeituraGps> getOperacoes() {
        if (operacoes == null) { operacoes = new OperacoesImpl(); }
        return operacoes;
    }

    @GET
    @Path("/")
    public Response getInformacoes() {
        return Response.ok("Serviço de Logística (Sem Otimização)", MediaType.TEXT_PLAIN).build();
    }

    @POST
    @Path("/leituras/{dados}")
    public Response gravarLeitura(@PathParam("dados") String dados) {
        try {
            String json = new String(Base64.getUrlDecoder().decode(dados));

            ObjectMapper mapeador = new ObjectMapper();
            JsonNode dic = mapeador.readTree(json);

            Motocicleta moto = new Motocicleta(dic.get("id").asText());
            LeituraGps leitura = new LeituraGps(dic.get("distancia").asInt(), dic.get("tempo").asInt());

            getOperacoes().gravar(moto, leitura);
            
            // Força o servidor a rodar o algoritmo pesado a cada requisição
            int lentidoes = getOperacoes().analisarDiscrepanciasTempo(15);
            System.out.println("Processamento concluído. Lentidões totais detectadas: " + lentidoes);

            return Response.ok().build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError().build();
        }
    }
}