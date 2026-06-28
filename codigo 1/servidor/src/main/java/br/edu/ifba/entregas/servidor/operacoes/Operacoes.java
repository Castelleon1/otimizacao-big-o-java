package br.edu.ifba.entregas.servidor.operacoes;

public interface Operacoes<Monitorado, Leitura> {

    public void gravar(Monitorado monitorado, Leitura leitura);
    
    public int analisarDiscrepanciasTempo(int limiteDiferencaTempo);
}