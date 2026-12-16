package es.ucm.fdi.ici.c2627.practica4.GIRM_OGA_LIN_LING.depurar;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import es.ucm.fdi.ici.c2627.practica4.GIRM_OGA_LIN_LING.v3MsPacMan.MsPacManv3;
import es.ucm.fdi.ici.fuzzy.FuzzyEngineObserver;
import es.ucm.fdi.ici.rivales.GhostsAvanzado;
import es.ucm.fdi.ici.rivales.GhostsBasico;
import es.ucm.fdi.ici.rivales.GhostsIntermedio;
import net.sourceforge.jFuzzyLogic.rule.Rule;
import pacman.controllers.GhostController;
import pacman.game.Game;

// solo para las pruebas. el controlador de las partidas no imprime nada
public class ComprobarTrazaPacMan implements FuzzyEngineObserver {
    private final Map<Integer, Integer> veces = new TreeMap<>();
    private final Map<Integer, Integer> conPoder = new TreeMap<>();
    private final Map<String, Integer> acciones = new TreeMap<>();
    private final List<Rule> reglas;
    private int turno, semilla;

    private ComprobarTrazaPacMan(MsPacManv3 pacman) {
        reglas = TrazaBorrosa.reglasDe(pacman.getMotor());
        pacman.getMotor().addObserver(this);
    }

    @Override public String getObservedRules() { return null; }

    @Override
    public void actionFired(String accion, HashMap<String, Double> entradas,
            HashMap<String, Double> salidas, Collection<String> ignorado) {
        acciones.merge(accion, 1, Integer::sum);
        for (Rule regla : reglas) {
            double grado = regla.getDegreeOfSupport();
            if (grado <= 0) continue;
            int id = Integer.parseInt(regla.getName());
            veces.merge(id, 1, Integer::sum);
            // evitamos usar como ejemplo el -150 de cuando no quedan pastillas
            if (entradas.get("ppill") >= 150) continue;
            int n = conPoder.merge(id, 1, Integer::sum);
            if (n == 1 && (id == 2 || id == 4 || id == 8 || id == 9))
                System.out.printf("R%d: %.3f, semilla %d, turno %d, %s -> %s, gana %s%n",
                        id, grado, semilla, turno, new TreeMap<>(entradas), new TreeMap<>(salidas), accion);
        }
    }

    public static void main(String[] args) {
        MsPacManv3 pacman = new MsPacManv3();
        ComprobarTrazaPacMan traza = new ComprobarTrazaPacMan(pacman);
        for (GhostController rival : List.of(new GhostsBasico(), new GhostsIntermedio(), new GhostsAvanzado())) {
            for (int i = 5001; i <= 5024; i++) {
                Game juego = new Game(i);
                traza.semilla = i;
                pacman.preCompute(rival.getClass().getName());
                rival.preCompute(pacman.getClass().getName());
                while (!juego.gameOver() && juego.getTotalTime() <= 4000) {
                    traza.turno = juego.getTotalTime();
                    long fin = System.currentTimeMillis() + 40;
                    juego.advanceGame(pacman.getMove(juego.copy(), fin), rival.getMove(juego.copy(), fin));
                }
                pacman.postCompute();
                rival.postCompute();
            }
        }
        System.out.println("activaciones: " + traza.veces);
        System.out.println("con power pill a menos de 150: " + traza.conPoder);
        System.out.println("acciones: " + traza.acciones);
        for (int id : new int[]{2, 4, 8, 9})
            if (!traza.conPoder.containsKey(id)) throw new AssertionError("no se ha visto R" + id);
    }
}
