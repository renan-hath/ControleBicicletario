package equipamento.constantes;

public class Endpoints
{
    private Endpoints () {}


    public static final String BICICLETA = "bicicleta/";
    public static final String BICICLETA_ID = "bicicleta/{id}";

    public static final String TOTEM = "totem/";
    public static final String TOTEM_ID = "totem/{id}";

    public static final String TRANCA = "tranca/";
    public static final String TRANCA_ID = "tranca/{id}";

    public static final String ENDERECO = "http://localhost:";
    public static final String PORTA = "7010/";
    public static final String LOCALHOST = ENDERECO + PORTA;

    public static final String MICROSSERVICO_ALUGUEL_DEVOLUCAO = "https://scb-pm.herokuapp.com/devolucao";
    public static final String MICROSSERVICO_EXTERNO_ENVIAREMAIL = "https://pm-externo.herokuapp.com/enviarEmail";
}
