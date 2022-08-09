package g5;

import g5.equipamento.controles.Aplicacao;

public class Main
{
    public static void main (String[] args)
    {
        Aplicacao aplicacao = new Aplicacao();
        aplicacao.iniciar(Aplicacao.getHerokuAssignedPort());
    }
}