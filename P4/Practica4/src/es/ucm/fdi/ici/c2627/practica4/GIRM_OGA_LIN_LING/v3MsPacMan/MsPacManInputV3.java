package es.ucm.fdi.ici.c2627.practica4.GIRM_OGA_LIN_LING.v3MsPacMan;

import java.util.HashMap;

import es.ucm.fdi.ici.fuzzy.FuzzyInput;
import pacman.game.Constants.GHOST;
import pacman.game.Game;

public class MsPacManInputV3 extends FuzzyInput {

    public static final double LEJOS = 150;
    private static final double RADIO_PERSEGUIDORES = 35;

    private double peligro;
    private double comestible;
    private double ppill;
    private double ventajaPPill;
    private double perseguidoresCerca;
    private double comidaRestante;

    private int objetivo;

    public int getObjetivo() { return objetivo; }

    public MsPacManInputV3(Game game) {
        super(game);
    }

    @Override
    public void parseInput() {
        int yo = game.getPacmanCurrentNodeIndex();

        peligro = LEJOS;
        comestible = LEJOS;
        perseguidoresCerca = 0;

        // la accion y los fantasmas tienen que ir a la misma power pill
        objetivo = -1;
        int pasos = Integer.MAX_VALUE;
        for (int p : game.getActivePowerPillsIndices()) {
            int d = game.getShortestPathDistance(yo, p);
            if (d >= 0 && d < pasos) {
                objetivo = p;
                pasos = d;
            }
        }
        ppill = Math.min(LEJOS, pasos);
        int primero = Integer.MAX_VALUE;

        for (GHOST g : GHOST.values()) {
            if (game.getGhostLairTime(g) > 0) continue;

            int nodoFantasma = game.getGhostCurrentNodeIndex(g);
            double d = game.getShortestPathDistance(yo, nodoFantasma);
            if (d < 0) continue;

            if (game.isGhostEdible(g)) {
                int tiempo = game.getGhostEdibleTime(g);
                // Criterio estricto de P3: solo cazar si da tiempo de sobra
                if (tiempo > (2 * d + 2)) {
                    comestible = Math.min(comestible, d);
                }
            } else {
                peligro = Math.min(peligro, d);
                if (objetivo >= 0) {
                    // el fantasma no puede dar media vuelta en el pasillo
                    int llegada = nodoFantasma == objetivo ? 0 : game.getShortestPathDistance(
                            nodoFantasma, objetivo, game.getGhostLastMoveMade(g));
                    if (llegada >= 0) primero = Math.min(primero, llegada);
                }
                if (d < RADIO_PERSEGUIDORES) {
                    perseguidoresCerca++;
                }
            }
        }

        // si no queda ninguna, no hay carrera. si nadie compite, llegamos antes
        if (objetivo < 0) ventajaPPill = -LEJOS;
        else if (primero == Integer.MAX_VALUE) ventajaPPill = LEJOS;
        else ventajaPPill = Math.max(-LEJOS, Math.min(LEJOS, primero - pasos));

        comidaRestante = game.getActivePillsIndices().length;
    }

    @Override
    public HashMap<String, Double> getFuzzyValues() {
        HashMap<String, Double> vars = new HashMap<>();
        vars.put("peligro", peligro);
        vars.put("comestible", comestible);
        vars.put("ppill", ppill);
        vars.put("ventajaPPill", ventajaPPill);
        vars.put("perseguidoresCerca", perseguidoresCerca);
        vars.put("comidaRestante", comidaRestante);
        return vars;
    }
}
