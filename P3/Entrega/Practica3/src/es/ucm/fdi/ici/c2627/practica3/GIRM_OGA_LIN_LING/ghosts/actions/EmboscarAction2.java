
package es.ucm.fdi.ici.c2627.practica3.GIRM_OGA_LIN_LING.ghosts.actions;

import es.ucm.fdi.ici.rules.RulesAction;
import jess.Fact;
import pacman.game.Constants.GHOST;
import pacman.game.Constants.MOVE;
import pacman.game.Game;

/** Interceptacion mediante prediccion real de la posicion de Pac-Man. */
public class EmboscarAction2 implements RulesAction {

    private final GHOST yo;

    public EmboscarAction2(GHOST yo) {
        this.yo = yo;
    }

    @Override
    public MOVE execute(Game game) {
        return LogicaFantasma.emboscarPrediccion(game, yo);
    }

    @Override
    public void parseFact(Fact actionFact) { }

    @Override
    public String getActionId() {
        return "emboscarPrediccion";
    }
}
