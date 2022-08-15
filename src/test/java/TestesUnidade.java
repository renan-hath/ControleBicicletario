import equipamento.constantes.Mocks;
import equipamento.constantes.Status;
import equipamento.Aplicacao;
import equipamento.entidades.Bicicleta;
import equipamento.entidades.Totem;
import equipamento.entidades.Tranca;
import equipamento.servicos.BicicletaServico;
import equipamento.servicos.TotemServico;
import equipamento.servicos.TrancaServico;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

public class TestesUnidade
{
    //region Testes

    //region Bicicleta

    //region GET
    @Test // 1 - GET Bicicletas
    void getBicicletas_test()
    {
        BicicletaServico.deleteBicicletas();
        Bicicleta bicicleta1 = BicicletaServico.getBicicleta1_mock();
        Bicicleta bicicleta2 = BicicletaServico.getBicicleta2_mock();
        Bicicleta bicicleta3 = BicicletaServico.getBicicleta3_mock();
        List<Bicicleta> bicicletasReturn = BicicletaServico.getBicicletas();


        assertEquals(bicicleta1.getMarca(), bicicletasReturn.get(0).getMarca());
        assertEquals(bicicleta1.getModelo(), bicicletasReturn.get(0).getModelo());
        assertEquals(bicicleta1.getAno(), bicicletasReturn.get(0).getAno());
        assertEquals(bicicleta1.getNumero(), bicicletasReturn.get(0).getNumero());

        assertEquals(bicicleta2.getMarca(), bicicletasReturn.get(1).getMarca());
        assertEquals(bicicleta2.getModelo(), bicicletasReturn.get(1).getModelo());
        assertEquals(bicicleta2.getAno(), bicicletasReturn.get(1).getAno());
        assertEquals(bicicleta2.getNumero(), bicicletasReturn.get(1).getNumero());

        assertEquals(bicicleta3.getMarca(), bicicletasReturn.get(2).getMarca());
        assertEquals(bicicleta3.getModelo(), bicicletasReturn.get(2).getModelo());
        assertEquals(bicicleta3.getAno(), bicicletasReturn.get(2).getAno());
        assertEquals(bicicleta3.getNumero(), bicicletasReturn.get(2).getNumero());
    }

    @Test // 2 - GET Bicicleta
    void getBicicleta_test()
    {
        BicicletaServico.deleteBicicletas();
        Bicicleta bicicleta = BicicletaServico.getBicicleta1_mock();
        Bicicleta bicicletaReturn = BicicletaServico.getBicicleta(bicicleta.getId());

        assertEquals(bicicleta.getMarca(), bicicletaReturn.getMarca());
        assertEquals(bicicleta.getModelo(), bicicletaReturn.getModelo());
        assertEquals(bicicleta.getAno(), bicicletaReturn.getAno());
        assertEquals(bicicleta.getNumero(), bicicletaReturn.getNumero());
    }

    @Test // 3 - GET Bicicleta (Erro)
    void getBicicleta_testErro()
    {
        Bicicleta bicicletaReturn = BicicletaServico.getBicicleta("8888888");

        assertEquals(null, bicicletaReturn);
    }
    //endregion GET

    //region POST
    @Test // 4 - POST Bicicleta
    void postBicicleta_test()
    {
        BicicletaServico.deleteBicicletas();
        Bicicleta bicicleta = BicicletaServico.getBicicleta1_mock();

        Bicicleta bicicletaReturn = BicicletaServico.postBicicleta(bicicleta);

        assertEquals(bicicleta.getMarca(), bicicletaReturn.getMarca());
        assertEquals(bicicleta.getModelo(), bicicletaReturn.getModelo());
        assertEquals(bicicleta.getAno(), bicicletaReturn.getAno());
        assertEquals(bicicleta.getNumero(), bicicletaReturn.getNumero());
    }

    @Test // 5 - POST Bicicleta (Erro)
    void postBicicleta_testErro()
    {
        Bicicleta bicicleta = BicicletaServico.getBicicletaErro_mock();

        Bicicleta bicicletaReturn = BicicletaServico.postBicicleta(bicicleta);

        assertEquals(null, bicicletaReturn);
    }

