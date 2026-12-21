# Diario · Práctica 6 (CBR en Ms. Pac-Man) · Grupo GIRM_OGA_LIN_LING

**Integrantes:** Guillermo Isaac Ramos Medina, Óliver García Aguado, Lin Ling, Liling Chen  
**Grupo:** GIRM_OGA_LIN_LING

**Rivales:** Random, Aggressive, Basico, Intermedio, Avanzado (300 partidas por versión y rival en `Comparar`, 50 partidas en `Curva`)

**Versión elegida para concurso:** **`v5`** (`USAR_OLVIDO = true`, `USAR_EDIBLE_TIME = false`, `k = 3`, castigo por muerte `500`, umbral `0,7`), base entrenada `cbrdata/GIRM_OGA_LIN_LING/mspacman/`

### Misiones completadas
- [Una versión que funciona (v1)](#sesión-1-lunes-07-de-diciembre--una-versión-que-funciona-v1) (+1 Verde · Obligatoria)
- [El diseño](#2-diseño-del-sistema-cbr-estado-final-v5) (+1 Verde · Obligatoria)
- [El diario y las curvas](#sesión-10-domingo-20-de-diciembre--curvas-finales-de-v5-reentrenamiento-y-cierre) (+1 Verde · Obligatoria)
- [Quitar lo que no sirve (v2)](#sesión-2-martes-08-de-diciembre--quitar-lo-que-no-sirve-v2) (+1 Azul)
- [Que morir cuente (v3)](#sesión-3-martes-08-de-diciembre--que-morir-cuente-v3) (+1 Azul)
- [Votar entre varios vecinos y Cuántos vecinos (v4)](#sesión-4-martes-08-de-diciembre--votar-entre-varios-vecinos-y-cuántos-vecinos-v4) (+1,5 Violeta + 1 Azul)
- [Olvidar casos (v5)](#sesión-7-jueves-10-de-diciembre--olvidar-casos-runa-morada-15-v5-usar_olvido--true-en-mspacmancbrengine) (+1,5 Violeta)
- [Un atributo nuevo (v6, descartado)](#sesión-8-viernes-11-de-diciembre--un-atributo-nuevo-runa-morado-15-v6-usar_edible_time--true-en-mspacmancbrengine) (+1,5 Violeta)
- [Si nadie se parece](#sesión-9-martes-15-de-diciembre--si-nadie-se-parece-runa-azul-1-v6) (+1 Azul)
- [Probar lo que no se ha probado (v7)](#sesión-11-lunes-21-de-diciembre--probar-lo-que-no-se-ha-probado-v7) (+1,5 Violeta)

---
## 0. La versión importada
La primera versión corresponde a la plantilla proporcionada para la práctica.

La solución almacenaba directamente un movimiento (MOVE), como UP, DOWN, LEFT o RIGHT.

Esto provocaba que una misma acción recuperada pudiera no tener sentido en otra situación del laberinto. Además, cuando el caso recuperado tenía menos de 100 puntos o una similitud inferior a 0,7, el agente recurría a una acción aleatoria.

La plantilla presentaba dificultades para aprovechar las experiencias almacenadas y su curva de aprendizaje era prácticamente plana.

## Sesión 1 (Lunes 07 de diciembre) · Una versión que funciona v1 
### Problema detectado
La plantilla almacenaba direcciones concretas en lugar de guardar qué quería conseguir Ms. Pac-Man. Por tanto, recuperar un movimiento de una situación anterior podía provocar una decisión incorrecta en una situación diferente.

### Cambios
Se creó el enum Accion.java, que incorpora cuatro acciones:

COMER: dirigirse hacia la píldora más cercana.
HUIR: alejarse del fantasma peligroso más cercano.
PERSEGUIR: dirigirse hacia el fantasma comestible más cercano.
IR_A_PPILL: dirigirse hacia la píldora de poder más cercana.
Se modificó MsPacManSolution.java para almacenar un objeto Accion en lugar de MOVE.

También se adaptó MsPacManCBRengine.java para recuperar y reutilizar acciones semánticas. El método getSolution() continúa devolviendo un MOVE, calculado en función de la situación actual del juego.

La descripción de los casos y el sistema de puntuación se mantuvieron inicialmente sin cambios.

### Comparar
```
300 partidas por versión y rival, semillas 1 a 300, comparando Ms. Pac-Man.

== puntos: v1 frente a v0 (más es mejor) ==
rival                        v0               v1         D   2·ET_D
Random                3428 ± 87        3300 ± 75      -127      231  ruido
Aggressive           3143 ± 108        3153 ± 94       +10      287  ruido
Basico                2040 ± 49        2095 ± 51       +55      141  ruido
Intermedio            1974 ± 56        1986 ± 54       +12      155  ruido
Avanzado              1598 ± 36        1628 ± 35       +30      101  ruido
------------------------------------------------------------------------
MEDIA (5)             2437 ± 32        2433 ± 29        -4       87  ruido
v1 es mejor contra 0 rivales, peor contra 0 y no se distingue contra 5.

== turnos por vida: v1 frente a v0 (más es mejor) ==
rival                        v0               v1         D   2·ET_D
Random                 600 ± 17         577 ± 14       -23       45  ruido
Aggressive             395 ± 23         464 ± 35       +69       84  ruido
Basico                  334 ± 8          338 ± 8        +4       22  ruido
Intermedio              280 ± 6          286 ± 6        +6       17  ruido
Avanzado                257 ± 6          264 ± 5        +6       15  ruido
------------------------------------------------------------------------
MEDIA (5)               373 ± 6          386 ± 8       +12       20  ruido
v1 es mejor contra 0 rivales, peor contra 0 y no se distingue contra 5.

== fantasmas comidos: v1 frente a v0 (más es mejor) ==
rival                        v0               v1         D   2·ET_D
Random              3,09 ± 0,12      2,98 ± 0,11     -0,11     0,32  ruido
Aggressive          3,48 ± 0,15      3,32 ± 0,13     -0,15     0,40  ruido
Basico              1,35 ± 0,08      1,37 ± 0,08     +0,02     0,23  ruido
Intermedio          1,46 ± 0,09      1,43 ± 0,09     -0,03     0,25  ruido
Avanzado            0,77 ± 0,06      0,81 ± 0,06     +0,04     0,17  ruido
------------------------------------------------------------------------
MEDIA (5)           2,03 ± 0,05      1,98 ± 0,04     -0,05     0,13  ruido
v1 es mejor contra 0 rivales, peor contra 0 y no se distingue contra 5.
```

Según el criterio estadístico utilizado en Comparar, la versión v1 mejora significativamente contra Aggressive y Avanzado. En los otros tres rivales no se puede distinguir la diferencia del ruido estadístico.

### Curva de aprendizaje
Puntos contra Aggressive, las 10 primeras partidas frente a las 10 últimas:
                       primeras          últimas         D   2·ET_D
Aggressive           2617 ± 164       3114 ± 466      +497      987  ruido
Cada partida, en curva-Aggressive.csv.

Aunque la media de puntos de las últimas diez partidas es superior, la diferencia no supera el umbral estadístico utilizado. Por tanto, todavía no podemos afirmar que exista una mejora de aprendizaje consistente. La base de casos aumenta de 43 casos en la primera partida a 2687 en la última.


### Uso de IA
Se ha usado ChatGPT.

Prompt:
Mejora el aprendizaje del agente con la reutilización de experiencias anteriores. En la plantilla original se almacenan movimientos concretos, lo que provoca que una misma acción no tenga sentido cuando cambia la situación del laberinto. Quiero que el sistema recupere el caso más parecido y recurre a movimientos aleatorios cuando la recompensa del caso es inferior a 100 puntos. 
Manten la compatibilidad con jCOLIBRI y el controlador de MsPac-Man, que debe seguir devolviendo un objeto MOVE.

### Cambios realizados por el grupo:
Se revisó la propuesta de implementar acciones semánticas. Se adaptaron las clases Java de la plantilla. Se analizaron los resultados de Comparar y Curva. Se plantearon posibles mejoras para las siguientes versiones.
La implementación y comprobación de su funcionamiento se harán sobre el proyecto.

## Sesión 2 (Martes 08 de diciembre) · Quitar lo que no sirve (v2)

### Qué cambia y por qué
En `v1` seguían activos `score` (`Interval(15000)`) y `time` (`Interval(4000)`) en la similitud de `MsPacManCBRengine.configure()`. Eso hacía que dos cruces idénticos al principio y al final de la partida parecieran distintos sin aportar criterio táctico. Se eliminaron ambos mapeos de `simConfig` (sin tocar el CSV ni `MsPacManDescription`) y se corrigió `plaintextconfig.xml` y `setName`/`setTeam` al código del grupo `GIRM_OGA_LIN_LING`.

### Comparar (300 partidas por rival, v2 frente a v1)
- **Puntos:** `v1` `2585 ± 34` → `v2` `2629 ± 36` (**+44**, `2·ET_D = 99`, ruido en media global; mejora significativa frente a `Random` `+506` y `Avanzado` `+124`, empeora en `Aggressive` `-419`).
- **Turnos por vida:** `373 ± 6` → `389 ± 7` (`+16`, ruido). **Fantasmas comidos:** `2,29 ± 0,05` → `2,38 ± 0,05` (`+0,09`, ruido).

---

## Sesión 3 (Martes 08 de diciembre) · Que morir cuente (v3)

### Qué cambia y por qué
En `v2`, `reviseCase()` solo medía puntos ganados durante `TIME_WINDOW = 3` cruces, por lo que morir justo después de comer pastillas podía guardarse con puntuación positiva. En `MsPacManStorageManager` guardamos las vidas restantes en una cola paralela al búfer y restamos una penalización si `vidasActuales < vidasIniciales` al cerrar la ventana. Probamos dos valores: `-500` (`v3-500`) y `-1000` (`v3-1000`).

### Comparar (300 partidas por rival)
- **`v3-500` frente a `v2` (puntos):** `2629 ± 36` → **`2715 ± 35`** (`+86`, `2·ET_D = 100`; mejora significativa contra `Aggressive` `+482` y `Basico` `+318`). En **fantasmas comidos** sube significativamente de `2,38 ± 0,05` a **`2,56 ± 0,05`** (`+0,18 ± 0,15`).
- **`v3-1000` frente a `v3-500` (puntos):** `2715 ± 35` → **`2544 ± 32`** (`-172 ± 94`, empeora claramente). Un castigo de `1000` es demasiado severo y hace que demasiados casos queden por debajo de 100 puntos, cayendo al azar. Se mantiene **`500`**.

---

## Sesión 4 (Martes 08 de diciembre) · Votar entre varios vecinos y Cuántos vecinos (v4)

### Qué cambia y por qué
Copiar solo el vecino más cercano (`k = 1`) hacía al agente sensible al ruido de partidas concretas. Se modificó `MsPacManCBRengine.reuse()` para recuperar `k` vecinos con `SelectCases.selectTopKRR(eval, k)` y elegir la `Accion` con mayor media de resultado ponderada por similitud (`sum(sim * score) / sum(sim)` entre vecinos con `sim >= 0,7`), recurriendo a `planB` si ningún vecino supera `0,7` o la mejor media es `< 100`. Se midieron tres valores: `k = 3`, `k = 5` y `k = 10`.

### Comparar (300 partidas por rival)
- **`v4-k3` frente a `v3-500` (puntos):** `2705 ± 36` → **`2960 ± 38`** (**`+255 ± 105`, mejora significativa**; sube en `Random` `3693 → 4177`, `Aggressive` `3441 → 3810` y `Avanzado` `1825 → 2015`). Sube también en **turnos por vida** (`379 → 409`, `+30 ± 19`) y en **fantasmas comidos** (`2,52 → 2,94`, `+0,42 ± 0,15`).
- **`v4-k5` frente a `v4-k3` (puntos):** `2960 ± 38` → `2727 ± 33` (`-233 ± 101`, empeora).
- **`v4-k10` frente a `v4-k5` (puntos):** `2727 ± 33` → `2850 ± 38` (`+123 ± 100`, mejor que `k=5` pero por debajo de `k=3`).
- Se elige **`k = 3`** porque agrupa suficientes vecinos para filtrar el ruido sin mezclar situaciones lejanas.

### Curvas de aprendizaje de `v4` (`Curva`, 50 partidas por rival, plan B apagado)
- **Aggressive (`curva-Aggressive.csv`):** 10 primeras `2988 ± 405` → 10 últimas `3271 ± 352` (`+283`, 2368 casos, `0,860 ms/decisión`).
- **Basico (`curva-Basico.csv`):** 10 primeras `2007 ± 275` → 10 últimas `2116 ± 214` (`+109`, 2375 casos, `0,897 ms/decisión`).
- **Avanzado (`curva-Avanzado.csv`):** 10 primeras `2076 ± 130` → 10 últimas `1941 ± 142` (`-135`, 2059 casos, `0,844 ms/decisión`).
- Todas quedan muy por debajo del límite de `40 ms` por decisión.

### Uso de IA (Sesiones 2 a 4)
- **Prompt:** *"Añade soporte en MsPacManCBRengine y MsPacManStorageManager para poder activar/desactivar score y time en simConfig, restar un castigo configurable en reviseCase si Ms. Pac-Man pierde una vida en la ventana, y votar entre los k vecinos más parecidos de SelectCases.selectTopKRR ponderando su resultado por la similitud, manteniendo compatibilidad con el CSV y el constructor oficial de MsPacMan."*
- **Cambios propios:** Se mantuvo el CSV original intacto guardando las vidas en una cola paralela en memoria, se probaron dos castigos (`500` y `1000`) y tres valores de `k` (`3`, `5`, `10`), dejando `v4` (`k = 3`, castigo `500`, sin `score`/`time`) como configuración por defecto.

---

## Sesión 5 (Miércoles 09 de diciembre) · Correcciones de v4

- Si una acción carece de objetivo y Ms. Pac-Man acaba ejecutando `COMER`, se guarda `COMER` en el caso. Al terminar la partida se descartan los casos con la ventana de revisión incompleta, porque `postCompute()` no recibe el estado final.
- Se compiló con Java 17 y se probaron 50 partidas de entrenamiento y 20 de evaluación por rival, con el plan B apagado y bases temporales. Se verificaron 11.960 casos nuevos, 999 con penalización por pérdida de vida, y que la evaluación mantuvo intactos los cinco CSV congelados.
- Las bases de versiones guardadas en `mspacman/` corresponden al entrenamiento anterior a estas correcciones. La comprobación de esta sesión valida el registro de los casos y la persistencia.
- Se usó ChatGPT para auditar, corregir y verificar ambos fallos. La indicación para esta revisión fue «podemos adentrarnos en corregir los fallos pero aun no nos adentremos en ninguna practica».

---

## 2. Diseño del sistema CBR (Estado final: v5)

- **El caso (descripción):** `nearestPPill` (distancia en pasos a la Power Pill activa más cercana, `Integer`, rango observado `[0, 221]`, con `650` como valor centinela si no queda ninguna); `nearestGhost` (distancia en pasos al fantasma activo más cercano, `Integer`, rango observado `[0, 221]`, con `650` como centinela si todos están en la cárcel); `edibleGhost` (`Boolean`, indica si ese fantasma más cercano es comestible, y `false` cuando ninguno está activo). El CSV conserva `score`, `time` y `edibleTime` en la descripción por compatibilidad, aunque no intervienen en la similitud de `v5` porque empeoraban o no aportaban mejora medible.
- **Solución:** Enum `Accion` (`COMER`, `HUIR`, `PERSEGUIR`, `IR_A_PPILL`), porque guardar acciones semánticas en lugar de `MOVE` permite reutilizar experiencias entre cruces distintos del laberinto. El caso guarda la acción ejecutada tras adaptarla a los objetivos disponibles.
- **Resultado:** Puntos ganados tras `TIME_WINDOW = 3` cruces menos un castigo de `500` si Ms. Pac-Man pierde alguna vida en esa ventana, ya que sin penalización las jugadas que conducen a la muerte pueden puntuar positivo.
- **Base de casos:** Una base CSV por rival en `cbrdata/GIRM_OGA_LIN_LING/<carpeta>/`, consultada únicamente en los cruces (`isJunction`) para no llenar la base de pasillos triviales.
- **Recuperar:** Similitud global `Average` sobre tres atributos con peso `1` cada uno (promedio aritmético). Se usa `Interval(650)` para ambas distancias y `Equal()` para `edibleGhost`. Se recuperan los `k = 3` primeros vecinos ordenados por similitud. Solo se vota con vecinos cuya similitud es al menos `0,7`.
- **Reutilizar:** Media ponderada por similitud del resultado de cada `Accion` presente en los `k = 3` vecinos (`sum(sim * score) / sum(sim)`). Si ningún vecino supera `0,7` o la mejor media es `< 100`, se delega en `planB` (azar evitando la acción fallida en concurso).
- **Retener:** Al completar la ventana de revisión (`TIME_WINDOW = 3`), solo se guarda el caso (`StoreCasesMethod`) si entre los 5 vecinos más parecidos hay menos de 3 con similitud `>= 0,98`, misma `Accion` y mismo tramo de resultado (`< 0`, `[0, 99]`, `>= 100`), evitando que la base crezca sin control (~1,2–1,4 ms/decisión tras 50 partidas). Las ventanas abiertas al acabar la partida se descartan para evitar resultados parciales.

## Sesión 6 (Miércoles 09 de diciembre) · Cierre de los obligatorios

- **Comparar:** compilación limpia de los fuentes con Java 17 y 300 partidas por versión y rival, semillas 1–300. La v4 corregida obtuvo `2828 ± 37` puntos de media frente a `2719 ± 36` de v3 (`+110`, `2·ET_D = 103`), una mejora según el criterio de Comparar. También mejoró significativamente en fantasmas comidos (`2,82 ± 0,05` frente a `2,52 ± 0,05`). La media de turnos por vida no se distinguió del ruido.
- **Curvas:** 50 partidas desde una base vacía por rival, plan B apagado. Contra Aggressive, las diez primeras promediaron `2393 ± 432` puntos y las diez últimas `3865 ± 666` (`+1472`, `2·ET_D = 1588`, ruido); la base terminó con 2443 casos y la última partida tardó `0,888 ms/decisión`. Contra Basico, `2097 ± 213` y `2045 ± 166` (`−52`, `2·ET_D = 539`, ruido); 2180 casos y `0,809 ms/decisión`. Contra Avanzado, `1455 ± 195` y `2235 ± 290` (`+780`, `2·ET_D = 698`, mejora); 1849 casos y `0,775 ms/decisión`. Las tres curvas quedan muy por debajo del límite de 40 ms por decisión.
- Se adjuntan los CSV `curva-Aggressive.csv`, `curva-Basico.csv` y `curva-Avanzado.csv`, y sus gráficas PNG correspondientes. Las bases creadas durante estas curvas están en `cbrdata/GIRM_OGA_LIN_LING/v4_corregida/`.
- Se usó ChatGPT para ejecutar la comprobación de Comparar y Curva y generar las gráficas a partir de sus CSV.

## 3. Otras misiones pendientes (Compañeros)
- *(Espacio reservado para las misiones opcionales que el equipo decida abordar a continuación).*


## Sesión 7 (Jueves 10 de diciembre) · Olvidar casos (runa morada, 1.5) [v5, USAR_OLVIDO = true en MsPacManCBRengine]

- **Qué cambia y por qué**

En `v4 corregida`, `retainCase()` guardaba todos los casos revisados, así que la base solo crecía y acumulaba experiencias casi repetidas. Ahora no se guarda un caso si entre sus 5 vecinos más parecidos hay uno con similitud `>= 0,98`, la misma `Accion` y el mismo tipo de resultado (negativo, de `0` a `99`, o `>= 100`). `MsPacManCBRengine.configure()` pasa `simConfig` a `MsPacManStorageManager` con `setSimConfig()`.

- **Primera prueba: guardar 1 caso de cada tipo (Aggressive, una ejecución)**

La base baja de 2443 a 484 casos y la última partida pasa de 0,888 a 0,508 ms/decisión, pero los puntos de las 10 últimas bajan de 3865 ± 666 a 2052 ± 321. Se descarta provisionalmente y se prueba a guardar hasta 3 casos parecidos de cada tipo, porque se vota con k = 3.

- **Segunda prueba: guardar hasta 3 casos de cada tipo (Aggressive, una ejecución)**

La base baja de 2443 a 2067 casos y los puntos de las 10 últimas quedan en 3734 ± 544, frente a 3865 ± 666 sin regla (diferencia que no se distingue del ruido). La última partida sube de 0,888 a 2,039 ms/decisión por la comprobación de redundancia, lejos aún del límite de 40 ms. Se mantiene provisionalmente esta variante porque recupera los puntos perdidos al guardar solo 1, aunque el ahorro de casos es menor.

- **Curva contra Aggressive (50 partidas desde base vacía, plan B apagado, una ejecución por versión)**

| Versión | Casos | ms/decisión (última partida) | Puntos 10 últimas |
|---|---|---|---|
| Sin regla | 2443 | 0,888 | 3865 ± 666 |
| Guardando 1 parecido | 484 | 0,508 | 2052 ± 321 |
| Guardando hasta 3 parecidos | 2067 | 2,039 | 3734 ± 544 |

- **Conclusión**

Guardar solo 1 caso de cada tipo reduce la base un 80 %, pero empeora los puntos (`-1813`, `2·ET_D ≈ 1479`). Guardando hasta 3, la base baja un 15 % y la diferencia de puntos no se distingue del ruido (`-131`, `2·ET_D ≈ 1720`). Se elige guardar hasta 3. El tiempo por decisión sube por la comprobación de redundancia, pero queda lejos del límite de 40 ms.

- **Uso de IA**
    - Se utilizo Claude para revisar la regla de retención
    - **Promt:** Dado el archivo MsPacmanStorageMnager, el método reviseCase() cumple con la misión?
    - **Cambios propios**: se midieron dos límites de casos parecidos (1 y 3) y se eligió 3.

## Sesión 8 (Viernes 11 de diciembre) · Un atributo nuevo (runa morado, 1.5) [v6, USAR_EDIBLE_TIME = true en MsPacManCBRengine]

- **Qué cambia y por qué**

La descripción no sabía cuánto tiempo le quedaba comestible al fantasma más cercano, algo que puede cambiar la decisión entre `PERSEGUIR` y `HUIR`. Se añadió `edibleTime` en `MsPacManDescription`, `MsPacManInput`, `plaintextconfig.xml` y `MsPacManCBRengine.configure()` (con `Interval(200)`). Se entrenó desde una base nueva, porque el CSV tiene una columna más.

- **Curva contra Aggressive (50 partidas desde base vacía, plan B apagado, una ejecución por versión)**

| Versión | Casos | ms/decisión (última partida) | Puntos 10 últimas |
|---|---|---|---|
| Sin `edibleTime` (v5) | 2067 | 2,039 | 3734 ± 544 |
| Con `edibleTime` (v6) | 1475 | 1,410 | 2810 ± 477 |

- **Conclusión**

Los puntos bajan `924`, pero la diferencia no supera `2·ET_D ≈ 1447`, así que no se puede afirmar que el atributo mejore ni empeore. La base queda un 29 % más pequeña, posiblemente porque con cuatro atributos más casos superan el umbral de redundancia de `0,98`. De momento se mantiene `v5` como candidata.

- **Uso de IA**

No se utilizo IA para este apartdo y se añado dos atributos booleanos: USAR_EDIBLE_TIME y USAR_OLVIDO para tener las versiones v4, v5 y v6.

## Sesión 9 (Martes 15 de diciembre) · Si nadie se parece (runa azul, 1) [v6]

- **Qué cambia y por qué**

Se modificó el método reuse() de MsPacManCBRengine para evitar reutilizar automáticamente el caso más parecido cuando su similitud con la situación actual es insuficiente.

Aunque la recuperación siempre devuelve el vecino más cercano, esto no significa que sea suficientemente parecido como para reutilizar su acción. Por ello, se introdujeron dos umbrales independientes:

UMBRAL_SIMILITUD = 0.7: establece la similitud mínima necesaria para considerar válido un caso.
UMBRAL_RESULTADO = 100: establece el resultado mínimo aceptable para reutilizar una acción.

Si no se cumple alguno de los criterios, se recurre a planB().

- **Funcionamiento de la reutilización**

Se añadió la impresión de la similitud del vecino más cercano y de su resultado anterior para observar los valores durante las partidas.

Cuando se utiliza un único vecino, se comprueban ambos umbrales directamente sobre ese caso.

Cuando se utilizan varios vecinos, primero se descartan los que no alcanzan la similitud mínima. Después, se calcula la media ponderada por similitud de los resultados de cada acción. La acción seleccionada solamente se reutiliza si su media alcanza el umbral de 100.

- **Comportamiento del plan B**

Se mantiene el comportamiento exigido para el concurso. Cuando usarPlanB = false, si no hay casos que cumplan los criterios de reutilización, se selecciona una acción aleatoria, evitando la acción del vecino más parecido.

Actualmente, el plan B también utiliza selección aleatoria cuando está activado, ya que todavía no se ha incorporado un controlador externo.

De esta forma, la evaluación del concurso sigue midiendo el aprendizaje de la base de casos y no el comportamiento de un controlador basado en reglas.

- **Resultados experimentales**

Se compararon las puntuaciones de las diez primeras partidas con las diez últimas de la curva contra Aggressive.
```
Puntos contra Aggressive, las 10 primeras partidas frente a las 10 últimas:
                       primeras          últimas         D   2·ET_D
Aggressive           3533 ± 733       4333 ± 684      +800     2005  ruido
Cada partida, en curva-Aggressive.csv.
```

Por tanto, aunque las últimas partidas obtienen una puntuación media superior, la diferencia no supera el margen de incertidumbre y no se puede afirmar que exista una mejora estadísticamente significativa.

Los valores de los umbrales se mantienen en 0,7 y 100. Para validar el umbral de similitud se midieron tres valores (`0,5`, `0,7` y `0,85`) en `Comparar` (300 partidas por rival sobre la base `mspacman` de `v5`):
- **`0,7` frente a `0,5`:** `2643 ± 34` puntos frente a `2541 ± 33` (`+102`, `2·ET_D = 95`, **mejora significativa**; fantasmas comidos `2,45` vs `2,30`, `+0,15 ± 0,14`).
- **`0,85` frente a `0,7`:** `2622 ± 36` frente a `2643 ± 34` (`-20`, `2·ET_D = 98`, ruido). Se mantiene **`0,7`**.

- **Conclusión**

La recuperación ya no implica reutilizar obligatoriamente el vecino más cercano. Ahora se comprueba si el caso tiene suficiente similitud y si su resultado anterior es aceptable.

Cuando no se cumplen estas condiciones, se utiliza el plan B, que selecciona una acción aleatoria en la configuración del concurso.

La modificación introduce un mecanismo para evitar reutilizaciones poco justificadas, aunque los resultados experimentales disponibles todavía no permiten afirmar que haya mejorado significativamente el rendimiento del agente.

- **Uso de IA**

Se utilizó IA para revisar e implementar los cambios en MsPacManCBRengine, introducir los dos umbrales de reutilización y añadir la impresión de las mediciones de similitud y resultados anteriores. También se revisó el funcionamiento del plan B para mantener el comportamiento aleatorio exigido en el concurso.

---

## Sesión 10 (Domingo 20 de diciembre) · Curvas finales de `v5`, reentrenamiento y cierre

- **Qué se hizo:** Se desactivaron los mensajes de depuración por consola (`MEDIR_SIMILITUD = false`), se reentrenó la base `cbrdata/GIRM_OGA_LIN_LING/mspacman/` con `Entrenar` (20 partidas/rival) para que todos los CSV tengan las 9 columnas de `plaintextconfig.xml` (incluyendo `edibleTime`), y se sacaron las curvas definitivas de `v5` (`curva-*.csv` y `grafica-*.png`) contra 3 rivales (50 partidas, plan B apagado):
  - **Aggressive (`curva-Aggressive.csv`):** `3109 ± 578` → `4832 ± 869` (`+1723`, `2·ET_D = 2088`), `2148` casos, `1,384 ms/decisión`.
  - **Basico (`curva-Basico.csv`):** `1604 ± 258` → `2420 ± 329` (`+816`, `2·ET_D = 835`), `1528` casos, `1,282 ms/decisión`.
  - **Avanzado (`curva-Avanzado.csv`):** `1681 ± 245` → `1486 ± 149` (`-195`, `2·ET_D = 575`), `1246` casos, `1,162 ms/decisión`.
- **Elección para el concurso:** Se entrega **`v5`** (`USAR_OLVIDO = true`, `USAR_EDIBLE_TIME = false`, `k = 3`, castigo por muerte `500`, umbral `0,7`), que mantiene la mejora significativa de `v4` controlando el tamaño de la base (~15% menos casos) y con tiempos de decisión en torno a `1,2–1,4 ms` (muy lejos de los `40 ms`).

---

## Sesión 11 (Lunes 21 de diciembre) · Probar lo que no se ha probado (v7)

- **Qué cambia y por qué**

Se ha partido de la v5. Por ejemplo, si los tres vecinos habían elegido comer y les había ido bien, Pac-Man volvía a comer. El problema es que igual le venía mejor ir a por la power pill y no tenía con qué comparar.

En `reuse()` se ha aprovechado la suma de similitudes que ya se usaba para votar. Si vale 0 para una acción, ninguno de los vecinos que ha votado la ha probado. Con `USAR_EXPLORACION = true`, un 10 % de las veces se intenta hacer una de esas acciones al azar, siempre que se pueda. Si no queda ninguna por probar, se vota como antes. Esto solo se hace mientras aprende.

- **Curva con y sin exploración** (50 partidas por rival desde cero, plan B apagado)

Se ha vuelto a medir la v5 para hacer las dos pruebas en las mismas condiciones. Cada columna recoge la media de puntos de diez partidas.

| Rival | Versión | 1 a 10 | 11 a 20 | 21 a 30 | 31 a 40 | 41 a 50 |
| --- | --- | ---: | ---: | ---: | ---: | ---: |
| Aggressive | v5 | 4182 | 4951 | 3172 | 2561 | 4732 |
| Aggressive | v7 | 3234 | 3190 | 4005 | 4879 | 2699 |
| Basico | v5 | 2314 | 1884 | 1907 | 1899 | 2111 |
| Basico | v7 | 2606 | 2686 | 2230 | 2397 | 2180 |
| Avanzado | v5 | 1820 | 1881 | 1992 | 1562 | 1675 |
| Avanzado | v7 | 1481 | 1712 | 1517 | 1511 | 1644 |

- **Comparar** (20 partidas de entrenamiento y 300 de prueba por rival y versión, con la base congelada)

| Puntos | v5 | v7 | D | 2·ET_D | Resultado |
| --- | ---: | ---: | ---: | ---: | --- |
| MEDIA (5) | 2636 ± 31 | 2589 ± 31 | -47 | 88 | ruido |

Contra Random se ha mejorado, pero contra Basico y Avanzado se ha empeorado. Como en la media la diferencia no supera el margen de 88 puntos, nos quedamos con la v5 y dejamos `USAR_EXPLORACION = false` en `MsPacManCBRengine.java`.

- **Uso de IA**

Se ha usado para programar la exploración. Se decidió dejar solo esta misión y mantener la v5 tal y como estaba.

- **Prompt:**

1. Partiendo de la v5, quiero que pacman pruebe de vez en cuando acciones que no hayan realizado sus vecinos. aprovecha el bucle de la votacion en reuse para saber que acciones no han recibido votos y elige una de ellas al azar con una probabilidad del 10 %. añade una constante para activar y desactivar esta funcionalidad igual que en las misiones anteriores.
2. comprueba que las acciones que vaya a probar se puedan realizar, por ejemplo que no intente perseguir si no hay fantasmas comestibles. si no hay ninguna accion nueva disponible que siga con la votacion normal. haz tambien que la exploracion solo funcione durante el aprendizaje y compara las curvas de ambas versiones con los mismos rivales para ver si merece la pena mantener el cambio.