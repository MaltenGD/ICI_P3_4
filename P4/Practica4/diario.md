# Diario · Práctica 4 · Grupo GIRM_OGA_LIN_LING

**Integrantes:** Guillermo Isaac Ramos Medina, Óliver García Aguado, Lin Ling, Liling Chen  
**Grupo:** GIRM_OGA_LIN_LING  
**Controladores a concurso:** 
- **Ms. Pac-Man:** Versión elegida **v2** (mspacman-v2.fcl)
- **Ghosts:** Versión elegida **v4** (ghosts-v4.fcl)  
**Rivales de referencia:** 
- Para Ms. Pac-Man: 5 rivales de referencia (Random, Aggressive, Basico, Intermedio, Avanzado).
- Para Ghosts: 3 rivales de referencia (Basico, Intermedio, Avanzado).  
**Partidas por rival:** 300  
**Métricas:** Puntos, turnos por vida, fantasmas comidos  

---

# CONTROLADOR MS. PAC-MAN


## Sesión 1 (Jueves 12 de noviembre) · Porteo de Pac-Man de la P3 a reglas borrosas (v0)

Empezamos la práctica mirando la wiki y lo que venía en el proyecto de partida. El archivo `mspacman-v0.fcl` de la plantilla era demasiado básico (solo 6 reglas simples de comer o huir sin píldoras de poder ni matices), así que para que la v0 tuviera sentido decidimos hacer un port directo del Pac-Man que teníamos en la Práctica 3 a lógica borrosa, igual que hicimos en su momento con los fantasmas.

Para trasladarlo a Java adaptamos las acciones para que implementen `Action` directa (`ComerAction`, `HuirAction`, `PerseguirAction`, `IrAPPillAction`) y en `MsPacManInput.java` calculamos las distancias en pasos acotadas a 150 (`peligro`, `comestible`, `ppill` y `ventajaPPill = peligro - ppill`) para que no metan valores raros al motor borroso. Al escribir el FCL nos encontramos con que `jFuzzyLogic` da error de parseo si metes más de dos consecuentes en un `THEN`, así que tuvimos que separar esas acciones en reglas independientes.

### Uso de IA y Prompts (Sesión 1)
- **Prompt:** *"Traduce la lógica de reglas de Jess de este proyecto (practica 3) a un bloque FCL de jFuzzyLogic para MsPacMan, con 4 entradas (peligro, comestible, ppill, ventajaPPill) y 4 salidas (comer, huir, perseguir, irAPPill) usando COG."*
- **Qué cambiamos nosotros:** La IA intentó meter tres consecuentes en un solo `THEN` (`THEN huir IS mucho, comer IS poco, irAPPill IS poco;`), lo que hacía fallar el parser de FCL. Tuvimos que separar esas acciones a mano en reglas de dos salidas como máximo y retocar los trapecios de `encima` y `cerca` para que la transición al huir fuera progresiva y no pegase saltos bruscos.

---

## Sesión 2 (Viernes 13 de noviembre) · Ajuste de reglas de la v0, pruebas y resultados

Terminamos de ajustar las 9 reglas de la v0 en `mspacman-v0.fcl`. La idea era mantener la lógica que ya nos funcionaba bien en la P3: huida a tope si el peligro está encima ($d \le 10$), ir a por la Power Pill solo si llegamos antes que el fantasma (`ventajaPPill IS ventaja`), perseguir comestibles si da tiempo a cazarlos y comer por defecto cuando no hay peligro cerca.

Para comprobar que todo funcionaba antes de ponernos a jugar partidas, probamos el FCL con `ProbarBorroso` sobre 7 situaciones típicas (peligro encima, peligro a distancia media, píldora con ventaja y sin ventaja, caza de comestibles). En todos los casos ganó la acción que esperábamos y la curva mostró una transición limpia hacia huir por debajo de 35 pasos. También miramos un par de partidas en `VerPartida` con la traza conectada para comprobar que se movía con sentido antes de lanzar las 300 partidas oficiales de `Comparar.java`.

### Resultados de la línea base (MsPacMan v0 - Porteo P3)

Ejecutamos 300 partidas por rival frente a los cinco fantasmas de referencia (1500 partidas cada MsPacMan)

#### Puntos obtenidos
| rival | v0 ± error típico |
| :--- | ---: |
| Random | 4016.87 ± 113.39 |
| Aggressive | 3104.83 ± 112.44 |
| Basico | 2220.17 ± 68.43 |
| Intermedio | 2119.33 ± 70.92 |
| Avanzado | 1716.47 ± 48.06 |
| **MEDIA (5)** | **2635.53 ± 38.74** |

#### Turnos por vida
| rival | v0 ± error típico |
| :--- | ---: |
| Random | 668.08 ± 26.54 |
| Aggressive | 796.03 ± 72.28 |
| Basico | 286.83 ± 7.36 |
| Intermedio | 230.03 ± 7.27 |
| Avanzado | 392.41 ± 39.26 |
| **MEDIA (5)** | **474.68 ± 17.41** |

#### Fantasmas comidos
| rival | v0 ± error típico |
| :--- | ---: |
| Random | 4.38 ± 0.15 |
| Aggressive | 3.50 ± 0.15 |
| Basico | 2.33 ± 0.11 |
| Intermedio | 2.18 ± 0.11 |
| Avanzado | 1.52 ± 0.09 |
| **MEDIA (5)** | **2.78 ± 0.06** |

## Sesión 2 (Viernes 13 de noviembre) · Realización de un nuevo controlador (MsPacMan v1 - MsPacMan v0)

Elegimos crear una versión v1 porque En la v0 la variable ventajaPPil cambia muy rapido cuando pacman gira una esquina porque "desventaja" se solapa con "ventaja" en valores muy cercanos a 0, por lo que la accion de irAPPil y huir terminan estando muy juntas.
Tambien, en el v0 no se estaba teniendo en cuenta el número de PowerPills que quedan, puede venir bien para que al final se prioricen las ultimas pildoras aisladas. Además, estábamos en duda de que se tuviera en cuenta la cantidad de fantasmas cerca del pacman, porque antes era al más cercano, provocando que MsPacMan pudiera huir hacia la direccion por la que le viene otro.
Para ello, sería conveniente añadir a MsPacManInput una variable tipo perseguidoresCerca(), relajando la exigencia de la ventaja en la power pill para buscarla como salvaguardia en caso de huir a la desesperada.

## Problemas de la integración de este v1

1. **Variables inexistentes en el FCL:** al añadir `perseguidoresCerca` y `ppillsRestantes` a Java, el motor devolvía `No such variable`. Las entradas también tenían que estar declaradas en el archivo FCL correspondiente.
2. **Valores nulos:** detectamos que algunas entradas llegaban como `null`, provocando excepciones al evaluar la lógica borrosa en estos primeros casos.
3. **Ruta de los archivos FCL:** comprobamos que los archivos se cargaban correctamente desde `bin/`. Para reutilizar la misma ruta entre Ms. Pac-Man y los fantasmas, compartimos la constante `FCL_PATH` de `MsPacMan`.
4. **Error de carga del motor:** al utilizar una ruta incorrecta, `FIS.load()` devolvía `null`, provocando posteriormente un `NullPointerException`.
5. **Controlador de fantasmas:** adaptamos también su constructor para utilizar la ruta compartida y cargar correctamente sus archivos FCL.

### Verificación unitaria con `ProbarBorroso`

Realizamos cinco pruebas unitarias con diferentes situaciones para comprobar el comportamiento de las nuevas reglas:

1. Nada cerca: gana `comer` (8,7 frente a 1,3). Se activan R26 y R27. [BIEN]
2. Peligro extremo: gana `huir` (8,7 frente a 1,3). Se activan R1, R2 y R3. [BIEN]
3. Varios fantasmas cerca: gana `huir` (8,7 frente a 1,3). Se activan R8, R9 y R10. [BIEN]
4. Power Pill como escape: gana `irAPPill` (8,7), por delante de huir (5,0). Se activan R4, R5, R6 y R7. [BIEN]
5. Últimas Power Pills: gana `irAPPill` (8,6), por delante de comer (1,4) y huir (1,4). Se activan R22, R35 y R27. [BIEN]

