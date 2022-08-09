package g5.equipamento.controles;

import g5.equipamento.constantes.Retornos;
import g5.equipamento.entidades.Bicicleta;
import g5.equipamento.entidades.Totem;
import g5.equipamento.entidades.Tranca;
import g5.equipamento.servicos.TotemServico;
import g5.equipamento.util.FuncoesJson;
import io.javalin.http.Context;

import java.util.ArrayList;

public class TotemControle
{
    //region Construtor
    private TotemControle() {}
    //endregion Construtor

    //region Métodos do controle Totem

    //region GET Totem
    public static void getTotens(Context ctx)
    {
        ctx.status(200); // OK
        ctx.result(TotemServico.getTotens());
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
            ctx.result(trancasTotem.toString());
        }
        else
        {
            ctx.status(400);
            ctx.result(FuncoesJson.gerarResponseErro(idTotem, "404", Retornos.NAO_ENCONTRADO));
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
            ctx.result(bicicletasTotem.toString());
        }
        else
        {
            ctx.status(404);
            ctx.result(FuncoesJson.gerarResponseErro(idTotem, "404", Retornos.NAO_ENCONTRADO));
        }
    }
    //endregion GET Totem

    //region POST Totem
    public static void postTotem(Context ctx)
    {
        String body = ctx.body();

        Totem novoTotem = TotemServico.validaNovoTotem(body);
        TotemServico.postTotem(novoTotem);

        ctx.status(200);
        ctx.result(TotemServico.gerarResponsePostTotem(novoTotem));
    }
    //endregion POST Totem

    //region PUT Totem
    public static void putTotem(Context ctx)
    {
        String idTotem = ctx.pathParam("id");
        Totem totem = TotemServico.getTotem(idTotem);

        if (totem != null)
        {
            Totem totemEditado = TotemServico.putTotem(ctx.body(), totem);

            ctx.status(200);
            ctx.result(totemEditado.toString());
        }
        else
        {
            ctx.status(404);
            ctx.result(FuncoesJson.gerarResponseErro(idTotem, "404", Retornos.NAO_ENCONTRADO));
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
                ctx.result(FuncoesJson.gerarResponseErro(idTotem, "200", "Dados removidos"));
            }
            else
            {
                ctx.status(403);
                ctx.result(FuncoesJson.gerarResponseErro(idTotem, "403", "Totem com trancas não removido"));
            }
        }
        else
        {
            ctx.status(404);
            ctx.result(FuncoesJson.gerarResponseErro(idTotem, "404", Retornos.NAO_ENCONTRADO));
        }
    }
    //endregion DELETE Totem

    //endregion Métodos do controle Totem
}
