package br.edu.ifba.entregas.cliente;

import br.edu.ifba.entregas.cliente.impl.ClienteImpl;
import br.edu.ifba.entregas.cliente.impl.LeituraGps;
import br.edu.ifba.entregas.cliente.impl.Motocicleta;
import br.edu.ifba.entregas.cliente.impl.SensoriamentoImpl;
import br.edu.ifba.entregas.cliente.sensoriamento.Sensoriamento;

public class ClienteApp {
    
    public static void main(String[] args) throws Exception {
        System.out.println("Iniciando a frota de 10 Motocicletas...");

        for (int i = 1; i <= 10; i++) {
            Motocicleta moto = new Motocicleta("MOTO-0" + i);
            Sensoriamento<LeituraGps> sensoriamento = new SensoriamentoImpl();
            
            ClienteImpl cliente = new ClienteImpl();
            cliente.configurar(moto, sensoriamento);

            Thread threadMoto = new Thread(cliente);
            threadMoto.start();
        }
    }
}