    @Test // 6 - POST Bicicleta_IntegrarNaRede
    void postBicicleta_IntegrarNaRede_test()
    {
        BicicletaServico.deleteEntidades();

        Tranca tranca = TrancaServico.getTranca1_mock();
        Bicicleta bicicleta = (Bicicleta) BicicletaServico.getObject_mock("bicicleta", BicicletaServico.getBicicleta1_mock(),
                                                                          tranca);

        bicicleta.setStatus(Status.Bicicleta.NOVA);
        BicicletaServico.validaStatusTrancaBicicleta(tranca, bicicleta);
        bicicleta.setStatus(Status.Bicicleta.DISPONIVEL);
        tranca.setBicicleta(bicicleta.getId());
        tranca.setStatus(Status.Tranca.OCUPADA);
        TotemServico.postBicicletaRedeDeTotens(tranca.getId(), bicicleta);

        List<Bicicleta> bicicletasReturn = TotemServico.getBicicletasDeTotem(TotemServico.getTotem(0).getId()).getBicicletas();

        assertEquals(bicicleta.getMarca(), bicicletasReturn.get(0).getMarca());
        assertEquals(bicicleta.getModelo(), bicicletasReturn.get(0).getModelo());
        assertEquals(bicicleta.getAno(), bicicletasReturn.get(0).getAno());
        assertEquals(bicicleta.getNumero(), bicicletasReturn.get(0).getNumero());
        assertEquals(bicicleta.getStatus(), bicicletasReturn.get(0).getStatus());
    }

    //region PUT
    @Test // 11 - PUT Bicicleta
    void putBicicleta_test()
    {
        BicicletaServico.deleteBicicletas();
        Bicicleta bicicleta = BicicletaServico.postBicicleta(BicicletaServico.getBicicleta1_mock());
        Bicicleta bicicletaEditada = bicicleta;
        bicicletaEditada.setAno("2017");

        Bicicleta bicicletaReturn = BicicletaServico.putBicicleta(bicicletaEditada, bicicleta);

        assertEquals(bicicletaEditada.getMarca(), bicicletaReturn.getMarca());
        assertEquals(bicicletaEditada.getModelo(), bicicletaReturn.getModelo());
        assertEquals("2017", bicicletaReturn.getAno());
        assertEquals(bicicletaEditada.getNumero(), bicicletaReturn.getNumero());
        assertEquals(bicicletaEditada.getStatus(), bicicletaReturn.getStatus());
    }
    //endregion PUT

    //region DELETE
    @Test // 12 - DELETE Bicicleta
    void deleteBicicleta_test()
    {
        BicicletaServico.deleteEntidades();

        Bicicleta bicicleta = BicicletaServico.getBicicleta1_mock();
        String idBicicleta = bicicleta.getId();
        Tranca tranca = TrancaServico.getTranca1_mock();
        tranca.setBicicleta(bicicleta.getId());

        BicicletaServico.deleteBicicleta(bicicleta);

        assertEquals("Excluída", bicicleta.getStatus());
    }
    //endregion DELETE

    //endregion Bicicleta

    //region Tranca