Todos los casos dieron el resultado esperado.

### Ampliación de reglas en mspacman-v1.fcl

Pasamos de las 9 reglas a 35 reglas borrosas, organizadas en varios bloques:

- **Supervivencia ante peligro extremo (R1-R7)**: Misma lógica que v0.
- **Múltiples fantasmas peligrosos (R8-R15):** Incorporamos el número de perseguidores cercanos. Si hay muchos fantasmas, la huida será de prioridad máxima y se reduce la intención de comer y perseguir.
- **Power Pills como vía de escape (R16-R21)**: Metemos decisiones basadas en la ventaja calculada. Si Pac-Man puede alcanzar una Power Pill antes que los fantasmas, aumenta la prioridad de dirigirse hacia ella. Si la ventaja no está clara y hay varios perseguidores, se prioriza huir.
- **Administración de Power Pills (R22-R24)**: Tenemos en cuenta cuántas píldoras quedan en el mapa. Cuando quedan pocas, aumenta la prioridad de recogerlas, siempre que el nivel de peligro lo permita.
- **Comportamiento de comida (R25-R28)**: Se mantiene la prioridad de comer cuando no existe peligro importante, reduciendo esta acción cuando hay fantasmas comestibles que perseguir.
- **Persecución de fantasmas comestibles (R29-R35)**: Ampliamos la lógica de caza. Se persigue con intensidad cuando no hay peligro cercano, y se reduce progresivamente la intención de perseguir cuando hay varios fantasmas peligrosos alrededor.


Uso de IA: Se utilizó IA como apoyo para diseñar y revisar los problemas que fueron surgiendo con la nueva versión para comprobarlo con el motor borroso. Para la incorporación de perseguidoresCerca para considerar varios fantasmas peligrosos y ppillsRestantes para conocer cuántas Power Pills quedan en el mapa. Ayuda a construir el mspacman-v1.fcl que incorpora los nuevos criterios de supervivencia, gestión de Power Pills y persecución.

### Resultados de la línea base (MsPacMan v1 - MsPacMan v0)

Ejecutamos 300 partidas por rival frente a los cinco fantasmas de referencia (1500 partidas cada MsPacMan)

#### Puntos obtenidos
rival                        v0               v1         D   2·ET_D
Random               3866 ± 110       4348 ± 109      +482      309  mejor
Aggressive           3233 ± 106       3422 ± 116      +188      315  ruido
Basico                2124 ± 67        2805 ± 73      +680      198  mejor
Intermedio            2176 ± 71        2555 ± 79      +379      212  mejor
Avanzado              1789 ± 49        1960 ± 52      +171      143  mejor
------------------------------------------------------------------------
MEDIA (5)             2638 ± 37        3018 ± 40      +380      109  mejor
v1 es mejor contra 4 rivales, peor contra 0 y no se distingue contra 1.

#### Turnos por vida
rival                        v0               v1         D   2·ET_D
Random                 671 ± 27         731 ± 29       +60       79  ruido
Aggressive             797 ± 71         989 ± 77      +192      210  ruido
Basico                  278 ± 7          394 ± 9      +116       23  mejor
Intermedio              241 ± 7         309 ± 20       +68       43  mejor
Avanzado               362 ± 34         333 ± 24       -29       84  ruido
------------------------------------------------------------------------
MEDIA (5)              470 ± 17         551 ± 18       +81       49  mejor
v1 es mejor contra 2 rivales, peor contra 0 y no se distingue contra 3.

#### Fantasmas comidos
rival                        v0               v1         D   2·ET_D
Random              4,07 ± 0,15      4,82 ± 0,15     +0,75     0,42  mejor
Aggressive          3,73 ± 0,14      4,11 ± 0,16     +0,39     0,43  ruido
Basico              2,18 ± 0,11      3,18 ± 0,12     +0,99     0,33  mejor
Intermedio          2,27 ± 0,11      2,71 ± 0,12     +0,45     0,33  mejor
Avanzado            1,65 ± 0,09      1,94 ± 0,09     +0,30     0,26  mejor
------------------------------------------------------------------------
MEDIA (5)           2,78 ± 0,06      3,35 ± 0,06     +0,57     0,16  mejor
v1 es mejor contra 4 rivales, peor contra 0 y no se distingue contra 1.

## Conclusión de la sesión
Los resultados de esta primera ampliación son positivos:
La puntuación media aumenta de 2638 a 3018 puntos (+380).
Los turnos por vida aumentan de 470 a 551 (+81).
Los fantasmas comidos aumentan de 2,78 a 3,35 (+0,57).
Las pruebas unitarias terminan con los cinco escenarios correctos.
La mejora que más se nota es que el controlador consigue combinar mejor la supervivencia con la caza de fantasmas comestibles, sin limitarse a huir constantemente ante cualquier situación de peligro. Decidiremos conservar esta versión como nuestra entrega y nuevo modelo para futuras versiones.

---

## Sesión 3 (Lunes 16 de noviembre) · Versión v2: Corrección táctica de Power Pills y barrido final de laberinto

Mirando las partidas y el FCL de la v1 vimos que aunque los números subían, Pac-Man hacía una cosa muy rara: se iba directo a comerse las Power Pills aunque los fantasmas estuvieran en la otra punta del mapa. Al mirar el código vimos el fallo: en `MsPacManInputV1` se metió `ppillsRestantes` contando las 4 Power Pills en vez de las bolitas normales. Las reglas R22 y R35 se activaban y Pac-Man quemaba su mejor salvavidas aunque no hubiera peligro cerca. Además, el FCL se había ido a 35 micro-reglas bastante difíciles de seguir.

Para la **v2** cambiamos `ppillsRestantes` por `comidaRestante` con las píldoras normales ($0 \dots 220$) y dejamos el FCL en solo 22 reglas. La idea era no tocar las Power Pills si no hay moros en la costa, usarlas para emboscar cuando se acercan a media distancia, acelerar a por la píldora si tenemos un fantasma cerca al que le pudieramos ganar en carrera, y usarlas para limpiar el laberinto cuando quedan pocas pills normales. En Java ajustamos `IrAPPillAction` con la heurística de píldoras aisladas y el movimiento aproximado para que no baile en los cruces.
### Resultados comparativos (300 partidas por rival, semillas 1 a 300)

Ejecutamos `Comparar.java` con las 300 partidas oficiales frente a los 5 rivales de referencia (1500 partidas por versión):

#### Puntos obtenidos (v2 frente a v1)
```
rival                        v1               v2         D   2·ET_D
Random               4408 ± 126       4686 ± 137      +279      372  ruido
Aggressive           3438 ± 106       3570 ± 119      +132      319  ruido
Basico                2577 ± 71        2674 ± 76       +98      208  ruido
Intermedio            2454 ± 75        2206 ± 70      -249      206  peor
Avanzado              1953 ± 53        2027 ± 56       +74      155  ruido
------------------------------------------------------------------------
MEDIA (5)             2966 ± 40        3033 ± 43       +67      118  ruido
v2 es mejor contra 0 rivales, peor contra 1 y no se distingue contra 4.
```

#### Turnos por vida (v2 frente a v1)
```
rival                        v1               v2         D   2·ET_D
Random                 761 ± 31         727 ± 31       -34       89  ruido
Aggressive            1004 ± 77         948 ± 76       -56      217  ruido
Basico                 371 ± 10         366 ± 16        -5       37  ruido
Intermedio             321 ± 22         275 ± 10       -45       49  ruido
Avanzado               412 ± 37         320 ± 20       -92       84  peor
------------------------------------------------------------------------
MEDIA (5)              573 ± 19         527 ± 17       -46       51  ruido
v2 es mejor contra 0 rivales, peor contra 1 y no se distingue contra 4.
```

