
package es.ucm.fdi.ici.c2627.practica6.GIRM_OGA_LIN_LING.mspacman;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import es.ucm.fdi.gaia.jcolibri.cbraplications.StandardCBRApplication;
import es.ucm.fdi.gaia.jcolibri.cbrcore.Attribute;
import es.ucm.fdi.gaia.jcolibri.cbrcore.CBRCase;
import es.ucm.fdi.gaia.jcolibri.cbrcore.CBRCaseBase;
import es.ucm.fdi.gaia.jcolibri.cbrcore.CBRQuery;
import es.ucm.fdi.gaia.jcolibri.exception.ExecutionException;
import es.ucm.fdi.gaia.jcolibri.method.retrieve.RetrievalResult;
import es.ucm.fdi.gaia.jcolibri.method.retrieve.NNretrieval.NNConfig;
import es.ucm.fdi.gaia.jcolibri.method.retrieve.NNretrieval.NNScoringMethod;
import es.ucm.fdi.gaia.jcolibri.method.retrieve.NNretrieval.similarity.local.Equal;
import es.ucm.fdi.gaia.jcolibri.method.retrieve.NNretrieval.similarity.local.Interval;
import es.ucm.fdi.gaia.jcolibri.method.retrieve.selection.SelectCases;
import es.ucm.fdi.gaia.jcolibri.util.FileIO;
import es.ucm.fdi.ici.c2627.practica6.GIRM_OGA_LIN_LING.CBRengine.Average;
import es.ucm.fdi.ici.c2627.practica6.GIRM_OGA_LIN_LING.CBRengine.CachedLinearCaseBase;
import es.ucm.fdi.ici.c2627.practica6.GIRM_OGA_LIN_LING.CBRengine.CustomPlainTextConnector;
import pacman.game.Constants.MOVE;
import pacman.game.Game;

public class MsPacManCBRengine implements StandardCBRApplication {

    public final static String TEAM = "GIRM_OGA_LIN_LING";

    final static String CONNECTOR_FILE_PATH =
            "es/ucm/fdi/ici/c2627/practica6/"
            + TEAM + "/mspacman/plaintextconfig.xml";

    private final MsPacManStorageManager storageManager;
    private final String caseBasePath;
    private final boolean aprender;
    private final boolean usarPlanB;
    private final boolean usarScoreYTime;
    private final int kVecinos;
    private final double umbralSimilitud;

    private String opponent;
    private Game game;
    private Accion.Decision decision;

    CustomPlainTextConnector connector;
    CachedLinearCaseBase caseBase;
    NNConfig simConfig;

    private static final boolean USAR_EDIBLE_TIME = false;
    private static final boolean USAR_OLVIDO = true;

    // v5 apagado, v7 encendido solo mientras aprende
    private static final boolean USAR_EXPLORACION = false;
    // probabilidad de probar una accion que no aparece entre los vecinos
    private static final double PROB_EXPLORAR = 0.10;
    
    // Umbrales de reutilización
    private static final double UMBRAL_SIMILITUD = 0.7;
    private static final double UMBRAL_RESULTADO = 100.0;

    // Medición de similitudes durante las partidas
    private static final boolean MEDIR_SIMILITUD = false;
    
    
    public MsPacManCBRengine(
            MsPacManStorageManager storageManager,
            String baseDeCasos,
            boolean aprender,
            boolean usarPlanB) {
        this(storageManager, baseDeCasos, aprender, usarPlanB, false, 3);
    }

    public MsPacManCBRengine(
            MsPacManStorageManager storageManager,
            String baseDeCasos,
            boolean aprender,
            boolean usarPlanB,
            boolean usarScoreYTime,
            int kVecinos) {
        this(storageManager, baseDeCasos, aprender, usarPlanB, usarScoreYTime, kVecinos, UMBRAL_SIMILITUD);
    }

