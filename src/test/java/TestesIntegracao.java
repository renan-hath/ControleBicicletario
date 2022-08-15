import equipamento.constantes.Endpoints;
import equipamento.constantes.Mocks;
import equipamento.constantes.Status;
import equipamento.Aplicacao;
import equipamento.entidades.Bicicleta;
import equipamento.entidades.Totem;
import equipamento.entidades.Tranca;
import equipamento.servicos.BicicletaServico;
import equipamento.servicos.TotemServico;
import equipamento.servicos.TrancaServico;
import equipamento.util.FuncoesJson;
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import java.util.UUID;

public class TestesIntegracao
{
    private static Aplicacao aplicacao = new Aplicacao();

    @BeforeAll
    static void inicializar()
    {
        aplicacao.iniciar(7010);
    }

    @AfterAll
    static void finalizar()
    {
        aplicacao.parar();
    }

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

        HttpResponse<JsonNode> response = Unirest.get(Endpoints.LOCALHOST + Endpoints.BICICLETA)
                                                 .header("accept", "application/json").asJson();

        List<Bicicleta> bicicletasResponse = FuncoesJson.converterJsonParaListBicicleta(response.getBody().toString());

        assertEquals(200, response.getStatus());

        assertEquals(bicicleta1.getMarca(), bicicletasResponse.get(0).getMarca());
        assertEquals(bicicleta1.getModelo(), bicicletasResponse.get(0).getModelo());
        assertEquals(bicicleta1.getAno(), bicicletasResponse.get(0).getAno());
        assertEquals(bicicleta1.getNumero(), bicicletasResponse.get(0).getNumero());

        assertEquals(bicicleta2.getMarca(), bicicletasResponse.get(1).getMarca());
        assertEquals(bicicleta2.getModelo(), bicicletasResponse.get(1).getModelo());
        assertEquals(bicicleta2.getAno(), bicicletasResponse.get(1).getAno());
        assertEquals(bicicleta2.getNumero(), bicicletasResponse.get(1).getNumero());

