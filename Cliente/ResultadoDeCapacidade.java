public class ResultadoDeCapacidade extends Comunicado
{
    private int qtdProcessadores;

    public ResultadoDeCapacidade(int qtdProcessadores)
    {
        this.qtdProcessadores = qtdProcessadores;
    }

    public int getQtdProcessadores()
    {
        return this.qtdProcessadores;
    }
}
