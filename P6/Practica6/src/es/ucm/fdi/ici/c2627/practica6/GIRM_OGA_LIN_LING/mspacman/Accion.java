
package es.ucm.fdi.ici.c2627.practica6.GIRM_OGA_LIN_LING.mspacman;

import pacman.game.Constants.DM;
import pacman.game.Constants.GHOST;
import pacman.game.Constants.MOVE;
import pacman.game.Game;

/** La solución de un caso: qué hacer, no hacia dónde moverse. */
public enum Accion {
    COMER, HUIR, PERSEGUIR, IR_A_PPILL;

    public MOVE mover(Game game) {
        int yo = game.getPacmanCurrentNodeIndex();

        switch (this) {
            case HUIR: {
                int g = fantasmaMasCercano(game, false);
                if (g != -1)
                    return game.getNextMoveAwayFromTarget(yo, g, DM.PATH);
                break;
            }

            case PERSEGUIR: {
                int g = fantasmaMasCercano(game, true);
                if (g != -1)
                    return game.getNextMoveTowardsTarget(yo, g, DM.PATH);
                break;
            }

            case IR_A_PPILL: {
                int[] pp = game.getActivePowerPillsIndices();

                if (pp.length > 0) {
                    int destino = game.getClosestNodeIndexFromNodeIndex(
                            yo, pp, DM.PATH);
                    return game.getNextMoveTowardsTarget(
                            yo, destino, DM.PATH);
                }
                break;
            }

            default:
                break;
        }

        // COMER o acción imposible: buscar una píldora normal.
        int[] pills = game.getActivePillsIndices();

        if (pills.length == 0)
            pills = game.getActivePowerPillsIndices();

        if (pills.length == 0)
            return MOVE.NEUTRAL;

        int destino = game.getClosestNodeIndexFromNodeIndex(
                yo, pills, DM.PATH);

        return game.getNextMoveTowardsTarget(yo, destino, DM.PATH);
    }

    /** Busca el fantasma más cercano del tipo indicado. */
    private static int fantasmaMasCercano(
            Game game, boolean comestible) {

        int yo = game.getPacmanCurrentNodeIndex();
        int mejor = -1;
        int distanciaMinima = Integer.MAX_VALUE;

        for (GHOST g : GHOST.values()) {

            if (game.getGhostLairTime(g) > 0
                    || game.isGhostEdible(g) != comestible)
                continue;

            int nodo = game.getGhostCurrentNodeIndex(g);

            if (nodo < 0)
                continue;

            int distancia = game.getShortestPathDistance(yo, nodo);

            if (distancia >= 0 && distancia < distanciaMinima) {
                distanciaMinima = distancia;
                mejor = nodo;
            }
        }

        return mejor;
    }
}
