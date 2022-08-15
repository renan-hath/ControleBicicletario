package equipamento.controles;

import com.google.gson.Gson;
import equipamento.constantes.Retornos;
import equipamento.entidades.Bicicleta;
import equipamento.entidades.Totem;
import equipamento.entidades.Tranca;
import equipamento.servicos.TotemServico;
import equipamento.util.FuncoesJson;
import io.javalin.http.Context;

import java.util.ArrayList;
import java.util.List;

public class TotemControle
{
    //region Construtor
    private TotemControle() {}
    //endregion Construtor

    //region Métodos do controle Totem

    //region GET Totem
    public static void getTotens(Context ctx)
    {
        List<Totem> totens = TotemServico.getTotens();

        ctx.status(200); // OK
        ctx.json(totens);
    }

    public static void getTrancasTotem(Context ctx)
    {
        String idTotem = ctx.pathParam("id");
        ArrayList<Tranca> trancasTotem = null;
        Totem totem = TotemServico.getTrancasDeTotem(idTotem);

        if (totem != null)
        {
            trancasTotem = totem.getTrancas();

            ctx.status(200);
            ctx.json(trancasTotem);
        }
        else
        {
            ctx.status(400);
            ctx.result(FuncoesJson.gerarResponse(idTotem, "404", Retornos.NAO_ENCONTRADO));
        }
    }

    public static void getBicicletasTotem(Context ctx)
    {
        String idTotem = ctx.pathParam("id");
        ArrayList<Bicicleta> bicicletasTotem = null;
        Totem totem = TotemServico.getBicicletasDeTotem(idTotem);

        if (totem != null)
        {
            bicicletasTotem = totem.getBicicletas();

            ctx.status(200);
            ctx.json(bicicletasTotem);
        }
        else
        {
            ctx.status(404);
            ctx.result(FuncoesJson.gerarResponse(idTotem, "404", Retornos.NAO_ENCONTRADO));
        }
    }
    //endregion GET Totem

    //region POST Totem
    public static void postTotem(Context ctx)
    {
        String body = ctx.body();
        Gson deserializador = new Gson();

        Totem totem = deserializador.fromJson(body, Totem.class);
        Totem novoTotem = TotemServico.validaNovoTotem(totem);
        TotemServico.postTotem(novoTotem);

        ctx.status(200);
        ctx.json(novoTotem);
    }
    //endregion POST Totem

    //region PUT Totem
    public static void putTotem(Context ctx)
    {
        String body = ctx.body();
        Gson deserializador = new Gson();

        String idTotem = ctx.pathParam("id");
        Totem totem = TotemServico.getTotem(idTotem);
        Totem totemEditado = deserializador.fromJson(body, Totem.class);

        if (totem != null)
        {
            ctx.status(200);
            ctx.json(TotemServico.putTotem(totemEditado, totem));
        }
        else
        {
            ctx.status(404);
            ctx.result(FuncoesJson.gerarResponse(idTotem, "404", Retornos.NAO_ENCONTRADO));
        }
    }
    //endregion PUT Totem

    //region DELETE Totem
    public static void deleteTotem(Context ctx)
    {
        String idTotem = ctx.pathParam("id");
        Totem totem = TotemServico.getTotem(idTotem);

        if (totem != null)
        {
            if (totem.getTrancas().isEmpty())
            {
                TotemServico.deleteTotem(idTotem);

                ctx.status(200);
                ctx.result(FuncoesJson.gerarResponse(idTotem, "200", "Dados removidos"));
            }
            else
            {
                ctx.status(403);
                ctx.result(FuncoesJson.gerarResponse(idTotem, "403", "Totem com trancas não removido"));
            }
        }
        else
        {
            ctx.status(404);
            ctx.result(FuncoesJson.gerarResponse(idTotem, "404", Retornos.NAO_ENCONTRADO));
        }
    }
    //endregion DELETE Totem

    //endregion Métodos do controle Totem
}
