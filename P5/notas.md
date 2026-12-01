# Notas · Práctica 5 (Juegos por turnos) · Grupo GIRM_OGA_LIN_LING

**Integrantes:** Guillermo Isaac Ramos Medina, Óliver García Aguado, Lin Ling, Liling Chen  
**Grupo:** GIRM_OGA_LIN_LING  

---

## 1. Guía paso a paso

- **Alfa-beta (A1, A2, A3):** Comprobados con `comprobar.py a`. Todos en **BIEN**. Alfa-beta reduce de 8.902 a 519 las posiciones evaluadas a profundidad 3 desde la posición inicial. Minimax tarda 0,23 s en un medio juego típico.
- **MCTS (M1, M2, M3, M4, M5, M6):** Comprobados con `comprobar.py m`. Todos en **BIEN**. MCTS realiza ~1.123 iteraciones por segundo desde la posición inicial y resuelve mates tácticos en las pruebas de verificación.

---

## 2. Experimentos

- **Experimento MCTS (`mcts` vs `mcts-centro`):** Probamos añadir a la recompensa un término heurístico de ocupación del centro (+0.1 por pieza propia en d4, e4, d5, e5). Pasa del 62% al 68% total contra Aleatorio, Voraz y AlfaBeta2, arañando un 9% de victorias contra AlfaBeta2.
- **Experimento Alfa-Beta (`ab2` con profundidad 2):** Minimax con poda alfa-beta a profundidad 2 obtiene un 83% de puntos global, dominando a Voraz (94%) y puntuando un 59% contra AlfaBeta2.

---

## 3. Retos

### Resultados del banco de pruebas oficial (`comparar.py` - 256 partidas, 16 por apertura/color):

```
                            Aleatorio                 Voraz             AlfaBeta2             MCTS guia         TOTAL
mcts                 100% ±0 (16-0-0)      88% ±14 (13-2-1)        0% ±0 (0-0-16)       50% ±26 (8-0-8)       59% ±12
mcts-rival           100% ±0 (16-0-0)      81% ±18 (12-2-2)        0% ±0 (0-0-16)      62% ±25 (10-0-6)       61% ±12
mcts-capturas        100% ±0 (16-0-0)       59% ±21 (7-5-4)        0% ±0 (0-0-16)      28% ±20 (3-3-10)       47% ±12
mcts-comb            100% ±0 (16-0-0)       66% ±22 (9-3-4)        3% ±6 (0-1-15)      38% ±25 (6-0-10)       52% ±12
```

### Reto 1: El rival también elige (+2,5 pts · Violeta · MCTS)
- **Qué se probó:** Clase `MCTSRival(MCTS)` redefiniendo `seleccionar`: en los nodos donde mueve el rival (`nodo.color == self.yo`), UCB1 maximiza `1 - media` en lugar de la media. De este modo, MCTS modela que el rival busca minimizar nuestra recompensa y no confía en errores rivales forzados.
- **Resultado en `comparar.py`:** Frente a `MCTS guia` supera con claridad el 50% alcanzando un **62% ±25 (10 victorias, 0 tablas, 6 derrotas)**, tal como anticipaba la guía, y logra la puntuación global más alta de los MCTS (61% ±12).

### Reto 3: Simulaciones que capturan (+2,5 pts · Violeta · MCTS)
- **Qué se probó:** Clase `MCTSCapturas(MCTS)` redefiniendo `simular`: durante las jugadas aleatorias del rollout, si hay capturas legales (`tablero.is_capture(j)`), se elige al azar únicamente entre ellas para evitar ignorar piezas colgadas.
- **Resultado en `comparar.py`:** Baja al 47% global (28% contra `MCTS guia` y 59% contra Voraz) debido a que forzar cualquier captura indiscriminada incita a entregar piezas pesadas en capturas venenosas (por ejemplo comer un peón defendido con la dama). Sin embargo, combinada en `mcts-comb`, fue la única variante de MCTS capaz de arañar tablas a `AlfaBeta2` (3% ±6).

### Reto 4: Un híbrido
- **Qué se probó:** Clase `MCTSAlfaBeta(MCTS)`, redefiniendo `simular` para sustituir las simulaciones aleatorias por una evaluación mediante poda Alfa-Beta. Después de cada expansión, se evalúa la posición con Alfa-Beta a profundidad 1 o 2, y, se transforma el valor material obtenido mediante M1: 1 / (1 + exp(-valor / 3)). De esta forma, MCTS combina su exploración del árbol con una evaluación táctica más precisa.
- **Resultado en comparar.py:** Se realizaron 384 partidas, enfrentando las distintas variantes contra los cuatro rivales, con ocho aperturas y ambos colores.

