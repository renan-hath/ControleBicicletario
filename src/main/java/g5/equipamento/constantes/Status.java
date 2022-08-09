package g5.equipamento.constantes;

public class Status
{
    public enum Bicicleta
    {
        DISPONIVEL("Disponível"),
        EM_USO("Em uso"),
        NOVA("Nova"),
        APOSENTADA("Aposentada"),
        REPARO_SOLICITADO("Reparo solicitado"),
        EM_REPARO("Em reparo"),
        EXCLUIDA("Excluída");

        private final String status;

        private Bicicleta(String status)
        {
            this.status = status;
        }
    }

    public enum Tranca
    {
        LIVRE("Livre"),
        OCUPADA("Ocupada"),
        NOVA("Nova"),
        APOSENTADA("Aposentada"),
        REPARO_SOLICITADO("Reparo solicitado"),
        EM_REPARO("Em reparo"),
        EXCLUIDA("Excluída");

        private final String status;

        private Tranca(String status)
        {
            this.status = status;
        }
    }

    public enum TrancaAcao
    {
        DESTRANCAR("Destrancada"),
        TRANCAR("Trancada");

        private final String status;

        private TrancaAcao(String status) { this.status = status; }
    }
}
