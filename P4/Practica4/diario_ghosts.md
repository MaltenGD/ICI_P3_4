# Diario - Práctica 4: Ghosts (Razonamiento Borroso)

**Integrantes:** Guillermo Isaac Ramos Medina, Óliver García Aguado, Lin Ling, Liling Chen  
**Grupo:** GIRM_OGA_LIN_LING  

**Concurso de fantasmas:** v4, con `ghosts-v4.fcl`.  
**Rivales:** Ms. Pac-Man Básico, Intermedio y Avanzado, los tres de referencia.  
**Medición:** 300 partidas por versión y rival en cada tanda. Cada comparación indica debajo las semillas usadas. Se mantiene el límite de 4000 turnos del banco, la visión completa y los 40 ms por turno. El motor no repite todos los detalles de una partida solo con la semilla, así que los valores pueden variar al volver a ejecutar el banco.  
**Métricas:** puntos de Pac-Man, turnos por vida y fantasmas comidos. Para los fantasmas interesa que las tres bajen.

# DIARIO DE GHOSTS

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
# Reentrega sesión 4 - sesión 6 #
---

## Reentrega · 16 de diciembre de 2026

Para las sesiones 4, 5 y 6 se ha revisado qué cambios aparecen en los ficheros que se entregaron y se han vuelto a jugar las partidas.

Las versiones que se han probado son las de `v1Ghosts`, `v2Ghosts`, `v3Ghosts` y `v4Ghosts`. Hay dos `ghosts-v1.fcl` en el zip. El que carga `Ghosts.java` es el de `v1Ghosts`, que tiene 38 reglas.

Con `Comparar` se han jugado 300 partidas por versión y rival, con las semillas del 1 al 300 y un límite de 4000 turnos. Las cifras son de Pac-Man, así que a los fantasmas les interesa que bajen. El ± es el error típico. Si la diferencia no supera el doble de su error típico, en la tabla sale «ruido».

Para ver qué hacía cada fantasma se ha pasado aparte `ComprobarTrazaGhosts` con 24 partidas por rival y versión, de la semilla 5001 a la 5024.

## Sesión 4 · Reentrega · v2: perseguir y huir (24 reglas)

En la v1 pasaba una cosa rara con Pinky. Con `soy` a 0 también se activaba el término de Inky. Además, por mucho que subiese el valor de `controlarpills`, el selector no podía elegirlo porque no tenía esa acción en Java.

En `ghosts-v2.fcl` se dejó lo básico para ver qué tal iba si los cuatro iban a por Pac-Man. Solo hay dos salidas, `perseguir` y `huir`. Ahora `soy` sigue el orden del motor (0 Blinky, 1 Pinky, 2 Inky y 3 Sue) y cada número activa solo el nombre que le toca. Al huir se mira hasta dónde llegaría el fantasma en 9 pasos por cada salida y se intenta que no se junte con otro que también sea comestible.

En `ProbarBorrosoGhosts`, con Blinky a 45 pasos de Pac-Man y 13 turnos de comestible, salió `huir`. Dejando todo igual y poniendo el tiempo a 0, salió `perseguir`. Los 6 casos dieron BIEN.

En las 72 partidas se activaron las 24 reglas. De las 40.238 decisiones, 37.160 fueron perseguir y 3.078 huir. Esas 3.078 coinciden con las veces que se activó la R1. Por ejemplo, en el turno 468 Inky tenía a Pac-Man a 8 pasos. La R2 se activó con 0,43 y la R4 con 1. Ganó huir por 6,72 frente a 1,26. El problema es que, aunque cambie ese valor, mientras sea comestible siempre acaba huyendo.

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

Lo que más se nota es el intermedio. Pac-Man dura más por vida, pero pasa de comerse 4,59 fantasmas a 1,01 y hace 2605 puntos menos. Con el básico y el avanzado la diferencia en puntos entra dentro del ruido.

## Sesión 5 · Reentrega · v3: cortar el paso a Pac-Man (34 reglas)

Si los cuatro entran en un pasillo por detrás de Pac-Man, los cuatro acaban yendo al mismo sitio. La idea de la v3 es que Pinky e Inky puedan ir a por él por delante.

En `ghosts-v3.fcl` se mantienen las 24 reglas y se añaden las R25 a R34 para `interceptar`. En Java se mira dónde estaría Pac-Man si siguiera en la dirección que lleva hasta 18 pasos. A la distancia del fantasma a ese punto se le resta la distancia hasta donde está Pac-Man ahora. Eso es `desvio`. Si para cortarle el paso tiene que dar mucha vuelta, le sale mejor ir directo a por él.

En `ProbarBorrosoGhosts` se ve bien con Pinky a 45 pasos de Pac-Man y a 8 de otro fantasma. Con un desvío de 10 todavía gana interceptar (3,809 frente a 3,695). Con 11 ya gana perseguir (3,900 frente a 3,414). Solo se ha cambiado un paso. Los 6 casos dieron BIEN.