```
384 partidas, 12 procesos, 0.3 s por jugada: hasta 10 minutos.
384/384 partidas  (9.3 min)
                            Aleatorio                 Voraz             AlfaBeta2             MCTS guia         TOTAL
mcts                 100% ±0 (16-0-0)      78% ±18 (11-3-2)        0% ±0 (0-0-16)       41% ±25 (6-1-9)       55% ±12
mcts-rival           100% ±0 (16-0-0)      88% ±17 (14-0-2)       6% ±12 (1-0-15)       50% ±26 (8-0-8)       61% ±12
mcts-capturas        94% ±12 (15-0-1)       62% ±23 (9-2-5)        0% ±0 (0-0-16)      16% ±18 (2-1-13)       43% ±12
mcts-comb            100% ±0 (16-0-0)      78% ±18 (11-3-2)        6% ±9 (0-2-14)      34% ±24 (5-1-10)       55% ±12
mcts-ab1             100% ±0 (16-0-0)      69% ±22 (10-2-4)        3% ±6 (0-1-15)      28% ±20 (3-3-10)       50% ±12
mcts-ab2             100% ±0 (16-0-0)      25% ±20 (3-2-11)       6% ±12 (1-0-15)      25% ±20 (3-2-11)       39% ±12
```


### Reto 2: Gestionar el tiempo (+1,75 pts · Azul · MCTS)
- **Qué se probó:** 
    * Clase `MCTS` cambios en `elegir`: si solo hay una jugada legal se devuelve sin crear el árbol. Dentro del bucle, cada cierto número de iteraciones se estima cuántas caben en el tiempo que queda (iteraciones/s × tiempo restante) y se para si `visitas de la segunda + caben < 0,9 × visitas de la primera`, porque la jugada ya está decidida. Se añadió la opción `parada=True/False` para comparar con y sin la regla.
    * Clase `Minimax` cambios en `elegir`: también devuelve directamente la jugada única. La regla de subir profundidad con 10 o menos piezas se probó primero tal cual (+1 con ≤16 piezas, +2 con ≤10), pero algunas jugadas tardaban de 0,5 a 2,6 s con 0,3 s de reloj, superando 1,5 veces el tiempo (pérdida de partida). Se sustituyó por **profundización iterativa con reloj**: se busca a profundidad 1, 2, 3… hasta gastar el 60 % del tiempo y se juega con la última profundidad completada. Así los finales, con pocas jugadas, llegan más hondo de forma natural sin pasarse.

- **Resultado en `comparar.py`:**  Se corrieron las versiones: MTCS sin y con las reglas junto con minimax.

```
192 partidas, 12 procesos, 0.3 s por jugada: hasta 5 minutos.

160/192 partidasOJO: grupoGIRM_OGA_LIN_LING-ab ha tardado 0.52 s y tenía 0.3 s
161/192 partidasOJO: grupoGIRM_OGA_LIN_LING-ab ha tardado 0.65 s y tenía 0.3 s
162/192 partidasOJO: grupoGIRM_OGA_LIN_LING-ab ha tardado 0.69 s y tenía 0.3 s
OJO: grupoGIRM_OGA_LIN_LING-ab ha tardado 0.51 s y tenía 0.3 s
OJO: grupoGIRM_OGA_LIN_LING-ab ha tardado 0.60 s y tenía 0.3 s
OJO: grupoGIRM_OGA_LIN_LING-ab ha tardado 0.52 s y tenía 0.3 s
192/192 partidas  (4.3 min)

Puntos (victoria 1, tablas ½) y, entre paréntesis, ganadas-tablas-perdidas.
±: dos errores típicos. Si los intervalos de dos versiones se solapan mucho, no hay diferencia clara.

                            Aleatorio                 Voraz             AlfaBeta2             MCTS guia         TOTAL
mcts                100% ±0 (16-0-0)       41% ±21 (4-5-7)        0% ±0 (0-0-16)       56% ±26 (9-0-7)       49% ±12
mcts-sinparada      100% ±0 (16-0-0)       47% ±21 (5-5-6)        0% ±0 (0-0-16)       56% ±22 (7-4-5)       51% ±12
minimax             100% ±0 (16-0-0)      100% ±0 (16-0-0)       47% ±23 (6-3-7)       97% ±6 (15-1-0)        86% ±8
```

