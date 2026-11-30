# grupo-10

### Ana Beatriz Maranho 23000755
### Júlia Carolina Kimura 23031075
### Juliana Prado Ferreira 24003497

## Diário de desenvolvimento da atividade

### 29/09/2026 - 19h20 - 21h

 Ana Beatriz: Desenvolvimento das classes de tarefa ordenadora e juntadora

 Júlia: Desenvolvimento das classes de progama (main) e lógica de ordenação sem paralelismo usando merge sort, ajuste classe Teclado

 Juliana: Desenvolvimento da classe de Merge Sort e lógica de ordenação sem paralelismo usando merge sort

### 29/09/2026 - 22h - 00h

Ana Beatriz: Testes, criação da classe Fase1, conclusão, ajustes necessários de logs

Júlia: Integração das classes na main, conclusão, ajustes de funcionamento, criação da classe MaiorVetorAproximado

Juliana: Testes, criação da classe Fase2, conclusão, ajustes de exceção


## Conclusão dos devs
Durante o desenvolvimento, a equipe pôde observar na prática os desafios e as vantagens da programação concorrente em Java. A adaptação do algoritmo MergeSort para operar corretamente com a divisão das arrays exigiu bastante atenção aos índices de intercalação. O ponto alto e de maior aprendizado prático foi a orquestração das threads: utilizar o método join() foi fundamental para garantir que a TarefaJuntadora apenas iniciasse seu trabalho após a conclusão das subdivisões da TarefaOrdenadora.

## Relato breve (até 10 linhas) sobre os testes realizados.
Os testes avaliaram vetores de 50, 10.000 e até 1.000.000.000 de elementos. A execução paralela operou com 12 processadores e 11 threads ordenadoras. No vetor menor, a versão sequencial foi superior (0 ms), pois o custo de criar e sincronizar threads excedeu o tempo de ordenação. Contudo, no teste extremo de 1 milhão de posições, o paralelismo se provou mais eficiente, finalizando o trabalho em apenas 14988 ms e provando que a divisão de tarefas compensa o custo adicional em grandes volumes, enquanto o teste com 1 milhão de elementos na ordenação sem paralelismo demorou 78137ms. Cabe ressaltar também que os println() dentro das threads geram um alto custo de I/O, logo, embora exigidos pela atividade, esses logs tornam a versão paralela artificialmente mais lenta em comparações puras de desempenho.

![alt text](image.png)

![alt text](image-1.png)

![alt text](image-2.png)


## Parte 2


## Como executar a atividade distribuida

O projeto precisa ser testado em pelo menos dois computadores:

- os **servidores** recebem uma parte do vetor, ordenam essa parte e devolvem o resultado;
- o **cliente** cria o vetor, divide-o entre os servidores, recebe todas as partes ordenadas e faz o mergeamento final.

Os servidores e o cliente devem estar na mesma rede ou conseguir acessar os IPs uns dos outros.

### 1. Copiar o projeto

Copie esta pasta para todos os computadores e abra o PowerShell na raiz do projeto:

```powershell
cd "\grupo-10"
```

Verifique se o Java esta instalado:

```powershell
java -version
javac -version
```

### 2. Compilar no computador servidor

Repita esta parte em cada computador que sera servidor:

```powershell
cd "\grupo-10"
New-Item -ItemType Directory -Force out-servidor
javac -d out-servidor (Get-ChildItem *.java).FullName (Get-ChildItem Servidor/*.java).FullName
```

Quando o comando terminar sem apresentar erros, a compilacao foi concluida.

### 3. Descobrir o IP de cada servidor

Em cada computador servidor, execute:

```powershell
ipconfig
```

Anote o endereco **IPv4** da conexao de rede usada. Exemplo:

```text
192.168.0.10
192.168.0.11
192.168.0.12
```

### 4. Liberar a porta no firewall

No PowerShell como administrador de cada servidor, execute:

```powershell
New-NetFirewallRule -DisplayName "Servidor Distribuido Java" -Direction Inbound -Protocol TCP -LocalPort 3001 -Action Allow
```

### 5. Iniciar cada servidor

Em cada computador servidor, execute:

```powershell
cd "\grupo-10"
java -cp out-servidor ServidorDistribuido 3001
```