#### Fantasmas comidos (v2 frente a v1)
```
rival                        v1               v2         D   2·ET_D
Random              4.90 ± 0.17      5.99 ± 0.20     +1.09     0.52  mejor
Aggressive          4.19 ± 0.15      4.22 ± 0.16     +0.03     0.44  ruido
Basico              2.82 ± 0.12      3.17 ± 0.13     +0.35     0.35  mejor
Intermedio          2.59 ± 0.11      2.52 ± 0.12     -0.07     0.34  ruido
Avanzado            1.96 ± 0.10      2.25 ± 0.11     +0.29     0.29  ruido
------------------------------------------------------------------------
MEDIA (5)           3.29 ± 0.06      3.63 ± 0.07     +0.34     0.18  mejor
v2 es mejor contra 2 rivales, peor contra 0 y no se distingue contra 3.
```

### Uso de IA y Prompts (Sesión 3)
- **Prompt:** *"Tengo un controlador borroso en FCL con 35 reglas donde el agente come Power Pills innecesariamente cuando los fantasmas están lejos. Refactorizalo a un conjunto modular de mas o menos 20 reglas en jFuzzyLogic que sustituya ppillsRestantes por comidaRestante (0 a 220), preserve las Power Pills para emboscadas a media distancia o escape ante acoso, y dé prioridad a limpiar las últimas pills del mapa."*
- **Qué cambiamos nosotros:** La IA propuso una regla de escape que exigía `perseguidoresCerca IS ninguno`, lo que era contradictorio porque si un fantasma está cerca ya cuenta como 1 perseguidor (`pocos`), provocando que la regla nunca se disparase en partidas reales. La modificamos manualmente para evaluar `perseguidoresCerca IS pocos` y añadimos la modulación `huir IS poco` en las carreras ganables para evitar empates por centro de gravedad en intersecciones estrechas.

### Conclusión de la sesión
El cambio ha merecido la pena: al no malgastar las píldoras a lo tonto, Pac-Man sobrevive mejor y caza mucho más. Los fantasmas comidos suben a 3.63 de media (+0.34 sobre v1 y casi un fantasma más que en v0), comiéndose casi 6 fantasmas por partida contra Random y más de 3.1 contra Básico. En puntos sube a 3033 de media y el código queda mucho más limpio con 22 reglas en vez de las 35 anteriores.

---

# CONTROLADOR GHOSTS

## Sesión 1 (Sábado 14 de noviembre) · Porteo de Ghosts de la P3 a reglas borrosas (v0)

Miramos la wiki y descargamos la base de la practica 4. El archivo `ghosts-v0.fcl` solo contenía 2 reglas y no se diferenciaba por tipo de fantasma y por ende realizamos un port directo del Ghosts que teníamos en la Práctica 3 a lógica borrosa.

Para trasladarlo a Java adaptamos las acciones para que implementen `Action` directa (`DispersarAction`, `HuirAction`, `EmboscarAction`, `GuardarPPillAction`, `PerseguirAction`) y en `GhostsInput.java` calculamos los valores (`comestible`, `enCarcel`, `distPacman`, `distOtro` , `restantes`, `ventajaPPill` y `soy`) para pasarlos al motor borroso por cada fantasma siendo los valores que devuelven estos:

* `comestible`: Devuelve 1 si el fantasma está comestible (huyendo de Pac-Man) y 0 si está en modo normal.
* `enCarcel`: Devuelve 1 si el fantasma está en la cárcel (muerto) y 0 si está jugando.
* `distPacman`: La distancia en pasos desde el fantasma hasta Ms. Pac-Man (si está en la cárcel, vale 150).
* `distOtro`: La distancia al fantasma aliado más cercano (sirve para saber si el grupo está "apretado" y deben dispersarse).
* `restantes`: La cantidad de píldoras normales que quedan en el mapa (para saber si es momento de controlar la comida).
* `ventajaPPill`: La diferencia de distancia entre Ms. Pac-Man y el fantasma para llegar a la píldora de poder más cercana. Si es positiva, el fantasma llega antes; si es negativa, llega antes Pac-Man.
* `soy`: Un número identificativo del fantasma (0=Pinky, 1=Inky, 2=Blinky, 3=Sue) para que las reglas del FCL sepan de quién se trata y respeten su rol.

Al escribir el FCL intentamos acercarnos a las reglas que se plantearon en la clp de la prática anterior y vimos que era necesario separar las acciones en reglas independientes, eliminar algunas de ellas o editarlas ya que veíamos que: añadía más variables de `DEFUZZIFY` para una sola cosa que complicaría su condición y no la veíamos viable, adaptar PACMAN_CERCA que fue un hecho booleano de distPacman<=10 a la lógica borrosa donde ahora se usa repetidamente `distPacman IS cerca/lejos` (lo mismo que con GRUPO apretado a `distOtro IS apretado`) o que tuvimos que repetir reglas pero para diferentes fantasmas por su número identificativo.

### Uso de IA y Prompts (Sesión 1)
- **Prompt:** *"Traduce la lógica de reglas de Jess de este archivo a un bloque FCL de jFuzzyLogic para Ghosts, con estas entradas (comestible, enCarcel, distPacman, distOtro, restantes, ventajaPPill, soy) + (los usos de estas variables anteriormente explicadas) y 5 salidas (guardarPPill, huir, perseguir, dispersar, emboscar, controlarPills) usando COG."*

- **Qué cambiamos nosotros:** La IA intentó meter varios consecuentes en un solo `THEN` (`IF comestible IS si THEN huir IS mucho, controlarPills IS poco, emboscar IS poco, dispersar IS poco, guardarPPill IS poco, perseguir IS poco;`), lo que hacía fallar el parser de FCL además de tener algunos de los DEFUZZIFY con mayúsculas. Tuvimos que separar esas acciones en varias en caso de que los fantasmas si fueran comestibles terminado con 6 reglas:

``` 
   RULE 1 : IF comestible IS si THEN huir IS mucho;
   RULE 2 : IF comestible IS si THEN controlarpills IS poco;
   RULE 3 : IF comestible IS si THEN emboscar IS poco;
   RULE 4 : IF comestible IS si THEN dispersar IS poco;
   RULE 5 : IF comestible IS si THEN guardarppill IS poco;
   RULE 6 : IF comestible IS si THEN perseguir IS poco;
```

Entre otras más y cambiar esos DEFUZZIFY que contenían mayúsculas ya que la nomenclatura no lo permitía y por tanto también el retuen de los identificadores de las acciones guardarPPill y controlarPills.

---

## Sesión 2 (Domingo 15 de noviembre) · Crear ControlarPillsAction y adaptar los ejecutores

Vimos que existía en la anterior práctica una salida que al final ,al parecer, se destartó pero lo integramos para esta, su objetivo es ir hacia la píldora más cercana y si no quedan entonces persiguen a Ms.Pac-Man, sabemos que es una acción bastante arriesgada pero queríamos probrar con ella.

Adaptamos los ejecutores de Comparar y verPartida para ver sus trazas además de ProbarBorroso para los casos.

### Resultados de la línea base (v0Ghosts - Porteo P3)