**Conclusión:**
* `mcts` (con parada) 49 % ±12 frente a `mcts-sinparada` 51 % ±12: los intervalos se solapan, así que **la parada no cambia los puntos**. Con 0,3 s por jugada casi nunca se dispara; se notaría más con 1 s o más.
* `minimax` con iterativa llega al 86 % ±8 (100 % contra Voraz, 97 % contra `MCTS guia`, 47 % contra `AlfaBeta2`).
* La pasada con el +1/+2 fijo produjo decenas de avisos `OJO` (hasta 2,65 s). Con la iterativa solo quedan 6 en 192 partidas (0,51-0,69 s), porque el reloj se comprueba entre jugadas raíz y una llamada puede empezar justo antes de agotarse.
* Duración: 4,3 min con 3 versiones (192 partidas).

**Resultado en `comparar.py`:** 64 partidas por versión, dos pasadas separadas por cada tiempo:

| Tiempo/jugada | Versión | Minutos | Voraz | MCTS guía | TOTAL |
|---|---|---|---|---|---|
| 0,3 s | `mcts` (con parada) | 1,8 | 12 % ±14 | 53 % ±25 | 41 % ±12 |
| 0,3 s | `mcts-sinparada` | 1,9 | 53 % ±23 | 69 % ±22 | 55 % ±12 |
| 1,0 s | `mcts` (con parada) | 5,5 | 84 % ±18 | 50 % ±26 | 59 % ±12 |
| 1,0 s | `mcts-sinparada` | 6,3 | 84 % ±18 | 50 % ±26 | 59 % ±12 |

* **Tiempo:** a 0,3 s la parada apenas ahorra (1,8 frente a 1,9 min) porque casi nunca se dispara. A 1 s ahorra unos 0,8 min (5,5 frente a 6,3), alrededor de un 13 %.
* **Puntos:** a 1 s son idénticos (59 % ±12 en ambos). A 0,3 s la versión con parada sacó menos (41 % frente a 55 %), pero en una pasada anterior de 192 partidas la diferencia era nula (49 % frente a 51 %), así que lo atribuimos al ruido de usar solo 64 partidas.

* **Conclusión:** la parada ahorra tiempo sin perder fuerza, y el ahorro crece con el tiempo por jugada, porque hay más iteraciones y la estimación de las que caben es más fiable. Contra `AlfaBeta2` el MCTS sigue en 0 % con y sin parada, así que eso no depende de la gestión del tiempo.

### Reto 5: Profundización iterativa (+2,5 pts · Morado · Alfa-beta)

- **Qué se probó:** 
    * Clase `MinimaxIterativo` cambios en `elegir`: Se reescribió el método `elegir` para buscar a profundidad 1, 2, 3... hasta agotar el tiempo. Se introdujeron tres mejoras clave:

        * **Chequeo de tiempo dentro del bucle**: Comprobar el reloj al evaluar cada jugada (no al final de la profundidad) para abortar limpiamente si se agota el tiempo.

        * **Ordenación total por valor**: Ordenar todas las jugadas de la iteración anterior de mejor a peor. Esto multiplica la eficiencia de la poda Alfa-Beta (salto del 45% al 84% vs Minimax2).

        * **Margen del 92% + Factor 6**: El 95% provocaba abortos por latencia (bajón al 23%). El 92% con factor 6 maximiza el tiempo útil sin generar avisos OJO.

**Resultado en `comparar.py`:** Se corrieron las versiones con diferentes configuraciones de tiempo y márgenes. La siguiente tabla muestra la evolución del rendimiento a lo largo de las pruebas (32 partidas, 12 procesos, 1.0 s por jugada):

```
Versión / Cambio	        Margen	Factor	Puntos vs Minimax2	Puntos vs Minimax3	TOTAL
Iterativo (1er intento)	    80%	    10	    66% ±20	            38% ±21	            52% ±15
Iterativo (margen 85%)	    85%	    10	    72% ±20	            19% ±18	            45% ±16
Iterativo (margen 95%)	    95% 	10	    41% ±23	            6% ±9	            23% ±13
Iterativo (orden total) 	90%	    10	    84% ±18	            16% ±15	            50% ±17
Iterativo (final)	        92%	    6	    91% ±10	            31% ±22	            61% ±16
```

**Conclusión:** Pasamos del 23% al 61% global (91% vs Minimax2). La ordenación total es la clave. Contra Minimax3 (31%) seguimos en desventaja porque el rival se salta el límite de tiempo (1.83s vs 1.0s) y busca más profundo. Para ganarle, el siguiente paso obligatorio es mejorar la función evaluar con valor posicional.

---

## 4. Jugador final

