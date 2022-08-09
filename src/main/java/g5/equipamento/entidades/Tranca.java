package g5.equipamento.entidades;

import g5.equipamento.constantes.Status;
import java.util.UUID;

public class Tranca
{
    //region Propriedades
    private String id;
    private String bicicleta;
    private Integer numero;
    private String localizacao;
    private String anoDeFabricacao;
    private String modelo;
    private Status.Tranca status;
    //endregion Propriedades

    //region Construtor
    public Tranca (Integer numero, String localizacao, String anoDeFabricacao, String modelo)
    {
        this.id = UUID.randomUUID().toString();
        this.numero = numero;
        this.localizacao = localizacao;
        this.anoDeFabricacao = anoDeFabricacao;
        this.modelo = modelo;
        this.status = Status.Tranca.NOVA;
    }
    //endregion Construtor

    //region Getters e setters
    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getIdBicicleta()
    {
        return bicicleta;
    }

    public void setBicicleta(String idBicicleta)
    {
        this.bicicleta = idBicicleta;
    }

    public Integer getNumero()
    {
        return numero;
    }

    public void setNumero(Integer numero)
    {
        this.numero = numero;
    }

    public String getLocalizacao()
    {
        return localizacao;
    }

    public void setLocalizacao(String localizacao)
    {
        this.localizacao = localizacao;
    }

    public String getAnoDeFabricacao()
    {
        return anoDeFabricacao;
    }

    public void setAnoDeFabricacao(String anoDeFabricacao)
    {
        this.anoDeFabricacao = anoDeFabricacao;
    }

    public String getModelo()
    {
        return modelo;
    }

    public void setModelo(String modelo)
    {
        this.modelo = modelo;
    }

    public Status.Tranca getStatus()
    {
        return status;
    }

    public void setStatus(Status.Tranca status)
    {
        this.status = status;
    }
    //endregion Getters e setters
}
