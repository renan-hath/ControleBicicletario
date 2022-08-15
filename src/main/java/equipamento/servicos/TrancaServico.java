package equipamento.servicos;

import com.google.gson.Gson;
import equipamento.constantes.FormatoDados;
import equipamento.constantes.Mocks;
import equipamento.constantes.Status;
import equipamento.entidades.Tranca;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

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
    public static List<Tranca> getTrancas()
    {
        return trancas;
    }

    public static Tranca getTranca(String idTranca)
    {
        if (trancas != null)
        {
            for (Tranca tranca : trancas)
            {
                if (tranca.getId().equals(idTranca))
                    return tranca;
            }
        }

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

        if (FormatoDados.NUMERO_ENTIDADE.matcher(tranca.getAno()).matches())
        {
            Tranca novaTranca = new Tranca(tranca.getNumero(), tranca.getLocalizacao(),
                                           tranca.getAno(), tranca.getModelo());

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
            trancaEditada.setStatus(Status.Tranca.valueOf(Status.Tranca.getNomePorValor(tranca.getStatus())));

        if (trancaEditada.getAno() == null)
            trancaEditada.setAno(tranca.getAno());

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
        if (trancas != null) {
            for (int i = 0; i < trancas.size(); i++) {
                if (trancas.get(i).getId().equals(tranca.getId())) {
                    trancas.get(i).setStatus(Status.Tranca.EXCLUIDA);
                }
            }
        }
    }

    public static void deleteTrancas()
    {
        trancas.clear();
    }
    //endregion DELETE Tranca

    //region Mocks
    public static Tranca getTranca1_mock()
    {
        Tranca tranca_mock = new Tranca(Mocks.TRANCA1_NUMERO, Mocks.TRANCA1_LOCALIZACAO,
                                        Mocks.TRANCA1_ANO, Mocks.TRANCA1_MODELO);
        tranca_mock.setStatus(Status.Tranca.APOSENTADA);
        postTranca(tranca_mock);

        return tranca_mock;
    }

    public static Tranca getTranca2_mock()
    {
        Tranca tranca_mock = new Tranca(Mocks.TRANCA2_NUMERO, Mocks.TRANCA2_LOCALIZACAO,
                Mocks.TRANCA2_ANO, Mocks.TRANCA2_MODELO);
        tranca_mock.setStatus(Status.Tranca.APOSENTADA);
        postTranca(tranca_mock);

        return tranca_mock;
    }

    public static Tranca getTranca3_mock()
    {
        Tranca tranca_mock = new Tranca(Mocks.TRANCA3_NUMERO, Mocks.TRANCA3_LOCALIZACAO,
                Mocks.TRANCA3_ANO, Mocks.TRANCA3_MODELO);
        tranca_mock.setStatus(Status.Tranca.APOSENTADA);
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
            if (trancas.get(i).getIdBicicleta() != null &&
                trancas.get(i).getIdBicicleta().equals(idBicicleta))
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