- **Versión elegida:** `jugador()` en `grupoGIRM_OGA_LIN_LING/__init__.py` instancia `MCTSRival(nombre="grupoGIRM_OGA_LIN_LING")`.
- **Justificación:** Es la variante MCTS más equilibrada y sólida tácticamente, demostrando una ventaja medible (62% de victorias) frente a la versión base de la guía en enfrentamiento directo.


---

## 5. revision y retos nuevos - 1 de diciembre

### lo que ya estaba hecho

se han revisado los archivos antes de añadir nada. A1, A2 y A3 pasan las comprobaciones, y M1, M2, M3, M4, M5 y M6 tambien. se han vuelto a ejecutar los nueve pasos con el entorno oficial actualizado y todos salen en BIEN.

los experimentos anteriores ya recogen pruebas con alfa-beta y con mcts, asi que esa parte esta cubierta. sus tablas se conservan como resultados del grupo; no se han vuelto a medir esas tandas. los retos del rival, las capturas, el hibrido, el tiempo y la profundizacion iterativa tambien tienen codigo y notas.

los dos retos nuevos no estaban hechos. mcts creaba una raiz nueva en cada turno. habia una prueba con el centro, pero la guia dice que ese ejemplo no cuenta para el reto de heuristica propia.

se han dejado intactos mcts.py, minimax.py, __init__.py y el comparador anterior. lo nuevo esta en archivos separados. la carpeta ajedrez se ha copiado del zip oficial, sin editar su codigo, porque la copia anterior no tenia el reloj de 60 segundos del concurso.

una aclaracion al leer las tablas anteriores: 62% ±25 frente a mcts no demuestra por si solo una mejora, porque el margen incluye el 50%. tampoco conviene comparar porcentajes de tandas distintas como si fueran una sola prueba.

### reto 6 - reaprovechar el arbol del mcts

se ha creado MCTSArbol en mcts_arbol.py. guarda el arbol en el objeto y, en el siguiente turno, busca nuestra jugada y la respuesta del rival. si encuentra ese nodo, conserva sus visitas y su valor. se le quita el padre para que la retropropagacion termine ahi. si no lo encuentra, crea una raiz nueva.

antes de reutilizarlo comprueba tambien el historial, el color y la posicion anterior. asi no mezcla partidas ni usa el arbol de un tablero distinto. las visitas se pueden ver con traza_arbol.py; no se imprimen dentro del jugador.

se han jugado 36 partidas, con dos aperturas y ambos colores, 0.1 segundos por jugada y un limite de 100 medias jugadas. cada casilla tiene solo cuatro partidas. mcts es la version anterior sin parada anticipada. sin-arbol usa el mismo codigo nuevo que arbol, pero desactiva la reutilizacion, para aislar ese cambio.

| version | Voraz | AlfaBeta2 | mcts | total |
|---|---:|---:|---:|---:|
| mcts | 50% ±58 | 0% ±0 | 25% ±50 | 25% ±26 |
| sin-arbol | 88% ±25 | 0% ±0 | 12% ±25 | 33% ±26 |
| arbol | 62% ±48 | 0% ±0 | 38% ±48 | 33% ±26 |

la version arbol ha reutilizado visitas en 211 de sus 443 turnos y ha conservado 411 visitas en total. en esta tanda, arbol y sin-arbol terminan con el mismo 33% de puntos. el arbol se aprovecha, pero no se ha visto una mejora clara de fuerza. con tan poco tiempo, muchas ramas guardadas tienen pocas visitas.

### reto 7 - nuestra heuristica

se ha creado heuristica.py para valorar algo mas que el material. da un premio pequeño a los peones que avanzan, sobre todo si no tienen peones rivales delante, a los caballos alejados del borde y a conservar los dos alfiles. con damas, valora los peones delante del rey; sin damas, que el rey se acerque al centro.

se usa 0.04 por fila avanzada y 0.08 extra si el peon es pasado. los dos alfiles suman 0.25. la diferencia total de colocacion se limita a 0.90 puntos para que no valga mas que un peon. el mate sigue valiendo mas que cualquier otra cosa y las tablas valen cero. para mcts se convierte esta valoracion a una recompensa entre cero y uno.

se han jugado 48 partidas con las mismas dos aperturas, ambos colores, 0.1 segundos por jugada y 100 medias jugadas. se compara cada jugador con material y con la heuristica propia. arbol-rival mantiene la seleccion del rival que ya hizo el grupo.

| version | Voraz | AlfaBeta2 | mcts | total |
|---|---:|---:|---:|---:|
| arbol-rival | 38% ±48 | 0% ±0 | 0% ±0 | 12% ±18 |
| arbol-heuristica | 25% ±50 | 0% ±0 | 25% ±29 | 17% ±19 |
| ab2 | 100% ±0 | 25% ±50 | 100% ±0 | 75% ±26 |
| ab2-heuristica | 100% ±0 | 100% ±0 | 100% ±0 | 100% ±0 |

