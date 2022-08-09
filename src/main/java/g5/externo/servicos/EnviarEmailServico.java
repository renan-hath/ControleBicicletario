package g5.externo.servicos;

public class EnviarEmailServico
{
    private EnviarEmailServico() {}


    /* Método falso do microsserviço Externo */
    public static String notificarViaEmail(String bodyEmail)
    {
        String body = bodyEmail;
        String response;

        // JSON de body do e-mail recebido é deserializado.
        if (body.contains("dados válidos")) // Se é formato válido:
        {
            // É verificado se e-mail existe. Se e-mail existe:
            if (body.contains("e-mail válido"))
                response = "Externo solicitado";
            else
                response = "E-mail não existe";
        }
        else
        {
            response = "422";
        }

        return response;
    }
}
