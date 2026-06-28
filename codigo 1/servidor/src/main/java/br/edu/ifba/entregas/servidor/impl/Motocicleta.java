package br.edu.ifba.entregas.servidor.impl;

public class Motocicleta implements Comparable<Motocicleta> {
    private String identificacao = "";

    public Motocicleta(String identificacao) {
        this.identificacao = identificacao;
    }

    public String getIdentificacao() { return identificacao; }

    @Override
    public String toString() { return identificacao; }

    // Complexidade: O(K) onde K e o tamanho da String de identificacao. Realiza a comparacao lexicografica para ordenacao no TreeMap.
    @Override
    public int compareTo(Motocicleta outra) {
        return identificacao.compareTo(outra.getIdentificacao());
    }
}
