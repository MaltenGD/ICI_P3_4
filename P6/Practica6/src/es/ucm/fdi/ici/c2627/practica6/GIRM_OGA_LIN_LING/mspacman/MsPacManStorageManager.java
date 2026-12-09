package es.ucm.fdi.ici.c2627.practica6.GIRM_OGA_LIN_LING.mspacman;

import java.util.Vector;

import es.ucm.fdi.gaia.jcolibri.cbrcore.CBRCase;
import es.ucm.fdi.gaia.jcolibri.cbrcore.CBRCaseBase;
import es.ucm.fdi.gaia.jcolibri.method.retain.StoreCasesMethod;
import pacman.game.Game;

/**
 * Revisar y retener. Lo bueno o malo de una decisión no se sabe en el momento:
 * cada caso espera en un búfer TIME_WINDOW cruces, y entonces se puntúa con los
 * puntos ganados desde que se tomó y se guarda.
 */
public class MsPacManStorageManager {

    private final static int TIME_WINDOW = 3;

    private final int castigoMuerte;

    Game game;
    CBRCaseBase caseBase;
    Vector<CBRCase> buffer;
    Vector<Integer> bufferVidas;

    public MsPacManStorageManager() {
        this(0);
    }

    public MsPacManStorageManager(int castigoMuerte) {
        this.castigoMuerte = castigoMuerte;
        this.buffer = new Vector<CBRCase>();
        this.bufferVidas = new Vector<Integer>();
    }

    public void setGame(Game game) {
        this.game = game;
    }

    public void setCaseBase(CBRCaseBase caseBase) {
        this.caseBase = caseBase;
    }

    public void reviseAndRetain(CBRCase newCase) {
        buffer.add(newCase);
        bufferVidas.add(game.getPacmanNumberOfLivesRemaining());

        if (buffer.size() < TIME_WINDOW)        // todavía es pronto para puntuar el más viejo
            return;

        CBRCase bCase = buffer.remove(0);
        int vidasIniciales = bufferVidas.remove(0);
        reviseCase(bCase, vidasIniciales);
        retainCase(bCase);
    }

    /** El resultado del caso: los puntos ganados desde que se decidió hasta ahora, restando castigo si murió. */
    private void reviseCase(CBRCase bCase, int vidasIniciales) {
        MsPacManDescription description = (MsPacManDescription) bCase.getDescription();
        int oldScore = description.getScore();
        int currentScore = game.getScore();
        int resultValue = currentScore - oldScore;

        if (castigoMuerte > 0 && game.getPacmanNumberOfLivesRemaining() < vidasIniciales) {
            resultValue -= castigoMuerte;
        }

        MsPacManResult result = (MsPacManResult) bCase.getResult();
        result.setScore(resultValue);
    }

    /** Se guardan los casos que han completado la ventana de revisión. */
    private void retainCase(CBRCase bCase) {
        // Va a la base en memoria; CachedLinearCaseBase lo escribe en el .csv al acabar la partida
        StoreCasesMethod.storeCase(caseBase, bCase);
    }

    /** postCompute no recibe el estado final, así que se descartan las ventanas incompletas. */
    public void close() {
        buffer.removeAllElements();
        bufferVidas.removeAllElements();
    }

    public int getPendingCases() {
        return buffer.size();
    }
}
