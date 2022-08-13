package equipamento;

import equipamento.constantes.Endpoints;
import equipamento.controles.BicicletaControle;
import equipamento.controles.TotemControle;
import equipamento.controles.TrancaControle;
import io.javalin.Javalin;
import io.javalin.apibuilder.ApiBuilder;

import static io.javalin.apibuilder.ApiBuilder.path;
import static io.javalin.apibuilder.ApiBuilder.get;
import static io.javalin.apibuilder.ApiBuilder.post;
import static io.javalin.apibuilder.ApiBuilder.put;
import static io.javalin.apibuilder.ApiBuilder.delete;

public class Aplicacao
{
    private Javalin app = Javalin.create(config ->
                                         config.defaultContentType =
                                         "application/json").
                                         routes(() ->
    //region Endpoints
    {
        path(Endpoints.BICICLETA,                            () -> ApiBuilder.get(BicicletaControle::getBicicletas));
        path(Endpoints.BICICLETA,                            () -> post(BicicletaControle::postBicicleta));
        path(Endpoints.BICICLETA + "/integrarNaRede",   () -> post(BicicletaControle::postBicicleta_IntegrarNaRede));
        path(Endpoints.BICICLETA + "/retirarDaRede",    () -> post(BicicletaControle::postBicicleta_RetirarDaRede));
        path(Endpoints.BICICLETA_ID,                         () -> get(BicicletaControle::getBicicleta));
        path(Endpoints.BICICLETA_ID,                         () -> put(BicicletaControle::putBicicleta));
        path(Endpoints.BICICLETA_ID,                         () -> delete(BicicletaControle::deleteBicicleta));
        path(Endpoints.BICICLETA_ID + "/status/{acao}", () -> post(BicicletaControle::postBicicletaStatus));
        path(Endpoints.TOTEM,                                () -> ApiBuilder.get(TotemControle::getTotens));
        path(Endpoints.TOTEM,                                () -> post(TotemControle::postTotem));
        path(Endpoints.TRANCA + "/integrarNaRede",      () -> ApiBuilder.post(TrancaControle::postTranca_IntegrarNaRede));
        path(Endpoints.TRANCA + "/retirarDaRede",       () -> post(TrancaControle::postTranca_RetirarDaRede));
        path(Endpoints.TOTEM_ID,                             () -> put(TotemControle::putTotem));
        path(Endpoints.TOTEM_ID,                             () -> delete(TotemControle::deleteTotem));
        path(Endpoints.TOTEM_ID + "/trancas",           () -> get(TotemControle::getTrancasTotem));
        path(Endpoints.TOTEM_ID + "/bicicletas",        () -> get(TotemControle::getBicicletasTotem));
        path(Endpoints.TRANCA,                               () -> get(TrancaControle::getTrancas));
        path(Endpoints.TRANCA,                               () -> post(TrancaControle::postTranca));
        path(Endpoints.TRANCA_ID,                            () -> get(TrancaControle::getTranca));
        path(Endpoints.TRANCA_ID,                            () -> put(TrancaControle::putTranca));
        path(Endpoints.TRANCA_ID,                            () -> delete(TrancaControle::deleteTranca));
        path(Endpoints.TRANCA_ID + "/bicicleta",        () -> get(TrancaControle::getBicicletaDaTranca));
        path(Endpoints.TRANCA_ID + "/status/{acao}",    () -> post(TrancaControle::postTrancaStatus));
    });
    //endregion Endpoints

    //region Métodos da aplicação
    public void iniciar(int port)
    {
        this.app.start(port);
    }

    public void parar()
    {
        this.app.stop();
    }

    // Método Javalin para ouvir na porta correta
    public static int getHerokuAssignedPort() {
        String herokuPort = System.getenv("PORT");

        if (herokuPort != null) {
            return Integer.parseInt(herokuPort);
        }

        return 7000;
    }
    //endregion Métodos da aplicação
}
