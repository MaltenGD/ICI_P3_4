
package es.ucm.fdi.ici.c2627.practica3.GIRM_OGA_LIN_LING.ghosts.actions;

import es.ucm.fdi.ici.rules.RulesAction;
import jess.Fact;
import pacman.game.Constants.GHOST;
import pacman.game.Constants.MOVE;
import pacman.game.Game;

/**
 * Accion para controlar las pildoras restantes.
 */
public class ControlarPillsAction implements RulesAction {

    private final GHOST yo;

    public ControlarPillsAction(GHOST yo) {
        this.yo = yo;
    }

    @Override
    public MOVE execute(Game game) {
        // Movimiento de reserva hacia Pac-Man.
        return LogicaFantasma.perseguir(game, yo);
    }

    @Override
    public void parseFact(Fact actionFact) {
    }

    @Override
    public String getActionId() {
        return "controlarPills";
    }
}
