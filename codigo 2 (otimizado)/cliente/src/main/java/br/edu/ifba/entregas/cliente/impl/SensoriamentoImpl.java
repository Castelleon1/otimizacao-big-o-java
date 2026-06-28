package br.edu.ifba.entregas.cliente.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import br.edu.ifba.entregas.cliente.sensoriamento.Sensoriamento;

public class SensoriamentoImpl implements Sensoriamento<LeituraGps> {

    // Complexidade: O(N) onde N e o totalDeLeituras solicitado.
    // O laco itera linearmente, gerando os tempos e distancias de forma proporcional a quantidade de pacotes que a Moto precisa simular.
    @Override
    public List<LeituraGps> gerar(int totalLeituras) {
        List<LeituraGps> leituras = new ArrayList<>();
        Random randomizador = new Random();

        for (int i = 0; i < totalLeituras; i++) {
            int distancia = randomizador.nextInt(14) + 2;
            int tempoParado = randomizador.nextInt(8) + 5;
            int minutosPorKm = randomizador.nextInt(3) + 2; 
            int tempoFinal = tempoParado + (distancia * minutosPorKm); 

            leituras.add(new LeituraGps(distancia, tempoFinal));
        }
        return leituras;
    }
}