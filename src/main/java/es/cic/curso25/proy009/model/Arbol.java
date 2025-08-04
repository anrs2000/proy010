package es.cic.curso25.proy009.model;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import es.cic.curso25.proy009.exceptiones.CreacionSecurityException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Version;

@Entity
public class Arbol {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Version
    private Long version;

    private double altura;

    @OneToMany(cascade = {CascadeType.ALL }, mappedBy = "arbol", orphanRemoval = true)
    @JsonManagedReference
    private List<Rama> ramas = new ArrayList<>();

    private boolean caducifolio;

    //Método para agregar una relación bidireccionalmente en el momento de crear una rama en un arbol
    public void addRama(Rama rama) {
        if (rama == null) {
            throw new IllegalArgumentException("La rama no puede ser null");
        }
        ramas.add(rama);
        rama.setArbol(this);
    }

    //Método para eliminar la relación bidireccionalmente en el momento de eliminar una rama de un árbol (y, por el orphanremove, la rama huérfana desaparecerá de la BD)
    public void removeRama(Rama rama) {
        ramas.remove(rama);
        rama.setArbol(null);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public double getAltura() {
        return altura;
    }

    public void setAltura(double altura) {
        this.altura = altura;
    }

    public List<Rama> getRamas() {
        return ramas;
    }

    //Actualización del listado de ramas, incluyendo las referencias de árbol a rama y de rama a árbol
    public void setRamas(List<Rama> ramas) {
        //Quitamos las referencias actuales
        Iterator<Rama> iterator = this.ramas.iterator();
        while(iterator.hasNext()){
            Rama rama = iterator.next();
            rama.setArbol(null); //Quitamos la referencia al padre del hijo
            iterator.remove(); //Y la referencia al hijo del padre
        }

        //Agregamos las nuevas relaciones bidireccionalmente, utilizando el método add
        if(ramas != null){
            for(Rama rama : ramas){
                addRama(rama);
            }
        }
    }

    public boolean isCaducifolio() {
        return caducifolio;
    }

    public void setCaducifolio(boolean caducifolio) {
        this.caducifolio = caducifolio;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((id == null) ? 0 : id.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Arbol other = (Arbol) obj;
        if (id == null) {
            if (other.id != null)
                return false;
        } else if (!id.equals(other.id))
            return false;
        return true;
    }

    @Override
    public String toString() {
        return "Arbol [id=" + id + ", version=" + version + ", altura=" + altura + ", ramas=" + ramas + ", caducifolio="
                + caducifolio + "]";
    }

}
