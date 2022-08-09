package g5.equipamento.entidades;

import g5.equipamento.constantes.Status;
import java.util.UUID;

public class Bicicleta
{
    //region Propriedades
    private String id;
    private String marca;
    private String modelo;
    private String ano;
    private Integer numero;
    private Status.Bicicleta status;
    //endregion Propriedades

    //region Construtor
    public Bicicleta(String marca, String modelo, String ano, Integer numero)
    {
        this.id = UUID.randomUUID().toString();
        this.marca = marca;
        this.modelo = modelo;
        this.ano = ano;
        this.numero = numero;
        this.status = Status.Bicicleta.NOVA;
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

    public String getMarca()
    {
        return marca;
    }

    public void setMarca(String marca)
    {
        this.marca = marca;
    }

    public String getModelo()
    {
        return modelo;
    }

    public void setModelo(String modelo)
    {
        this.modelo = modelo;
    }

    public String getAno()
    {
        return ano;
    }

    public void setAno(String ano)
    {
        this.ano = ano;
    }

    public Integer getNumero()
    {
        return numero;
    }

    public void setNumero(Integer numero)
    {
        this.numero = numero;
    }

    public Status.Bicicleta getStatus()
    {
        return status;
    }

    public void setStatus(Status.Bicicleta status)
    {
        this.status = status;
    }
    //endregion Getters e setters
}
