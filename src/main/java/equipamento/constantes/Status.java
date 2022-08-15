package equipamento.constantes;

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

        private final String valor;

        @Override
        public String toString()
        {
            return valor;
        }

        public static String getNomePorValor(String valor)
        {
            for (Bicicleta statusBicicleta : Bicicleta.values())
            {
                if (statusBicicleta.toString().equals(valor))
                    return statusBicicleta.name();
            }

            return null;
        }

        private Bicicleta(String status)
        {
            this.valor = status;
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

        private final String valor;

        @Override
        public String toString()
        {
            return valor;
        }

        public static String getNomePorValor(String valor)
        {
            for (Tranca statusTranca : Tranca.values())
            {
                if (statusTranca.toString().equals(valor))
                    return statusTranca.name();
            }

            return null;
        }

        private Tranca(String status)
        {
            this.valor = status;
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
