import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.*;

public class ServidorDistribuido
{
    public static String PORTA_PADRAO = "3001";

    public static void main (String[] args)
    {
        if (args.length>1)
        {
            System.err.println("Uso: java ServidorDistribuido [PORTA]");
            return;
        }

        String porta=ServidorDistribuido.PORTA_PADRAO;

        if (args.length==1)
            porta = args[0];

        ArrayList<Parceiro> usuarios = new ArrayList<Parceiro> ();
        AceitadoraDeConexao aceitadoraDeConexao;

        try
        {
            aceitadoraDeConexao = new AceitadoraDeConexao(porta, usuarios);
            aceitadoraDeConexao.start();
        }
        catch (Exception erro)
        {
            System.err.println("Nao foi possivel iniciar na porta " + porta + ": " + mensagemDe(erro));
            return;
        }

        System.out.println("Servidor ativo na porta " + porta + ". Digite DESATIVAR para encerrar.");

        try
        {
            BufferedReader entrada = new BufferedReader(new InputStreamReader(System.in));
            String comando;
            while ((comando = entrada.readLine()) != null)
            {
                if ("DESATIVAR".equalsIgnoreCase(comando.trim()))
                    break;
                System.out.println("Comando desconhecido. Digite DESATIVAR.");
            }

            if (comando == null)
                System.out.println("Entrada encerrada; desativando o servidor.");
        }
        catch (IOException erro)
        {
            System.err.println("Erro ao ler comando: " + mensagemDe(erro));
        }
        finally
        {
            try
            {
                aceitadoraDeConexao.encerrar();
                aceitadoraDeConexao.join();
            }
            catch (InterruptedException erro)
            {
                Thread.currentThread().interrupt();
                System.err.println("Interrompido ao aguardar a aceitadora.");
            }
            catch (IOException erro)
            {
                System.err.println("Erro ao encerrar servidor: " + mensagemDe(erro));
            }
        }
        System.out.println("Servidor desativado.");
    }

    private static String mensagemDe(Exception erro)
    {
        return erro.getMessage() == null
            ? erro.getClass().getSimpleName()
            : erro.getMessage();
    }
}
