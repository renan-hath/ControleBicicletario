import equipamento.controles.Aplicacao;

public class Main
{
    public static void main (String[] args)
    {
        Aplicacao aplicacao = new Aplicacao();
        aplicacao.iniciar(getHerokuAssignedPort());
    }

    // Método Javalin para ouvir na porta correta
    private static int getHerokuAssignedPort() {
        String herokuPort = System.getenv("PORT");

        if (herokuPort != null)
        {
            return Integer.parseInt(herokuPort);
        }

        return 7000;
    }
}