A mensagem esperada sera parecida com:

```text
Servidor ativo na porta 3001. Digite DESATIVAR para encerrar.
```

Deixe os servidores em execucao.

### 6. Compilar no computador cliente

No computador que fara o papel de cliente, execute:

```powershell
cd "\grupo-10"
New-Item -ItemType Directory -Force out-cliente
javac -d out-cliente (Get-ChildItem *.java).FullName (Get-ChildItem Cliente/*.java).FullName
```

### 7. Testar a conexao com os servidores

No computador cliente, substitua os IPs pelos valores encontrados no passo 3:

```powershell
Test-NetConnection 192.168.0.10 -Port 3001
Test-NetConnection 192.168.0.11 -Port 3001
Test-NetConnection 192.168.0.12 -Port 3001
```

Cada teste precisa mostrar:

```text
TcpTestSucceeded : True
```

### 8. Executar o cliente

Informe todos os servidores no formato `IP:PORTA`.

Exemplo com tres servidores:

```powershell
cd "\grupo-10"
java -cp out-cliente ClienteDistribuido 192.168.0.10:3001 192.168.0.11:3001 192.168.0.12:3001
```

Exemplo com dois servidores:

```powershell
java -cp out-cliente ClienteDistribuido 192.168.0.10:3001 192.168.0.11:3001
```

Durante a execucao, o cliente ira perguntar:

1. o tamanho do vetor;
2. se o vetor sera preenchido manualmente ou aleatoriamente;
3. se deseja imprimir todo o vetor, apenas uma parte ou nenhum elemento.

### 9. Encerrar os servidores

Depois dos testes, digite o comando abaixo em cada terminal servidor:

```text
DESATIVAR
```

## Relatorio comparativo: versao em aula x versao final

A versao em aula da Parte 2 ja continha uma base para atender ao enunciado, mas o fluxo distribuido ainda nao estava concluido.

### O que ja havia sido implementado na versao inicial

- **Adaptacao da atividade 1 para o modelo cliente-servidor:** o projeto passou a usar `ClienteDistribuido` como principal programa do cliente. O cliente solicita o tamanho do vetor e permite preenchimento manual ou aleatorio, conforme a especificacao.
- **Divisao inicial do vetor:** o vetor era dividido em partes e enviado aos servidores informados na linha de comando.
- **Thread de conversacao com cada servidor:** a versao inicial criava uma instancia de `ConversaComServidor` para cada servidor, iniciava todas as conversacoes em paralelo e aguardava a conclusao com `join()`.
- **Proposta de protocolo de pedido de ordenacao:** a classe `PedidoDeOrdenacao` transportava a parte do vetor enviada ao servidor, enquanto a classe `Resultado` transportava o vetor recebido de volta.
- **Estrutura do servidor:** existiam `ServidorDistribuido`, `AceitadoraDeConexao`, `SupervisoraDeConexao` e as classes de comunicacao necessarias para aceitar conexoes TCP.
- **Aceitacao de conexoes:** `AceitadoraDeConexao` recebia a conexao e a encaminhava para uma `SupervisoraDeConexao`, criando a separacao entre a thread aceitadora e as threads de atendimento.
- **Mergeamento no cliente:** a versao inicial ja usava `Fase2` para juntar no cliente as partes ordenadas devolvidas pelos servidores.
- **Opcoes de exibicao:** o cliente mantinha as opcoes de imprimir todo o vetor, imprimir apenas um intervalo ou nao exibir o resultado.

### O que faltou concluir na versao inicial

Na versao em aula, a distribuicao considerava apenas a quantidade de servidores. O enunciado exige que os vetores sejam distribuidos proporcionalmente aos processadores de cada maquina, portanto a versao inicial ainda nao realizava essa distribuicao correta.

