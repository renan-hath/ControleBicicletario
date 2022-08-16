package equipamento.controles;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import equipamento.constantes.Endpoints;
import equipamento.constantes.Mocks;
import equipamento.constantes.DadosJson;
import equipamento.constantes.Status;
import equipamento.modelos.Bicicleta;
import equipamento.modelos.Tranca;
import equipamento.servicos.TotemServico;
import io.javalin.http.Context;
import equipamento.servicos.BicicletaServico;
import equipamento.servicos.TrancaServico;
import equipamento.util.FuncoesJson;
import kong.unirest.Unirest;

import java.util.Date;
import java.util.List;

public class BicicletaControle
{
    //region Construtor
    private BicicletaControle() {}
    //endregion Construtor

    //region Métodos do controle Bicicleta

    //region GET Bicicleta
    public static void getBicicletas(Context ctx)
    {
        List<Bicicleta> bicicletas = BicicletaServico.getBicicletas();

        ctx.status(200); // OK
        ctx.json(bicicletas);
    }

    public static void getBicicleta(Context ctx)
    {
        String idBicicleta = ctx.pathParam("id");
        Bicicleta bicicleta = BicicletaServico.getBicicleta(idBicicleta);

        if (bicicleta != null)
        {
            ctx.status(200);
            ctx.json(bicicleta);
        }
        else
        {
            ctx.status(404);
            ctx.result(FuncoesJson.gerarResponse(idBicicleta, "404", DadosJson.NAO_ENCONTRADO));
        }
    }
    //endregion GET Bicicleta

    //region POST Bicicleta
    public static void postBicicleta(Context ctx)
    {
        String body = ctx.body();
        Gson deserializador = new Gson();

        Bicicleta bicicleta = deserializador.fromJson(body, Bicicleta.class);
        Bicicleta response = BicicletaServico.postBicicleta(bicicleta);

        if (response != null)
        {
            ctx.status(200);
            ctx.json(response);
        }
        else
        {
            ctx.status(422); // Unprocessable entity
            ctx.result(FuncoesJson.gerarResponse("-", "422", DadosJson.DADOS_INVALIDOS));
        }
    }

    public static void postBicicleta_IntegrarNaRede(Context ctx)
    {
        String body = ctx.body();
        JsonObject objJson = FuncoesJson.deserializarJson(body);
        String idTranca = objJson.get("idTranca").getAsString();
        String idBicicleta = objJson.get("idBicicleta").getAsString();

        Tranca       tranca = TrancaServico.getTranca(idTranca);
        Bicicleta bicicleta = BicicletaServico.getBicicleta(idBicicleta);

        if (tranca != null)
        {
            if (BicicletaServico.validaStatusTrancaBicicleta(tranca, bicicleta))
            {
                if (bicicleta.getStatus().equals(Status.Bicicleta.EM_USO.toString()))
                {
                    String bodyDevolucao = FuncoesJson.gerarRequestDevolucao(tranca, bicicleta);

                    // Chamada para o método POST /devolucao do microsserviço Devolução
                    Unirest.post(Endpoints.MICROSSERVICO_ALUGUEL_DEVOLUCAO).body(bodyDevolucao).asJson();
                }

                bicicleta.setStatus(Status.Bicicleta.DISPONIVEL);
                tranca.setBicicleta(bicicleta.getId());
                tranca.setStatus(Status.Tranca.OCUPADA);
                TotemServico.postBicicletaRedeDeTotens(tranca.getId(), bicicleta);

                String bodyEmail = FuncoesJson.gerarRequestEnviarEmail(Mocks.EMAIL_CICLISTA,
                                   "Inclusão", new Date(System.currentTimeMillis()), bicicleta.getNumero(),
                                    tranca.getNumero());

                // Chamada para o método POST /enviarEmail do microsserviço Externo
                Unirest.post(Endpoints.MICROSSERVICO_EXTERNO_ENVIAREMAIL).body(bodyEmail).asJson().
                        ifFailure(response -> {
                            ctx.result(FuncoesJson.gerarResponse(bicicleta.getId(), "500",
                                                                     response.getParsingError().toString()));
                     }).ifSuccess(response -> {
                            ctx.status(200);
                            ctx.result(FuncoesJson.gerarResponse(bicicleta.getId(), "200",
                                                                 DadosJson.DADOS_CADASTRADOS));
                        });
            }
            else
            {
                ctx.status(422);
                ctx.result(FuncoesJson.gerarResponse(bicicleta.getId(), "422", DadosJson.DADOS_INVALIDOS));
            }
        }
        else
        {
            ctx.status(404);
            ctx.result(FuncoesJson.gerarResponse("-", "404", DadosJson.DADOS_INVALIDOS));
        }
    }

