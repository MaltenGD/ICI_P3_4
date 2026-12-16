package es.ucm.fdi.ici.c2627.practica4.GIRM_OGA_LIN_LING.v3MsPacMan;

import es.ucm.fdi.ici.Action;
import pacman.game.Constants.DM;
import pacman.game.Constants.MOVE;
import pacman.game.Game;

// no cambiamos de pildora despues de calcular la ventaja
final class IrAPPillAction implements Action {
    int objetivo = -1;

    @Override
    public MOVE execute(Game game) {
        if (objetivo < 0) return MOVE.NEUTRAL;
        return game.getApproximateNextMoveTowardsTarget(game.getPacmanCurrentNodeIndex(),
                objetivo, game.getPacmanLastMoveMade(), DM.PATH);
    }

    @Override
    public String getActionId() { return "irAPPill"; }

    @Override
    public String toString() { return getActionId(); }
}
