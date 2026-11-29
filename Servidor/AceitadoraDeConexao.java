import java.net.*;
import java.util.*;
import java.io.IOException;
import java.net.ServerSocket;

public class AceitadoraDeConexao extends Thread
{
    private ServerSocket        pedido;
    private ArrayList<Parceiro> usuarios;
    private volatile boolean ativa = true;
    private SupervisoraDeConexao supervisoraAtiva;

    public AceitadoraDeConexao(String porta, ArrayList<Parceiro> usuarios) throws Exception
    {
        if (porta==null)
            throw new Exception ("Porta ausente");

        try
        {
            this.pedido = new ServerSocket (Integer.parseInt(porta));
        }
        catch (Exception  erro)
        {
            throw new Exception ("Porta invalida", erro);
        }

        if (usuarios==null)
            throw new Exception ("Usuarios ausentes");

        this.usuarios = usuarios;
    }

    public void run()
    {
        while (this.ativa)
        {
            Socket conexao=null;
            try
            {
                conexao = this.pedido.accept();
                SupervisoraDeConexao supervisora = new SupervisoraDeConexao(conexao, this.usuarios);

                synchronized (this)
                {
                    if (!this.ativa)
                    {
                        fechar(conexao);
                        break;
                    }

                    this.supervisoraAtiva = supervisora;
                    supervisora.start();
                }

                supervisora.join();
            }
            catch (InterruptedException erro)
            {
                Thread.currentThread().interrupt();
                try
                {
                    encerrar();
                }
                catch (IOException fechamento)
                {
                    System.err.println("Erro ao encerrar aceitadora: " +
                        fechamento);
                }
                break;
            }
            catch (Exception erro)
            {
                if (this.ativa)
                    System.err.println("Erro ao atender conexao: " + erro);
                fechar(conexao);
            }
            finally
            {
                synchronized (this)
                {
                    this.supervisoraAtiva = null;
                }
            }
        }
    }

    private static void fechar(Socket conexao)
    {
        if (conexao == null)
            return;

        try
        {
            conexao.close();
        }
        catch (IOException erro)
        {
            System.err.println("Erro ao fechar conexao: " + erro);
        }
    }

    public void encerrar() throws IOException
    {
        synchronized (this)
        {
            this.ativa = false;
            try
            {
                this.pedido.close();
            }
            finally
            {
                if (this.supervisoraAtiva != null)
                    this.supervisoraAtiva.encerrar();
            }
        }
    }
}
