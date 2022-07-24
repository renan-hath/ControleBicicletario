package equipamento.servicos;

import com.google.gson.Gson;
import equipamento.constantes.FormatoDados;
import equipamento.constantes.Status;
import equipamento.entidades.Tranca;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class TrancaServico
{
    //region Propriedades
    private static ArrayList<Tranca> trancas = new ArrayList<Tranca>();
    //endregion Propriedades

    //region Construtor
    private TrancaServico() {}
    //endregion Construtor

    //region Métodos do serviço Tranca

    //region GET Tranca
    public static String getTrancas()
    {
        return trancas.toString();
    }

    public static Tranca getTranca(String idTranca)
    {
        if (FormatoDados.ID_ENTIDADE.matcher(idTranca).matches())
        {
            Tranca trancaProcurada = trancas.stream().filter(tranca ->
                                                      idTranca.equals(tranca.getId()))
                                                     .findAny().orElse(null);
            return trancaProcurada;
        }
        else
            return null;
    }

    public static Tranca getTranca(int indice)
    {
        return trancas.get(indice);
    }
    //endregion GET Tranca

    //region POST Tranca
    public static void postTranca(Tranca tranca)
    {
        trancas.add(tranca);
    }

    public static Tranca validaNovaTranca(String body)
    {
        Gson deserializador = new Gson();
        Tranca tranca = deserializador.fromJson(body, Tranca.class);

        if (FormatoDados.NUMERO_ENTIDADE.matcher(tranca.getAnoDeFabricacao()).matches())
        {
            Tranca novaTranca = new Tranca(tranca.getNumero(), tranca.getLocalizacao(),
                                           tranca.getAnoDeFabricacao(), tranca.getModelo());

            return novaTranca;
        }
        else
            return null;
    }
    //endregion POST Tranca

    //region PUT Tranca
    public static Tranca putTranca(String body, Tranca tranca)
    {
        Gson deserializador = new Gson();
        Tranca trancaEditada = deserializador.fromJson(body, Tranca.class);

        trancaEditada.setId(tranca.getId());
        trancaEditada.setLocalizacao(tranca.getLocalizacao());

        if (trancaEditada.getNumero() == null)
            trancaEditada.setNumero(tranca.getNumero());

        if (trancaEditada.getStatus() == null)
            trancaEditada.setStatus(tranca.getStatus());

        if (trancaEditada.getAnoDeFabricacao() == null)
            trancaEditada.setAnoDeFabricacao(tranca.getAnoDeFabricacao());

        if (trancaEditada.getModelo() == null)
            trancaEditada.setModelo(tranca.getModelo());

        atualizarListaDeTrancas(trancaEditada);

        return trancaEditada;
    }

    public static void atualizarListaDeTrancas(Tranca tranca)
    {
        for (int i = 0; i < trancas.size(); i++)
        {
            if (trancas.get(i).getId().equals(tranca.getId()))
            {
                trancas.set(i, tranca);
            }
        }
    }
    //endregion PUT Tranca

    //region DELETE Tranca
    public static void deleteTranca(Tranca tranca)
    {
        for (int i = 0; i < trancas.size(); i++)
        {
            if (trancas.get(i).getId().equals(tranca.getId()))
            {
                trancas.get(i).setStatus(Status.Tranca.EXCLUIDA);
            }
        }
    }

    public static void deleteTrancas()
    {
        trancas.clear();
    }
    //endregion DELETE Tranca

    //region Mocks
    public static Tranca getTranca_mock()
    {
        deleteTrancas();

        Tranca tranca_mock = new Tranca(9999, "coordenadas mockadas",
                                        "1000", "modelo mockado");
        postTranca(tranca_mock);

        return tranca_mock;
    }
    //endregion Mocks

    public static int getTamanhoListaTrancas()
    {
        return trancas.size();
    }

    public static boolean trancaPossuiBicicleta(String idBicicleta)
    {
        for (int i = 0; i < trancas.size(); i++)
        {
            if (trancas.get(i).getBicicleta().equals(idBicicleta))
            {
                return true;
            }
        }

        return false;
    }

    public static String montarEmail_TrancaRedeDeTotens(String emailFuncionario, String operacao, Date dataHora,
                                                        Integer numeroTranca, String matriculaFuncionario)
    {
        SimpleDateFormat dateFormater = new SimpleDateFormat(FormatoDados.DATA);

        String bodyEmail = "{" +
                                "\"email\": \""    + emailFuncionario + "\"," +
                                "\"mensagem\": \"" + operacao + " da Tranca " + numeroTranca + " na rede de Totens, " +
                                "pelo reparador de matrícula " + matriculaFuncionario + " na data " +
                                 dateFormater.format(dataHora) + "\"" +
                           "}";

        return bodyEmail;
    }
    //endregion Métodos do serviço Tranca
}
