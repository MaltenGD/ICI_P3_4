package es.ucm.fdi.ici.c2627.practica4.GIRM_OGA_LIN_LING.depurar;

import es.ucm.fdi.ici.c2627.practica4.GIRM_OGA_LIN_LING.v3MsPacMan.MsPacManInputV3;
import pacman.game.Game;
import java.nio.file.Files;
import java.nio.file.Path;
import net.sourceforge.jFuzzyLogic.FIS;
import net.sourceforge.jFuzzyLogic.FunctionBlock;
import net.sourceforge.jFuzzyLogic.rule.Rule;
import net.sourceforge.jFuzzyLogic.rule.Variable;

public class ProbarBorroso {
    static int fallos = 0;

    public static void main(String[] args) {
        for (int v : new int[]{2, 3}) {
            Path ruta = Path.of("bin", "es/ucm/fdi/ici/c2627/practica4/GIRM_OGA_LIN_LING", "v" + v + "MsPacMan", "mspacman-v" + v + ".fcl");
            if (!Files.isRegularFile(ruta)) ruta = Path.of("Practica4").resolve(ruta);
            FIS fis = FIS.load(ruta.toString(), false);
            if (fis == null) throw new IllegalStateException("no encuentro " + ruta);
            FunctionBlock fb = fis.getFunctionBlock("MsPacMan");
            System.out.println("pruebas pacman v" + v);
            anteriores(fb);
            if (v == 3) {
                carrera(fb, 110, "UP", 10, 10, "irAPPill");
                carrera(fb, 147, "LEFT", 30, -10, "huir");
            }
        }
        if (fallos != 0) throw new AssertionError(fallos + " casos MAL");
    }

    // en el primer laberinto la power pill 97 esta a 20 pasos del nodo 16.
    // usamos el estado del motor para probar tambien el calculo de las distancias.
    static void carrera(FunctionBlock fb, int blinky, String direccion, int peligro,
                        int ventaja, String esperada) {
        Game juego = new Game(1L, 0);
        String[] estado = juego.getGameState().split(",");
        estado[5] = "16";
        estado[6] = "LEFT";
        estado[9] = String.valueOf(blinky);
        estado[10] = "0";
        estado[11] = "0";
        estado[12] = direccion;
        // los otros tres quedan en la carcel
        estado[15] = estado[19] = estado[23] = "40";
        juego.setGameState(String.join(",", estado));

        MsPacManInputV3 input = new MsPacManInputV3(juego);
        var datos = input.getFuzzyValues();
        if (input.getObjetivo() != 97 || datos.get("peligro") != peligro
                || datos.get("ppill") != 20 || datos.get("ventajaPPill") != ventaja)
            throw new AssertionError("distancias de la carrera: " + datos);
        caso(fb, "carrera: peligro " + peligro + ", ventaja " + ventaja, esperada,
                datos.get("peligro"), datos.get("comestible"), datos.get("ppill"),
                datos.get("ventajaPPill"), datos.get("perseguidoresCerca"), datos.get("comidaRestante"));
    }

    static void anteriores(FunctionBlock fb) {
        // caso: (fb, nombre, esperada, peligro, comestible, ppill, ventaja, perseguidores, comidaRestante)

        // 1. Sin peligro y comida normal: come
        caso(fb, "1. Sin peligro: come tranquilamente",
             "comer", 150, 150, 150, -150, 0, 150);

        // 2. Peligro extremo (fantasma a distancia 5): huir
        caso(fb, "2. Peligro extremo: huir",
             "huir", 5, 150, 150, -150, 1, 150);

        // 3. Varios perseguidores cerca y sin ventaja a ppill: huir
        caso(fb, "3. Varios fantasmas cerca sin escape: huir",
             "huir", 20, 150, 150, -150, 3, 120);

        // 4. Peligro con ventaja a Power Pill: irAPPill (salvavidas)
        caso(fb, "4. Peligro pero llego antes a PPill: irAPPill",
             "irAPPill", 25, 150, 20, 25, 1, 120);

        // 5. Múltiples perseguidores pero con ventaja a PPill: irAPPill
        caso(fb, "5. Múltiples perseguidores con ventaja a PPill",
             "irAPPill", 20, 150, 15, 15, 2, 80);

        // 6. Fantasmas lejos y PPill cerca: NO comerla! Debe seguir comiendo (no malgastar PPill)
        caso(fb, "6. Fantasmas lejos y PPill cerca: NO comerla (comer)",
             "comer", 120, 150, 10, -50, 0, 100);

        // 7. Fantasma comestible cerca: perseguir
        caso(fb, "7. Fantasma comestible a tiro: perseguir",
             "perseguir", 150, 20, 150, -150, 0, 100);

        // 8. Poca comida restante en el laberinto y sin peligro: comer prioritario
        caso(fb, "8. Pocas píldoras restantes en laberinto: comer",
             "comer", 100, 150, 80, -30, 0, 15);

        // Curva de control según distancia al peligro
        System.out.println("\npeligro  salidas -> gana");
        for (int d = 0; d <= 100; d += 10) {
            evaluar(fb, d, 150, 150, -150, 1, 100);
            System.out.printf("%5d   %s -> %s%n", d, salidas(fb), gana(fb));
        }
    }

    static void caso(FunctionBlock fb, String nombre, String esperada,
                     double peligro, double comestible, double ppill, double ventaja,
                     double perseguidores, double comidaRestante) {
        evaluar(fb, peligro, comestible, ppill, ventaja, perseguidores, comidaRestante);
        String gana = gana(fb);
        StringBuilder activas = new StringBuilder();
        for (Rule r : fb.getRuleBlocks().values().iterator().next().getRules())
            if (r.getDegreeOfSupport() > 0) activas.append(String.format(" R%s:%.2f", r.getName(), r.getDegreeOfSupport()));

        boolean bien = gana.equals(esperada);
        if (!bien) fallos++;
        System.out.printf("%s  %-48s gana %-9s (esperaba %s)%n      salidas: %s%n      reglas: %s%n",
                bien ? "BIEN" : "MAL ", nombre, gana, esperada, salidas(fb), activas);
    }

    static void evaluar(
            FunctionBlock fb,
            double peligro,
            double comestible,
            double ppill,
            double ventaja,
            double perseguidores,
            double comidaRestante) {

        fb.setVariable("peligro", peligro);
        fb.setVariable("comestible", comestible);
        fb.setVariable("ppill", ppill);
        fb.setVariable("ventajaPPill", ventaja);
        fb.setVariable("perseguidoresCerca", perseguidores);
        fb.setVariable("comidaRestante", comidaRestante);

        fb.evaluate();
    }

    static String gana(FunctionBlock fb) {
        String gana = "(ninguna)";
        double max = Double.NEGATIVE_INFINITY;
        for (String id : new String[]{"comer", "huir", "irAPPill", "perseguir"}) {
            Variable v = fb.getVariable(id);
            if (v.getLatestDefuzzifiedValue() > max) {
                max = v.getLatestDefuzzifiedValue();
                gana = v.getName();
            }
        }
        return gana;
    }

    static String salidas(FunctionBlock fb) {
        StringBuilder sb = new StringBuilder();
        for (Variable v : new java.util.TreeMap<>(fb.getVariables()).values())
            if (v.isOutput()) sb.append(String.format("%s=%.1f ", v.getName(), v.getLatestDefuzzifiedValue()));
        return sb.toString().trim();
    }
}