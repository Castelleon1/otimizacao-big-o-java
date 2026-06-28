package br.edu.ifba.entregas.cliente.sensoriamento;
import java.util.List;

public interface Sensoriamento<Leitura> {
    
    public List<Leitura> gerar(int totalLeituras);
}