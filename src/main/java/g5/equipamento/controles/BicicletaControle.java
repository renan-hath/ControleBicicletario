package g5.equipamento.controles;

import com.google.gson.Gson;
import g5.equipamento.constantes.Retornos;
import g5.equipamento.constantes.Status;
import g5.equipamento.entidades.Bicicleta;
import g5.equipamento.entidades.Tranca;
import g5.equipamento.servicos.TotemServico;
import g5.externo.servicos.EnviarEmailServico;
import io.javalin.http.Context;
import g5.equipamento.servicos.BicicletaServico;
import g5.equipamento.servicos.TrancaServico;
import g5.equipamento.util.FuncoesJson;

import java.util.Date;

public class BicicletaControle
{
    //region Construtor
    private BicicletaControle() {}
    //endregion Construtor

    //region Métodos do controle Bicicleta

    //region GET Bicicleta
    public static void getBicicletas(Context ctx)
    {
        ctx.status(200); // OK

        ctx.result(BicicletaServico.getBicicletas());
    }

    public static void getBicicleta(Context ctx)
    {
        String idBicicleta = ctx.pathParam("id");

        Bicicleta bicicleta = BicicletaServico.getBicicleta(idBicicleta);

        Gson serializador = new Gson();

        if (bicicleta != null)
        {
            ctx.status(200);
            ctx.result(serializador.toJson(bicicleta));
        }
        else
        {
            ctx.status(404);
            ctx.result(FuncoesJson.gerarResponseErro(idBicicleta, "404", Retornos.NAO_ENCONTRADO));
        }
    }
    //endregion GET Bicicleta

    //region POST Bicicleta
    public static void postBicicleta(Context ctx)
    {
        Bicicleta response = BicicletaServico.postBicicleta(ctx.body());

        if (response != null)
        {
            ctx.status(200);
            ctx.json(response);
        }
        else
        {
            ctx.status(422); // Unprocessable entity
            ctx.result(FuncoesJson.gerarResponseErro("-", "422", Retornos.DADOS_INVALIDOS));
        }
    }

    public static void postBicicleta_IntegrarNaRede(Context ctx)
    {
        String body = ctx.body();

        String[] tranca_e_Bicicleta = BicicletaServico.getTranca_e_Bicicleta(body);
        Tranca       tranca = TrancaServico.getTranca(tranca_e_Bicicleta[0]);
        Bicicleta bicicleta = BicicletaServico.getBicicleta(tranca_e_Bicicleta[1]);
        bicicleta.setStatus(Status.Bicicleta.NOVA);

        if (tranca != null)
        {
            if (BicicletaServico.validaStatusTrancaBicicleta(tranca, bicicleta))
            {
                bicicleta.setStatus(Status.Bicicleta.DISPONIVEL);
                tranca.setBicicleta(bicicleta.getId());
                tranca.setStatus(Status.Tranca.OCUPADA);
                TotemServico.postBicicletaRedeDeTotens(tranca.getId(), bicicleta);

                String bodyEmail = TotemServico.montarEmail_BicicletaRedeDeTotens("emailCiclista@mockado.com",
                                   "Inclusão", new Date(System.currentTimeMillis()), bicicleta.getNumero(),
                                    tranca.getNumero());
                EnviarEmailServico.notificarViaEmail(bodyEmail);
            }
            else
            {
                ctx.status(422);
                ctx.result(FuncoesJson.gerarResponseErro(bicicleta.getId(), "422", Retornos.DADOS_INVALIDOS));
            }
        }
        else
        {
            ctx.status(404);
            ctx.result(FuncoesJson.gerarResponseErro("-", "404", Retornos.DADOS_INVALIDOS));
        }
    }

    public static void postBicicleta_RetirarDaRede(Context ctx)
    {
        String[] tranca_e_Bicicleta = BicicletaServico.getTranca_e_Bicicleta(ctx.body());
        Bicicleta bicicleta = BicicletaServico.getBicicleta(tranca_e_Bicicleta[1]);
        Tranca tranca = TrancaServico.getTranca(tranca_e_Bicicleta[0]);

        if (tranca != null && bicicleta != null)
        {
            if (bicicleta.getStatus().equals(Status.Bicicleta.REPARO_SOLICITADO)
                    && tranca.getIdBicicleta().equals(bicicleta.getId()))
            {
                tranca.setStatus(Status.Tranca.LIVRE);
                tranca.setBicicleta(null);
                TotemServico.postBicicleta_RetirarDaRedeTotens(bicicleta);

                String bodyEmail = TotemServico.montarEmail_BicicletaRedeDeTotens("emailCiclista@mockado.com",
                        "Retirada", new Date(System.currentTimeMillis()), bicicleta.getNumero(),
                        tranca.getNumero());
                EnviarEmailServico.notificarViaEmail(bodyEmail);
            }
            else
            {
                ctx.status(422);
                ctx.result(FuncoesJson.gerarResponseErro("-", "422",
                        Retornos.NAO_ENCONTRADO + "ou não precisa de reparo"));
            }
        }
        else
        {
            ctx.status(400);
            ctx.result(FuncoesJson.gerarResponseErro("-", "404", Retornos.NAO_ENCONTRADO));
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
                ctx.result(FuncoesJson.gerarResponseErro(idBicicleta, "422", Retornos.DADOS_INVALIDOS));
            }
            else
            {
                ctx.status(200);
                ctx.result(bicicleta.toString());
            }
        }
        else
        {
            ctx.status(404);
            ctx.result(FuncoesJson.gerarResponseErro(idBicicleta, "404", Retornos.NAO_ENCONTRADO));
        }
    }
    //endregion POST Bicicleta

    //region PUT Bicicleta
    public static void putBicicleta(Context ctx)
    {
        String idBicicleta = ctx.pathParam(("id"));
        Bicicleta bicicleta = BicicletaServico.getBicicleta(idBicicleta);

        if (bicicleta != null)
        {
            Bicicleta bicicletaEditada = BicicletaServico.putBicicleta(ctx.body(), bicicleta);

            ctx.status(200);
            ctx.result(bicicletaEditada.toString());
        }
        else
        {
            ctx.status(404);
            ctx.result(FuncoesJson.gerarResponseErro(idBicicleta, "404", Retornos.NAO_ENCONTRADO));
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
                if (bicicleta.getStatus().equals(Status.Bicicleta.APOSENTADA))
                {
                    BicicletaServico.deleteBicicleta(bicicleta);

                    ctx.status(200);
                    ctx.result(FuncoesJson.gerarResponseErro(idBicicleta, "200", "Dados removidos"));
                }
                else
                {
                    ctx.status(403);
                    ctx.result(FuncoesJson.gerarResponseErro(idBicicleta, "403", "Dados não removidos," +
                                                                                               "bicicleta não aposentada"));
                }
            }
            else
            {
                ctx.status(403);
                ctx.result(FuncoesJson.gerarResponseErro(idBicicleta, "403", "Bicicleta sem tranca"));
            }
        }
        else
        {
            ctx.status(404);
            ctx.result(FuncoesJson.gerarResponseErro(idBicicleta, "404", Retornos.NAO_ENCONTRADO));
        }
    }
    //endregion DELETE Bicicleta

    //endregion Métodos do controle Bicicleta
}