```
300 partidas por versión y rival, semillas 1 a 300, comparando fantasmas.

== puntos: v0 frente a anterior (menos es mejor) ==
rival                  anterior               v0         D   2·ET_D
Basico               4218 ± 130        2208 ± 59     -2010      286  mejor
Intermedio           9192 ± 148       4343 ± 151     -4849      423  mejor
Avanzado            10443 ± 157       8297 ± 192     -2145      496  mejor
------------------------------------------------------------------------
MEDIA (3)             7951 ± 84        4949 ± 84     -3002      237  mejor
v0 es mejor contra 3 rivales, peor contra 0 y no se distingue contra 0.

== turnos por vida: v0 frente a anterior (menos es mejor) ==
rival                  anterior               v0         D   2·ET_D
Basico                 737 ± 37        1742 ± 93     +1005      199  peor
Intermedio            2556 ± 76        2780 ± 83      +224      224  peor
Avanzado              3673 ± 47        3081 ± 71      -592      170  mejor
------------------------------------------------------------------------
MEDIA (3)             2322 ± 32        2535 ± 48      +212      115  peor
v0 es mejor contra 1 rivales, peor contra 2 y no se distingue contra 0.

== fantasmas comidos: v0 frente a anterior (menos es mejor) ==
rival                  anterior               v0         D   2·ET_D
Basico              4,12 ± 0,17      1,86 ± 0,09     -2,26     0,39  mejor
Intermedio         10,86 ± 0,22      4,46 ± 0,20     -6,40     0,59  mejor
Avanzado           12,57 ± 0,21     10,87 ± 0,25     -1,70     0,65  mejor
------------------------------------------------------------------------
MEDIA (3)           9,18 ± 0,11      5,73 ± 0,11     -3,45     0,32  mejor
v0 es mejor contra 3 rivales, peor contra 0 y no se distingue contra 0.
```

## Sesión 3 (Lunes 16 de noviembre) · v1: Arreglo de la fcl (38 reglas)
 
En la fcl anterior, que se tomo de base las reglas de la practic anterior nos dimos cuenta que era necesario realisar unos cambios ya que en las reglas de control de comina (desde R7 hasta R21) no se comprobaban a qué fantasma pertenecía y al no tener `soy IS ...`, todos los fantasmas activaban las reglas de control de píldoras y por eso PINKY, BLINKY y el resto ganaban con controlarpills aunque no fuera su rol.

El FCL de 38 reglas se conserva tal como venía en el proyecto. Al probarlo, se vio que el problema no era solo escribir `soy IS`: algunos términos de la identidad se solapaban. Con identidad 0, Pinky también activaba el término de Inky. Además, en el controlador original la salida `controlarpills` no tenía una acción registrada en el selector. Dejamos v1 así para comparar con lo que había y corregimos las dos cosas en la siguiente versión.

---
# Reentrega · Sesiones 4 a 6 de fantasmas
---

## 16 de diciembre de 2026

Al juntar las notas del grupo se nos hizo bastante lioso seguir qué habíamos probado en cada versión. Por ejemplo, pusimos que en la v3 Sue iba a por otra Power Pill. Al buscar la regla en `ghosts-v3.fcl` vimos que ni siquiera tenía la opción de defender. A partir de ahí revisamos los tres FCL y volvimos a pasar las pruebas con los ficheros que iban en el ZIP.

Había dos `ghosts-v1.fcl`. Para comparar con la v2 usamos el que carga `Ghosts.java`, el de la carpeta `v1Ghosts`. Ese es el de 38 reglas.

Con `Comparar` se jugaron 300 partidas por rival y versión, con las semillas del 1 al 300 y un límite de 4000 turnos. La puntuación es la de Pac-Man, así que para los fantasmas cuanto menos, mejor. El ± es el error típico. Si la diferencia entre las medias no supera el valor de la columna `2·ET_D`, sale «ruido».

Para ver qué reglas se activaban usamos `ComprobarTrazaGhosts` aparte, con 24 partidas por rival, de la semilla 5001 a la 5024. Son 72 partidas por versión.

## Sesión 4 · Reentrega · v2: perseguir y huir (24 reglas)

En la v1 ya habíamos puesto `soy` en las reglas y aun así seguía pasando algo raro. Al pasarle un 0 para indicar que era Pinky también se activaba el término de Inky. Con `controlarpills` pasaba otra cosa. Podía salir con un valor muy alto en el FCL, pero en `Ghosts.java` no estaba la acción para ejecutarlo.

Para la v2 dejamos solo `perseguir` y `huir` y probamos qué pasaba si los cuatro iban a por Pac-Man. En `ghosts-v2.fcl` quedan 24 reglas. También cambia el orden de `soy`: ahora el 0 es Blinky, el 1 Pinky, el 2 Inky y el 3 Sue, igual que en el motor. Al huir se miran hasta 9 pasos por cada salida para evitar, en lo posible, que se junten dos fantasmas comestibles.

En `ProbarBorrosoGhosts` dejamos a Blinky a 45 pasos de Pac-Man. Con 13 turnos de comestible salió `huir` y, sin mover a ninguno de los dos, al poner el tiempo a 0 salió `perseguir`. Los 6 casos dieron BIEN.

En la traza se activaron las 24 reglas. De 40.238 decisiones, en 37.160 ganó perseguir y en 3.078 huir. Lo curioso es que la R1, que comprueba si el fantasma es comestible, se activó justo 3.078 veces. En el turno 468, por ejemplo, Inky tenía a Pac-Man a 8 pasos. La R2 se activó con 0,43 y la R4 con 1. Salió huir con 6,72 frente a 1,26 de perseguir. Las reglas cambiaban cuánto valía huir, pero el fantasma acababa haciendo lo mismo.

### Resultados de v2 frente a v1

| Dato | Rival | v1 | v2 | D | 2·ET_D | Resultado |
| --- | --- | ---: | ---: | ---: | ---: | --- |
| Puntos | Básico | 2202 ± 58 | 2289 ± 63 | +87 | 172 | ruido |
|  | Intermedio | 4455 ± 148 | 1850 ± 64 | -2605 | 323 | mejor |
|  | Avanzado | 8481 ± 195 | 8711 ± 167 | +230 | 513 | ruido |
|  | **Media** | 5046 ± 84 | 4283 ± 63 | -763 | 210 | mejor |
| Turnos por vida | Básico | 1636 ± 91 | 845 ± 73 | -792 | 234 | mejor |
|  | Intermedio | 2986 ± 79 | 3808 ± 39 | +822 | 176 | peor |
|  | Avanzado | 3154 ± 70 | 2693 ± 74 | -461 | 203 | mejor |
|  | **Media** | 2592 ± 46 | 2449 ± 37 | -144 | 119 | mejor |
| Fantasmas comidos | Básico | 1,92 ± 0,09 | 2,53 ± 0,10 | +0,61 | 0,28 | peor |
|  | Intermedio | 4,59 ± 0,20 | 1,01 ± 0,10 | -3,58 | 0,45 | mejor |
|  | Avanzado | 11,13 ± 0,26 | 11,75 ± 0,23 | +0,62 | 0,69 | ruido |
|  | **Media** | 5,88 ± 0,11 | 5,09 ± 0,09 | -0,79 | 0,29 | mejor |

Mirando solo los turnos por vida parece que contra el intermedio nos ha ido peor. Pac-Man dura 822 turnos más por vida, pero pasa de comerse 4,59 fantasmas a 1,01 y hace 2605 puntos menos. Con el básico y el avanzado no se aprecia una diferencia clara en puntos.

### IA: prompt utilizados

1. mira la v1, en `GhostsInput` le paso un 0 cuando es pinky. ¿por qué se activa también inky? mira también lo de `controlarpills`, que aparece en el fcl pero no lo veo entre las acciones de `Ghosts.java`. de momento no cambies nada.

2. vale, para la v2 deja solo perseguir y huir, así vemos qué pasa si van todos a por pacman. usa el orden de `GHOST` para el valor de `soy` y revisa que coincida con el fcl. al huir prueba cada salida hasta 9 pasos y dale menos valor si acaba al lado de otro fantasma comestible.

3. ahora prueba con blinky a 45 pasos de pacman. ponle primero 13 turnos de comestible y luego 0 sin moverlo del sitio. mira en la traza si las reglas de huida cambian la acción o solo el valor que le dan a huir. compara la v2 con la v1 contra los tres rivales.


