package br.edu.ifba.entregas.cliente.impl;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;

import br.edu.ifba.entregas.cliente.comunicacao.Cliente;
import br.edu.ifba.entregas.cliente.comunicacao.Resultado;
import br.edu.ifba.entregas.cliente.sensoriamento.Sensoriamento;

public class ClienteImpl implements Cliente<Motocicleta, LeituraGps>, Runnable {

    private static final int TOTAL_DE_LEITURAS = 200; 
    private static final String URL_MOTOCICLETAS = "http://localhost:8080/motocicletas/";

    private Motocicleta moto = null;
    private Sensoriamento<LeituraGps> sensoriamento = null;
    private LeituraGps ultimaLeitura = new LeituraGps(0, 0);

    @Override
    public void configurar(Motocicleta moto, Sensoriamento<LeituraGps> sensoriamento) throws Exception {
        this.moto = moto;
        this.sensoriamento = sensoriamento;
    }

    @Override
    public boolean ocorreuDiscrepancia(LeituraGps leituraAtual, LeituraGps ultimaLeitura, int limiarDiferencaTempo) {
        return false; 
    }

    // Complexidade de Tempo: O(1) relativo a logica local.
    @Override
    public Resultado enviar(LeituraGps leitura) throws Exception {
        Resultado resultado = Resultado.SUCESSO;

        Map<String, String> json = new HashMap<>();
        json.put("id", moto.getIdentificacao());
        json.put("distancia", leitura.getDistancia() + "");
        json.put("tempo", leitura.getTempo() + "");

        ObjectMapper mapeador = new ObjectMapper();
        String jsonString = mapeador.writeValueAsString(json);
        
        String payload = new String(Base64.getUrlEncoder().encode(jsonString.getBytes()));
        
        URL urlEnvio = new URL(URL_MOTOCICLETAS + "leituras/" + payload);
        HttpURLConnection conexao = (HttpURLConnection) urlEnvio.openConnection();
        conexao.setRequestMethod("POST");
        
        if (conexao.getResponseCode() != 200) {
            resultado = Resultado.ERRO;
            throw new Exception("Erro de conexão com o servidor na moto " + moto.getIdentificacao());
        }
        conexao.disconnect();
        
        return resultado;
    }

    @Override
    public Resultado enviar(int discrepancias) throws Exception {
        return Resultado.SUCESSO; 
    }

    // Complexidade: O(N) onde N e a quantidade de leituras geradas pelo sensor.
    @Override
    public void run() {
        System.out.println("Thread da " + moto.getIdentificacao() + " iniciada. Iniciando envio caótico...");
        List<LeituraGps> leituras = sensoriamento.gerar(TOTAL_DE_LEITURAS);

        for (LeituraGps leitura: leituras) {
            try {
                enviar(leitura);
                ultimaLeitura = leitura;
                Thread.sleep(100); 
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }
    }
}