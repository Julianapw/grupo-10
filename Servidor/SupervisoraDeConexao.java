import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;

public class SupervisoraDeConexao extends Thread
{
    private Parceiro            usuario;
    private Socket              conexao;
    private ArrayList<Parceiro> usuarios;
    private volatile boolean encerrando;

    public SupervisoraDeConexao(Socket conexao, ArrayList<Parceiro> usuarios) throws Exception
    {
        if (conexao == null)
            throw new Exception("Conexao ausente");

        if (usuarios == null)
            throw new Exception("Usuarios ausentes");
            
        this.conexao = conexao;
        this.usuarios = usuarios;
    }

    public void run()
    {
        String endereco = String.valueOf(this.conexao.getRemoteSocketAddress());
        boolean solicitacaoIniciada = false;
        try
        {
            ObjectOutputStream transmissor = new ObjectOutputStream(this.conexao.getOutputStream());

            ObjectInputStream receptor = new ObjectInputStream(this.conexao.getInputStream());

            this.usuario = new Parceiro(this.conexao, receptor, transmissor);

            synchronized (this.usuarios)
            {
                this.usuarios.add(this.usuario);
            }

            while (true)
            {
                Comunicado comunicado = this.usuario.envie();

                if (comunicado instanceof PedidoParaSair)
                {
                    this.usuario.adeus();
                    break;
                }

                if (comunicado instanceof PedidoDeCapacidade)
                {
                    this.usuario.receba(new ResultadoDeCapacidade(
                        Runtime.getRuntime().availableProcessors()));
                    continue;
                }

                solicitacaoIniciada = true;
                long inicio = System.currentTimeMillis();

                if (comunicado instanceof PedidoDeOrdenacao)
                {
                    byte[] resultado =
                        ordenar(((PedidoDeOrdenacao) comunicado).getVetor());
                    this.usuario.receba(new OrdenacaoPronta());
                    this.usuario.receba(new Resultado(resultado));
                    System.out.println("Ordenacao pronta: " +
                        (System.currentTimeMillis() - inicio) + " ms.");
                }
                else if (comunicado instanceof PedidoDeMergeamento)
                {
                    PedidoDeMergeamento pedido =
                        (PedidoDeMergeamento) comunicado;
                    byte[] resultado = mergear(
                        pedido.getVetor1(), pedido.getVetor2());
                    this.usuario.receba(new MergeamentoPronto());
                    this.usuario.receba(new Resultado(resultado));
                    System.out.println("Mergeamento pronto: " +
                        (System.currentTimeMillis() - inicio) + " ms.");
                }
                else
                {
                    throw new Exception("Comunicado nao reconhecido.");
                }

                solicitacaoIniciada = false;
            }
        }
        catch (Exception erro)
        {
            if (this.encerrando)
                return;
            String mensagem = erro.getMessage() == null
                ? erro.getClass().getSimpleName()
                : erro.getMessage();
            if (solicitacaoIniciada)
                System.err.println("Fim da solicitacao (erro: " + mensagem + ").");
            else
                System.err.println("Erro ao atender " + endereco + ": " + mensagem);
            return;
        }
        finally
        {
            synchronized (this.usuarios)
            {
                if (this.usuario != null)
                    this.usuarios.remove(this.usuario);
            }

            try
            {
                if (!this.conexao.isClosed())
                    this.conexao.close();
            }
            catch (Exception erro)
            {}
        }
    }

    public void encerrar() throws java.io.IOException
    {
        this.encerrando = true;
        this.conexao.close();
    }

    private static byte[] ordenar(byte[] vetor) throws Exception
    {
        if (vetor == null)
            throw new Exception("Vetor ausente");
        if (vetor.length == 0)
            throw new Exception("Vetor vazio");

        System.out.println("Nova solicitacao: vetor de " + vetor.length + " elementos.");
        int qtdProcessadores = Runtime.getRuntime().availableProcessors();
        int qtdThreads = Math.max(1, qtdProcessadores - 1);
        qtdThreads = Math.min(qtdThreads, vetor.length);
        System.out.println("Ordenando com " + qtdThreads +
            " thread(s); processadores disponiveis: " + qtdProcessadores + ".");

        Fase1 fase1 = new Fase1(vetor, qtdThreads);
        fase1.iniciarFase1();
        Fase2 fase2 = new Fase2(fase1.getSubVetores());
        fase2.iniciarFase2();
        return fase2.getVetorResultado();
    }

    private static byte[] mergear(byte[] vetor1, byte[] vetor2)
        throws Exception
    {
        if (vetor1 == null || vetor2 == null)
            throw new Exception("Vetor ausente no pedido de mergeamento.");
        if (!estaOrdenado(vetor1) || !estaOrdenado(vetor2))
            throw new Exception("Os vetores do mergeamento devem estar ordenados.");
        return MergeSort.intercale(vetor1, vetor2);
    }

    private static boolean estaOrdenado(byte[] vetor)
    {
        for (int i = 1; i < vetor.length; i++)
            if (vetor[i - 1] > vetor[i])
                return false;
        return true;
    }
}