    //region GET
    @Test // 15 - GET Trancas
    void getTrancas_test()
    {
        BicicletaServico.deleteEntidades();

        Tranca tranca1 = (Tranca) BicicletaServico.getObject_mock("tranca", BicicletaServico.getBicicleta1_mock(),
                TrancaServico.getTranca1_mock());
        Tranca tranca2 = (Tranca) BicicletaServico.getObject_mock("tranca", BicicletaServico.getBicicleta2_mock(),
                TrancaServico.getTranca2_mock());
        Tranca tranca3 = (Tranca) BicicletaServico.getObject_mock("tranca", BicicletaServico.getBicicleta3_mock(),
                TrancaServico.getTranca3_mock());

        List<Tranca> trancasReturn = TrancaServico.getTrancas();

        assertEquals(tranca1.getNumero(), trancasReturn.get(0).getNumero());
        assertEquals(tranca1.getLocalizacao(), trancasReturn.get(0).getLocalizacao());
        assertEquals(tranca1.getAno(), trancasReturn.get(0).getAno());
        assertEquals(tranca1.getModelo(), trancasReturn.get(0).getModelo());
        assertEquals(tranca1.getStatus(), trancasReturn.get(0).getStatus());

        assertEquals(tranca2.getNumero(), trancasReturn.get(1).getNumero());
        assertEquals(tranca2.getLocalizacao(), trancasReturn.get(1).getLocalizacao());
        assertEquals(tranca2.getAno(), trancasReturn.get(1).getAno());
        assertEquals(tranca2.getModelo(), trancasReturn.get(1).getModelo());
        assertEquals(tranca2.getStatus(), trancasReturn.get(1).getStatus());

        assertEquals(tranca3.getNumero(), trancasReturn.get(2).getNumero());
        assertEquals(tranca3.getLocalizacao(), trancasReturn.get(2).getLocalizacao());
        assertEquals(tranca3.getAno(), trancasReturn.get(2).getAno());
        assertEquals(tranca3.getModelo(), trancasReturn.get(2).getModelo());
        assertEquals(tranca3.getStatus(), trancasReturn.get(2).getStatus());
    }

    @Test // 16 - GET Tranca
    void getTranca_test()
    {
        BicicletaServico.deleteEntidades();

        Tranca tranca = (Tranca) BicicletaServico.getObject_mock("tranca", BicicletaServico.getBicicleta1_mock(),
                TrancaServico.getTranca1_mock());

        Tranca trancaReturn = TrancaServico.getTranca(tranca.getId());

        assertEquals(tranca.getNumero(), trancaReturn.getNumero());
        assertEquals(tranca.getLocalizacao(), trancaReturn.getLocalizacao());
        assertEquals(tranca.getAno(), trancaReturn.getAno());
        assertEquals(tranca.getModelo(), trancaReturn.getModelo());
        assertEquals(tranca.getStatus(), trancaReturn.getStatus());
    }

    @Test // 17 - GET Tranca (Erro)
    void getTranca_testErro()
    {
        Tranca trancaReturn = TrancaServico.getTranca("80802020");

        assertEquals(null, trancaReturn);
    }

    //region POST
    @Test // 20 - POST Tranca
    void postTranca_test()
    {
        BicicletaServico.deleteEntidades();

        Tranca tranca = (Tranca) BicicletaServico.getObject_mock("tranca", BicicletaServico.getBicicleta1_mock(),
                TrancaServico.getTranca1_mock());
        Tranca novaTranca = TrancaServico.validaNovaTranca(tranca);

        TrancaServico.postTranca(novaTranca);

        Tranca trancaReturn = TrancaServico.getTranca(novaTranca.getId());

        assertEquals(tranca.getNumero(), trancaReturn.getNumero());
        assertEquals(tranca.getLocalizacao(), trancaReturn.getLocalizacao());
        assertEquals(tranca.getAno(), trancaReturn.getAno());
        assertEquals(tranca.getModelo(), trancaReturn.getModelo());
    }

    @Test // 21 - POST Tranca (Erro)
    void postTranca_testErro()
    {
        Tranca tranca = new Tranca (Mocks.TRANCA1_NUMERO, Mocks.TRANCA1_LOCALIZACAO, Mocks.ANO_ERRO, Mocks.TRANCA1_MODELO);

        Tranca trancaReturn = TrancaServico.getTranca(tranca.getId());

        assertEquals(null, trancaReturn);
    }

    //region PUT
    @Test // 26 - PUT Tranca
    void putTranca_test()
    {
        BicicletaServico.deleteEntidades();
        Tranca tranca = (Tranca) BicicletaServico.getObject_mock("tranca", BicicletaServico.getBicicleta1_mock(),
                TrancaServico.getTranca1_mock());
        Tranca trancaEditada = tranca;
        trancaEditada.setAno("1995");

        Tranca trancaReturn = TrancaServico.putTranca(trancaEditada, tranca);

        assertEquals(tranca.getNumero(), trancaReturn.getNumero());
        assertEquals(tranca.getLocalizacao(), trancaReturn.getLocalizacao());
        assertEquals("1995", trancaReturn.getAno());
        assertEquals(tranca.getModelo(), trancaReturn.getModelo());
        assertEquals(tranca.getStatus(), trancaReturn.getStatus());
    }
    //endregion PUT

