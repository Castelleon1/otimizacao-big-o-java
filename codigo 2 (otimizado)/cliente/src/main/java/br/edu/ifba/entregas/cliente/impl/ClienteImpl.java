package br.edu.ifba.entregas.cliente.impl;

import java.io.File;
import java.io.FileInputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.crypto.Cipher;

import com.fasterxml.jackson.databind.ObjectMapper;

import br.edu.ifba.entregas.cliente.comunicacao.Cliente;
import br.edu.ifba.entregas.cliente.comunicacao.Resultado;
import br.edu.ifba.entregas.cliente.sensoriamento.Sensoriamento;

public class ClienteImpl implements Cliente<Motocicleta, LeituraGps>, Runnable {

    private static final int TOTAL_DE_LEITURAS = 200; 
    private static final String URL_MOTOCICLETAS = "http://localhost:8080/motocicletas/";
    
    private static final String CAMINHO_CHAVE_PUBLICA = "C:\\Users\\joaov\\OneDrive\\Área de Trabalho\\Faculdade\\6° semestre 2026.1\\Complexidade de algoritmos\\Trabalho de complexidade 2\\codigo 2\\cliente\\chave\\ch_publica.chv";
    private static final String ALGORITMO_DE_ENCRIPTACAO = "RSA";
    private static final int LIMITE_DIFERENCA_TEMPO = 15;

    private Motocicleta moto = null;
    private Sensoriamento<LeituraGps> sensoriamento = null;
    private LeituraGps ultimaLeitura = new LeituraGps(0, 0);
    private PublicKey chavePublica = null;

    @Override
    public void configurar(Motocicleta moto, Sensoriamento<LeituraGps> sensoriamento) throws Exception {
        this.moto = moto;
        this.sensoriamento = sensoriamento;
        carregarChavePublica();
    }

    // Complexidade: O(1) Lê o arquivo .chv do disco e carrega para a memória
    private void carregarChavePublica() throws Exception {
        File arquivo = new File(CAMINHO_CHAVE_PUBLICA);
        FileInputStream stream = new FileInputStream(arquivo);
        byte[] bytes = stream.readAllBytes();
        stream.close();

        X509EncodedKeySpec spec = new X509EncodedKeySpec(bytes);
        KeyFactory kf = KeyFactory.getInstance(ALGORITMO_DE_ENCRIPTACAO);
        this.chavePublica = kf.generatePublic(spec);
    }

    // Complexidade: O(K) onde K é o tamanho do texto original. Criptografa o JSON usando a matemática RSA baseada no som da tempestade.
    private byte[] encriptar(String texto) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITMO_DE_ENCRIPTACAO);
        cipher.init(Cipher.ENCRYPT_MODE, chavePublica);
        return cipher.doFinal(texto.getBytes());
    }

    // Complexidade: O(1). A moto agora analisa os próprios dados! Se a diferença de tempo for maior que o limiar, ela avisa.
    @Override
    public boolean ocorreuDiscrepancia(LeituraGps leituraAtual, LeituraGps ultimaLeitura, int limiar) {
        if (ultimaLeitura != null && leituraAtual.getDistancia().equals(ultimaLeitura.getDistancia())) {
            int diferenca = Math.abs(leituraAtual.getTempo() - ultimaLeitura.getTempo());
            return diferenca > limiar;
        }
        return false;
    }

    // Complexidade: O(1) Envia os dados blindados com criptografia RSA forte para o servidor.
    @Override
    public Resultado enviar(LeituraGps leitura) throws Exception {
        Map<String, String> json = new HashMap<>();
        json.put("id", moto.getIdentificacao());
        json.put("distancia", leitura.getDistancia() + "");
        json.put("tempo", leitura.getTempo() + "");

        ObjectMapper mapeador = new ObjectMapper();
        String jsonString = mapeador.writeValueAsString(json);
        
        // Aplica a criptografia RSA antes de enviar
        byte[] dadosCriptografados = encriptar(jsonString);
        String payload = new String(Base64.getUrlEncoder().encode(dadosCriptografados));
        
        URL urlEnvio = new URL(URL_MOTOCICLETAS + "leituras/" + payload);
        HttpURLConnection conexao = (HttpURLConnection) urlEnvio.openConnection();
        conexao.setRequestMethod("POST");
        
        Resultado resultado = conexao.getResponseCode() == 200 ? Resultado.SUCESSO : Resultado.ERRO;
        conexao.disconnect();
        return resultado;
    }

    @Override
    public Resultado enviar(int discrepancias) throws Exception {
        Map<String, String> json = new HashMap<>();
        json.put("id", moto.getIdentificacao());
        json.put("discrepancias", discrepancias + "");

        ObjectMapper mapeador = new ObjectMapper();
        String jsonString = mapeador.writeValueAsString(json);
        
        byte[] dadosCriptografados = encriptar(jsonString);
        String payload = new String(Base64.getUrlEncoder().encode(dadosCriptografados));
        
        URL urlEnvio = new URL(URL_MOTOCICLETAS + "alertas/" + payload);
        HttpURLConnection conexao = (HttpURLConnection) urlEnvio.openConnection();
        conexao.setRequestMethod("POST");
        
        Resultado resultado = conexao.getResponseCode() == 200 ? Resultado.SUCESSO : Resultado.ERRO;
        conexao.disconnect();
        return resultado;
    }

    // Complexidade: O(N) onde N é o total de leituras simuladas. Só envia dados se os valores mudarem significativamente
    @Override
    public void run() {
        System.out.println("Thread da " + moto.getIdentificacao() + " iniciada. Iniciando envio OTIMIZADO...");
        List<LeituraGps> leituras = sensoriamento.gerar(TOTAL_DE_LEITURAS);

        for (LeituraGps leitura: leituras) {
            try {
                // Só envia se houver uma grande mudança na distância ou se houver discrepância grave de tempo
                if (Math.abs(leitura.getDistancia() - ultimaLeitura.getDistancia()) > 3) {
                    enviar(leitura);
                }
                
                if (ocorreuDiscrepancia(leitura, ultimaLeitura, LIMITE_DIFERENCA_TEMPO)) {
                    enviar(1); // Envia alerta direto para a rota de discrepância
                    System.out.println("Alerta de lentidão enviado pela " + moto.getIdentificacao());
                }
                
                ultimaLeitura = leitura;
                Thread.sleep(150); 
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }
    }
}