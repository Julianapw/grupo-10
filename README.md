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