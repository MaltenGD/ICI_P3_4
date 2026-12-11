package es.ucm.fdi.ici.c2627.practica6.GIRM_OGA_LIN_LING.mspacman;

import java.util.Collection;
import java.util.Vector;

import es.ucm.fdi.gaia.jcolibri.cbrcore.CBRCase;
import es.ucm.fdi.gaia.jcolibri.cbrcore.CBRCaseBase;
import es.ucm.fdi.gaia.jcolibri.method.retain.StoreCasesMethod;
import es.ucm.fdi.gaia.jcolibri.method.retrieve.NNretrieval.NNScoringMethod;
import es.ucm.fdi.gaia.jcolibri.method.retrieve.RetrievalResult;
import es.ucm.fdi.gaia.jcolibri.method.retrieve.selection.SelectCases;
import es.ucm.fdi.gaia.jcolibri.method.retrieve.NNretrieval.NNConfig;
import pacman.game.Game;


/**
 * Revisar y retener. Lo bueno o malo de una decisión no se sabe en el momento:
 * cada caso espera en un búfer TIME_WINDOW cruces, y entonces se puntúa con los
 * puntos ganados desde que se tomó y se guarda.
 */
public class MsPacManStorageManager {

    private final static int TIME_WINDOW = 3;

    private final static double UMBRAL_IGUAL = 0.98;
    
    private final int castigoMuerte;

    Game game;
    CBRCaseBase caseBase;
    NNConfig simConfig;    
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

    public void setSimConfig(NNConfig simConfig) {
        this.simConfig = simConfig;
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
    	if (esRedundante(bCase))
            return;
    	// Va a la base en memoria; CachedLinearCaseBase lo escribe en el .csv al acabar la partida
        StoreCasesMethod.storeCase(caseBase, bCase);
    }
    
    private boolean esRedundante(CBRCase nuevo) {
        if (simConfig == null || caseBase.getCases().isEmpty())
            return false;

        MsPacManSolution solucion = (MsPacManSolution) nuevo.getSolution();
        MsPacManResult resultado = (MsPacManResult) nuevo.getResult();

        Collection<RetrievalResult> eval =
            NNScoringMethod.evaluateSimilarity(caseBase.getCases(), nuevo, simConfig);

        int iguales = 0;
        for (RetrievalResult v : SelectCases.selectTopKRR(eval, 5)) {
            if (v.getEval() < UMBRAL_IGUAL)
                break;
            MsPacManSolution s = (MsPacManSolution) v.get_case().getSolution();
            MsPacManResult r = (MsPacManResult) v.get_case().getResult();
            if (s.getAction() == solucion.getAction() && tipo(r.getScore()) == tipo(resultado.getScore()))
                iguales++;
        }
        return iguales >= 3;
    }
    
    private int tipo(int puntos) {
        return puntos < 0 ? -1 : (puntos >= 100 ? 1 : 0);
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
