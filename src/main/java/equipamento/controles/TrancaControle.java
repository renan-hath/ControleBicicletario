package equipamento.controles;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import equipamento.constantes.Endpoints;
import equipamento.constantes.Retornos;
import equipamento.constantes.Status;
import equipamento.entidades.Bicicleta;
import equipamento.entidades.Tranca;
import equipamento.servicos.BicicletaServico;
import equipamento.servicos.TotemServico;
import equipamento.servicos.TrancaServico;
import equipamento.util.FuncoesJson;
import io.javalin.http.Context;
import kong.unirest.Unirest;

import java.util.Date;
import java.util.List;

public class TrancaControle
{
    //region Construtor
    private TrancaControle() {}
    //endregion Construtor

    //region Métodos do controle Tranca

    //region GET Tranca
    public static void getTrancas(Context ctx)
    {
        List<Tranca> trancas = TrancaServico.getTrancas();

        ctx.json(trancas);
    }

    public static void getTranca(Context ctx)
    {
        String idTranca = ctx.pathParam("id");
        Tranca tranca = TrancaServico.getTranca(idTranca);

        if (tranca != null)
        {
            ctx.status(200);
            ctx.json(tranca);
        }
        else
        {
            ctx.status(404);
            ctx.result(FuncoesJson.gerarResponse(idTranca, "404", Retornos.NAO_ENCONTRADO));
        }
    }

    public static void getBicicletaDaTranca(Context ctx)
    {
        String idTranca = ctx.pathParam("id");
        Tranca tranca = TrancaServico.getTranca(idTranca);

        if (tranca != null)
        {
            Bicicleta bicicleta = BicicletaServico.getBicicletaDaTranca(tranca.getIdBicicleta());

            if (bicicleta != null)
            {
                ctx.status(200);
                ctx.json(bicicleta);
            }
            else
            {
                ctx.status(404);
                ctx.result(FuncoesJson.gerarResponse(idTranca, "404", Retornos.NAO_ENCONTRADO));
            }
        }
        else
        {
            ctx.status(422);
            ctx.result(FuncoesJson.gerarResponse(idTranca, "422", Retornos.DADOS_INVALIDOS));
        }
    }
    //endregion GET Tranca

    //region POST Tranca
    public static void postTranca(Context ctx)
    {
        String body = ctx.body();
        Gson deserializador = new Gson();

        Tranca tranca = deserializador.fromJson(body, Tranca.class);
        Tranca novaTranca = TrancaServico.validaNovaTranca(tranca);
        TrancaServico.postTranca(novaTranca);

        if (novaTranca != null)
        {
            ctx.status(200);
            ctx.json(novaTranca);
        }
        else
        {
            ctx.status(422);
            ctx.result(FuncoesJson.gerarResponse("-", "422", Retornos.DADOS_INVALIDOS));
        }
    }

    public static void postTranca_IntegrarNaRede(Context ctx)
    {
        String body = ctx.body();
        JsonObject objJson = FuncoesJson.deserializarJson(body);

        String idTranca = objJson.get("idTranca").getAsString();
        String idTotem = objJson.get("idTotem").getAsString();
        Tranca tranca = TrancaServico.getTranca(idTranca);

        if (tranca != null)
        {
            tranca.setStatus(Status.Tranca.LIVRE);
            TotemServico.postTranca_IntegrarNaRedeDeTotens(idTotem, tranca);

            String bodyEmail = TrancaServico.montarEmail_TrancaRedeDeTotens("emailFuncionario@mockado.com",
                    "Inclusão", new Date(System.currentTimeMillis()), tranca.getNumero(), "numMatriculaFuncionarioMockado");

            // Chamada para o método POST /enviarEmail do microsserviço Externo
            Unirest.post(Endpoints.MICROSSERVICO_EXTERNO_ENVIAREMAIL).body(bodyEmail).asJson().
                    ifFailure(response -> {
                        ctx.result(FuncoesJson.gerarResponse(tranca.getIdBicicleta(), "500",
                                                                 response.getParsingError().toString()));
                 }).ifSuccess(response -> {
                        ctx.status(200);
                        ctx.result(FuncoesJson.gerarResponse(tranca.getIdBicicleta(), "200",
                                                                 Retornos.DADOS_CADASTRADOS));
                    });
        }
        else
        {
            ctx.status(422);
            ctx.result(FuncoesJson.gerarResponse(idTranca, "422", Retornos.DADOS_INVALIDOS));
        }
    }

