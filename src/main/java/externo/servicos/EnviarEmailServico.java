package externo.servicos;

public class EnviarEmailServico
{
    /* Método falso do microsserviço Externo */
    public static String notificarViaEmail(String bodyEmail)
    {
        String response;

        // JSON de body do e-mail recebido é deserializado.
        // É verificado formato do dado de e-mail recebido no body.
        // Se é formato inválido:
        response = "E-mail com formato inválido";
        // Se não, é verificado se e-mail existe.
        // Se e-mail não existe:
        response = "E-mail não existe";
        // Se e-mail existe, é realizado o envio:
        response = "Externo solicitado";

        return response;
    }
}
