package equipamento.servicos;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import equipamento.constantes.Endpoints;
import equipamento.constantes.FormatoDados;
import equipamento.constantes.Mocks;
import equipamento.constantes.Status;
import equipamento.entidades.Bicicleta;
import equipamento.entidades.Totem;
import equipamento.entidades.Tranca;
import equipamento.util.FuncoesJson;
import kong.unirest.Unirest;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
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
    public static List<Bicicleta> getBicicletas()
    {
        return bicicletas;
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
            bicicletaEditada.setStatus(Status.Bicicleta.valueOf(Status.Bicicleta.getNomePorValor(bicicleta.getStatus())));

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
    public static void deleteEntidades()
    {
        BicicletaServico.deleteBicicletas();
        TrancaServico.deleteTrancas();
        TotemServico.deleteTotens();
    }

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
        Status.Tranca statusTranca = Status.Tranca.valueOf(Status.Tranca.getNomePorValor(tranca.getStatus()));
        Status.Bicicleta statusBicicleta = Status.Bicicleta.valueOf(Status.Bicicleta.getNomePorValor(bicicleta.getStatus()));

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

                // Chamada para o método POST /devolucao do microsserviço Devolução
                Unirest.post(Endpoints.MICROSSERVICO_ALUGUEL_DEVOLUCAO).body(body).asJson();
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
    public static Bicicleta getBicicleta1_mock()
    {
        Bicicleta bicicleta_mock = new Bicicleta(Mocks.BICICLETA1_MARCA, Mocks.BICICLETA1_MODELO,
                Mocks.BICICLETA1_ANO, Mocks.BICICLETA1_NUMERO);
        bicicleta_mock.setStatus(Status.Bicicleta.APOSENTADA);
        bicicletas.add(bicicleta_mock);

        return bicicleta_mock;
    }

    public static Bicicleta getBicicleta2_mock()
    {
        Bicicleta bicicleta_mock = new Bicicleta(Mocks.BICICLETA2_MARCA, Mocks.BICICLETA2_MODELO,
                Mocks.BICICLETA2_ANO, Mocks.BICICLETA2_NUMERO);
        bicicleta_mock.setStatus(Status.Bicicleta.APOSENTADA);
        bicicletas.add(bicicleta_mock);

        return bicicleta_mock;
    }

    public static Bicicleta getBicicleta3_mock()
    {
        Bicicleta bicicleta_mock = new Bicicleta(Mocks.BICICLETA3_MARCA, Mocks.BICICLETA3_MODELO,
                Mocks.BICICLETA3_ANO, Mocks.BICICLETA3_NUMERO);
        bicicleta_mock.setStatus(Status.Bicicleta.APOSENTADA);
        bicicletas.add(bicicleta_mock);

        return bicicleta_mock;
    }

    public static Bicicleta getBicicletaErro_mock()
    {
        Bicicleta bicicleta_mock = new Bicicleta(Mocks.BICICLETA1_MARCA, Mocks.BICICLETA1_MODELO,
                Mocks.ANO_ERRO, Mocks.BICICLETA1_NUMERO);
        bicicleta_mock.setStatus(Status.Bicicleta.APOSENTADA);
        bicicletas.add(bicicleta_mock);

        return bicicleta_mock;
    }

    public static void setBicicleta_mock(String marca, String modelo, String ano, Integer numero)
    {
        Bicicleta bicicleta_mock = new Bicicleta(marca, modelo, ano, numero);
        bicicleta_mock.setStatus(Status.Bicicleta.APOSENTADA);
        bicicletas.add(bicicleta_mock);
    }

    public static Map<String, String> getTrancaBicicleta_mock()
    {
        Bicicleta bicicleta_mock = new Bicicleta(Mocks.BICICLETA1_MARCA, Mocks.BICICLETA1_MODELO,
                Mocks.BICICLETA1_ANO, 9999);
        bicicletas.add(bicicleta_mock);

        Tranca tranca_mock = new Tranca(8888, Mocks.TRANCA1_LOCALIZACAO, Mocks.BICICLETA1_ANO,
                Mocks.BICICLETA1_MODELO);
        tranca_mock.setStatus(Status.Tranca.LIVRE);
        TrancaServico.postTranca(tranca_mock);

        Totem totem_mock = new Totem(Mocks.TRANCA1_LOCALIZACAO);
        totem_mock.addTranca(tranca_mock);
        TotemServico.postTotem(totem_mock);

        Map<String, String> itens = new LinkedHashMap<>();
        itens.put("idTranca", tranca_mock.getId());
        itens.put("idBicicleta", bicicleta_mock.getId());

        return itens;
    }

    public static Object getObject_mock(String obj, Bicicleta bicicleta, Tranca tranca)
    {
        tranca.setBicicleta(bicicleta.getId());

        Totem totem_mock = new Totem(tranca.getLocalizacao());
        totem_mock.addBicicleta(bicicleta);
        totem_mock.addTranca(tranca);
        TotemServico.postTotem(totem_mock);

        switch (obj) {
            case "bicicleta":
                return bicicletas.get(bicicletas.size() - 1);
            case "tranca":
                return TrancaServico.getTranca(TrancaServico.getTamanhoListaTrancas() - 1);
            case "totem":
                return TotemServico.getTotem(TotemServico.getTamanhoRedeTotens() - 1);
            default:
                return null;
        }
    }
    //endregion Mocks

    //endregion Métodos do serviço Bicicleta

}