    public static void postTranca_RetirarDaRede(Context ctx)
    {
        String body = ctx.body();
        JsonObject objJson = FuncoesJson.deserializarJson(body);

        String idTranca = objJson.get("idTranca").getAsString();
        String idTotem = objJson.get("idTotem").getAsString();
        Tranca tranca = TrancaServico.getTranca(idTranca);

        if (tranca != null)
        {
            if (tranca.getIdBicicleta() != null)
            {
                if (tranca.getStatus().equals(Status.Tranca.REPARO_SOLICITADO.toString()))
                {
                    TotemServico.postTranca_RetirarDaRedeDeTotens(tranca);

                    String bodyEmail = TrancaServico.montarEmail_TrancaRedeDeTotens("emailFuncionario@mockado.com",
                                                                           "Retirada", new Date(System.currentTimeMillis()),
                                                                                    tranca.getNumero(), "numMatriculaFuncionarioMockado");

                    // Chamada para o método POST /enviarEmail do microsserviço Externo
                    Unirest.post(Endpoints.MICROSSERVICO_EXTERNO_ENVIAREMAIL).body(bodyEmail).asJson().
                            ifFailure(response -> {
                                ctx.result(FuncoesJson.gerarResponse(tranca.getIdBicicleta(), "500",
                                                                         response.getParsingError().toString()));
                         }).ifSuccess(response -> {
                                ctx.status(200);
                                ctx.result(FuncoesJson.gerarResponse(tranca.getIdBicicleta(), "200",
                                                                         Retornos.DADOS_CADASTRADOS));
                            });
                }
                else
                {
                    ctx.result(FuncoesJson.gerarResponse(idTranca, "403", "Tranca não está aposentada ou com reparo solicitado"));
                }
            }
            else
            {
                ctx.status(403);
                ctx.result(FuncoesJson.gerarResponse(idTranca, "403", "Tranca possui uma bicicleta"));
            }
        }
        else
        {
            ctx.status(422);
            ctx.result(FuncoesJson.gerarResponse(idTranca, "422", Retornos.DADOS_INVALIDOS));
        }
    }

    public static void postTrancaStatus(Context ctx)
    {
        String idTranca = ctx.pathParam("id");
        String statusTranca = ctx.pathParam("acao").toUpperCase();
        boolean statusTrancaAusente = false;
        Tranca tranca = TrancaServico.getTranca(idTranca);

        if (tranca != null)
        {
            if (statusTranca.equals("LIVRE"))
                tranca.setStatus(Status.Tranca.LIVRE);
            else if (statusTranca.equals("OCUPADA"))
                tranca.setStatus(Status.Tranca.OCUPADA);
            else if (statusTranca.equals("NOVA"))
                tranca.setStatus(Status.Tranca.NOVA);
            else if (statusTranca.equals("APOSENTADA"))
                tranca.setStatus(Status.Tranca.APOSENTADA);
            else if (statusTranca.equals("REPARO_SOLICITADO"))
                tranca.setStatus(Status.Tranca.REPARO_SOLICITADO);
            else if (statusTranca.equals("EM_REPARO"))
                tranca.setStatus(Status.Tranca.EM_REPARO);
            else if (statusTranca.equals("EXCLUIDA"))
                tranca.setStatus(Status.Tranca.EXCLUIDA);
            else
                statusTrancaAusente = true;

            if (statusTrancaAusente)
            {
                ctx.status(422);
                ctx.result(FuncoesJson.gerarResponse(idTranca, "422", Retornos.DADOS_INVALIDOS));
            }
            else
            {
                ctx.status(200);
                ctx.json(tranca);
            }
        }
        else
        {
            ctx.status(404);
            ctx.result(FuncoesJson.gerarResponse(idTranca, "404", Retornos.NAO_ENCONTRADO));
        }
    }
    //endregion POST Tranca

    //region PUT Tranca
    public static void putTranca(Context ctx)
    {
        String body = ctx.body();
        Gson deserializador = new Gson();

        String idTranca = ctx.pathParam("id");
        Tranca tranca = TrancaServico.getTranca(idTranca);
        Tranca trancaSendoEditada = deserializador.fromJson(body, Tranca.class);

        if (tranca != null)
        {
            Tranca trancaEditada = TrancaServico.putTranca(trancaSendoEditada, tranca);
            TrancaServico.atualizarListaDeTrancas(trancaEditada);
            TotemServico.putTrancaRedeDeTotens(trancaEditada);

            ctx.status(200);
            ctx.json(trancaEditada);
        }
        else
        {
            ctx.status(404);
            ctx.result(FuncoesJson.gerarResponse(idTranca, "404", Retornos.NAO_ENCONTRADO));
        }
    }
    //endregion PUT Tranca

    //region DELETE Tranca
    public static void deleteTranca(Context ctx)
    {
        String idTranca = ctx.pathParam("id");
        Tranca tranca = TrancaServico.getTranca(idTranca);

        if (tranca != null)
        {
            if (tranca.getIdBicicleta() == null)
            {
                TrancaServico.deleteTranca(tranca);

                ctx.status(200);
                ctx.result(FuncoesJson.gerarResponse(idTranca, "200", "Dados removidos"));
            }
            else
            {
                ctx.status(403);
                ctx.result(FuncoesJson.gerarResponse(idTranca, "403", "Tranca com bicicleta não removida"));
            }
        }
        else
        {
            ctx.status(404);
            ctx.result(FuncoesJson.gerarResponse(idTranca, "404", Retornos.NAO_ENCONTRADO));
        }
    }
    //endregion

    //endregion Métodos do controle Tranca
}