En la traza se activaron las 34 reglas. Pinky cortó el paso 1480 veces e Inky 1478. Blinky y Sue ninguna. En el turno 60, Pinky estaba a 62 pasos de Pac-Man y a 44 del punto de corte. La R25 se activó con 1 y la R22 con 0,5. Ganó interceptar con 8,70 frente a 5,73 de perseguir.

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

Con el básico sí se nota el cambio. Hace 425 puntos menos y pasa de durar 845 turnos por vida a 393. Con el avanzado sigue quedando un problema: de media se come más de 11 fantasmas por partida.

## Sesión 6 · Reentrega · v4: defender las Power Pills (44 reglas)

En la v3 se intentaba cortar el paso a Pac-Man, pero si llegaba a una Power Pill tocaba salir corriendo otra vez. En la v4 se prueba a defenderlas cuando Pac-Man ya se ha comido varios fantasmas.

`Ghosts.java` reparte las Power Pills entre Sue, Inky y Pinky según la distancia. Si un fantasma está en la cárcel o es comestible, se queda sin asignación. Si se le asigna una a Inky, por ejemplo, esa ya no se le puede dar a Pinky ni a Sue. Blinky sigue a por Pac-Man. En `ghosts-v4.fcl` se añaden las R35 a R44 y la salida `defender`. Para decidir se mira si hay una píldora asignada, cuánto le falta a Pac-Man para llegar a ella y cuántos fantasmas se ha comido.

Aquí hay un detalle: `comidos` cuenta toda la partida. Si Pac-Man se come dos fantasmas con una Power Pill y uno con otra, ya cuenta como tres. Tampoco hace falta que llegue a cinco como ponía antes en el diario.

En `ProbarBorrosoGhosts`, con Inky a 45 pasos de Pac-Man y una Power Pill asignada, con 2 comidos salió `interceptar`. Cambiando solo el 2 por un 3 salió `defender`. Al acercar a Pac-Man a 7 pasos volvió a `perseguir`. Los 12 casos dieron BIEN.

Se activaron las 44 reglas. De las 39.226 decisiones, `defender` ganó 3702 veces: 1365 con Pinky, 1177 con Inky y 1160 con Sue. En el turno 579, Pac-Man ya se había comido tres fantasmas. Para Pinky se activaron la R35 y la R36 con grado 1. Salió defender con 9,55 y perseguir se quedó en 5,85.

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

### Elección para el concurso

Nos quedamos con la v4 porque es la que menos puntos le deja hacer a Pac-Man: 3835 de media, frente a 4072 con la v3 y 4283 con la v2.  
Frente a la v3, Pac-Man dura de media 122 turnos más por vida, pero el avanzado se come 1,51 fantasmas menos y hace 767 puntos menos por partida.

---

# Sesión 7 · Reentrega de las misiones

## 16 de diciembre de 2026

Para estas pruebas se ha vuelto a pasar `Comparar` con 300 partidas por versión y rival, las semillas del 1 al 300 y el límite de 4000 turnos. Son 3000 partidas para Pac-Man y 2700 para los fantasmas. Las trazas se han sacado aparte, con 24 partidas contra el básico, el intermedio y el avanzado, de la semilla 5001 a la 5024.

En las tablas se mantiene el formato de las sesiones anteriores. Los puntos son siempre los de Pac-Man. Cuando probamos los fantasmas, lo que nos interesa es que haga menos puntos.

## Una huida que decida algo · Fantasmas v5

En la v4 daba igual que al fantasma le quedaran 5 turnos de comestible o 50. Si se lo podía comer Pac-Man, salía huyendo. En la traza de esta tanda se ve bastante claro: de las 2845 veces que tuvo que decidir estando comestible, huyó las 2845.

Si Pac-Man está en la otra punta del mapa y al fantasma se le va a acabar el tiempo, no tiene mucho sentido que se siga alejando para luego tener que volver. Para probar esto se han cambiado dos reglas en `ghosts-v5.fcl`. Se mantienen las 44 reglas.

- La R8 antes volvía a dar valor a huir. Ahora le da valor a perseguir si Pac-Man está lejos y queda poco tiempo de comestible.
- La R9 antes bajaba el valor de perseguir siempre que el fantasma fuera comestible. Ahora lo baja si queda bastante tiempo o Pac-Man no está lejos.

### Pruebas

En `ProbarBorrosoGhosts` se ha probado con Blinky. Primero se ha acercado a Pac-Man y luego se ha vuelto a dejar lejos cambiando el tiempo.

| Distancia a Pac-Man | Tiempo comestible | v4 | v5 |
| ---: | ---: | --- | --- |
| 90 | 5 | huir | BIEN, perseguir |
| 12 | 5 | huir | BIEN, huir |
| 90 | 50 | huir | BIEN, huir |

Con la v5, de las 2503 decisiones estando comestible, en 2434 ganó huir y en 69 perseguir. En una de las partidas, en el turno 452, a Pinky le quedaban 9 turnos y Pac-Man estaba a 107 pasos. La R8 se activó con 0,95 y la R9 con 0,05. Ganó perseguir con 7,71 frente a 5,30 de huir.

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

