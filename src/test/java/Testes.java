import g5.equipamento.constantes.Endpoints;
import g5.equipamento.constantes.Status;
import g5.equipamento.controles.Aplicacao;
import g5.equipamento.entidades.Bicicleta;
import g5.equipamento.entidades.Totem;
import g5.equipamento.entidades.Tranca;
import g5.equipamento.servicos.BicicletaServico;
import g5.equipamento.servicos.TotemServico;
import g5.equipamento.servicos.TrancaServico;
import io.javalin.Javalin;
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.UUID;

public class Testes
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
        HttpResponse<JsonNode> response = Unirest.get(Endpoints.LOCALHOST + Endpoints.BICICLETA)
                                                 .header("accept", "application/json").asJson();

        assertEquals(200, response.getStatus());
    }

    @Test // 2 - GET Bicicleta
    void getBicicleta_test()
    {
        String idBicicleta = ((Bicicleta) BicicletaServico.adicionarMock("bicicleta")).getId();
        HttpResponse<JsonNode> response = Unirest.get(Endpoints.LOCALHOST + Endpoints.BICICLETA + idBicicleta)
                                                 .asJson();

        assertEquals(200, response.getStatus());
    }

    @Test // 3 - GET Bicicleta (Erro)
    void getBicicleta_testErro()
    {
        HttpResponse<JsonNode> response = Unirest.get(Endpoints.LOCALHOST + Endpoints.BICICLETA + "/8888888")
                                                 .header("accept", "application/json").asJson();

        assertEquals(404, response.getStatus());
    }
    //endregion GET

    //region POST
    @Test // 4 - POST Bicicleta
    void postBicicleta_test()
    {
        Bicicleta bicicleta = new Bicicleta("Marca", "M0D3L0", "2022", 5);
        HttpResponse<JsonNode> response = Unirest.post(Endpoints.LOCALHOST + Endpoints.BICICLETA)
                                                 .body(bicicleta).asJson();

        assertEquals(200, response.getStatus());
    }

    @Test // 5 - POST Bicicleta (Erro)
    void postBicicleta_testErro()
    {
        Bicicleta bicicleta = new Bicicleta("Marca", "M0D3L0", "ZZZZ", 5);
        HttpResponse<JsonNode> response = Unirest.post(Endpoints.LOCALHOST + Endpoints.BICICLETA)
                                                 .body(bicicleta).asJson();

        assertEquals(422, response.getStatus());
    }

    @Test // 6 - POST Bicicleta_IntegrarNaRede
    void postBicicleta_IntegrarNaRede_test()
    {
        String tranca_e_Bicicleta = BicicletaServico.getTrancaBicicleta_mock();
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
        Bicicleta bicicleta = BicicletaServico.getBicicleta_mock();
        String[] statusBicicleta = {"DISPONIVEL", "EM_USO", "APOSENTADA", "REPARO_SOLICITADO", "EM_REPARO", "EXCLUIDA"};

        for (int i = 0; i < statusBicicleta.length; i++)
        {
            HttpResponse<JsonNode> response = Unirest.post(Endpoints.LOCALHOST + Endpoints.BICICLETA +
                                                          bicicleta.getId() + "/status/" + statusBicicleta[i])
                                                     .asJson();

            assertEquals(200, response.getStatus());
        }
    }

    @Test // 9 - POST Bicicleta Status (Erro)
    void postBicicletaStatus_testErro()
    {
        Bicicleta bicicleta = BicicletaServico.getBicicleta_mock();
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
        Bicicleta bicicleta = (Bicicleta) BicicletaServico.adicionarMock("bicicleta");
        HttpResponse<String> response = Unirest.put(Endpoints.LOCALHOST + Endpoints.BICICLETA + bicicleta.getId())
                                               .body("{" +
                                                            "\"ano\":\"2017\"" +
                                                        "}")
                                               .asString();

        assertEquals(200, response.getStatus());
    }
    //endregion PUT

    //region DELETE
    @Test // 12 - DELETE Bicicleta
    void deleteBicicleta_test()
    {
        Bicicleta bicicleta = BicicletaServico.getBicicleta_mock();
        Tranca tranca = TrancaServico.getTranca_mock();
        tranca.setBicicleta(bicicleta.getId());

        HttpResponse<String> response = Unirest.delete(Endpoints.LOCALHOST + Endpoints.BICICLETA + bicicleta.getId())
                                               .asString();

        assertEquals(200, response.getStatus());
    }

    @Test // 13 - DELETE Bicicleta (Erro)
    void deleteBicicleta_testErro()
    {
        Bicicleta bicicleta = (Bicicleta) BicicletaServico.adicionarMock("bicicleta");
        HttpResponse<String> response = Unirest.delete(Endpoints.LOCALHOST + Endpoints.BICICLETA + bicicleta.getId())
                                               .asString();

        assertEquals(403, response.getStatus());
    }

    @Test // 14 - DELTE Bicicleta_EmUso (Erro)
    void deleteBicicletaEmUso_testErro()
    {
        Bicicleta bicicleta = (Bicicleta) BicicletaServico.adicionarMock("bicicleta");
        bicicleta.setStatus(Status.Bicicleta.EM_USO);
        HttpResponse<String> response = Unirest.delete(Endpoints.LOCALHOST + Endpoints.BICICLETA + bicicleta.getId())
                                               .asString();

        assertEquals(403, response.getStatus());
    }
    //endregion DELETE

    //endregion Bicicleta

    //region Tranca

    //region GET
    @Test // 15 - GET Trancas (Erro)
    void getTrancas_testErro()
    {
        HttpResponse<JsonNode> response = Unirest.get(Endpoints.LOCALHOST + Endpoints.TRANCA)
                                                 .header("accept", "application/json").asJson();

        assertEquals(200, response.getStatus());
    }

    @Test // 16 - GET Tranca
    void getTranca_test()
    {
        String idTranca = ((Tranca) BicicletaServico.adicionarMock("tranca")).getId();
        HttpResponse<JsonNode> response = Unirest.get(Endpoints.LOCALHOST + Endpoints.TRANCA + idTranca)
                                                 .asJson();

        assertEquals(200, response.getStatus());
    }

    @Test // 17 - GET Tranca (Erro)
    void getTranca_testErro()
    {
        HttpResponse<JsonNode> response = Unirest.get(Endpoints.LOCALHOST + Endpoints.TRANCA + "/80802020")
                                                 .asJson();

        assertEquals(404, response.getStatus());
    }

    @Test // 18 - GET Bicicleta Da Tranca
    void getBicicletaDaTranca_test() {
        Tranca tranca = (Tranca) BicicletaServico.adicionarMock("tranca");
        HttpResponse<String> response = Unirest.get(Endpoints.LOCALHOST + Endpoints.TRANCA + tranca.getId() + "/" + Endpoints.BICICLETA)
                                               .asString();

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
        Tranca tranca = new Tranca (2, "Mockado", "2000", "Mockado");
        HttpResponse<JsonNode> response = Unirest.post(Endpoints.LOCALHOST + Endpoints.TRANCA)
                                                 .body(tranca).asJson();

        assertEquals(200, response.getStatus());
    }

    @Test // 21 - POST Tranca (Erro)
    void postTranca_testErro()
    {
        Tranca tranca = new Tranca (2, "Mockado", "ZZZZ", "Mockado");
        HttpResponse<JsonNode> response = Unirest.post(Endpoints.LOCALHOST + Endpoints.TRANCA)
                                                 .body(tranca).asJson();

        assertEquals(422, response.getStatus());
    }

    @Test // 22 - POST Tranca Status
    void postTrancaStatus_test()
    {
        Tranca tranca = TrancaServico.getTranca_mock();
        String[] statusTranca = {"LIVRE", "OCUPADA", "NOVA", "APOSENTADA", "REPARO_SOLICITADO", "EM_REPARO", "EXCLUIDA"};

        for (int i = 0; i < statusTranca.length; i++)
        {
            HttpResponse<JsonNode> response = Unirest.post(Endpoints.LOCALHOST + Endpoints.TRANCA + tranca.getId() +
                                                           "/status/" + statusTranca[i])
                                                     .asJson();

            assertEquals(200, response.getStatus());
        }
    }

    @Test // 23 - POST Tranca Status (Erro)
    void postTrancaStatus_testErro()
    {
        Tranca tranca = TrancaServico.getTranca_mock();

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
        Tranca tranca = (Tranca) BicicletaServico.adicionarMock("tranca");
        HttpResponse<JsonNode> response = Unirest.put(Endpoints.LOCALHOST + Endpoints.TRANCA + tranca.getId())
                                                 .body("{" +
                                                                "\"anoDeFabricacao\":\"1995\"" +
                                                          "}")
                                                 .asJson();

        assertEquals(200, response.getStatus());
    }
    //endregion PUT

    //region DELETE
    @Test // 27 - DELETE Tranca
    void deleteTranca_test()
    {
        Tranca tranca = TrancaServico.getTranca_mock();
        HttpResponse<String> response = Unirest.delete(Endpoints.LOCALHOST + Endpoints.TRANCA + tranca.getId())
                .asString();

        assertEquals(200, response.getStatus());
    }

    @Test // 28 - DELETE Tranca (Erro)
    void deleteTranca_testErro()
    {
        Tranca tranca = TrancaServico.getTranca_mock();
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
        HttpResponse<JsonNode> response = Unirest.get(Endpoints.LOCALHOST + Endpoints.TOTEM)
                                                 .header("accept", "application/json").asJson();

        assertEquals(200, response.getStatus());
    }

    @Test // 30 - GET Trancas Totem
    void getTrancasTotem_test()
    {
        Totem totem = (Totem) BicicletaServico.adicionarMock("totem");
        HttpResponse<String> response = Unirest.get(Endpoints.LOCALHOST + Endpoints.TOTEM + totem.getId() + "/trancas")
                                               .asString();

        assertEquals(200, response.getStatus());
    }

    @Test // 31 - GET Bicicletas Totem
    void getBicicletasTotem_test()
    {
        Totem totem = (Totem) BicicletaServico.adicionarMock("totem");
        HttpResponse<String> response = Unirest.get(Endpoints.LOCALHOST + Endpoints.TOTEM + totem.getId() + "/bicicletas")
                                               .asString();

        assertEquals(200, response.getStatus());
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
        Totem totem = new Totem("totemMockado");
        HttpResponse<JsonNode> response = Unirest.post(Endpoints.LOCALHOST + Endpoints.TOTEM)
                                                 .body(totem).asJson();

        assertEquals(200, response.getStatus());
    }
    //endregion POST

    //region PUT
    @Test // 34 - PUT Totem
    void putTotem_test()
    {
        Totem totem = (Totem) BicicletaServico.adicionarMock("totem");
        HttpResponse<String> response = Unirest.put(Endpoints.LOCALHOST + Endpoints.TOTEM + totem.getId())
                                               .body("{" +
                                                          "\"localizacao\":\"coordenadasMockadas\"" +
                                                        "}")
                                               .asString();

        assertEquals(200, response.getStatus());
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