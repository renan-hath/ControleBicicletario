package g5.equipamento.servicos;

import g5.aluguel.servicos.DevolucaoServico;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import g5.equipamento.constantes.FormatoDados;
import g5.equipamento.constantes.Mocks;
import g5.equipamento.constantes.Status;
import g5.equipamento.entidades.Bicicleta;
import g5.equipamento.entidades.Totem;
import g5.equipamento.entidades.Tranca;
import g5.equipamento.util.FuncoesJson;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class BicicletaServico
{
    //region Propriedades
    private static ArrayList<Bicicleta> bicicletas = new ArrayList<Bicicleta>();
    //endregion Propriedades

    //region Construtor
    private BicicletaServico() {}
    //endregion Construtor

    //region Métodos do serviço Bicicleta

    //region GET Bicicleta
    public static String getBicicletas()
    {
        Gson serializador = new Gson();
        return serializador.toJson(bicicletas);
    }

    public static Bicicleta getBicicleta(String idBicicleta)
    {
        if (FormatoDados.ID_ENTIDADE.matcher(idBicicleta).matches())
        {
            Bicicleta bicicletaProcurada = bicicletas.stream().filter(bicicleta ->
                                                               idBicicleta.equals(bicicleta.getId()))
                                                              .findAny().orElse(null);
            return bicicletaProcurada;
        }
        else
            return null;
    }

    public static Bicicleta getBicicletaDaTranca(String idTranca)
    {
        Bicicleta bicicletaDaTranca = bicicletas.stream().filter(bicicleta ->
                                                                 idTranca.equals(bicicleta.getId())).
                                                                 findFirst().orElse(null);

        return bicicletaDaTranca;
    }

    public static String[] getTranca_e_Bicicleta(String body)
    {
        JsonObject objJson = FuncoesJson.deserializarJson(body);
        String idTranca = objJson.get("idTranca").getAsString();
        String idBicicleta = objJson.get("idBicicleta").getAsString();
        String[] tranca_e_Bicicleta = {idTranca, idBicicleta};

        return tranca_e_Bicicleta;
    }
    //endregion GET Bicicleta

    //region POST Bicicleta
    public static Bicicleta postBicicleta(String body)
    {
        Gson deserializador = new Gson();
        Bicicleta bicicleta = deserializador.fromJson(body, Bicicleta.class);

        if (FormatoDados.NUMERO_ENTIDADE.matcher(bicicleta.getAno()).matches())
        {
            Bicicleta novaBicicleta = new Bicicleta(bicicleta.getMarca(), bicicleta.getModelo(),
                                                    bicicleta.getAno()  , bicicleta.getNumero());
            bicicletas.add(novaBicicleta);

            return novaBicicleta;
        }
        else
            return null;
    }
    //endregion POST Bicicleta

    //region PUT Bicicleta
    public static Bicicleta putBicicleta(String body, Bicicleta bicicleta)
    {
        Gson deserializador = new Gson();
        Bicicleta bicicletaEditada = deserializador.fromJson(body, Bicicleta.class);

        bicicletaEditada.setId(bicicleta.getId());

        if (bicicletaEditada.getNumero() == null)
            bicicletaEditada.setNumero(bicicleta.getNumero());

        if (bicicletaEditada.getMarca() == null)
            bicicletaEditada.setMarca(bicicleta.getMarca());

        if (bicicletaEditada.getModelo() == null)
            bicicletaEditada.setModelo(bicicleta.getModelo());

        if (bicicletaEditada.getAno() == null)
            bicicletaEditada.setAno(bicicleta.getAno());

        if (bicicletaEditada.getStatus() == null)
            bicicletaEditada.setStatus(bicicleta.getStatus());

        atualizarListaDeBicicletas(bicicletaEditada);
        TotemServico.putBicicletaRedeDeTotens(bicicletaEditada);

        return bicicletaEditada;
    }

    private static void atualizarListaDeBicicletas(Bicicleta bicicleta)
    {
        for (int i = 0; i < bicicletas.size(); i++)
        {
            if (bicicletas.get(i).getId().equals(bicicleta.getId()))
            {
                bicicletas.set(i, bicicleta);
            }
        }
    }
    //endregion PUT Bicicleta

    //region DELETE Bicicleta
    public static void deleteBicicletas()
    {
        bicicletas.clear();
    }

    public static void deleteBicicleta(Bicicleta bicicleta)
    {
        for (int i = 0; i < bicicletas.size(); i++)
        {
            if (bicicletas.get(i).getId().equals(bicicleta.getId()))
            {
                bicicletas.get(i).setStatus(Status.Bicicleta.EXCLUIDA);
            }
        }
    }
    //endregion DELETE Bicicleta


    public static boolean validaStatusTrancaBicicleta(Tranca tranca, Bicicleta bicicleta)
    {
        Status.Tranca statusTranca = tranca.getStatus();
        Status.Bicicleta statusBicicleta = bicicleta.getStatus();

        if (statusTranca.equals(Status.Tranca.LIVRE) && statusBicicleta.equals(Status.Bicicleta.NOVA)
                                                     || statusBicicleta.equals(Status.Bicicleta.EM_REPARO)
                                                     || statusBicicleta.equals(Status.Bicicleta.EM_USO))
        {
            if (statusBicicleta.equals(Status.Bicicleta.EM_USO))
            {
                String body = "{" +
                                "\"idTranca\": \"" + tranca.getId() + "\"," +
                                "\"idBicicleta\": \"" + bicicleta.getId() + "\"" +
                              "}";

                DevolucaoServico.postDevolucao(body);
            }

            return true;
        }
        else
            return false;
    }

    public static int getTamanhoListaBicicletas()
    {
        int tamanhoListaBicicletas = bicicletas.size();

        return tamanhoListaBicicletas;
    }

    //region Mocks
    public static Bicicleta getBicicleta_mock()
    {
        deleteBicicletas();

        Bicicleta bicicleta_mock = new Bicicleta(Mocks.BICICLETA_MARCA, Mocks.BICICLETA_MODELO,
                Mocks.BICICLETA_ANO, 9999);
        bicicleta_mock.setStatus(Status.Bicicleta.APOSENTADA);
        bicicletas.add(bicicleta_mock);

        return bicicleta_mock;
    }

    public static String getTrancaBicicleta_mock()
    {
        Bicicleta bicicleta_mock = new Bicicleta(Mocks.BICICLETA_MARCA, Mocks.BICICLETA_MODELO,
                Mocks.BICICLETA_ANO, 9999);
        bicicletas.add(bicicleta_mock);

        Tranca tranca_mock = new Tranca(8888, Mocks.LOCALIZACAO, Mocks.BICICLETA_ANO,
                Mocks.BICICLETA_MODELO);
        tranca_mock.setStatus(Status.Tranca.LIVRE);
        TrancaServico.postTranca(tranca_mock);

        Totem totem_mock = new Totem(Mocks.LOCALIZACAO);
        totem_mock.addTranca(tranca_mock);
        TotemServico.postTotem(totem_mock);

        Map<String, String> itens = new LinkedHashMap<>();
        itens.put("idTranca", tranca_mock.getId());
        itens.put("idBicicleta", bicicleta_mock.getId());

        String response = FuncoesJson.serializarJson(itens);
        return response;
    }

    public static Object adicionarMock(String obj)
    {
        deleteBicicletas();
        TrancaServico.deleteTrancas();
        TotemServico.deleteTotens();

        Bicicleta bicicleta_mock = new Bicicleta(Mocks.BICICLETA_MARCA, Mocks.BICICLETA_MODELO,
                Mocks.BICICLETA_ANO, 9999);
        bicicletas.add(bicicleta_mock);

        Tranca tranca_mock = new Tranca(8888, Mocks.LOCALIZACAO, Mocks.BICICLETA_ANO,
                Mocks.BICICLETA_MODELO);
        tranca_mock.setBicicleta(bicicleta_mock.getId());
        TrancaServico.postTranca(tranca_mock);
        Totem totem_mock = new Totem(Mocks.LOCALIZACAO);
        totem_mock.addBicicleta(bicicleta_mock);
        totem_mock.addTranca(tranca_mock);
        TotemServico.postTotem(totem_mock);

        if (obj.equals("bicicleta"))
            return bicicletas.get(bicicletas.size() - 1);
        else if (obj.equals("tranca"))
            return TrancaServico.getTranca(TrancaServico.getTamanhoListaTrancas() - 1);

        else if (obj.equals("totem"))
            return TotemServico.getTotem(TotemServico.getTamanhoRedeTotens() - 1);
        else
            return null;
    }
    //endregion Mocks

    //endregion Métodos do serviço Bicicleta

}
