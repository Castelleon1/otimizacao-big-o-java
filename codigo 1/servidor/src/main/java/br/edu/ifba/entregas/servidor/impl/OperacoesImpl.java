package br.edu.ifba.entregas.servidor.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import br.edu.ifba.entregas.servidor.operacoes.Operacoes;

public class OperacoesImpl implements Operacoes<Motocicleta, LeituraGps> {

    private Map<Motocicleta, List<LeituraGps>> bancoDeDados = new TreeMap<>();

    // Complexidade: O(log M) 
    // Utilizamos um TreeMap para organizar as motos, o que garante uma busca eficiente  das chaves na arvore Rubro-Negra. A insercao na lista e O(1).
    @Override
    public synchronized void gravar(Motocicleta moto, LeituraGps leitura) {
        List<LeituraGps> leituras = bancoDeDados.getOrDefault(moto, new ArrayList<>());
        leituras.add(leitura); 
        bancoDeDados.put(moto, leituras);

        System.out.println("Gravada nova leitura para a " + moto + ". Total de registros dela: " + leituras.size());
    }

    // Complexidade: O(M * N^2) 
    // Gargalo proposital da Versao 1. O(M) para iterar sobre todas as motos no Map, e O(N^2) para o laco aninhado que cruza cada leitura com todas as outras da mesma moto em busca de discrepancias de tempo em rotas da mesma distancia.
    @Override
    public synchronized int analisarDiscrepanciasTempo(int limiteDiferencaTempo) {
        int contadorInconsistencias = 0;

        for (Motocicleta moto : bancoDeDados.keySet()) {
            List<LeituraGps> leituras = bancoDeDados.get(moto);
            int m = leituras.size();

            for (int i = 0; i < m; i++) {
                for (int j = i + 1; j < m; j++) {
                    if (leituras.get(i).getDistancia().equals(leituras.get(j).getDistancia())) {
                        int diferencaTempo = Math.abs(leituras.get(i).getTempo() - leituras.get(j).getTempo());
                        if (diferencaTempo > limiteDiferencaTempo) {
                            contadorInconsistencias++;
                        }
                    }
                }
            }
        }
        return contadorInconsistencias;
    }
}