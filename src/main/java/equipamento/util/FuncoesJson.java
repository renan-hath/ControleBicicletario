package equipamento.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import equipamento.constantes.Status;
import equipamento.entidades.Bicicleta;
import equipamento.entidades.Totem;
import equipamento.entidades.Tranca;

import java.lang.reflect.Type;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FuncoesJson
{
    private FuncoesJson() {}


    public static String serializarJson(Object objeto)
    {
        Gson serializador = new GsonBuilder().setPrettyPrinting().create();

        return serializador.toJson(objeto);
    }

    public static JsonObject deserializarJson(String body)
    {
        JsonParser deserializador = new JsonParser();

        return deserializador.parse(body).getAsJsonObject();
    }

    public static Object converterJsonParaJavaObject(String json, Object objetoJava)
    {
        Gson conversor = new GsonBuilder().setPrettyPrinting().create();

        return conversor.fromJson(json, objetoJava.getClass());
    }

    public static List<Bicicleta> converterJsonParaListBicicleta(String json)
    {
        Gson conversor = new GsonBuilder().setPrettyPrinting().create();

        Type tipo = new TypeToken<List<Bicicleta>>(){}.getType();

        return conversor.fromJson(json, tipo);
    }

    public static List<Tranca> converterJsonParaListTranca(String json)
    {
        Gson conversor = new GsonBuilder().setPrettyPrinting().create();

        Type tipo = new TypeToken<List<Tranca>>(){}.getType();

        return conversor.fromJson(json, tipo);
    }

    public static List<Totem> converterJsonParaListTotem(String json)
    {
        Gson conversor = new GsonBuilder().setPrettyPrinting().create();

        Type tipo = new TypeToken<List<Totem>>(){}.getType();

        return conversor.fromJson(json, tipo);
    }

    public static String gerarRequestBicicleta(Bicicleta bicicleta)
    {
        Map<String, String> dadosRequest = new LinkedHashMap<>();
        String request;

        dadosRequest.put("marca", bicicleta.getMarca());
        dadosRequest.put("modelo", bicicleta.getModelo());
        dadosRequest.put("ano", bicicleta.getAno());
        dadosRequest.put("numero", bicicleta.getNumero().toString());
        dadosRequest.put("status", bicicleta.getStatus());

        request = serializarJson(dadosRequest);

        return request;
    }

    public static String gerarRequestTranca(Tranca tranca)
    {
        Map<String, String> dadosRequest = new LinkedHashMap<>();
        String request;

        dadosRequest.put("numero", tranca.getNumero().toString());
        dadosRequest.put("localizacao", tranca.getLocalizacao());
        dadosRequest.put("ano", tranca.getAno());
        dadosRequest.put("modelo", tranca.getModelo());
        dadosRequest.put("status", tranca.getStatus());

        request = serializarJson(dadosRequest);

        return request;
    }

    public static String gerarRequestTotem(Totem totem)
    {
        Map<String, String> dadosRequest = new LinkedHashMap<>();
        String request;

        dadosRequest.put("localizacao", totem.getLocalizacao());

        request = serializarJson(dadosRequest);

        return request;
    }

    public static String gerarResponse(String idEntidade, String codigoResponse, String mensagemErro)
    {
        Map<String, String> dadosErro = new LinkedHashMap<>();
        String response;

        dadosErro.put("id", idEntidade);
        dadosErro.put("codigo", codigoResponse);
        dadosErro.put("mensagem", mensagemErro);

        response = serializarJson(dadosErro);

        return response;
    }
}
