package br.edu.ifba.entregas.cliente.comunicacao;

import br.edu.ifba.entregas.cliente.sensoriamento.Sensoriamento;

public interface Cliente<Monitorado, Leitura> {

    public void configurar(Monitorado monitorado, Sensoriamento<Leitura> sensoriamento) throws Exception;

    // Adaptado de ocorreuAltaOscilacao para o nosso contexto logístico
    public boolean ocorreuDiscrepancia(Leitura leituraAtual, Leitura ultimaLeitura, int limiarDiferencaTempo);

    public Resultado enviar(Leitura leitura) throws Exception;

    public Resultado enviar(int discrepancias) throws Exception;

}