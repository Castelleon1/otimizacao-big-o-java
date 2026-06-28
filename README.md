# Otimização de Complexidade (Big-O) em Java 🚀

Este repositório contém um estudo prático e aplicado sobre a redução de complexidade assintótica (Notação Big-O), otimização de memória e segurança criptográfica em uma arquitetura Cliente-Servidor desenvolvida em Java.

O objetivo do projeto é demonstrar, na prática, como uma arquitetura não planejada entra em colapso sob alta carga de dados e como a aplicação de estruturas de dados corretas, aliada ao conceito de *Edge Computing*, pode refatorar o sistema para torná-lo altamente escalável.

---

## 🛠️ O Problema: Versão 1 (A Arquitetura Caótica)

A primeira versão do sistema simula um cenário onde o Cliente envia requisições ininterruptas para o Servidor, que precisa processar cálculos pesados de forma centralizada.

**Principais Gargalos:**
* **Vazamento de Memória (Memory Leak):** O servidor armazena todas as requisições em um `ArrayList` que cresce infinitamente, resultando no esgotamento da memória a longo prazo.
* **Complexidade de Tempo O(N²):** O algoritmo de cruzamento de dados no servidor executa dois laços `for` aninhados dentro de uma iteração `TreeMap`. O custo computacional de O(M * N²) paralisa a CPU à medida que a carga de dados aumenta.
* **Rede sobrecarregada:** Clientes disparam dados crus de forma O(N), sem nenhum tipo de filtro ou validação local.

---

## 💡 A Solução: Versão 2 (Refatorada e Criptografada)

A segunda versão resolve os gargalos matemáticos e estruturais transferindo a responsabilidade do cálculo para a borda da rede e limitando o uso da memória, além de blindar o tráfego de dados.

**Otimizações Implementadas:**
* **Edge Computing e Otimização de Rede:** O processamento pesado foi transferido do Servidor para o Cliente (motocicleta). O cliente agora calcula as discrepâncias localmente em tempo O(1) e só envia dados se houver alterações drásticas (Limiar).
* **Fila Circular de Memória:** O `ArrayList` infinito do Servidor foi substituído por uma estrutura `Queue` (Fila Circular) limitada a 40 posições. Inserções e remoções operam em tempo constante amortizado O(1).
* **Complexidade Reduzida:** O método O(N²) foi completamente removido do servidor. A recepção dos dados agora é feita em tempo direto O(1).

**🔒 Criptografia Baseada em Entropia Sonora:**
Para garantir a integridade dos pacotes, o sistema utiliza criptografia RSA. A chave assimétrica não é gerada aleatoriamente de forma tradicional, mas sim através da **extração de entropia de ondas sonoras**. O JavaCV lê os picos de amplitude e frequência de um arquivo de áudio real (tempestade), garantindo um nível de segurança matemática extremamente alto para selar o payload (JSON).

---

## 🚀 Tecnologias Utilizadas
* **Java** (Lógica de refatoração Big-O e Coleções)
* **API REST (Jersey)** (Comunicação Cliente-Servidor)
* **JavaCV (FFmpeg)** (Processamento de áudio para semente de criptografia RSA)
* **Jackson** (Serialização/Deserialização de JSON)

---

## ⚙️ Como Executar

O repositório está dividido em duas pastas principais. Para comparar o desempenho, execute primeiro a Versão 1 e, em seguida, a Versão 2.

1. Navegue até a versão desejada.
2. Inicie a classe `ServidorApp.java` (Aguarde o serviço iniciar na porta 8080).
3. Inicie a classe `ClienteApp.java` para começar o bombardeio/envio otimizado de dados.