## Sesión 5 · Reentrega · v3: cortar el paso a Pac-Man (34 reglas)

Con la v2 teníamos un problema si los cuatro entraban en el mismo pasillo por detrás de Pac-Man. Por mucho que lo persiguieran, iban todos en fila. Para la v3 probamos a que Pinky e Inky le cortaran el paso.

En Java se mira hasta dónde llegaría Pac-Man en 18 pasos si sigue en la dirección que lleva. Si no puede seguir recto y tiene varias salidas, dejamos de avanzar ahí. Luego calculamos cuánto le cuesta al fantasma ir hasta ese punto y le restamos lo que le cuesta ir directo a por Pac-Man. Esa diferencia es `desvio`. En `ghosts-v3.fcl` se mantienen las 24 reglas y se añaden las R25 a R34 para decidir si compensa `interceptar`.

En `ProbarBorrosoGhosts` dejamos a Pinky a 45 pasos de Pac-Man y a 8 de otro fantasma. Fuimos subiendo solo el desvío. Con 10 pasos de más todavía ganaba interceptar por poco (3,809 frente a 3,695). Con 11 ya ganaba perseguir (3,900 frente a 3,414). Los 6 casos dieron BIEN.

En la traza se activaron las 34 reglas. Pinky cortó el paso 1480 veces e Inky 1478. Blinky y Sue, ninguna. En el turno 60 se ve por qué le interesaba a Pinky: estaba a 62 pasos de Pac-Man y a 44 del punto de corte. La R25 se activó con 1 y la R22 con 0,5. Ganó interceptar con 8,70 frente a 5,73 de perseguir.

### Resultados de v3 frente a v2

| Dato | Rival | v2 | v3 | D | 2·ET_D | Resultado |
| --- | --- | ---: | ---: | ---: | ---: | --- |
| Puntos | Básico | 2289 ± 63 | 1864 ± 57 | -425 | 170 | mejor |
|  | Intermedio | 1850 ± 64 | 1945 ± 67 | +95 | 186 | ruido |
|  | Avanzado | 8711 ± 167 | 8408 ± 165 | -303 | 470 | ruido |
|  | **Media** | 4283 ± 63 | 4072 ± 63 | -211 | 178 | mejor |
| Turnos por vida | Básico | 845 ± 73 | 393 ± 39 | -452 | 166 | mejor |
|  | Intermedio | 3808 ± 39 | 3836 ± 36 | +28 | 107 | ruido |
|  | Avanzado | 2693 ± 74 | 2317 ± 78 | -376 | 215 | mejor |
|  | **Media** | 2449 ± 37 | 2182 ± 31 | -267 | 97 | mejor |
| Fantasmas comidos | Básico | 2,53 ± 0,10 | 1,65 ± 0,09 | -0,87 | 0,28 | mejor |
|  | Intermedio | 1,01 ± 0,10 | 1,11 ± 0,10 | +0,10 | 0,28 | ruido |
|  | Avanzado | 11,75 ± 0,23 | 11,32 ± 0,23 | -0,43 | 0,64 | ruido |
|  | **Media** | 5,09 ± 0,09 | 4,69 ± 0,09 | -0,40 | 0,25 | mejor |

Con el básico sí se nota. Pac-Man hace 425 puntos menos y pasa de durar 845 turnos por vida a 393. Lo que seguía sin ir bien era el avanzado, que se comía más de 11 fantasmas de media por partida.

### IA: prompt utilizados

1. con la v2, si entran todos por detrás de pacman en el mismo pasillo, van a ir uno detrás de otro. para la v3 quiero que pinky e inky puedan ir por delante. calcula hasta dónde llegaría pacman en 18 pasos si sigue en esa dirección. si no puede seguir recto y tiene varias salidas, para ahí.

2. ahora calcula cuánto le cuesta a cada fantasma ir hasta ese punto y réstale lo que le cuesta ir directo a por pacman. pasa esa diferencia al fcl como `desvio` y añade `interceptar`. si ya tiene a pacman al lado o tiene que dar mucha vuelta, que siga persiguiendo.

3. ¿a partir de qué desvío deja de compensar el corte? deja a pinky a 45 pasos de pacman y al otro fantasma a 8 de pinky. sube el desvío de uno en uno y enséñame los valores de perseguir e interceptar cuando cambie la decisión. luego compara con la v2.

## Sesión 6 · Reentrega · v4: defender las Power Pills (44 reglas)

Por mucho que Pinky e Inky le cortaran el paso, en cuanto Pac-Man llegaba a una Power Pill tocaba salir corriendo. Viendo lo que pasaba con el avanzado, en la v4 probamos a mandar a algún fantasma a defender las que quedaban.

En `v4Ghosts/Ghosts.java` se busca qué fantasma tiene más cerca una Power Pill. Si, por ejemplo, se la queda Inky, para la siguiente ya no se cuenta ni con Inky ni con esa píldora. Se reparte entre Sue, Inky y Pinky, dejando fuera a los que están en la cárcel o son comestibles. Blinky sigue a por Pac-Man.

Tener una Power Pill asignada no quiere decir que el fantasma vaya a defenderla. En `ghosts-v4.fcl` se añaden las R35 a R44 para decidirlo. También se mira a qué distancia está Pac-Man del fantasma y de la píldora, y cuántos fantasmas se ha comido. Aquí `comidos` todavía cuenta toda la partida.

En `ProbarBorrosoGhosts` se ve con Inky a 45 pasos de Pac-Man y con una Power Pill asignada. Con 2 comidos salió `interceptar`. Sin tocar nada más, al poner 3 salió `defender`. Al acercar a Pac-Man a 7 pasos volvió a `perseguir`. En esa primera prueba de la v4 pasaron los 12 casos. En la sesión 7 añadimos otros 3 para comparar la huida.

Se activaron las 44 reglas. De las 39.226 decisiones, en 3702 ganó defender: 1365 con Pinky, 1177 con Inky y 1160 con Sue. En el turno 579, Pac-Man ya se había comido tres fantasmas. Para Pinky se activaron la R35 y la R36 con grado 1. Salió defender con 9,55 y perseguir se quedó en 5,85.

### Resultados de v4 frente a v3

| Dato | Rival | v3 | v4 | D | 2·ET_D | Resultado |
| --- | --- | ---: | ---: | ---: | ---: | --- |
| Puntos | Básico | 1864 ± 57 | 1813 ± 53 | -51 | 156 | ruido |
|  | Intermedio | 1945 ± 67 | 2051 ± 85 | +106 | 217 | ruido |
|  | Avanzado | 8408 ± 165 | 7641 ± 128 | -767 | 418 | mejor |
|  | **Media** | 4072 ± 63 | 3835 ± 54 | -237 | 165 | mejor |
| Turnos por vida | Básico | 393 ± 39 | 640 ± 64 | +247 | 149 | peor |
|  | Intermedio | 3836 ± 36 | 3663 ± 52 | -173 | 127 | mejor |
|  | Avanzado | 2317 ± 78 | 2610 ± 78 | +292 | 221 | peor |
|  | **Media** | 2182 ± 31 | 2304 ± 38 | +122 | 99 | peor |
| Fantasmas comidos | Básico | 1,65 ± 0,09 | 1,67 ± 0,09 | +0,02 | 0,26 | ruido |
|  | Intermedio | 1,11 ± 0,10 | 1,27 ± 0,13 | +0,17 | 0,32 | ruido |
|  | Avanzado | 11,32 ± 0,23 | 9,81 ± 0,18 | -1,51 | 0,58 | mejor |
|  | **Media** | 4,69 ± 0,09 | 4,25 ± 0,08 | -0,44 | 0,24 | mejor |

### Por qué nos quedamos con la v4

Con la v4 Pac-Man hace 3835 puntos de media. Con la v3 hacía 4072 y con la v2, 4283.  
Aunque dura 122 turnos más por vida que con la v3, contra el avanzado se come 1,51 fantasmas menos y hace 767 puntos menos por partida.