        assertEquals(bicicleta3.getMarca(), bicicletasResponse.get(2).getMarca());
        assertEquals(bicicleta3.getModelo(), bicicletasResponse.get(2).getModelo());
        assertEquals(bicicleta3.getAno(), bicicletasResponse.get(2).getAno());
        assertEquals(bicicleta3.getNumero(), bicicletasResponse.get(2).getNumero());
    }

    @Test // 2 - GET Bicicleta
    void getBicicleta_test()
    {
        BicicletaServico.deleteBicicletas();
        Bicicleta bicicleta = BicicletaServico.getBicicleta1_mock();

        HttpResponse<JsonNode> response = Unirest.get(Endpoints.LOCALHOST + Endpoints.BICICLETA + bicicleta.getId())
                                                 .asJson();

        Bicicleta bicicletaResponse = (Bicicleta) FuncoesJson.converterJsonParaJavaObject(response.getBody().toString(), bicicleta);

        assertEquals(200, response.getStatus());

        assertEquals(bicicleta.getMarca(), bicicletaResponse.getMarca());
        assertEquals(bicicleta.getModelo(), bicicletaResponse.getModelo());
        assertEquals(bicicleta.getAno(), bicicletaResponse.getAno());
        assertEquals(bicicleta.getNumero(), bicicletaResponse.getNumero());
    }

    @Test // 3 - GET Bicicleta (Erro)
    void getBicicleta_testErro()
    {
        HttpResponse<JsonNode> response = Unirest.get(Endpoints.LOCALHOST + Endpoints.BICICLETA + "8888888")
                                                 .header("accept", "application/json").asJson();

        assertEquals(404, response.getStatus());
    }
    //endregion GET

    //region POST
    @Test // 4 - POST Bicicleta
    void postBicicleta_test()
    {
        BicicletaServico.deleteBicicletas();
        Bicicleta bicicleta = BicicletaServico.getBicicleta1_mock();

        HttpResponse<JsonNode> response = Unirest.post(Endpoints.LOCALHOST + Endpoints.BICICLETA)
                                                 .body(FuncoesJson.gerarRequestBicicleta(bicicleta)).asJson();

        Bicicleta bicicletaResponse = (Bicicleta) FuncoesJson.converterJsonParaJavaObject(response.getBody().toString(), bicicleta);

        assertEquals(200, response.getStatus());

        assertEquals(bicicleta.getMarca(), bicicletaResponse.getMarca());
        assertEquals(bicicleta.getModelo(), bicicletaResponse.getModelo());
        assertEquals(bicicleta.getAno(), bicicletaResponse.getAno());
        assertEquals(bicicleta.getNumero(), bicicletaResponse.getNumero());
    }

    @Test // 5 - POST Bicicleta (Erro)
    void postBicicleta_testErro()
    {
        Bicicleta bicicleta = BicicletaServico.getBicicletaErro_mock();

        HttpResponse<JsonNode> response = Unirest.post(Endpoints.LOCALHOST + Endpoints.BICICLETA)
                                                 .body(FuncoesJson.gerarRequestBicicleta(bicicleta)).asJson();

        assertEquals(422, response.getStatus());
    }

    @Test // 6 - POST Bicicleta_IntegrarNaRede
    void postBicicleta_IntegrarNaRede_test()
    {
        String tranca_e_Bicicleta = FuncoesJson.serializarJson(BicicletaServico.getTrancaBicicleta_mock());

        HttpResponse<JsonNode> response = Unirest.post(Endpoints.LOCALHOST + Endpoints.BICICLETA + "integrarNaRede/")
                                                 .body(tranca_e_Bicicleta).asJson();

        assertEquals(200, response.getStatus());
    }

    @Test // 7 - POST Bicicleta_IntegrarNaRede (Erro)
    void postBicicleta_IntegrarNaRede_testErro()
    {
        HttpResponse<JsonNode> response = Unirest.post(Endpoints.LOCALHOST + Endpoints.BICICLETA + "integrarNaRede/")
                                                 .body("{" +
                                                              "\"idTranca\":\"idInexistente\"" +
                                                              "\"idBicicleta\":\"outraIdInexistente\"" +
                                                          "}")
                                                 .asJson();

        assertEquals(500, response.getStatus());
    }

    @Test // 8 - POST Bicicleta Status
    void postBicicletaStatus_test()
    {
        BicicletaServico.deleteBicicletas();
        Bicicleta bicicleta = BicicletaServico.getBicicleta1_mock();
        String[] statusBicicleta = {"DISPONIVEL", "EM_USO", "APOSENTADA", "REPARO_SOLICITADO", "EM_REPARO", "EXCLUIDA"};

        for (int i = 0; i < statusBicicleta.length; i++)
        {
            HttpResponse<JsonNode> response = Unirest.post(Endpoints.LOCALHOST + Endpoints.BICICLETA +
                                                          bicicleta.getId() + "/status/" + statusBicicleta[i])
                                                     .asJson();

            Bicicleta bicicletaResponse = (Bicicleta) FuncoesJson.converterJsonParaJavaObject(response.getBody().toString(), bicicleta);

            assertEquals(200, response.getStatus());

            assertEquals(bicicleta.getStatus(), bicicletaResponse.getStatus());
        }
    }

    @Test // 9 - POST Bicicleta Status (Erro)
    void postBicicletaStatus_testErro()
    {
        BicicletaServico.deleteBicicletas();
        Bicicleta bicicleta = BicicletaServico.getBicicleta1_mock();
        HttpResponse<JsonNode> response = Unirest.post(Endpoints.LOCALHOST + Endpoints.BICICLETA +
                                                       bicicleta.getId() + "/status/quebrada")
                                                 .asJson();

        assertEquals(422, response.getStatus());
    }

    @Test // 10 - POST Bicicleta Status_IdAleatorio (Erro)
    void postBicicletaStatus_idAleatorio_testErro()
    {
        HttpResponse<JsonNode> response = Unirest.post(Endpoints.LOCALHOST + Endpoints.BICICLETA + UUID.randomUUID() +
                                                       "/status/disponivel")
                                                 .asJson();

        assertEquals(404, response.getStatus());
    }
    //endregion POST

    //region PUT
    @Test // 11 - PUT Bicicleta
    void putBicicleta_test()
    {
        BicicletaServico.deleteBicicletas();
        Bicicleta bicicleta = BicicletaServico.getBicicleta1_mock();

        HttpResponse<String> response = Unirest.put(Endpoints.LOCALHOST + Endpoints.BICICLETA + bicicleta.getId())
                                               .body("{" +
                                                            "\"ano\":\"2017\"" +
                                                        "}")
                                               .asString();

        Bicicleta bicicletaResponse = (Bicicleta) FuncoesJson.converterJsonParaJavaObject(response.getBody().toString(), bicicleta);

        assertEquals(200, response.getStatus());

        assertEquals(bicicleta.getMarca(), bicicletaResponse.getMarca());
        assertEquals(bicicleta.getModelo(), bicicletaResponse.getModelo());
        assertEquals("2017", bicicletaResponse.getAno());
        assertEquals(bicicleta.getNumero(), bicicletaResponse.getNumero());
        assertEquals(bicicleta.getStatus(), bicicletaResponse.getStatus());
    }
    //endregion PUT

    //region DELETE
    @Test // 12 - DELETE Bicicleta
    void deleteBicicleta_test()
    {
        BicicletaServico.deleteEntidades();

        Bicicleta bicicleta = BicicletaServico.getBicicleta1_mock();
        Tranca tranca = TrancaServico.getTranca1_mock();
        tranca.setBicicleta(bicicleta.getId());

        HttpResponse<String> response = Unirest.delete(Endpoints.LOCALHOST + Endpoints.BICICLETA + bicicleta.getId())
                                               .asString();

        assertEquals(200, response.getStatus());
    }

    @Test // 13 - DELETE Bicicleta (Erro)
    void deleteBicicleta_testErro()
    {
        Bicicleta bicicleta = BicicletaServico.getBicicleta1_mock();
        HttpResponse<String> response = Unirest.delete(Endpoints.LOCALHOST + Endpoints.BICICLETA + bicicleta.getId())
                                               .asString();

        assertEquals(403, response.getStatus());
    }

    @Test // 14 - DELETE Bicicleta_EmUso (Erro)
    void deleteBicicletaEmUso_testErro()
    {
        Bicicleta bicicleta = BicicletaServico.getBicicleta1_mock();
        bicicleta.setStatus(Status.Bicicleta.EM_USO);
        HttpResponse<String> response = Unirest.delete(Endpoints.LOCALHOST + Endpoints.BICICLETA + bicicleta.getId())
                                               .asString();

        assertEquals(403, response.getStatus());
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

        HttpResponse<JsonNode> response = Unirest.get(Endpoints.LOCALHOST + Endpoints.TRANCA)
                                                 .header("accept", "application/json").asJson();

        List<Tranca> trancasResponse = FuncoesJson.converterJsonParaListTranca(response.getBody().toString());

        assertEquals(tranca1.getNumero(), trancasResponse.get(0).getNumero());
        assertEquals(tranca1.getLocalizacao(), trancasResponse.get(0).getLocalizacao());
        assertEquals(tranca1.getAno(), trancasResponse.get(0).getAno());
        assertEquals(tranca1.getModelo(), trancasResponse.get(0).getModelo());
        assertEquals(tranca1.getStatus(), trancasResponse.get(0).getStatus());

        assertEquals(tranca2.getNumero(), trancasResponse.get(1).getNumero());
        assertEquals(tranca2.getLocalizacao(), trancasResponse.get(1).getLocalizacao());
        assertEquals(tranca2.getAno(), trancasResponse.get(1).getAno());
        assertEquals(tranca2.getModelo(), trancasResponse.get(1).getModelo());
        assertEquals(tranca2.getStatus(), trancasResponse.get(1).getStatus());

        assertEquals(tranca3.getNumero(), trancasResponse.get(2).getNumero());
        assertEquals(tranca3.getLocalizacao(), trancasResponse.get(2).getLocalizacao());
        assertEquals(tranca3.getAno(), trancasResponse.get(2).getAno());
        assertEquals(tranca3.getModelo(), trancasResponse.get(2).getModelo());
        assertEquals(tranca3.getStatus(), trancasResponse.get(2).getStatus());

        assertEquals(200, response.getStatus());
    }

    @Test // 16 - GET Tranca
    void getTranca_test()
    {
        BicicletaServico.deleteEntidades();

        Tranca tranca = (Tranca) BicicletaServico.getObject_mock("tranca", BicicletaServico.getBicicleta1_mock(),
                                                                 TrancaServico.getTranca1_mock());

        HttpResponse<JsonNode> response = Unirest.get(Endpoints.LOCALHOST + Endpoints.TRANCA + tranca.getId())
                                                 .asJson();

        Tranca trancaResponse = (Tranca) FuncoesJson.converterJsonParaJavaObject(response.getBody().toString(), tranca);

        assertEquals(200, response.getStatus());

        assertEquals(tranca.getNumero(), trancaResponse.getNumero());
        assertEquals(tranca.getLocalizacao(), trancaResponse.getLocalizacao());
        assertEquals(tranca.getAno(), trancaResponse.getAno());
        assertEquals(tranca.getModelo(), trancaResponse.getModelo());
        assertEquals(tranca.getStatus(), trancaResponse.getStatus());
    }

    @Test // 17 - GET Tranca (Erro)
    void getTranca_testErro()
    {
        HttpResponse<JsonNode> response = Unirest.get(Endpoints.LOCALHOST + Endpoints.TRANCA + "/80802020")
                                                 .asJson();

        assertEquals(404, response.getStatus());
    }

    @Test // 18 - GET Bicicleta Da Tranca
    void getBicicletaDaTranca_test()
    {
        BicicletaServico.deleteEntidades();

        Bicicleta bicicleta = BicicletaServico.getBicicleta1_mock();
        Tranca tranca = (Tranca) BicicletaServico.getObject_mock("tranca", bicicleta,
                                                                 TrancaServico.getTranca1_mock());

        HttpResponse<String> response = Unirest.get(Endpoints.LOCALHOST + Endpoints.TRANCA + tranca.getId() + "/" + Endpoints.BICICLETA)
                                               .asString();

        Bicicleta bicicletaResponse = (Bicicleta) FuncoesJson.converterJsonParaJavaObject(response.getBody().toString(), bicicleta);

        assertEquals(200, response.getStatus());
    }

    @Test // 19 - GET Bicicleta Da Tranca (Erro)
    void getBicicletaDaTranca_testErro() {
        HttpResponse<String> response = Unirest.get(Endpoints.LOCALHOST + Endpoints.TRANCA + UUID.randomUUID() + "/" + Endpoints.BICICLETA)
                                               .asString();

        assertEquals(422, response.getStatus());
    }
    //endregion GET

    //region POST
    @Test // 20 - POST Tranca
    void postTranca_test()
    {
        BicicletaServico.deleteEntidades();

        Tranca tranca = (Tranca) BicicletaServico.getObject_mock("tranca", BicicletaServico.getBicicleta1_mock(),
                                                                 TrancaServico.getTranca1_mock());

        HttpResponse<JsonNode> response = Unirest.post(Endpoints.LOCALHOST + Endpoints.TRANCA)
                                                 .body(FuncoesJson.gerarRequestTranca(tranca)).asJson();

        Tranca trancaResponse = (Tranca) FuncoesJson.converterJsonParaJavaObject(response.getBody().toString(), tranca);

        assertEquals(200, response.getStatus());

        assertEquals(tranca.getNumero(), trancaResponse.getNumero());
        assertEquals(tranca.getLocalizacao(), trancaResponse.getLocalizacao());
        assertEquals(tranca.getAno(), trancaResponse.getAno());
        assertEquals(tranca.getModelo(), trancaResponse.getModelo());
    }

    @Test // 21 - POST Tranca (Erro)
    void postTranca_testErro()
    {
        Tranca tranca = new Tranca (Mocks.TRANCA1_NUMERO, Mocks.TRANCA1_LOCALIZACAO, Mocks.ANO_ERRO, Mocks.TRANCA1_MODELO);
        HttpResponse<JsonNode> response = Unirest.post(Endpoints.LOCALHOST + Endpoints.TRANCA)
                                                 .body(tranca).asJson();

        assertEquals(422, response.getStatus());
    }

    @Test // 22 - POST Tranca Status
    void postTrancaStatus_test()
    {
        BicicletaServico.deleteEntidades();
        Tranca tranca = TrancaServico.getTranca1_mock();
        String[] statusTranca = {"LIVRE", "OCUPADA", "NOVA", "APOSENTADA", "REPARO_SOLICITADO", "EM_REPARO", "EXCLUIDA"};

        for (int i = 0; i < statusTranca.length; i++)
        {
            HttpResponse<JsonNode> response = Unirest.post(Endpoints.LOCALHOST + Endpoints.TRANCA + tranca.getId() +
                                                           "/status/" + statusTranca[i])
                                                     .asJson();

            Tranca trancaResponse = (Tranca) FuncoesJson.converterJsonParaJavaObject(response.getBody().toString(), tranca);

            assertEquals(200, response.getStatus());

            assertEquals(tranca.getStatus(), trancaResponse.getStatus());
        }
    }

    @Test // 23 - POST Tranca Status (Erro)
    void postTrancaStatus_testErro()
    {
        BicicletaServico.deleteEntidades();

        Tranca tranca = TrancaServico.getTranca1_mock();

        HttpResponse<JsonNode> response = Unirest.post(Endpoints.LOCALHOST + Endpoints.TRANCA + tranca.getId() +
                                                       "/status/quebrada")
                                                 .asJson();

        assertEquals(422, response.getStatus());
    }

    @Test // 24 - POST Tranca Status_IdAleatorio (Erro)
    void postTrancaStatus_idAleatorio_testErro()
    {
        HttpResponse<JsonNode> response = Unirest.post(Endpoints.LOCALHOST + Endpoints.TRANCA + UUID.randomUUID() +
                                                       "/status/quebrada")
                                                 .asJson();

        assertEquals(404, response.getStatus());
    }

    @Test // 25 - POST Tranca_IntegrarNaRede
    void postTranca_IntegrarNaRede_test()
    {
        String tranca_e_Totem = TotemServico.getTrancaTotem_mock();
        HttpResponse<JsonNode> response = Unirest.post(Endpoints.LOCALHOST + Endpoints.TRANCA + "integrarNaRede/")
                .body(tranca_e_Totem).asJson();

        assertEquals(200, response.getStatus());
    }
    //endregion POST

    //region PUT
    @Test // 26 - PUT Tranca
    void putTranca_test()
    {
        BicicletaServico.deleteEntidades();
        Tranca tranca = (Tranca) BicicletaServico.getObject_mock("tranca", BicicletaServico.getBicicleta1_mock(),
                                                                 TrancaServico.getTranca1_mock());
        HttpResponse<JsonNode> response = Unirest.put(Endpoints.LOCALHOST + Endpoints.TRANCA + tranca.getId())
                                                 .body("{" +
                                                                "\"anoDeFabricacao\":\"1995\"" +
                                                          "}")
                                                 .asJson();

        Tranca trancaResponse = (Tranca) FuncoesJson.converterJsonParaJavaObject(response.getBody().toString(), tranca);

        assertEquals(200, response.getStatus());

        assertEquals(tranca.getNumero(), trancaResponse.getNumero());
        assertEquals(tranca.getLocalizacao(), trancaResponse.getLocalizacao());
        assertEquals(tranca.getAno(), trancaResponse.getAno());
        assertEquals(tranca.getModelo(), trancaResponse.getModelo());
        assertEquals(tranca.getStatus(), trancaResponse.getStatus());
    }
    //endregion PUT

    //region DELETE
    @Test // 27 - DELETE Tranca
    void deleteTranca_test()
    {
        BicicletaServico.deleteEntidades();

        Tranca tranca = TrancaServico.getTranca1_mock();
        HttpResponse<String> response = Unirest.delete(Endpoints.LOCALHOST + Endpoints.TRANCA + tranca.getId())
                .asString();

        assertEquals(200, response.getStatus());
    }

    @Test // 28 - DELETE Tranca (Erro)
    void deleteTranca_testErro()
    {
        BicicletaServico.deleteEntidades();

        Tranca tranca = TrancaServico.getTranca1_mock();
        tranca.setBicicleta(UUID.randomUUID().toString());
        HttpResponse<String> response = Unirest.delete(Endpoints.LOCALHOST + Endpoints.TRANCA + tranca.getId())
                .asString();

        assertEquals(403, response.getStatus());
    }
    //endregion DELETE

    //endregion

    //region Totem

    //region GET
    @Test // 29 - GET Totens
    void getTotens_test()
    {
        Totem totem = TotemServico.getTotem_mock();

        HttpResponse<JsonNode> response = Unirest.get(Endpoints.LOCALHOST + Endpoints.TOTEM)
                                                 .header("accept", "application/json").asJson();

        List<Totem> totensResponse = FuncoesJson.converterJsonParaListTotem(response.getBody().toString());

        assertEquals(200, response.getStatus());
        assertEquals(totem.getLocalizacao(), totensResponse.get(0).getLocalizacao());


    }

    @Test // 30 - GET Trancas Totem
    void getTrancasTotem_test()
    {
        BicicletaServico.deleteEntidades();

        Tranca tranca = TrancaServico.getTranca1_mock();
        Totem totem = (Totem) BicicletaServico.getObject_mock("totem", BicicletaServico.getBicicleta1_mock(), tranca);

        HttpResponse<String> response = Unirest.get(Endpoints.LOCALHOST + Endpoints.TOTEM + totem.getId() + "/trancas")
                                               .asString();

        List<Tranca> trancasResponse = FuncoesJson.converterJsonParaListTranca(response.getBody().toString());

        assertEquals(200, response.getStatus());

        assertEquals(tranca.getNumero(), trancasResponse.get(0).getNumero());
        assertEquals(tranca.getLocalizacao(), trancasResponse.get(0).getLocalizacao());
        assertEquals(tranca.getAno(), trancasResponse.get(0).getAno());
        assertEquals(tranca.getModelo(), trancasResponse.get(0).getModelo());
        assertEquals(tranca.getStatus(), trancasResponse.get(0).getStatus());
    }

    @Test // 31 - GET Bicicletas Totem
    void getBicicletasTotem_test()
    {
        BicicletaServico.deleteEntidades();

        Bicicleta bicicleta = BicicletaServico.getBicicleta1_mock();
        Totem totem = (Totem) BicicletaServico.getObject_mock("totem", bicicleta, TrancaServico.getTranca1_mock());

        HttpResponse<String> response = Unirest.get(Endpoints.LOCALHOST + Endpoints.TOTEM + totem.getId() + "/bicicletas")
                                               .asString();

        List<Bicicleta> bicicletasResponse = FuncoesJson.converterJsonParaListBicicleta(response.getBody().toString());

        assertEquals(200, response.getStatus());

        assertEquals(bicicleta.getMarca(), bicicletasResponse.get(0).getMarca());
        assertEquals(bicicleta.getModelo(), bicicletasResponse.get(0).getModelo());
        assertEquals(bicicleta.getAno(), bicicletasResponse.get(0).getAno());
        assertEquals(bicicleta.getNumero(), bicicletasResponse.get(0).getNumero());
        assertEquals(bicicleta.getStatus(), bicicletasResponse.get(0).getStatus());
    }

    @Test // 32 - GET Bicicletas Totem (Erro)
    void getBicicletasTotem_testErro()
    {
        HttpResponse<String> response = Unirest.get(Endpoints.LOCALHOST + Endpoints.TOTEM + UUID.randomUUID() + "/bicicletas")
                                               .asString();

        assertEquals(404, response.getStatus());
    }
    //endregion GET

    //region POST
    @Test // 33 - POST Totem
    void postTotem_test()
    {
        BicicletaServico.deleteEntidades();
        Totem totem = TotemServico.getTotem_mock();

        HttpResponse<JsonNode> response = Unirest.post(Endpoints.LOCALHOST + Endpoints.TOTEM)
                                                 .body(FuncoesJson.gerarRequestTotem(totem)).asJson();

        Totem totemResponse = (Totem) FuncoesJson.converterJsonParaJavaObject(response.getBody().toString(), totem);

        assertEquals(200, response.getStatus());

        assertEquals(totem.getLocalizacao(), totemResponse.getLocalizacao());
    }
    //endregion POST

    //region PUT
    @Test // 34 - PUT Totem
    void putTotem_test()
    {
        BicicletaServico.deleteEntidades();
        Totem totem = TotemServico.getTotem_mock();

        HttpResponse<String> response = Unirest.put(Endpoints.LOCALHOST + Endpoints.TOTEM + totem.getId())
                                               .body(FuncoesJson.gerarRequestTotem(totem))
                                               .asString();

        Totem totemResponse = (Totem) FuncoesJson.converterJsonParaJavaObject(response.getBody().toString(), totem);

        assertEquals(200, response.getStatus());

        assertEquals(totem.getLocalizacao(), totemResponse.getLocalizacao());
    }

    @Test // 35 - PUT Totem (Erro)
    void putTotem_testErro()
    {
        String[] objetos = {"bicicleta", "tranca", "totem"};

        for (int i = 0; i < objetos.length; i++)
        {
            HttpResponse<String> response = Unirest.put(Endpoints.LOCALHOST + objetos[i] + "/" + UUID.randomUUID())
                                                   .body("{" +
                                                                "\"localizacao\":\"coordenadasMockadas\"" +
                                                            "}")
                                                   .asString();

            assertEquals(404, response.getStatus());
        }
    }
    //endregion PUT

    //region DELETE
    @Test // 36 - DELETE Totem
    void deleteTotem_test()
    {
        BicicletaServico.deleteEntidades();

        Totem totem = TotemServico.getTotem_mock();
        HttpResponse<String> response = Unirest.delete(Endpoints.LOCALHOST + Endpoints.TOTEM + totem.getId())
                                               .asString();

        assertEquals(200, response.getStatus());
    }

    @Test // 37 - DELETE Totem (Erro)
    void deleteTotem_testErro()
    {
        Totem totem = TotemServico.getTotem_mock();
        Tranca tranca = new Tranca(9, "coordenadasMockadas", "1000", "m0d3l0");
        totem.addTranca(tranca);

        HttpResponse<String> response = Unirest.delete(Endpoints.LOCALHOST + Endpoints.TOTEM + totem.getId())
                                               .asString();

        assertEquals(403, response.getStatus());
    }
    //endregion DELETE

    //endregion Totem

    //region Objeto
    @Test // 38 - DELETE Objeto (Erro)
    void deleteObjeto_testErro()
    {
        String[] objetos = {"bicicleta", "totem"};

        for (int i = 0; i < objetos.length; i++) {
            HttpResponse<String> response = Unirest.delete(Endpoints.LOCALHOST + objetos[i] + "/" + UUID.randomUUID())
                                                   .asString();

            assertEquals(404, response.getStatus());
        }
    }
    //endregion Objeto

    //endregion Testes
}