- **Supervisora sem comportamento implementado:** a classe `SupervisoraDeConexao` continha apenas um bloco pendente de implementacao. Ela nao recebia pedidos, nao chamava o algoritmo de ordenacao e nao devolvia resultados ao cliente.
- **Servidor nao consultava nem informava sua capacidade:** nao existiam `PedidoDeCapacidade` e `ResultadoDeCapacidade`. O cliente nao podia descobrir quantos processadores havia em cada servidor.
- **Aceitadora sem encerramento controlado:** a versao inicial aceitava conexoes em um loop infinito e nao possuia o comando `DESATIVAR` nem o fechamento seguro da aceitadora e das supervisoras.
- **Ciclo de mensagens incompleto:** `ConversaComServidor` nao guardava nem informava a causa da falha e nao tinha uma confirmacao completa do protocolo. Uma resposta do servidor nao era validada adequadamente.
- **Ausencia de confirmacoes de ordenacao e mergeamento:** nao existiam `OrdenacaoPronta` e `MergeamentoPronto`, que permitem ao cliente identificar cada etapa concluida antes do recebimento do vetor.
- **Ausencia do suporte a mergeamento no servidor:** nao havia `PedidoDeMergeamento`. A versao inicial nao atendia ao pedido 1.d do enunciado, que permite ao servidor receber dois vetores ordenados e combinar a parte nova com a parte existente.
- **Distribuicao uniforme em vez de proporcional:** o codigo inicial dividia o vetor pelo numero de servidores. Ele nao considerava a capacidade de processadores de cada maquina.
- **Uso incorreto dos servidores excedentes:** se o vetor tivesse menos elementos que a quantidade de servidores, a versao inicial podia criar partes vazias. Nao garantia que fossem usados apenas `N` servidores para um vetor de `N` elementos.
- **Validacao incompleta dos resultados:** o cliente nao verificava o tamanho, a ordem nem a integridade dos vetores devolvidos pelos servidores.
- **Tratamento de erros incompleto:** falhas de endereco, porta, conexao, resposta inesperada e interrupcao nao eram todas registradas e informadas de forma clara.

### O que foi incluido na versao final

- **Protocolo de comunicacao completo:** a `SupervisoraDeConexao` passou a reconhecer pedidos de capacidade, ordenacao, mergeamento e encerramento.
- **Consulta da capacidade dos servidores:** o cliente envia `PedidoDeCapacidade`, recebe `ResultadoDeCapacidade` e identifica a quantidade de processadores disponiveis em cada maquina.
- **Distribuicao proporcional:** o vetor passou a ser dividido de acordo com a capacidade de cada servidor.
- **Aproveitamento correto da quantidade de servidores:** a versao final utiliza no maximo um servidor por elemento e impede a criacao de partes vazias.
- **Sequencia de mensagens confirmada:** foram criadas as classes `OrdenacaoPronta` e `MergeamentoPronto`, seguidas pelo envio do `Resultado`.
- **Pedido de mergeamento no servidor:** foram adicionados `PedidoDeMergeamento` e o tratamento correspondente na supervisora. O servidor valida os dois vetores, realiza o mergeamento e devolve o vetor combinado.
- **Ordenacao local paralela em cada servidor:** a supervisora usa `Fase1` e `Fase2` com uma quantidade de threads limitada pelos processadores da maquina e pelo tamanho da parte recebida.
- **Validacao dos vetores recebidos:** o cliente verifica se os resultados nao sao nulos, possuem o tamanho enviado e estao ordenados antes de realizar o mergeamento final.
- **Informacoes de execucao:** o cliente mostra a capacidade de cada servidor, a quantidade utilizada, o tempo total e se o vetor final esta corretamente ordenado.
- **Encerramento por comando:** o servidor agora aceita o comando `DESATIVAR`, fecha a aceitadora e encerra as conexoes supervisionadas.
- **Fechamento seguro de sockets:** a aceitadora e a supervisora controlam o fechamento das conexoes, removem parceiros da lista e tratam erros e interrupcoes.
- **Melhor rastreamento de falhas:** a classe `ConversaComServidor` guarda o endereco e a mensagem de erro de cada servidor, permitindo identificar a maquina que falhou.
- **Ajustes no cliente e no servidor:** foram corrigidas mensagens de uso, limites de porta, memoria insuficiente, respostas inesperadas, interrupcoes e estado da solicitacao.
- **Separacao de arquivos compilados:** os diretorios `out-cliente` e `out-servidor` separam os resultados da compilacao para facilitar a execucao distribuida.
- **Instrucoes completas de execucao:** o README final documenta compilacao, descoberta de IP, liberacao da porta no firewall, teste da rede, inicializacao dos servidores, execucao do cliente e encerramento.