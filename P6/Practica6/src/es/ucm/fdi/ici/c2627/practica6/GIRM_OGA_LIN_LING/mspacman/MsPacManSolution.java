
package es.ucm.fdi.ici.c2627.practica6.GIRM_OGA_LIN_LING.mspacman;

import es.ucm.fdi.gaia.jcolibri.cbrcore.Attribute;
import es.ucm.fdi.gaia.jcolibri.cbrcore.CaseComponent;

public class MsPacManSolution implements CaseComponent {

    Integer id;
    Accion action;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Accion getAction() {
        return action;
    }

    public void setAction(Accion action) {
        this.action = action;
    }

    @Override
    public Attribute getIdAttribute() {
        return new Attribute("id", MsPacManSolution.class);
    }

    @Override
    public String toString() {
        return "MsPacManSolution [id=" + id
                + ", action=" + action + "]";
    }
}
