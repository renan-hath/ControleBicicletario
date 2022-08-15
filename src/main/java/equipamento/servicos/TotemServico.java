package equipamento.servicos;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import equipamento.constantes.FormatoDados;
import equipamento.constantes.Mocks;
import equipamento.constantes.Status;
import equipamento.entidades.Bicicleta;
import equipamento.entidades.Totem;
import equipamento.entidades.Tranca;
import equipamento.util.FuncoesJson;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

public class TotemServico
{
    //region Propriedades
    private static ArrayList<Totem> totens = new ArrayList<>();
    //endregion Propriedades

    //region Construtor
    private TotemServico() {}
    //endregion Construtor

    //region Métodos do serviço Totem
    //region GET Totem
    public static String getTotens()
    {
        return totens.toString();
    }

    public static Totem getTotem(String idTotem)
    {
        if (FormatoDados.ID_ENTIDADE.matcher(idTotem).matches())
        {
            Totem totemProcurado = totens.stream().filter(totem ->
                                                   idTotem.equals(totem.getId()))
                                                  .findAny().orElse(null);
//            totens.add(totemProcurado); (VOLTAR AQUI)
            return totemProcurado;
        }
        else
            return null;
    }

    public static Totem getTotem(int indice)
    {
        Totem totem = totens.get(indice);

        return totem;
    }
    //endregion GET Totem

    //region POST Totem
    public static void postTotem(Totem totem)
    {
        totens.add(totem);
    }

    public static Totem validaNovoTotem(String body)
    {
        Gson deserializador = new Gson();
        Totem totem = deserializador.fromJson(body, Totem.class);

        Totem novoTotem = new Totem(totem.getLocalizacao());

        return novoTotem;
    }

    public static String gerarResponsePostTotem(Totem totem)
    {
        Map<String, String> localizacao = new LinkedHashMap<>();
        localizacao.put("localizacao", totem.getLocalizacao());
        String response = FuncoesJson.serializarJson(localizacao);

        return response;
    }
    //endregion POST Totem

    //region PUT Totem
    public static Totem putTotem(String body, Totem totem)
    {
        Gson deserializador = new Gson();
        Totem totemEditado = deserializador.fromJson(body, Totem.class);

        totemEditado.setId(totem.getId());
        totemEditado.setBicicletas(totem.getBicicletas());
        totemEditado.setTrancas(totem.getTrancas());

        if (totemEditado.getLocalizacao() == null)
            totemEditado.setLocalizacao(totem.getLocalizacao());

        atualizarListaDeTotens(totem);

        return totemEditado;
    }

    public static void atualizarListaDeTotens(Totem totem)
    {
        for (int i = 0; i < totens.size(); i++)
        {
            if (totens.get(i).getId().equals(totem.getId()))
            {
                totens.set(i, totem);
            }
        }
    }
    //endregion PUT Totem

    //region DELETE Totem
    public static void deleteTotens()
    {
        totens.clear();
    }

    public static ArrayList<Totem> deleteTotem(String idTotem)
    {
        totens.removeIf(totem ->
                        totem.getId().equals(idTotem));

        return totens;
    }
    //endregion DELETE Totem


    //region GET Bicicletas de Totem
    public static Totem getBicicletasDeTotem(String idTotem)
    {
        return totens.stream().filter(totem ->
                                      idTotem.equals(totem.getId())).
                                      findAny().orElse(null);
    }
    //endregion GET Bicicletas de Totem

    //region POST Bicicleta na Rede de Totens
    public static void postBicicletaRedeDeTotens(String idTranca, Bicicleta bicicleta)
    {
        totens.stream().filter(totem ->
                               totem.getTrancas().stream().
                               map(Tranca::getId).anyMatch(idTranca::equals)).
                               findFirst().ifPresent(totem ->
                               {
                                   totem.addBicicleta(bicicleta);
                               });
    }

    public static void postBicicleta_RetirarDaRedeTotens(Bicicleta bicicleta)
    {
        totens.forEach(totem ->
                totem.getBicicletas().remove(bicicleta));
    }
    //endregion POST Bicicleta na Rede de Totens