### IA: prompt utilizados

1. con la v3 el avanzado se sigue comiendo más de 11 fantasmas de media. prueba a repartir las power pills entre sue, inky y pinky. busca primero la pareja de fantasma y píldora que esté más cerca y quita a los dos antes de buscar la siguiente. deja a blinky persiguiendo.

2. que tenga una píldora asignada no quiere decir que se tenga que ir a defenderla siempre. en `Ghosts.java` suma una vez por turno los fantasmas que se ha comido pacman y reinicia al empezar la partida. pasa al fcl ese contador, si tiene píldora y la distancia de pacman a esa píldora. prueba a dar prioridad a defender a partir de tres comidos si pacman no está encima.

3. prueba con inky y la misma power pill, primero con dos fantasmas comidos y luego con tres. después acerca a pacman a 7 pasos, a ver si inky sigue defendiendo. mira cuántas veces gana defender en partida y compara con la v3. me interesa ver también si el avanzado se come menos fantasmas aunque dure más por vida.


---

# Elección para el concurso de la primera entrega

- **Ms. Pac-Man:** se entregó la **v2**. En la tabla de la sesión 3 pasa de 2966 a 3033 puntos. Son 67 más, pero el margen era de 118. Lo que sí mejoró fue el número de fantasmas que se comía, de 3,29 a 3,63. En turnos por vida bajó de 573 a 527, así que los datos tampoco permiten decir que sobreviviera más.
- **Fantasmas:** se entregó la **v4**. Es la que menos puntos le dejó hacer a Pac-Man en la comparación de las sesiones 4 a 6.

---

# Sesión 7 · Las misiones

## 16 de diciembre de 2026

Volvimos a pasar `Comparar` con 300 partidas por rival y versión, de la semilla 1 a la 300 y con el límite de 4000 turnos. Para Pac-Man fueron 3000 partidas y para los fantasmas 2700. La tanda de la v5 nos sirvió tanto para compararla con la v4 como con la v6.

Las trazas van aparte. Usamos 24 partidas contra el básico, 24 contra el intermedio y 24 contra el avanzado, con las semillas del 5001 al 5024. Volvimos a probar a Pac-Man v2 y a los fantasmas v4. Por eso sus resultados pueden variar respecto a las tablas anteriores.

## Una ventaja que mida la carrera · Pac-Man v3

En el ejemplo de la corrección, Pac-Man tenía la Power Pill a 20 pasos y el fantasma venía 10 pasos por detrás. En la v2 salía que Pac-Man perdía la carrera por 10. Y claro, para llegar a la píldora el fantasma tenía que recorrer los 10 pasos que lo separaban de Pac-Man y luego otros 20.

El fallo estaba en `MsPacManInputV2`. Hacíamos `peligro - ppill`, o sea, 10 − 20. En `MsPacManInputV3` primero buscamos la Power Pill más cercana y calculamos cuánto tarda cada fantasma en llegar a esa misma píldora. Tenemos en cuenta el último movimiento porque el fantasma no puede dar media vuelta. Los que están en la cárcel o son comestibles no cuentan.

Al tiempo del fantasma que llega antes le restamos lo que tarda Pac-Man. Ahora en el mismo ejemplo sale 30 − 20 = 10 a favor de Pac-Man. También cambiamos `IrAPPillAction`. Si no, podía hacer la cuenta para una píldora y luego irse a por otra por estar más aislada.

En `mspacman-v3.fcl`, si llegan a la vez se considera desventaja. Con 4 pasos a favor la carrera está ajustada y con 8 ya hay ventaja clara. Tocamos la R8 porque a 10 pasos el fantasma cuenta como `encima` y antes la regla solo miraba `cerca`. La R10 hacía lo mismo que la R8 añadiendo una condición más, así que la quitamos. Quedan 21 reglas.

### Pruebas

En `ProbarBorroso` dejamos a Pac-Man y la Power Pill en los mismos sitios y cambiamos la posición y la dirección de Blinky. Los 8 casos que ya había dieron BIEN con las dos versiones. Estos son los dos que añadimos para la v3:

| Caso | Pasos de Pac-Man a la píldora | Pasos de Blinky a la píldora | Cálculo v2 | Cálculo v3 | Resultado v3 |
| --- | ---: | ---: | ---: | ---: | --- |
| Blinky 10 pasos por detrás | 20 | 30 | −10 | +10 | BIEN, ir a por la Power Pill |
| Blinky a 30 pasos de Pac-Man pero a 10 de la píldora | 20 | 10 | +10 | −10 | BIEN, huir |

Luego miramos en `ComprobarTrazaPacMan` si esas reglas llegaban a salir en partida. La segunda columna cuenta todas las activaciones. Para los ejemplos escogimos turnos en los que aún quedaba una Power Pill a menos de 150 pasos.

| Regla | Veces que se activó en total | Semilla y turno del ejemplo | Grado | Acción que ganó |
| --- | ---: | --- | ---: | --- |
| R2 | 6946 | 5001, turno 95 | 0,200 | huir |
| R4 | 7214 | 5001, turno 92 | 0,933 | huir |
| R8 | 3404 | 5001, turno 201 | 0,067 | ir a por la Power Pill |
| R9 | 16 | 5021, turno 362 | 0,067 | huir |

Al ver la R9 en la traza parecía que Pac-Man se iba a ir a por la píldora. En el turno 362 le sacaba 6 pasos al fantasma, pero todavía le quedaban 34 hasta la píldora y tenía al fantasma a 18. Al final ganó huir con 6,54 frente a 5,25 de ir a por la Power Pill.

### Resultados de v3 frente a v2

| Dato | Rival | v2 | v3 | D | 2·ET_D | Resultado |
| --- | --- | ---: | ---: | ---: | ---: | --- |
| Puntos | Random | 4832 ± 129 | 4863 ± 137 | +31 | 376 | ruido |
|  | Aggressive | 3711 ± 128 | 3768 ± 140 | +58 | 380 | ruido |
|  | Básico | 2776 ± 83 | 2810 ± 84 | +34 | 237 | ruido |
|  | Intermedio | 2339 ± 85 | 2585 ± 81 | +246 | 234 | mejor |
|  | Avanzado | 1978 ± 57 | 2062 ± 55 | +84 | 158 | ruido |
|  | **Media** | 3127 ± 45 | 3218 ± 47 | +91 | 130 | ruido |
| Turnos por vida | Random | 751 ± 26 | 765 ± 34 | +13 | 86 | ruido |
|  | Aggressive | 991 ± 77 | 921 ± 76 | -70 | 216 | ruido |
|  | Básico | 358 ± 11 | 338 ± 9 | -19 | 29 | ruido |
|  | Intermedio | 268 ± 8 | 271 ± 14 | +2 | 32 | ruido |
|  | Avanzado | 341 ± 26 | 402 ± 36 | +61 | 89 | ruido |
|  | **Media** | 542 ± 17 | 539 ± 18 | -2 | 51 | ruido |
| Fantasmas comidos | Random | 6,12 ± 0,18 | 6,30 ± 0,20 | +0,18 | 0,54 | ruido |
|  | Aggressive | 4,40 ± 0,17 | 4,54 ± 0,19 | +0,13 | 0,52 | ruido |
|  | Básico | 3,34 ± 0,14 | 3,48 ± 0,14 | +0,14 | 0,39 | ruido |
|  | Intermedio | 2,64 ± 0,14 | 3,21 ± 0,14 | +0,57 | 0,39 | mejor |
|  | Avanzado | 2,15 ± 0,11 | 2,31 ± 0,10 | +0,16 | 0,30 | ruido |
|  | **Media** | 3,73 ± 0,07 | 3,97 ± 0,07 | +0,24 | 0,19 | mejor |