    public static void postBicicleta_RetirarDaRede(Context ctx)
    {
        String body = ctx.body();
        JsonObject objJson = FuncoesJson.deserializarJson(body);
        String idTranca = objJson.get("idTranca").getAsString();
        String idBicicleta = objJson.get("idBicicleta").getAsString();

        Tranca       tranca = TrancaServico.getTranca(idTranca);
        Bicicleta bicicleta = BicicletaServico.getBicicleta(idBicicleta);

        if (tranca != null && bicicleta != null)
        {
            if (bicicleta.getStatus().equals(Status.Bicicleta.REPARO_SOLICITADO.toString())
                    && tranca.getIdBicicleta().equals(bicicleta.getId()))
            {
                tranca.setStatus(Status.Tranca.LIVRE);
                tranca.setBicicleta(null);
                TotemServico.postBicicleta_RetirarDaRedeTotens(bicicleta);

                String bodyEmail = FuncoesJson.gerarRequestEnviarEmail(Mocks.EMAIL_CICLISTA,
                        "Retirada", new Date(System.currentTimeMillis()), bicicleta.getNumero(),
                        tranca.getNumero());

                // Chamada para o método POST /enviarEmail do microsserviço Externo
                Unirest.post(Endpoints.MICROSSERVICO_EXTERNO_ENVIAREMAIL).body(bodyEmail).asJson().
                        ifFailure(response -> {
                            ctx.result(FuncoesJson.gerarResponse(bicicleta.getId(), "500",
                                                                     response.getParsingError().toString()));
                     }).ifSuccess(response -> {
                            ctx.status(200);
                            ctx.result(FuncoesJson.gerarResponse(bicicleta.getId(), "200",
                                                                     DadosJson.DADOS_CADASTRADOS));
                        });
            }
            else
            {
                ctx.status(422);
                ctx.result(FuncoesJson.gerarResponse("-", "422",
                        DadosJson.NAO_ENCONTRADO + "ou não precisa de reparo"));
            }
        }
        else
        {
            ctx.status(400);
            ctx.result(FuncoesJson.gerarResponse("-", "404", DadosJson.NAO_ENCONTRADO));
        }
    }

    public static void postBicicletaStatus(Context ctx)
    {
        String idBicicleta = ctx.pathParam("id");
        String statusBicicleta = ctx.pathParam("acao").toUpperCase();
        boolean statusBicicletaAusente = false;
        Bicicleta bicicleta = BicicletaServico.getBicicleta(idBicicleta);

        if (bicicleta != null)
        {
            if (statusBicicleta.equals("DISPONIVEL"))
                bicicleta.setStatus(Status.Bicicleta.DISPONIVEL);
            else if (statusBicicleta.equals("EM_USO"))
                bicicleta.setStatus(Status.Bicicleta.EM_USO);
            else if (statusBicicleta.equals("APOSENTADA"))
                bicicleta.setStatus(Status.Bicicleta.APOSENTADA);
            else if (statusBicicleta.equals("REPARO_SOLICITADO"))
                bicicleta.setStatus(Status.Bicicleta.REPARO_SOLICITADO);
            else if (statusBicicleta.equals("EM_REPARO"))
                bicicleta.setStatus(Status.Bicicleta.EM_REPARO);
            else if (statusBicicleta.equals("EXCLUIDA"))
                bicicleta.setStatus(Status.Bicicleta.EXCLUIDA);
            else
                statusBicicletaAusente = true;

            if (statusBicicletaAusente)
            {
                ctx.status(422);
                ctx.result(FuncoesJson.gerarResponse(idBicicleta, "422", DadosJson.DADOS_INVALIDOS));
            }
            else
            {
                ctx.status(200);
                ctx.json(bicicleta);
            }
        }
        else
        {
            ctx.status(404);
            ctx.result(FuncoesJson.gerarResponse(idBicicleta, "404", DadosJson.NAO_ENCONTRADO));
        }
    }
    //endregion POST Bicicleta

    //region PUT Bicicleta
    public static void putBicicleta(Context ctx)
    {
        String body = ctx.body();
        Gson deserializador = new Gson();

        String idBicicleta = ctx.pathParam(("id"));
        Bicicleta bicicleta = BicicletaServico.getBicicleta(idBicicleta);
        Bicicleta bicicletaEditada = deserializador.fromJson(body, Bicicleta.class);

        if (bicicleta != null)
        {
            ctx.status(200);
            ctx.json(BicicletaServico.putBicicleta(bicicletaEditada, bicicleta));
        }
        else
        {
            ctx.status(404);
            ctx.result(FuncoesJson.gerarResponse(idBicicleta, "404", DadosJson.NAO_ENCONTRADO));
        }
    }
    //endregion PUT Bicicleta

    //region DELETE Bicicleta
    public static void deleteBicicleta(Context ctx)
    {
        String idBicicleta = ctx.pathParam("id");
        Bicicleta bicicleta = BicicletaServico.getBicicleta(idBicicleta);

        if (bicicleta != null)
        {
            if (TrancaServico.trancaPossuiBicicleta(idBicicleta))
            {
                if (bicicleta.getStatus().equals(Status.Bicicleta.APOSENTADA.toString()))
                {
                    BicicletaServico.deleteBicicleta(bicicleta);

                    ctx.status(200);
                    ctx.result(FuncoesJson.gerarResponse(idBicicleta, "200", "Dados removidos"));
                }
                else
                {
                    ctx.status(403);
                    ctx.result(FuncoesJson.gerarResponse(idBicicleta, "403", "Dados não removidos," +
                                                                                               "bicicleta não aposentada"));
                }
            }
            else
            {
                ctx.status(403);
                ctx.result(FuncoesJson.gerarResponse(idBicicleta, "403", "Bicicleta sem tranca"));
            }
        }
        else
        {
            ctx.status(404);
            ctx.result(FuncoesJson.gerarResponse(idBicicleta, "404", DadosJson.NAO_ENCONTRADO));
        }
    }
    //endregion DELETE Bicicleta

    //endregion Métodos do controle Bicicleta
}
