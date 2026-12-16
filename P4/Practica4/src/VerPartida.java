import es.ucm.fdi.ici.c2627.practica4.GIRM_OGA_LIN_LING.depurar.TrazaBorrosa;
import es.ucm.fdi.ici.c2627.practica4.GIRM_OGA_LIN_LING.v3MsPacMan.MsPacManv3;
import pacman.Executor;

/** Una partida en pantalla, con la traza borrosa de Ms. Pac-Man en la consola. */
public class VerPartida {

    public static void main(String[] args) {
        Executor executor = new Executor.Builder()
                .setTickLimit(4000)
                .setVisual(true)
                .setScaleFactor(3.0)
                .build();

        MsPacManv3 pacman = new MsPacManv3();
        TrazaBorrosa traza = new TrazaBorrosa("MSPACMAN", pacman.getMotor(), true);   // true: sólo los cambios

        executor.runGame(pacman, new GhostsAggressive(), 40);   // 40 ms por turno: más, para verlo despacio
        traza.resumen();
    }
}