Para la reentrega nos quedamos con la v3. Resuelve las dos carreras y contra el intermedio hace 246 puntos más. En la media sube 91, pero el margen es de 130, así que no podemos decir que haya mejorado en general.

### IA: prompt utilizados

1. mira cómo se calcula `ventajaPPill` en la v2. si tengo un fantasma 10 pasos detrás y la power pill está 20 pasos delante, ¿por qué me sale que pierdo la carrera por 10? antes de cambiar nada dime qué está restando y qué tendría que restar.

2. vale, crea `MsPacManInputV3` y busca primero la power pill más cercana a pacman. recorre los fantasmas que no estén en la cárcel ni sean comestibles y calcula cuánto tarda cada uno en llegar a esa misma píldora teniendo en cuenta su último movimiento. al que llegue antes réstale los pasos de pacman. pásale esa misma píldora a `IrAPPillAction`, que si luego elige otra el cálculo no sirve.

3. ahora adapta el fcl de la v2 a esos valores y quita la R10, que la R8 ya cubre ese caso. prueba el ejemplo de antes y luego pon el fantasma a 30 pasos de pacman pero a 10 de la píldora. mira qué acción gana en cada caso, comprueba en partida las R2, R4, R8 y R9 y compara la v3 con la v2 contra los cinco rivales.

## Una huida que decida algo · Fantasmas v5

Nos pasó lo mismo que habíamos visto en la sesión 4. Al fantasma le podían quedar 5 turnos de comestible o 50, que iba a salir corriendo igual. En esta tanda de la v4, de las 2845 veces que tuvo que decidir estando comestible, huyó las 2845.

Si tiene a Pac-Man a 90 pasos y le quedan 5 turnos, ¿para qué se va a alejar más si luego le va a tocar volver? Para probarlo cambiamos dos de las 44 reglas en `ghosts-v5.fcl`.

- La R8 antes volvía a dar valor a huir. Ahora da prioridad a perseguir si Pac-Man está lejos y queda poco tiempo de comestible.
- La R9 bajaba el valor de perseguir siempre que el fantasma era comestible. Ahora lo baja si queda bastante tiempo o Pac-Man no está lejos.

### Pruebas

En `ProbarBorrosoGhosts` probamos con Blinky. Primero acercamos a Pac-Man sin cambiar el tiempo. Luego lo dejamos otra vez a 90 pasos y subimos el tiempo de 5 a 50.

| Distancia a Pac-Man | Tiempo comestible | v4 | v5 |
| ---: | ---: | --- | --- |
| 90 | 5 | huir | BIEN, perseguir |
| 12 | 5 | huir | BIEN, huir |
| 90 | 50 | huir | BIEN, huir |

En la v5 hubo 2503 decisiones con el fantasma comestible. Huyó 2434 veces y volvió a perseguir en 69. Una de esas 69 fue la de Pinky en el turno 452. Le quedaban 9 turnos y Pac-Man estaba a 107 pasos. La R8 se activó con 0,95 y la R9 con 0,05. Ganó perseguir con 7,71 frente a 5,30 de huir.

### Resultados de v5 frente a v4

| Dato | Rival | v4 | v5 | D | 2·ET_D | Resultado |
| --- | --- | ---: | ---: | ---: | ---: | --- |
| Puntos | Básico | 1907 ± 59 | 1914 ± 56 | +8 | 162 | ruido |
|  | Intermedio | 1974 ± 82 | 2100 ± 91 | +127 | 245 | ruido |
|  | Avanzado | 7623 ± 138 | 7709 ± 136 | +86 | 387 | ruido |
|  | **Media** | 3835 ± 57 | 3908 ± 58 | +73 | 162 | ruido |
| Turnos por vida | Básico | 610 ± 59 | 599 ± 59 | -11 | 166 | ruido |
|  | Intermedio | 3719 ± 48 | 3738 ± 46 | +19 | 133 | ruido |
|  | Avanzado | 2656 ± 79 | 2723 ± 79 | +66 | 224 | ruido |
|  | **Media** | 2328 ± 37 | 2353 ± 36 | +25 | 103 | ruido |
| Fantasmas comidos | Básico | 1,73 ± 0,10 | 1,77 ± 0,09 | +0,03 | 0,27 | ruido |
|  | Intermedio | 1,07 ± 0,12 | 1,29 ± 0,13 | +0,22 | 0,36 | ruido |
|  | Avanzado | 9,87 ± 0,19 | 9,92 ± 0,19 | +0,05 | 0,54 | ruido |
|  | **Media** | 4,22 ± 0,08 | 4,32 ± 0,08 | +0,10 | 0,23 | ruido |

La v5 ya no huye siempre, pero tampoco nos ha servido para bajarle la puntuación a Pac-Man. Hace 73 puntos más de media y la diferencia entra dentro del ruido. Entre las dos nos quedamos con la v4. Para probar la defensa partimos de la v5 porque, si volvíamos a la v4, estaríamos cambiando otra vez la huida.

### IA: prompt utilizados

1. mira la traza de la v4 y cuenta cuántas veces decide un fantasma estando comestible y cuántas de esas veces gana huir. si le quedan 5 turnos y pacman está a 90 pasos, ¿qué regla hace que siga huyendo?

2. para la v5 prueba a cambiar la R8 para que vuelva a perseguir si le queda poco tiempo y pacman está lejos. revisa también la R9, porque si sigue bajando el valor de perseguir siempre que sea comestible, una regla le va a quitar lo que le da la otra. deja la defensa como está en la v4.

3. prueba con blinky a 90 pasos y 5 turnos de comestible. luego acerca a pacman a 12 pasos sin tocar el tiempo. por último vuelve a ponerlo a 90 y cambia el tiempo a 50. saca por separado las veces que gana cada acción estando comestible y compara la v5 con la v4 contra los tres pacman.

## La defensa, cuando toca · Fantasmas v6

Si Pac-Man se comía dos fantasmas con una Power Pill y uno con la siguiente, en la v5 ya contaba como tres. El problema era que, aunque luego cogiese otra y no se comiera a nadie, las reglas seguían contando esos tres para decidir si defender.

En la v6 la cuenta empieza de cero cada vez que Pac-Man coge una Power Pill. Primero se pone a cero y luego se suman los fantasmas que se haya comido en ese turno. Si lo hiciéramos al revés perderíamos la captura cuando se come las dos cosas a la vez. Este cambio está en `v4Ghosts/Ghosts.java`, porque las versiones 4, 5 y 6 comparten esa clase. El reinicio al coger otra píldora solo se aplica a la v6.

La otra cosa que nos llamó la atención fue lo que pasaba con Inky. Al alejar a Pac-Man de 17 a 18 pasos, defender pasaba de 0,997 a 9,550. Por un solo paso dejaba de cortar el camino y se iba a por la píldora. En `ghosts-v6.fcl` dejamos las 44 reglas de la v5 y ampliamos estos tres tramos:

| Qué se mira | v5 | v6 |
| --- | --- | --- |
| `distanciaGuardia`: si el fantasma tiene espacio para ir a defender | de 7 a 8 pasos | de 7 a 16 |
| `sinContacto`: si Pac-Man se ha alejado del fantasma | de 17 a 18 | de 12 a 24 |
| `distPoder`: si Pac-Man está cerca de la Power Pill asignada | de 23 a 25 | de 16 a 32 |

Por ejemplo, a 24 pasos de la Power Pill, `amenazado` y `tranquilo` valen 0,5 cada uno. Entre 12 y 16 pasos del fantasma también se solapan `distanciaGuardia` y `sinContacto`.

### Pruebas y curva de 0 a 40 pasos

En `ProbarBorrosoGhosts` dejamos a Inky con una Power Pill asignada y un desvío de 2 pasos. Pac-Man está a 20 de la píldora y se ha comido tres fantasmas. En la prueba solo cambiamos `distPacman`, de uno en uno. Juntamos las filas que daban lo mismo.

