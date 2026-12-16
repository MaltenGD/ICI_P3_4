package es.ucm.fdi.ici.c2627.practica4.GIRM_OGA_LIN_LING.v3MsPacMan;

import es.ucm.fdi.ici.c2627.practica4.GIRM_OGA_LIN_LING.v2MsPacMan.ComerAction;
import es.ucm.fdi.ici.c2627.practica4.GIRM_OGA_LIN_LING.v2MsPacMan.HuirAction;
import es.ucm.fdi.ici.c2627.practica4.GIRM_OGA_LIN_LING.v2MsPacMan.PerseguirAction;
import es.ucm.fdi.ici.Action;
import java.nio.file.Files;
import java.nio.file.Path;
import es.ucm.fdi.ici.c2627.practica4.GIRM_OGA_LIN_LING.MaxActionSelector;
import es.ucm.fdi.ici.fuzzy.FuzzyEngine;
import pacman.controllers.PacmanController;
import pacman.game.Constants.MOVE;
import pacman.game.Game;

public class MsPacManv3 extends PacmanController {

    static final String FCL_PATH = "bin/es/ucm/fdi/ici/c2627/practica4/GIRM_OGA_LIN_LING/v3MsPacMan/";

    private final FuzzyEngine motor;
    private final IrAPPillAction poder = new IrAPPillAction();

    public MsPacManv3() {
        this("mspacman-v3.fcl");
    }

    public MsPacManv3(String ficheroFcl) {
        setName("MsPacMan GIRM_OGA_LIN_LING");
        setTeam("GIRM_OGA_LIN_LING");
        Action[] acciones = { new ComerAction(), new HuirAction(), poder, new PerseguirAction() };
        Path ruta = Path.of(FCL_PATH, ficheroFcl);
        if (!Files.isRegularFile(ruta)) ruta = Path.of("Practica4").resolve(ruta);
        motor = new FuzzyEngine("MSPACMAN", ruta.toString(), "MsPacMan", new MaxActionSelector(acciones));
    }

    public FuzzyEngine getMotor() { return motor; }

    @Override
    public MOVE getMove(Game game, long timeDue) {
        MsPacManInputV3 input = new MsPacManInputV3(game);
        poder.objetivo = input.getObjetivo();
        return motor.run(input.getFuzzyValues(), game);
    }
}
