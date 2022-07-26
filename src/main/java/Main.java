import equipamento.controles.Aplicacao;
import io.javalin.Javalin;

public class Main
{
    public static void main (String[] args)
    {
        // Teste de funcionamento do Javalin
//        Javalin app = Javalin.create().start(7070);
//        app.get("/", ctx -> ctx.result("Hellooooooooow"));

        Aplicacao aplicacao = new Aplicacao();
        aplicacao.iniciar(Aplicacao.getHerokuAssignedPort());
    }
}