    //region PUT Bicicleta na Rede de Totens
    public static void putBicicletaRedeDeTotens(Bicicleta bicicleta)
    {
        totens.stream().filter(totem ->
                               totem.getBicicletas().stream().
                               map(Bicicleta::getId).anyMatch(bicicleta.getId()::equals)).
                               findFirst().ifPresent(totem ->
                               {
                                   for (int i = 0; i < totem.getTrancas().size(); i++)
                                   {
                                       if (totem.getBicicletas().get(i).getId().equals(bicicleta.getId()))
                                       {
                                           totem.getBicicletas().set(i, bicicleta);
                                       }
                                   }
                               });
    }
    //endregion PUT Bicicleta na Rede de Totens


    //region GET Trancas de Totem
    public static Totem getTrancasDeTotem(String idTotem)
    {
        return totens.stream().filter(totem ->
                                      idTotem.equals(totem.getId())).
                                      findAny().orElse(null);
    }

    public static String[] getTranca_e_Totem(String body)
    {
        JsonObject objJson = FuncoesJson.deserializarJson(body);
        String idTranca = objJson.get("idTranca").getAsString();
        String idTotem = objJson.get("idTotem").getAsString();
        String[] tranca_e_Totem = {idTranca, idTotem};

        return tranca_e_Totem;
    }
    //endregion GET Trancas de Totem

    //region POST Tranca na Rede de Totens
    public static void postTranca_IntegrarNaRedeDeTotens(String idTotem, Tranca tranca)
    {
        totens.stream().filter(totem ->
                               idTotem.equals(totem.getId())).
                               findFirst().ifPresent(totem ->
                               totem.addTranca(tranca));
    }

    public static void postTranca_RetirarDaRedeDeTotens(Tranca tranca)
    {
        totens.forEach(totem ->
                totem.getTrancas().remove(tranca));
    }
    //endregion POST Tranca na Rede de Totens

    //region PUT Tranca na Rede de Totens
    public static void putTrancaRedeDeTotens(Tranca tranca)
    {
        totens.stream().filter(totem ->
                               totem.getTrancas().stream().map(Tranca::getId).
                               anyMatch(tranca.getId()::equals)).
                               findFirst().ifPresent(totem ->
                               {
                                   for (int i = 0; i < totem.getTrancas().size(); i++)
                                   {
                                       if (totem.getTrancas().get(i).getId().equals(tranca.getId()))
                                       {
                                           totem.getTrancas().set(i, tranca);
                                       }
                                   }
                               });

    }
    //endregion PUT Tranca na Rede de Totens


    //region Mocks
    public static Totem getTotem_mock()
    {
        Totem totem_mock = new Totem(Mocks.TRANCA1_LOCALIZACAO);
        postTotem(totem_mock);

        return totem_mock;
    }

    public static String getTrancaTotem_mock()
    {
        BicicletaServico.deleteEntidades();

        Totem totem_mock = getTotem_mock();
        Tranca tranca_mock = TrancaServico.getTranca1_mock();
        tranca_mock.setStatus(Status.Tranca.LIVRE);

        totem_mock.addTranca(tranca_mock);
        TotemServico.postTotem(totem_mock);

        Map<String, String> itens = new LinkedHashMap<>();
        itens.put("idTranca", tranca_mock.getId());
        itens.put("idTotem", totem_mock.getId());

        String response = FuncoesJson.serializarJson(itens);
        return response;
    }
    //endregion Mocks

    public static int getTamanhoRedeTotens()
    {
        int tamanhoRedeTotens = totens.size();

        return tamanhoRedeTotens;
    }

    public static String montarEmail_BicicletaRedeDeTotens(String emailCiclista, String operacao, Date dataHora,
                                                           Integer numeroBicicleta, Integer numeroTranca)
    {
        SimpleDateFormat dateFormater = new SimpleDateFormat(FormatoDados.DATA);

        String bodyEmail = "{" +
                                "\"email\": \""    + emailCiclista + "\"," +
                                "\"mensagem\": \"" + operacao + " da Bicicleta " + numeroBicicleta + " de tranca " +
                                 numeroTranca + "na rede de Totens, na data " + dateFormater.format(dataHora) + "\"" +
                           "}";

        return bodyEmail;
    }
    //endregion Métodos do serviço Totem
}
