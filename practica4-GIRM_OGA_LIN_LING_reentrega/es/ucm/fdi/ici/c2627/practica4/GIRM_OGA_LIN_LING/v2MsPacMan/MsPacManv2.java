package es.ucm.fdi.ici.c2627.practica4.GIRM_OGA_LIN_LING.v2MsPacMan;

import java.nio.file.Files;
import java.nio.file.Path;
import es.ucm.fdi.ici.Action;
import es.ucm.fdi.ici.c2627.practica4.GIRM_OGA_LIN_LING.MaxActionSelector;
import es.ucm.fdi.ici.fuzzy.FuzzyEngine;
import pacman.controllers.PacmanController;
import pacman.game.Constants.MOVE;
import pacman.game.Game;

public class MsPacManv2 extends PacmanController {

    static final String FCL_PATH = "bin/es/ucm/fdi/ici/c2627/practica4/GIRM_OGA_LIN_LING/v2MsPacMan/";

    private final FuzzyEngine motor;

    public MsPacManv2() {
        this("mspacman-v2.fcl");
    }

    public MsPacManv2(String ficheroFcl) {
        setName("MsPacMan GIRM_OGA_LIN_LING");
        setTeam("GIRM_OGA_LIN_LING");
        Action[] acciones = { new ComerAction(), new HuirAction(), new IrAPPillAction(), new PerseguirAction() };
        Path ruta = Path.of(FCL_PATH, ficheroFcl);
        if (!Files.isRegularFile(ruta)) ruta = Path.of("Practica4").resolve(ruta);
        motor = new FuzzyEngine("MSPACMAN", ruta.toString(), "MsPacMan", new MaxActionSelector(acciones));
    }

    public FuzzyEngine getMotor() { return motor; }

    @Override
    public MOVE getMove(Game game, long timeDue) {
        MsPacManInputV2 input = new MsPacManInputV2(game);
        return motor.run(input.getFuzzyValues(), game);
    }
}