    //region DELETE
    @Test // 27 - DELETE Tranca
    void deleteTranca_test()
    {
        BicicletaServico.deleteEntidades();

        Bicicleta bicicleta = BicicletaServico.getBicicleta1_mock();
        Tranca tranca = TrancaServico.getTranca1_mock();
        tranca.setBicicleta(bicicleta.getId());

        TrancaServico.deleteTranca(tranca);

        assertEquals("Excluída", tranca.getStatus());
    }
    //endregion DELETE

    //endregion

    //region Totem

    //region GET
    @Test // 29 - GET Totens
    void getTotens_test()
    {
        Totem totem = TotemServico.getTotem_mock();

        List<Totem> totensReturn = TotemServico.getTotens();

        assertEquals(totem.getLocalizacao(), totensReturn.get(0).getLocalizacao());
    }

    @Test // 30 - GET Trancas Totem
    void getTrancasTotem_test()
    {
        BicicletaServico.deleteEntidades();

        Tranca tranca = TrancaServico.getTranca1_mock();
        Totem totem = (Totem) BicicletaServico.getObject_mock("totem", BicicletaServico.getBicicleta1_mock(), tranca);


        List<Tranca> trancasReturn = TotemServico.getTrancasDeTotem(totem.getId()).getTrancas();

        assertEquals(tranca.getNumero(), trancasReturn.get(0).getNumero());
        assertEquals(tranca.getLocalizacao(), trancasReturn.get(0).getLocalizacao());
        assertEquals(tranca.getAno(), trancasReturn.get(0).getAno());
        assertEquals(tranca.getModelo(), trancasReturn.get(0).getModelo());
        assertEquals(tranca.getStatus(), trancasReturn.get(0).getStatus());
    }

    @Test // 31 - GET Bicicletas Totem
    void getBicicletasTotem_test()
    {
        BicicletaServico.deleteEntidades();

        Bicicleta bicicleta = BicicletaServico.getBicicleta1_mock();
        Totem totem = (Totem) BicicletaServico.getObject_mock("totem", bicicleta, TrancaServico.getTranca1_mock());

        List<Bicicleta> bicicletasReturn = TotemServico.getBicicletasDeTotem(totem.getId()).getBicicletas();

        assertEquals(bicicleta.getMarca(), bicicletasReturn.get(0).getMarca());
        assertEquals(bicicleta.getModelo(), bicicletasReturn.get(0).getModelo());
        assertEquals(bicicleta.getAno(), bicicletasReturn.get(0).getAno());
        assertEquals(bicicleta.getNumero(), bicicletasReturn.get(0).getNumero());
        assertEquals(bicicleta.getStatus(), bicicletasReturn.get(0).getStatus());
    }
    //endregion GET

    //region POST
    @Test // 33 - POST Totem
    void postTotem_test()
    {
        BicicletaServico.deleteEntidades();
        Totem totem = TotemServico.getTotem_mock();

        Totem totemReturn = TotemServico.postTotem(totem);

        assertEquals(totem.getLocalizacao(), totemReturn.getLocalizacao());
    }
    //endregion POST

    //region PUT
    @Test // 34 - PUT Totem
    void putTotem_test()
    {
        BicicletaServico.deleteEntidades();
        Totem totem = TotemServico.getTotem_mock();
        Totem totemEditado = totem;
        totemEditado.setLocalizacao(Mocks.TRANCA3_LOCALIZACAO);

        Totem totemReturn = TotemServico.putTotem(totemEditado, totem);

        assertEquals(totem.getLocalizacao(), totemReturn.getLocalizacao());
    }
    //endregion PUT

    //region DELETE
    @Test // 36 - DELETE Totem
    void deleteTotem_test()
    {
        BicicletaServico.deleteEntidades();

        Totem totem = TotemServico.getTotem_mock();

        TotemServico.deleteTotem(totem.getId());

        assertEquals(null, TotemServico.getTotem(totem.getId()));
    }
    //endregion DELETE

    //endregion Totem

    //endregion Testes
}