package equipamento.entidades;

import equipamento.constantes.Status;
import java.util.UUID;

public class Tranca
{
    //region Propriedades
    private String id;
    private String bicicleta;
    private Integer numero;
    private String localizacao;
    private String ano;
    private String modelo;
    private String status;
    //endregion Propriedades

    //region Construtor
    public Tranca (Integer numero, String localizacao, String ano, String modelo)
    {
        this.id = UUID.randomUUID().toString();
        this.numero = numero;
        this.localizacao = localizacao;
        this.ano = ano;
        this.modelo = modelo;
        this.status = Status.Tranca.NOVA.toString();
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

    public String getAno()
    {
        return ano;
    }

    public void setAno(String ano)
    {
        this.ano = ano;
    }

    public String getModelo()
    {
        return modelo;
    }

    public void setModelo(String modelo)
    {
        this.modelo = modelo;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(Status.Tranca status)
    {
        this.status = status.toString();
    }
    //endregion Getters e setters
}