en mcts la diferencia es pequeña y los margenes se solapan. en alfa-beta a profundidad 2 el resultado pasa del 75% al 100%, con cuatro victorias contra AlfaBeta2 en vez de una. es un buen resultado en esta tanda, pero son solo doce partidas por version. el 100% y su margen calculado de cero no garantizan que vaya a ganar siempre.

la heuristica tarda mas. en las ocho posiciones de apertura, evaluar solo material tarda unos 13.68 microsegundos por posicion y la propia unos 41.22. una decision de alfa-beta a profundidad 2 pasa de 0.0179 a 0.0516 segundos de media. por eso tambien se prueba con el reloj, donde buscar menos profundidad puede cambiar el resultado.

### prueba para el concurso

se ha añadido MinimaxConReloj en otro archivo, sin cambiar el MinimaxIterativo de los compañeros. comprueba el tiempo dentro de la busqueda y devuelve lo elegido en la ultima profundidad que termino entera. si se corta una llamada, deshace su jugada antes de salir.

esta version usa el 55% del tiempo recibido. con un segundo por turno serian unos 55 segundos en cien turnos, dejando margen dentro de los 60 del concurso. se compara exactamente la misma clase con material y con nuestra heuristica.

se han jugado 32 partidas con dos aperturas y ambos colores, un segundo por jugada, 60 segundos de reloj por jugador y 200 medias jugadas. el modo estricto del entorno oficial comprueba jugadas ilegales, excepciones y tiempo.

| version | AlfaBeta2 | mcts-rival | total |
|---|---:|---:|---:|
| mcts-rival | 0% ±0 | 12% ±25 | 6% ±12 |
| arbol-heuristica | 0% ±0 | 12% ±25 | 6% ±12 |
| ab-reloj | 62% ±48 | 88% ±25 | 75% ±27 |
| ab-heuristica | 88% ±25 | 100% ±0 | 94% ±12 |

alfa-beta con nuestra heuristica es el candidato que mejor ha salido: siete victorias y unas tablas, un 94% de puntos. la misma clase con solo material obtiene un 75%. recomendamos probar el candidato con heuristica para el concurso, pero son ocho partidas por version y los margenes de ambos alfa-beta se solapan: no queda demostrada una ventaja general entre ellos.

el mcts con arbol y heuristica obtiene un 6%, igual que el mcts-rival anterior en esta tanda. ha reutilizado visitas en 350 de 377 turnos, asi que el arbol funciona, pero eso no basta para jugar mejor. alfa-beta con heuristica ha gastado unos 0.509 segundos por decision. en las 116 partidas de las tres tandas no ha habido excepciones, jugadas ilegales ni derrotas por tiempo.

para respetar la version que eligieron los compañeros, jugador() en __init__.py no se ha cambiado. sigue creando MCTSRival. el candidato nuevo se crea en candidato.py. en NUEVOS_RETOS.md esta el cambio de dos lineas para seleccionarlo si el grupo decide usarlo.

### comprobaciones nuevas

las 15 pruebas de comprobar_retos.py pasan. revisan las visitas y los valores conservados, la separacion entre partidas y entre objetos, la respuesta no explorada, la falta de historial y la parada en la nueva raiz. tambien comprueban la heuristica con ambos colores, mates y tablas, los peones avanzados y que las busquedas no dejen cambiado el tablero.

se han probado tiempos de cero, 0.01 y 0.05 segundos. las versiones nuevas devuelven jugadas legales dentro del margen de las pruebas. hay una traza de doce turnos con 1200 iteraciones por decision: tras la primera jugada se recuperan visitas en nueve de los once turnos restantes. cuando solo hay una jugada legal, se devuelve directamente.

los resultados completos y los motivos de final de cada partida estan en resultados_revision. las tablas nuevas usan dos errores tipicos, como el comparador de la guia. son muestras pequeñas y sirven para orientar la eleccion, no para asegurar un resultado en el concurso.

### ayuda de ia

se ha pedido a la ia que revise lo que ya estaba hecho, añada los dos retos en archivos nuevos y los compare con las versiones anteriores. tambien ha preparado las comprobaciones, revisado el reloj del concurso y escrito esta parte de las notas. los retos y las notas anteriores del grupo se han conservado.

las peticiones reales de esta parte estan en prompts_nuevos.md en el proyecto y al final de las notas en el zip de entrega. no se han inventado conversaciones ni resultados para el diario.
