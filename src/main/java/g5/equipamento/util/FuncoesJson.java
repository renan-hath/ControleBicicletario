package g5.equipamento.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.LinkedHashMap;
import java.util.Map;

public class FuncoesJson
{
    private FuncoesJson() {}


    public static String serializarJson(Map<String, String> itens)
    {
        Gson serializador = new GsonBuilder().setPrettyPrinting().create();

        return serializador.toJson(itens);
    }

    public static JsonObject deserializarJson(String body)
    {
        JsonParser deserializador = new JsonParser();
        JsonObject objJson = deserializador.parse(body).getAsJsonObject();

        return objJson;
    }

    public static String gerarResponseErro(String idEntidade, String codigoResponse, String mensagemErro)
    {
        Map<String, String> itens = new LinkedHashMap<>();
        String response;

        itens.put("id", idEntidade);
        itens.put("codigo", codigoResponse);
        itens.put("mensagem", mensagemErro);

        response = serializarJson(itens);

        return response;
    }
}
