package es.ucm.fdi.ici.c2627.practica4.GIRM_OGA_LIN_LING;

import es.ucm.fdi.ici.c2627.practica4.GIRM_OGA_LIN_LING.v3MsPacMan.MsPacManv3;
import pacman.controllers.PacmanController;
import pacman.game.Constants.MOVE;
import pacman.game.Game;
import es.ucm.fdi.ici.c2627.practica4.GIRM_OGA_LIN_LING.v2MsPacMan.MsPacManv2;

/**
 * Controlador de Ms. Pac-Man.
 * La reentrega usa v3. La v2 sigue disponible para comparar.
 */
public class MsPacMan extends PacmanController {

    private final PacmanController controlador;

    public MsPacMan() {
        this(new MsPacManv3());
    }

    public MsPacMan(PacmanController version) {
        this.controlador = version;
        setName("MsPacMan GIRM_OGA_LIN_LING");
        setTeam("GIRM_OGA_LIN_LING");
    }

    public MsPacMan(String fcl) {
        this("mspacman-v3.fcl".equals(fcl) ? new MsPacManv3(fcl) : new MsPacManv2(fcl));
    }

    @Override
    public void preCompute(String rival) {
        controlador.preCompute(rival);
    }

    @Override
    public MOVE getMove(Game game, long timeDue) {
        return controlador.getMove(game, timeDue);
    }
}
