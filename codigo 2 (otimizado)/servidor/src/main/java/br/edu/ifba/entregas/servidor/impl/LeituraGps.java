package br.edu.ifba.entregas.servidor.impl;

public class LeituraGps {
    private Integer distancia = 0;
    private Integer tempo = 0;

    // Complexidade: O(1) 
    // Operacao de atribuicao/acesso direto em memoria.
    public LeituraGps(Integer distancia, Integer tempo) {
        this.distancia = distancia;
        this.tempo = tempo;
    }

    public Integer getDistancia() { return distancia; }
    public Integer getTempo() { return tempo; }

    @Override
    public String toString() {
        return "distância: " + distancia + "km, tempo: " + tempo + "min";
    }
}