| Pasos a Pac-Man | Defender v5 | Gana v5 | Defender v6 | Gana v6 |
| ---: | ---: | --- | ---: | --- |
| 0 a 7 | 0,997 | perseguir | 0,997 | perseguir |
| 8 | 0,997 | perseguir | 1,519 | perseguir |
| 9 | 0,997 | perseguir | 1,979 | perseguir |
| 10 a 14 | 0,997 | perseguir | 2,089 | perseguir |
| 15 | 0,997 | interceptar | 2,089 | interceptar |
| 16 | 0,997 | interceptar | 2,415 | interceptar |
| 17 | 0,997 | interceptar | 2,746 | interceptar |
| 18 | 9,550 | defender | 3,096 | interceptar |
| 19 | 9,550 | defender | 3,486 | interceptar |
| 20 | 9,550 | defender | 3,948 | interceptar |
| 21 | 9,550 | defender | 4,536 | interceptar |
| 22 | 9,550 | defender | 5,364 | interceptar |
| 23 | 9,550 | defender | 6,715 | interceptar |
| 24 a 40 | 9,550 | defender | 9,550 | defender |

A 18 pasos, en la v5 Inky ya se va a defender y en la v6 sigue cortando el paso. A 24 defiende en las dos. En la v6 volvimos a poner `comidos` a cero sin mover a nadie y volvió a interceptar. Los cuatro casos dieron BIEN.

En la v5 ganó defender 3563 veces de 37.951 decisiones y en la v6, 879 de 36.165. Para comprobar el contador, en la traza contamos por separado las capturas desde la última Power Pill. En 171 ocasiones Pac-Man cogió otra cuando ya llevaba alguna captura. La cuenta que recibieron las reglas coincidió con la de la traza.

En el turno 230, por ejemplo, Pinky tenía una píldora asignada. Pac-Man estaba a 67 pasos y ya se había comido tres fantasmas con la última Power Pill. La R35 y la R36 se activaron con grado 1. Ganó defender con 9,55 frente a 5,82 de perseguir. También comprobamos que seguía funcionando la huida de la v5: estando comestibles huyeron 2981 veces y persiguieron 87.

### Resultados de v6 frente a v5

| Dato | Rival | v5 | v6 | D | 2·ET_D | Resultado |
| --- | --- | ---: | ---: | ---: | ---: | --- |
| Puntos | Básico | 1914 ± 56 | 1854 ± 56 | -61 | 159 | ruido |
|  | Intermedio | 2100 ± 91 | 1939 ± 71 | -162 | 231 | ruido |
|  | Avanzado | 7709 ± 136 | 8081 ± 166 | +372 | 429 | ruido |
|  | **Media** | 3908 ± 58 | 3958 ± 63 | +50 | 171 | ruido |
| Turnos por vida | Básico | 599 ± 59 | 529 ± 54 | -70 | 159 | ruido |
|  | Intermedio | 3738 ± 46 | 3699 ± 50 | -39 | 135 | ruido |
|  | Avanzado | 2723 ± 79 | 2328 ± 80 | -394 | 224 | mejor |
|  | **Media** | 2353 ± 36 | 2185 ± 36 | -168 | 102 | mejor |
| Fantasmas comidos | Básico | 1,77 ± 0,09 | 1,73 ± 0,10 | -0,03 | 0,27 | ruido |
|  | Intermedio | 1,29 ± 0,13 | 1,07 ± 0,11 | -0,22 | 0,34 | ruido |
|  | Avanzado | 9,92 ± 0,19 | 10,89 ± 0,23 | +0,97 | 0,59 | peor |
|  | **Media** | 4,32 ± 0,08 | 4,56 ± 0,09 | +0,24 | 0,25 | ruido |

Si miramos solo los turnos por vida parece que la v6 va mejor. Pac-Man dura 168 turnos menos de media y contra el avanzado dura 394 menos. Pero el avanzado también pasa de comerse 9,92 fantasmas a 10,89 y hace 372 puntos más. En puntos la diferencia no supera el margen de 429.

Para los fantasmas seguimos con la v4. En esta tanda Pac-Man hizo 3835 puntos de media contra la v4, 3908 contra la v5 y 3958 contra la v6. Conseguimos que no huyeran siempre y que defendieran menos veces, pero con ninguno de los dos cambios se ve una mejora clara en puntos.

### IA: prompt utilizados

1. revisa dónde se reinicia `comidos` en la v5. si pacman se come dos fantasmas con una power pill y uno con la siguiente, en la v6 quiero que cuente uno. reinicia al coger la píldora y después suma las capturas del turno, por si se come un fantasma a la vez. cuidado con sumarlo cuatro veces al recorrer los fantasmas.

2. ahora mira por qué inky pasa de interceptar a defender con solo alejar a pacman de 17 a 18 pasos. parte del fcl de la v5 y haz que `distanciaGuardia` y `sinContacto` suban poco a poco y se solapen. haz lo mismo con `amenazado` y `tranquilo` en `distPoder`. mantén el cambio de la huida.

3. deja a inky con una power pill asignada, tres fantasmas comidos y un desvío de 2. pon a pacman a 20 pasos de la píldora y cambia solo su distancia a inky de 0 a 40. enséñame una al lado de la otra las salidas de la v5 y la v6. luego mira cuántas veces gana defender en partida y si al defender menos el avanzado se come más fantasmas.


## Un diario que cuente los ficheros

Las tres comparaciones están en las sesiones 4, 5 y 6. La v2 solo puede perseguir o huir. La v3 añade el corte de Pinky e Inky y es en la v4 donde se reparten las Power Pills. Para repetir esas tres comparaciones se pasa el argumento `diario` a `Comparar`.

## La IA, declarada

Se ha añadido seccion IA en todas las secciones que incluye los prompt utilizados. 

### Que paso con el .md original de las sesiones 4, 5 y 6 antes de la correccion:

Esta parte del diario la habiamos escrito entre varios del grupo y en varios dias. Cada uno iba apuntando lo suyo y al juntarlo todo quedó bastante lioso. Leías la parte de las pruebas y costaba entender qué habíamos cambiado para que salieran esos resultados.

Y por eso pedimos ayuda a ChatGPT para ordenar el texto. Para revisar cada entrada hemos comparado esa parte del MD con las dos versiones que le corresponden: la v1 y la v2 en la sesión 4, la v2 y la v3 en la 5 y la v3 y la v4 en la 6.

Al volver a leer la sesión 5 vimos que ponía que Sue iba a por otra Power Pill. Sin embargo, lo que se añadió en la v3 fue que Pinky e Inky pudieran cortar el paso a Pac-Man. Puede que al rehacer el texto con la IA se mezclaran datos de distintas pruebas. Lo que sí se ve es que esa explicación no corresponde con la v3 que entregamos.

También usamos la IA para preparar el código de los fantasmas, repetir las pruebas y redactar las entradas con los resultados.


**prompt que habiamos usado para redactar esa parte del diario en la entrega original**

> te he pasado dos zips, uno con la versión anterior y otro con la que estamos probando, y debajo te dejo la parte del md de esta sesión. analiza que falla en el md respecto a los cambios reales entre versiones y reestructuralo para que sea tan caótico. quiero que al leer una prueba se entienda qué estamos probando sin tener que buscar la explicación en otra sesión.
>
> primero mira qué cambia de un zip a otro en Ghosts.java y en el fcl que carga cada uno. luego lee lo que te paso del diario y avísame si hay algo que no cuadra con el código. si ves una regla que no está en esa versión, señálamela antes de cambiar el texto.
>
> después ordénalo como las primeras sesiones del md. empieza por el problema que teníamos, explica qué se cambió y usa una de las pruebas para que se entienda. deja la tabla al final y pon en dos líneas contra qué rival se nota el cambio. mantén el lenguaje sencillo y no añadas pruebas ni decisiones que no estén en lo que te paso.
