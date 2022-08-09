package g5.aluguel.servicos;

import g5.equipamento.constantes.Retornos;

public class DevolucaoServico
{
    private DevolucaoServico() {}


    /* Método falso do microsserviço Aluguel */
    public static String postDevolucao(String body)
    {
        // Se ID de tranca ou ID de bicicleta no body for nulo
        if (body == null)
            return Retornos.DADOS_INVALIDOS;
        // Altera estado da tranca
        // Calcula possíveis custos adicionais a serem pagos pelo ciclista
        // Recorre a fila de cobrança para realizá-lo
        // Notifica o ciclista da devolução e taxa a ser paga

        return "Devolução realizada";
    }
}
