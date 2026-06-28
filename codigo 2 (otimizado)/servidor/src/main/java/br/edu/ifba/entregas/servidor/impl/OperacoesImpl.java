package br.edu.ifba.entregas.servidor.impl;

import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.TreeMap;

import br.edu.ifba.entregas.servidor.operacoes.Operacoes;

public class OperacoesImpl implements Operacoes<Motocicleta, LeituraGps> {

    private static final int LIMITE_FILA_CIRCULAR = 40;

    private Map<Motocicleta, Queue<LeituraGps>> bancoDeDados = new TreeMap<>();
    private Map<Motocicleta, Integer> ocorrenciasDeLentidao = new TreeMap<>();

    // Complexidade: O(1) amortizado para a inserção e remoção da fila. Agora o servidor não guarda lixo, apenas as 40 leituras mais recentes.
    @Override
    public synchronized void gravar(Motocicleta moto, LeituraGps leitura) {
        Queue<LeituraGps> leituras = bancoDeDados.getOrDefault(moto, new LinkedList<>());
        
        if (leituras.size() >= LIMITE_FILA_CIRCULAR) {
            leituras.poll(); // Tira a leitura mais velha da fila (Rotacionamento)
            System.out.println("Fila cheia. Leitura mais antiga da " + moto + " descartada.");
        }
        leituras.add(leitura);
        bancoDeDados.put(moto, leituras);

        System.out.println("Gravada nova leitura OTIMIZADA para a " + moto);
    }

    // Complexidade: O(N) onde N é o número de motos no sistema. Deslocamento de Complexidade.
    public synchronized int analisarDiscrepanciasTempo(int limiteDiferencaTempo) {
        int lentidoesTotais = 0;
        for (Integer lentidoes : ocorrenciasDeLentidao.values()) {
            lentidoesTotais += lentidoes;
        }
        return lentidoesTotais;
    }

    // Complexidade: O(1) - Busca e inserção direta no Map Método novo para receber o alerta já mastigado pela Moto
    public synchronized void registrarLentidaoDetectadaPelaMoto(Motocicleta moto, int qtdLentidoes) {
        int atual = ocorrenciasDeLentidao.getOrDefault(moto, 0);
        ocorrenciasDeLentidao.put(moto, atual + qtdLentidoes);
        System.out.println("ALERTA CRIPTOGRAFADO RECEBIDO: A " + moto + " detectou anomalia de tempo!");
    }
}