Aunque ahora hay veces que el fantasma deja de huir, en puntos no se nota una mejora. Pac-Man hace 73 puntos más de media y la diferencia entra dentro del ruido. Entre las dos nos quedamos con la v4. Para la siguiente prueba partimos de la v5 para mantener el cambio de la huida y probar solo la defensa.

## La defensa, cuando toca · Fantasmas v6

En la v5, si Pac-Man se comía dos fantasmas con una Power Pill y uno con otra, ya contaba como tres. Aunque luego pasara el resto de la partida sin comerse ninguno, las reglas de defender seguían teniendo en cuenta esos tres.

En `Ghosts.java` se ha cambiado la cuenta para la v6. Al comerse otra Power Pill se vuelve a empezar de cero. Primero se reinicia y después se suman los fantasmas de ese turno, por si se come alguno a la vez que la píldora. La cuenta se actualiza una sola vez por turno, aunque les toque moverse a varios fantasmas.

El otro problema se ve probando con Inky. Si Pac-Man se alejaba un solo paso, de 17 a 18, defender pasaba de 0,997 a 9,550. En `ghosts-v6.fcl` se parte de las 44 reglas de la v5 y se han cambiado estos valores:

| Qué se mira | v5 | v6 |
| --- | --- | --- |
| `distanciaGuardia`: si el fantasma tiene espacio para ir a defender | de 7 a 8 pasos | de 7 a 16 |
| `sinContacto`: si Pac-Man se ha alejado del fantasma | de 17 a 18 | de 12 a 24 |
| `distPoder`: si Pac-Man está cerca de la Power Pill asignada | de 23 a 25 | de 16 a 32 |

Por ejemplo, si Pac-Man está a 24 pasos de la Power Pill, ahora `amenazado` y `tranquilo` valen 0,5 cada uno. Entre 12 y 16 pasos de distancia al fantasma también se solapan los otros dos cambios.

### Pruebas y curva de 0 a 40 pasos

En `ProbarBorrosoGhosts` se ha dejado a Inky con una Power Pill asignada. Pac-Man está a 20 pasos de la píldora, se ha comido tres fantasmas y el desvío de Inky es de 2 pasos. Solo se cambia `distPacman` de uno en uno. En la tabla se han juntado las filas que salen iguales.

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

A 18 pasos la v5 defiende y la v6 sigue cortando el paso. A 24 las dos defienden. En la v6, dejando todo igual y volviendo a poner la cuenta a cero, Inky vuelve a interceptar. Los cuatro casos dieron BIEN.

En la traza de la v5 ganó defender 3563 veces de 37.951 decisiones. En la v6 ganó 879 de 36.165. También se comprobó la cuenta con lo que pasaba en partida. En 171 ocasiones Pac-Man cogió otra Power Pill cuando ya se había comido algún fantasma con la anterior. La cuenta de la v6 coincidió con la del motor al revisar las capturas desde cada píldora.

En el turno 230 de una de las partidas, Pinky tenía una píldora asignada, Pac-Man estaba a 67 pasos y ya se había comido tres fantasmas con la última Power Pill. Las R35 y R36 se activaron con grado 1. Ganó defender con 9,55 frente a 5,82 de perseguir. En la v6 también se mantuvo el cambio de la huida: estando comestibles huyeron 2981 veces y persiguieron 87.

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

Con la v6 Pac-Man dura 168 turnos menos por vida de media. Contra el avanzado se nota más, pero también se come casi un fantasma más por partida y acaba haciendo más puntos. La diferencia de puntos entra dentro del ruido.

Para los fantasmas seguimos con la v4. En esta tanda es la que menos puntos deja hacer de media (3835 frente a 3908 y 3958). Las dos pruebas nuevas cambian cuándo huyen y cuándo defienden, pero ninguna demuestra una mejora en puntos.

## Un diario que cuente los ficheros

La explicación y las tres comparaciones están en las sesiones 4, 5 y 6 de la reentrega. Para comprobarlas se han usado los FCL de las carpetas de cada versión, que son los que carga el controlador.

| Sesión | Comparación | Qué se ve en el fichero y en la prueba |
| --- | --- | --- |
| 4 | v2 frente a v1 | De 38 reglas se pasa a 24. Blinky huye o persigue según el tiempo que le queda de comestible. |
| 5 | v3 frente a v2 | Hay 34 reglas. Pinky e Inky pueden interceptar. En el caso de Pinky se ve el cambio al pasar de 10 a 11 pasos de desvío. |
| 6 | v4 frente a v3 | Hay 44 reglas. Se añade defender. Inky cambia de interceptar a defender al pasar de dos a tres fantasmas comidos. |

Las tres tablas usan las semillas del 1 al 300. La elección de la v4 está al final de la sesión 6. La v4 se ha vuelto a probar para compararla con la v5 y la v6, por eso algunas cifras por rival cambian respecto a la sesión 6.


Para ver las pruebas y el uso de IA de esta sesión, consultar el diario completo en [diario.md](diario.md).
