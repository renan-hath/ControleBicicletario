package g5.equipamento.entidades;

import java.util.ArrayList;
import java.util.UUID;

public class Totem
{
    //region Propriedades
    private String id;
    private String localizacao;
    private ArrayList<Bicicleta> bicicletas;
    private ArrayList<Tranca> trancas;
    //endregion Propriedades

    //region Construtor
    public Totem (String localizacao)
    {
        this.id = UUID.randomUUID().toString();
        this.localizacao = localizacao;
        this.bicicletas = new ArrayList<Bicicleta>();
        this.trancas = new ArrayList<Tranca>();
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

    public String getLocalizacao()
    {
        return localizacao;
    }

    public void setLocalizacao(String localizacao)
    {
        this.localizacao = localizacao;
    }

    public ArrayList<Bicicleta> getBicicletas()
    {
        return bicicletas;
    }

    public void setBicicletas(ArrayList<Bicicleta> bicicletas)
    {
        this.bicicletas = bicicletas;
    }

    public void addBicicleta(Bicicleta bicicleta)
    {
        this.bicicletas.add(bicicleta);
    }

    public ArrayList<Tranca> getTrancas()
    {
        return trancas;
    }

    public void setTrancas(ArrayList<Tranca> trancas)
    {
        this.trancas = trancas;
    }

    public void addTranca(Tranca tranca)
    {
        this.trancas.add(tranca);
    }

    //endregion Getters e setters
}