    public MsPacManCBRengine(
            MsPacManStorageManager storageManager,
            String baseDeCasos,
            boolean aprender,
            boolean usarPlanB,
            boolean usarScoreYTime,
            int kVecinos,
            double umbralSimilitud) {

        this.storageManager = storageManager;
        this.caseBasePath = "cbrdata" + File.separator
                + TEAM + File.separator
                + baseDeCasos + File.separator;

        this.aprender = aprender;
        this.usarPlanB = usarPlanB;
        this.usarScoreYTime = usarScoreYTime;
        this.kVecinos = Math.max(1, kVecinos);
        this.umbralSimilitud = umbralSimilitud;
    }

    public void setOpponent(String opponent) {
        this.opponent = opponent;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    @Override
    public void configure() throws ExecutionException {

        connector = new CustomPlainTextConnector();
        caseBase = new CachedLinearCaseBase();

        connector.initFromXMLfile(FileIO.findFile(CONNECTOR_FILE_PATH));

        connector.setCaseBaseFile(caseBasePath, opponent + ".csv");

        storageManager.setCaseBase(caseBase);

        simConfig = new NNConfig();
        simConfig.setDescriptionSimFunction(new Average());

        if (usarScoreYTime) {
            simConfig.addMapping(
                    new Attribute("score", MsPacManDescription.class),
                    new Interval(15000));

            simConfig.addMapping(
                    new Attribute("time", MsPacManDescription.class),
                    new Interval(4000));
        }

        simConfig.addMapping(
                new Attribute("nearestPPill", MsPacManDescription.class),
                new Interval(650));

        simConfig.addMapping(
                new Attribute("nearestGhost", MsPacManDescription.class),
                new Interval(650));

        simConfig.addMapping(
                new Attribute("edibleGhost", MsPacManDescription.class),
                new Equal());
        if (USAR_EDIBLE_TIME) {
        simConfig.addMapping(
                new Attribute("edibleTime", MsPacManDescription.class),
                new Interval(200));
        }
        
        if (USAR_OLVIDO) {
        storageManager.setSimConfig(simConfig); 
        }
    }

    @Override
    public CBRCaseBase preCycle() throws ExecutionException {
        caseBase.init(connector);
        return caseBase;
    }

    @Override
    public void cycle(CBRQuery query) throws ExecutionException {

        Accion action;
        if (caseBase.getCases().isEmpty()) {
            action = planB(null);
        } else {
            Collection<RetrievalResult> eval =
                    NNScoringMethod.evaluateSimilarity(
                            caseBase.getCases(), query, simConfig);

            action = reuse(eval);
        }

        decision = action.decidir(game);
        if (aprender) {
            storageManager.reviseAndRetain(createNewCase(query));
        }
    }


    private Accion accionSinProbar(double[] sumaSim) {
        List<Accion> opciones = new ArrayList<>();
        for (Accion accion : Accion.values()) {
            // si ya tiene votos, algun vecino la ha probado
            if (sumaSim[accion.ordinal()] > 0) continue;

            // si no hay objetivo, decidir cambia la accion por comer
            if (accion == Accion.COMER && game.getNumberOfActivePills() == 0) continue;
            if (accion.decidir(game).accion == accion) opciones.add(accion);
        }
        if (opciones.isEmpty()) return null;
        return opciones.get((int) (Math.random() * opciones.size()));
    }

	private Accion reuse(Collection<RetrievalResult> eval) {
	
	    Collection<RetrievalResult> topK =
	            SelectCases.selectTopKRR(eval, kVecinos);
	
	    if (topK.isEmpty()) {
	        return planB(null);
	    }
	
	    RetrievalResult first = topK.iterator().next();
	
	    double mejorSimilitud = first.getEval();
	
	    Accion primeraAccion =
	            ((MsPacManSolution) first.get_case().getSolution()).getAction();
	
	    MsPacManResult primerResultado =
	            (MsPacManResult) first.get_case().getResult();
	
	    // Medimos la similitud del caso más parecido.
	    if (MEDIR_SIMILITUD) {
	        System.out.printf(
	                "[CBR] Similitud: %.3f | Resultado anterior: %d%n",
	                mejorSimilitud,
	                primerResultado.getScore()
	        );
	    }
	
	    // Primer umbral: el caso debe parecerse suficientemente.
	    if (mejorSimilitud < umbralSimilitud) {
	        return planB(primeraAccion);
	    }
	
	    // Caso especial: solamente utilizamos el vecino más cercano.
	    if (kVecinos <= 1) {
	
	        if (primerResultado.getScore() < UMBRAL_RESULTADO) {
	            return planB(primeraAccion);
	        }
	
	        return primeraAccion;
	    }
	
	    // Recuperación de varios vecinos.
	    int nAcciones = Accion.values().length;
	
	    double[] sumaPonderada = new double[nAcciones];
	    double[] sumaSim = new double[nAcciones];
	
	    for (RetrievalResult rr : topK) {
	
	        double sim = rr.getEval();
	
	        if (sim < umbralSimilitud) {
	            continue;
	        }
	
	        CBRCase c = rr.get_case();
	
	        Accion acc =
	                ((MsPacManSolution) c.getSolution()).getAction();
	
	        int score =
	                ((MsPacManResult) c.getResult()).getScore();
	
	        int idx = acc.ordinal();
	
	        sumaPonderada[idx] += sim * score;
	        sumaSim[idx] += sim;
	    }
	
	    // si no queda nada nuevo que probar, seguimos con la votacion
	    if (aprender && USAR_EXPLORACION && Math.random() < PROB_EXPLORAR) {
	        Accion nueva = accionSinProbar(sumaSim);
	        if (nueva != null) return nueva;
	    }

	    Accion mejorAccion = null;
	    double mejorMedia = Double.NEGATIVE_INFINITY;
	
	    for (Accion acc : Accion.values()) {
	
	        int idx = acc.ordinal();
	
	        if (sumaSim[idx] > 0) {
	
	            double media = sumaPonderada[idx] / sumaSim[idx];
	
	            if (media > mejorMedia) {
	                mejorMedia = media;
	                mejorAccion = acc;
	            }
	        }
	    }
	
	    // Segundo umbral: la acción debe haber dado buenos resultados.
	    if (mejorAccion == null || mejorMedia < UMBRAL_RESULTADO) {
	
	        if (MEDIR_SIMILITUD) {
	            System.out.printf(
	                    "[CBR] Plan B: resultado medio %.2f inferior al umbral %.2f%n",
	                    mejorMedia,
	                    UMBRAL_RESULTADO
	            );
	        }
	
	        return planB(
	                mejorAccion != null ? mejorAccion : primeraAccion
	        );
	    }
	
	    return mejorAccion;
	}

    private Accion planB(Accion evitar) {

        if (!usarPlanB) {
            return alAzar(evitar);
        }

        // Todavía no implementamos reglas adicionales.
        return alAzar(evitar);
    }

    private Accion alAzar(Accion evitar) {

        Accion[] acciones = Accion.values();

        int index = (int) (Math.random() * acciones.length);

        if (acciones[index] == evitar) {
            index = (index + 1) % acciones.length;
        }

        return acciones[index];
    }

    private CBRCase createNewCase(CBRQuery query) {

        CBRCase newCase = new CBRCase();

        MsPacManDescription newDescription =
                (MsPacManDescription) query.getDescription();

        MsPacManResult newResult = new MsPacManResult();
        MsPacManSolution newSolution = new MsPacManSolution();

        int newId =
                caseBase.getNextId() + storageManager.getPendingCases();

        newDescription.setId(newId);
        newResult.setId(newId);
        newSolution.setId(newId);

        newSolution.setAction(decision.accion);

        newCase.setDescription(newDescription);
        newCase.setResult(newResult);
        newCase.setSolution(newSolution);

        return newCase;
    }

    public MOVE getSolution() {
        return decision.movimiento;
    }

    public int getCaseBaseSize() {
        return caseBase.getCases().size();
    }

    @Override
    public void postCycle() throws ExecutionException {

        if (aprender)
        {
        	storageManager.close();
        }
        
        caseBase.close();
    }
}
