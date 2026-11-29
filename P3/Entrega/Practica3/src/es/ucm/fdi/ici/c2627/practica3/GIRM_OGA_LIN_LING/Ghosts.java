
package es.ucm.fdi.ici.c2627.practica3.GIRM_OGA_LIN_LING;

import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;

import es.ucm.fdi.ici.c2627.practica3.GIRM_OGA_LIN_LING.ghosts.GhostsInput;
import es.ucm.fdi.ici.c2627.practica3.GIRM_OGA_LIN_LING.ghosts.GhostsInput2;
import es.ucm.fdi.ici.c2627.practica3.GIRM_OGA_LIN_LING.ghosts.actions.EmboscarAction2;
import es.ucm.fdi.ici.c2627.practica3.GIRM_OGA_LIN_LING.ghosts.actions.ControlarPillsAction;
import es.ucm.fdi.ici.c2627.practica3.GIRM_OGA_LIN_LING.ghosts.actions.DispersarAction;
import es.ucm.fdi.ici.c2627.practica3.GIRM_OGA_LIN_LING.ghosts.actions.EmboscarAction;
import es.ucm.fdi.ici.c2627.practica3.GIRM_OGA_LIN_LING.ghosts.actions.GuardarPPillAction;
import es.ucm.fdi.ici.c2627.practica3.GIRM_OGA_LIN_LING.ghosts.actions.HuirAction;
import es.ucm.fdi.ici.c2627.practica3.GIRM_OGA_LIN_LING.ghosts.actions.PerseguirAction;
import es.ucm.fdi.ici.rules.RuleEngine;
import es.ucm.fdi.ici.rules.RulesAction;
import pacman.controllers.GhostController;
import pacman.game.Constants.GHOST;
import pacman.game.Constants.MOVE;
import pacman.game.Game;

public class Ghosts extends GhostController {

    private static final String RULES_PATH =
            "es/ucm/fdi/ici/c2627/practica3/GIRM_OGA_LIN_LING/";

    private final EnumMap<GHOST, RuleEngine> motores =
            new EnumMap<>(GHOST.class);

    private final boolean version21;

    public Ghosts() {
        this("ghosts-v2.2.clp");
    }

    public Ghosts(String ficheroReglas) {
        setName("Ghosts GIRM_OGA_LIN_LING");
        setTeam("GIRM_OGA_LIN_LING");

        version21 = ficheroReglas.equals("ghosts-v2.1.clp");

        for (GHOST g : GHOST.values()) {
            HashMap<String, RulesAction> acciones = new HashMap<>();

            List<RulesAction> lista = new java.util.ArrayList<>(
                    List.of(
                            new PerseguirAction(g),
                            new HuirAction(g),
                            new EmboscarAction(g),
                            new EmboscarAction2(g),

                            new GuardarPPillAction(g),
                            new DispersarAction(g)
                    )
            );

            if (version21) {
                lista.add(new ControlarPillsAction(g));
            }

            for (RulesAction a : lista) {
                acciones.put(a.getActionId(), a);
            }

            motores.put(
                    g,
                    new RuleEngine(
                            g.name(),
                            RULES_PATH + ficheroReglas,
                            acciones
                    )
            );
        }
    }

    public RuleEngine getMotor(GHOST g) {
        return motores.get(g);
    }

    @Override
    public EnumMap<GHOST, MOVE> getMove(Game game, long timeDue) {

        Collection<String> hechos;

        if (version21) {
            hechos = new GhostsInput2(game).getFacts();
        } else {
            hechos = new GhostsInput(game).getFacts();
        }

        EnumMap<GHOST, MOVE> movimientos =
                new EnumMap<>(GHOST.class);

        for (GHOST g : GHOST.values()) {
            if (!game.doesGhostRequireAction(g)) continue;

            RuleEngine motor = motores.get(g);

            motor.reset();
            motor.assertFacts(hechos);
            motor.assertFacts(
                    List.of("(YO (nombre " + g + "))")
            );

            movimientos.put(g, motor.run(game));
        }

        return movimientos;
    }
}
