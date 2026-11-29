# Diario - Práctica 3: Fantasmas

**Integrantes:** Óliver García Aguado y Guillermo Isaac Ramos Medina  
**Grupo:** OGA_GIRM  
**Controlador:** Fantasmas  

---

## Sesión 1 (Jueves 29) · Primer contacto con Jess y port de la Pracitca 2 a reglas (version v0)

Empezamos la práctica leyendo la wiki de la asignatura y mirando qué traía el zip de partida. Al principio el tema de las reglas con Jess nos chocó un poco, sobre todo al ver cómo se integraba Java con CLIPS: las clases RuleEngine, RulesInput y RulesAction, cómo funciona la agenda de Rete y cómo se resuelve qué acción ejecutar con el campo "priority" del hecho "ACTION".

Estuvimos un buen rato decidiendo qué estrategia seguir. Vimos claro que ponernos a inventar una lógica de cero en un lenguaje nuevo era una mala idea e iba a ser complicado. Como el controlador de la práctica anterior (GhostsV0Me) funciona bien, decidimos que la "v0" de esta práctica fuera un port directo de la máquina de estados a reglas.

Antes de programar tuvimos en cuenta que:
- CLIPS tiene que usarse para evaluar condiciones y decidir prioridades, sin meter logica pesada ahí dentro.
- Toda la matemática pesada la dejariamos en metodos estáticos en alguna clase auxiliar (esta terminó siendo LogicaFantasma.java.)
- Las acciones de la FSM anterior las adaptamos a clases que heredan de "RulesAction": "PerseguirAction", "HuirAction", "EmboscarAction", "GuardarPPillAction" y "DispersarAction".
- En "GhostsInput.java" preparamos los hechos que necesita leer el motor: el hecho "FANTASMA" con las distancias calculadas y si está en la cárcel o comestible, el hecho "MSPACMAN" con la distancia a la píldora de poder más cercana, y el hecho "GRUPO" con el booleano "apretado" para saber si hay compañeros a menos de 5 nodos.

Al principio dudamos si crear cuatro archivos ".clp" separados (uno para cada fantasma), pero era una locura mantener cuatro ficheros casi iguales. Lo solucionamos metiendo el hecho "(YO (nombre ?yo))" que se aserta antes de cada turno en Java, y así usamos un único archivo "ghosts-v0.clp" para los cuatro.

Tuvimos un par de problemas al arrancar con Jess (por ejemplo, recordar que los booleanos en los templates van como símbolos en minúsculas tipo "true"/"false", y ajustar los tipos de los slots numéricos para que no diera error de parseo). Una vez resuelto, dejamos montadas las **6 reglas** de partida:

- "huirComestible" (prioridad 90): si somos comestibles y estamos libres, huir.
- "dispersar" (prioridad 40): si el grupo está apretado y Ms. Pac-Man no está encima, abrirse en las intersecciones.
- "emboscarPinky" (prioridad 20): solo para Pinky, prediciendo casillas por delante de Pac-Man.
- "guardarPPillInky" (prioridad 20): solo para Inky, si llega a una píldora de poder con ventaja frente a Pac-Man.
- "perseguir" (prioridad 10): regla base por defecto para Blinky y Sue, o cuando los otros no tienen rol activo.
- "pacmanCerca" (salience 10): regla intermedia. Si Pac-Man está a 10 o menos pasos, mete el hecho "(PACMAN_CERCA)" para que la regla de dispersión no se dispare y los fantasmas no se abran cuando están a punto de cazarla.

Probamos la "v0" en "VerPartida" y con "TrazaReglas". La traza salía limpia, sin excepciones de Jess, y vimos que las prioridades funcionaban como esperábamos.

---

## Sesión 2 (Viernes 30)· Ver las partidas y la idea de la v1

Una vez teníamos la base funcionando, nos pusimos a mirar varias partidas en pantalla con "VerPartida" para ver cómo se comportaban en juego real. 

En general se movían coordinados, pero cuando Ms. Pac-Man va directa a una píldora de poder, los fantasmas morían de forma absurda. Los fantasmas seguían en su persecución o emboscada a tope hacia ella, Pac-Man tocaba la píldora y justo en ese momento, se comía al fantasma que tenía a dos casillas sin que este pudiera hacer nada. En muchos turnos perdíamos dos o tres fantasmas seguidos por el mismo motivo.

Pensamos que la solución era meter una regla preventiva en "ghosts-v1.clp" en la que si vemos que Ms. Pac-Man está muy cerca de una píldora de poder y nosotros estamos cerca de ella, cancelar el ataque y salir corriendo antes de que se la coma.

Añadimos la regla R7 ("huirDeLaPPill"):

```clips
;; =================== v1: UN CAMBIO ===================
;; R7 . Ms. Pac-Man junto a una ppill y yo a menos de 20 de ella: no acercarse
(defrule huirDeLaPPill
   (MSPACMAN (distPPill ?p&:(< ?p 15)))
   (YO (nombre ?yo))
   (FANTASMA (nombre ?yo) (comestible false) (enCarcel false) (distPacman ?d&:(< ?d 20)))
   =>
   (assert (ACTION (id huir) (info "R7: Ms. Pac-Man junto a una PPill") (priority 45))))
```

Le pusimos prioridad a 45 para que estuviese por encima de dispersarse (40) y de los roles de ataque (20 y 10), pero sin interferir con la huida cuando ya somos comestibles (90).

Comprobamos con "TrazaReglas" que la regla se disparaba en las situaciones previstas y dejamos el código listo para medirlo contra la v0.


### Resultados frente a v0 (300 partidas)

#### puntos concedidos
| rival | v0 ± error tipico | v1 ± error tipico | D | 2 · ET_D | resultado |
| :--- | ---: | ---: | ---: | ---: | :--- |
| Basico | 2322 ± 58 | 2219 ± 50 | -103 | 153 | ruido |
| Intermedio | 4318 ± 142 | 4316 ± 143 | -2 | 402 | ruido |
| Avanzado | 8811 ± 142 | 9404 ± 150 | +593 | 412 | **peor** |
| media (3 rivales) | 5150 ± 69 | 5313 ± 71 | +163 | 199 | **ruido** |

*Veredicto de puntos:* v1 es mejor contra 0 rivales, peor contra 1 y no se distingue contra 2.

#### turnos por vida
| rival | v0 ± error tipico | v1 ± error tipico | D | 2 · ET_D | resultado |
| :--- | ---: | ---: | ---: | ---: | :--- |
| Basico | 578 ± 50 | 689 ± 60 | +111 | 157 | ruido |
| Intermedio | 2603 ± 84 | 2543 ± 87 | -61 | 241 | ruido |
| Avanzado | 2229 ± 77 | 2385 ± 78 | +155 | 218 | ruido |
| media (3 rivales) | 1804 ± 42 | 1872 ± 44 | +69 | 120 | **ruido** |

*Veredicto de turnos:* no hay diferencia estadística en ningún rival ($|D| \le 2\cdot ET_D$).

#### fantasmas comidos
| rival | v0 ± error tipico | v1 ± error tipico | D | 2 · ET_D | resultado |
| :--- | ---: | ---: | ---: | ---: | :--- |
| Basico | 2.22 ± 0.09 | 2.09 ± 0.08 | -0.13 | 0.25 | ruido |
| Intermedio | 4.52 ± 0.20 | 4.53 ± 0.20 | +0.00 | 0.56 | ruido |
| Avanzado | 11.77 ± 0.20 | 12.58 ± 0.20 | +0.81 | 0.57 | **peor** |
| media (3 rivales) | 6.17 ± 0.10 | 6.40 ± 0.10 | +0.23 | 0.28 | **ruido** |

*Veredicto de fantasmas comidos:* v1 es peor contra Avanzado y ruido contra los otros dos.

---

### ¿Por qué ha salido tan mal contra Avanzado?

La idea parecía buena en teoría, pero la puntuacion incluso empeora con el pacman en avanzado.

Pusimos de nuevo "VerPartida" contra el rival Avanzado y nos dimos cuenta de varias cosas:

1. Poner un radio de 15 pasos para la píldora hace que los fantasmas salgan corriendo antes de tiempo. 
2. Los fantasmas se acorralan solos para cuando pacman se ha comido la power pil, de forma que no tienen forma de huir



### Qué hacer en la siguiente versión (v2)
Lo dejamos aquí por hoy. Visto que la huida preventiva aislada de la v1 empeora el control del mapa, para la `v2` tenemos claro el plan:
- Quitar esa regla de huida preventiva por píldoras de poder y volver a la huida cuando son comestibles.
- Mejorar mas la intercepción anticipada de rutas (aprovechando la acción de emboscada) para que todos los fantasmas puedan hacerlo (no solo Pinkys).
- Controlar el final de partida supervisando las últimas píldoras ya que es mas facil campear las pocas pildoras del final.

---

## Sesión 3 (Viernes 30) Versión v2: Intercepción, control de comida y 15 reglas

Se ha creado una nueva versión de las reglas de los fantasmas (`ghosts-v2.clp`) a partir de la plantilla y de los problemas detectados en las versiones anteriores. Definimos quince reglas para controlar el comportamiento de BLINKY, PINKY, INKY y SUE. Usamos la estrategia de diferentes prioridades para decidir las acciones: Huir tiene prioridad 90, controlar comida 70, interceptar 60-65, dispersarse 40, guardar una píldora de poder / roles 20-25 y perseguir 10.

Detectaremos si Ms. Pac-Man está cerca cuando la distancia es de diez pasos o menos. 
También se comprueba si el grupo está demasiado junto para permitir que los fantasmas se distribuyan por el mapa. 
Se han añadido reglas para huir cuando el fantasma es comestible. 
También se permite perseguir cuando no es comestible, y se asignan comportamientos diferentes según el fantasma: PINKY puede emboscar/interceptar, INKY puede guardar una píldora de poder o sustituir a Sue en el control de comida, SUE y BLINKY controlan las últimas píldoras normales restantes (`COMIDA`), y el resto mantiene la presión o persecución. Por último, se han añadido reglas individuales de dispersión (`separarBlinky`, `separarPinky`, `separarInky`, `separarSue`) cuando están demasiado juntos y Pac-Man se encuentra lejos.

### Resultados de v2 frente a v1

#### Turnos por vida
| rival | v1 ± error tipico | v2 ± error tipico | D | 2 · ET_D | resultado |
| --- | ---: | ---: | ---: | ---: | --- |
| Basico | 487 ± 42 | 440 ± 38 | -47 | 113 | ruido |
| Intermedio | 2910 ± 83 | 2939 ± 82 | +29 | 234 | ruido |
| Avanzado | 2171 ± 78 | 2034 ± 72 | -138 | 213 | ruido |
| MEDIA (3) | 1856 ± 41 | 1804 ± 39 | -52 | 112 | ruido |

La media de turnos por vida pasa de 1856 a 1804. v2 reduce los turnos por vida.

#### Fantasmas comidos
| rival | v1 ± error tipico | v2 ± error tipico | D | 2 · ET_D | resultado |
| --- | ---: | ---: | ---: | ---: | --- |
| Basico | 2,05 ± 0,09 | 2,01 ± 0,09 | -0,04 | 0,26 | ruido |
| Intermedio | 3,31 ± 0,18 | 3,66 ± 0,18 | +0,34 | 0,52 | ruido |
| Avanzado | 12,14 ± 0,22 | 11,97 ± 0,21 | -0,17 | 0,61 | ruido |
| MEDIA (3) | 5,83 ± 0,10 | 5,88 ± 0,10 | +0,04 | 0,28 | ruido |

#### Puntos concedidos
| rival | v1 ± error tipico | v2 ± error tipico | D | 2 · ET_D | resultado |
| --- | ---: | ---: | ---: | ---: | --- |
| Basico | 2230 ± 57 | 2221 ± 54 | -10 | 157 | ruido |
| Intermedio | 3446 ± 131 | 3661 ± 136 | +214 | 378 | ruido |
| Avanzado | 9079 ± 156 | 8926 ± 152 | -152 | 436 | ruido |
| MEDIA (3) | 4918 ± 71 | 4936 ± 70 | +17 | 199 | ruido |

La media de puntos pasa de 4918 a 4936 (una diferencia imperceptible). Por lo tanto, v2 obtiene una puntuación ligeramente mayor.

### Valoración de los cambios

v2 da resultados muy parecidos a v1. Hay mejora contra el rival Avanzado (de 9079 a 8926 y los turnos por vida de 2171 a 2034), pero empeora un poco contra Intermedio. No hay mucha diferencia frente a los rivales individuales.

# REENTREGA Fantasmas

## Fantasmas que se reparten

Evolución de los fantasmas: v0, v2 y v3
En v2 detectamos un problema de solapamiento entre las reglas interceptar y perseguir: ambas tenían las mismas condiciones, pero interceptar tenía prioridad 60 frente a la prioridad 10 de perseguir. Esto provocaba que la persecución quedase eclipsada.

También existían reglas específicas para PINKY y SUE que repetían el comportamiento de interceptación, y cuatro reglas independientes para dispersar a los fantasmas.

En v3 hemos realizado los siguientes cambios:

Hemos añadido una condición propia a interceptar: Pac-Man debe estar a más de 10 unidades y el grupo no debe estar apretado.
Hemos unificado las cuatro reglas de separación en una única regla separar, utilizando la variable ?yo.
Hemos eliminado interceptarPinky e interceptarSue.
Hemos conservado las estrategias de control de comida, protección de PPill y presión de BLINKY.
Resultados de Comparar


### Resultados de v3 frente a v2 y v1

#### Puntos concedidos
```
== puntos: v2 frente a v1 (menos es mejor) ==
rival                        v1               v2         D   2·ET_D
Basico                2150 ± 46        2291 ± 67      +141      163  ruido
Intermedio           4141 ± 127       5059 ± 195      +918      466  peor
Avanzado             9120 ± 148      10808 ± 185     +1689      473  peor
------------------------------------------------------------------------
MEDIA (3)             5137 ± 67        6053 ± 92      +916      228  peor
v2 es mejor contra 0 rivales, peor contra 2 y no se distingue contra 1.

== puntos: v3 frente a v2 (menos es mejor) ==
rival                        v2               v3         D   2·ET_D
Basico                2291 ± 67        2277 ± 63       -14      184  ruido
Intermedio           5059 ± 195       5205 ± 147      +145      488  ruido
Avanzado            10808 ± 185       9496 ± 149     -1312      475  mejor
------------------------------------------------------------------------
MEDIA (3)             6053 ± 92        5659 ± 73      -393      235  mejor
v3 es mejor contra 1 rivales, peor contra 0 y no se distingue contra 2.

```
#### Turnos por vida
```
== turnos por vida: v2 frente a v1 (menos es mejor) ==
rival                        v1               v2         D   2·ET_D
Basico                 626 ± 55         816 ± 68      +190      174  peor
Intermedio            2662 ± 86        3178 ± 73      +517      226  peor
Avanzado              2266 ± 79        2717 ± 76      +450      219  peor
------------------------------------------------------------------------
MEDIA (3)             1851 ± 43        2237 ± 42      +386      120  peor
v2 es mejor contra 0 rivales, peor contra 3 y no se distingue contra 0.

== turnos por vida: v3 frente a v2 (menos es mejor) ==
rival                        v2               v3         D   2·ET_D
Basico                 816 ± 68         568 ± 46      -248      164  mejor
Intermedio            3178 ± 73        1982 ± 81     -1197      218  mejor
Avanzado              2717 ± 76        2444 ± 76      -272      215  mejor
------------------------------------------------------------------------
MEDIA (3)             2237 ± 42        1665 ± 40      -572      116  mejor
v3 es mejor contra 3 rivales, peor contra 0 y no se distingue contra 0.
```
#### Fantasmas comidos
```
== fantasmas comidos: v2 frente a v1 (menos es mejor) ==
rival                        v1               v2         D   2·ET_D
Basico              1,93 ± 0,09      2,16 ± 0,11     +0,24     0,28  ruido
Intermedio          4,19 ± 0,17      5,22 ± 0,26     +1,03     0,61  peor
Avanzado           12,22 ± 0,20     13,99 ± 0,24     +1,77     0,63  peor
------------------------------------------------------------------------
MEDIA (3)           6,11 ± 0,09      7,13 ± 0,12     +1,01     0,31  peor
v2 es mejor contra 0 rivales, peor contra 2 y no se distingue contra 1.

== fantasmas comidos: v3 frente a v2 (menos es mejor) ==
rival                        v2               v3         D   2·ET_D
Basico              2,16 ± 0,11      2,04 ± 0,10     -0,13     0,30  ruido
Intermedio          5,22 ± 0,26      5,75 ± 0,21     +0,52     0,66  ruido
Avanzado           13,99 ± 0,24     12,32 ± 0,20     -1,67     0,63  mejor
------------------------------------------------------------------------
MEDIA (3)           7,13 ± 0,12      6,70 ± 0,10     -0,42     0,32  mejor
v3 es mejor contra 1 rivales, peor contra 0 y no se distingue contra 2.
```
### Valoración de los cambios
Elegimos la versión v3 porque consigue mejores resultados medios que v2 en los tres apartados. Destaca la reducción de turnos por vida y la mejora frente al rival avanzado.

Además, v3 tiene una estructura de reglas más sencilla y coherente: evita condiciones duplicadas, permite que las estrategias específicas puedan ganar y reduce cuatro reglas de dispersión a una sola.

Por tanto, consideramos que v3 ofrece un mejor equilibrio entre rendimiento y organización del sistema de reglas. La comparación con v0 queda pendiente de completar para determinar si también supone una mejora respecto a la versión inicial.

## La comida que nadie controla
Usamos los archivos GhostsInput2.java y ghostsv2.1.clp.
Modificamos Ghosts.java

BIEN R3 SUE
BIEN R4 BLINKY
BIEN R5 INKY

Estas reglas ahora funcionan correctamente en sus respectivos casos de prueba.

Para evaluar el cambio introducido en la versión v2.1, se ha utilizado la clase Comparar, enfrentando la nueva versión con la versión anterior v2.

Se han ejecutado 300 partidas por versión y rival, utilizando las mismas semillas (del 1 al 300) y las mismas métricas.

Resultados:
```
300 partidas por versión y rival, semillas 1 a 300, comparando fantasmas.

== puntos: v2.1 frente a v2 (menos es mejor) ==
rival                        v2             v2.1         D   2·ET_D
Basico                2432 ± 74        2354 ± 70       -78      204  ruido
Intermedio           4948 ± 186       5004 ± 202       +56      550  ruido
Avanzado            10791 ± 172      10904 ± 167      +113      480  ruido
------------------------------------------------------------------------
MEDIA (3)             6057 ± 88        6087 ± 91       +30      253  ruido
v2.1 es mejor contra 0 rivales, peor contra 0 y no se distingue contra 3.

== turnos por vida: v2.1 frente a v2 (menos es mejor) ==
rival                        v2             v2.1         D   2·ET_D
Basico                 748 ± 64         721 ± 60       -27      175  ruido
Intermedio            3156 ± 75        3174 ± 73       +18      208  ruido
Avanzado              2837 ± 75        2790 ± 75       -48      212  ruido
------------------------------------------------------------------------
MEDIA (3)             2247 ± 41        2228 ± 40       -19      115  ruido
v2.1 es mejor contra 0 rivales, peor contra 0 y no se distingue contra 3.

== fantasmas comidos: v2.1 frente a v2 (menos es mejor) ==
rival                        v2             v2.1         D   2·ET_D
Basico              2,16 ± 0,11      2,08 ± 0,11     -0,07     0,31  ruido
Intermedio          5,14 ± 0,24      5,14 ± 0,25     +0,00     0,70  ruido
Avanzado           14,10 ± 0,22     14,12 ± 0,22     +0,01     0,62  ruido
------------------------------------------------------------------------
MEDIA (3)           7,13 ± 0,12      7,11 ± 0,12     -0,02     0,33  ruido
v2.1 es mejor contra 0 rivales, peor contra 0 y no se distingue contra 3.
```

En las tres métricas, las diferencias se encuentran dentro del margen de error.

En conclusión, la incorporación del control de comida permite activar las tres reglas que anteriormente no se ejecutaban, pero no produce una mejora estadísticamente significativa en el rendimiento global de los fantasmas frente a v2.

Por tanto, el cambio cumple su objetivo funcional, aunque experimentalmente ambas versiones presentan un rendimiento equivalente dentro del margen de error observado.

## Emboscar por delante
Usamos los archivos GhostsInput2.java y ghostsv2.2.clp.
Modificamos Ghosts.java

En esta versión hemos introducido una nueva acción de emboscada que corrige el error de la implementación anterior. Antes, el cálculo de los pasos de predicción utilizaba repetidamente la posición del fantasma, en lugar de avanzar desde la posición de Ms. Pac-Man. La nueva acción calcula correctamente un objetivo situado hasta PASOS_PREDICCION nodos por delante de Ms. Pac-Man, siguiendo su dirección actual.

Hemos mantenido la acción antigua y creado una nueva implementación para poder comparar ambas versiones sin modificar el resto del comportamiento. Las reglas de interceptación pasan a utilizar la nueva acción.

Observación en VerPartida

Al observar las partidas y la traza, comprobamos que las distintas estrategias siguen activándose según sus prioridades. Se producen situaciones de interceptación, persecución, huida y búsqueda de zonas con comida. La traza muestra que las reglas de interceptación se activan en diferentes momentos y que pueden perder frente a otras acciones de mayor prioridad.

Resultados de Comparar

Se realizaron 300 partidas por versión y rival, utilizando las semillas de la 1 a la 300.

En puntos, v2.2 obtiene una media de 6049 frente a los 6245 de v2.1. La diferencia es de -196 puntos, pero queda por debajo del umbral de incertidumbre (2·ET_D = 259), por lo que se considera ruido.

En turnos por vida, ambas versiones prácticamente empatan: 2225 frente a 2227.

En fantasmas comidos, v2.2 obtiene 7,20 frente a 7,38 de v2.1, una diferencia de -0,18 que tampoco resulta significativa.
```
300 partidas por versión y rival, semillas 1 a 300, comparando fantasmas.

== puntos: v2.1 frente a v2 (menos es mejor) ==
rival                        v2             v2.1         D   2·ET_D
Basico                2440 ± 69        2391 ± 71       -48      197  ruido
Intermedio           5057 ± 190       5381 ± 205      +324      559  ruido
Avanzado            10769 ± 174      10963 ± 172      +194      490  ruido
------------------------------------------------------------------------
MEDIA (3)             6089 ± 89        6245 ± 92      +157      256  ruido
v2.1 es mejor contra 0 rivales, peor contra 0 y no se distingue contra 3.

== puntos: v2.2 frente a v2.1 (menos es mejor) ==
rival                      v2.1             v2.2         D   2·ET_D
Basico                2391 ± 71        2392 ± 67        +1      194  ruido
Intermedio           5381 ± 205       5114 ± 193      -267      562  ruido
Avanzado            10963 ± 172      10641 ± 182      -323      501  ruido
------------------------------------------------------------------------
MEDIA (3)             6245 ± 92        6049 ± 91      -196      259  ruido
v2.2 es mejor contra 0 rivales, peor contra 0 y no se distingue contra 3.

== turnos por vida: v2.1 frente a v2 (menos es mejor) ==
rival                        v2             v2.1         D   2·ET_D
Basico                 710 ± 60         709 ± 60        -1      169  ruido
Intermedio            3214 ± 73        3178 ± 76       -36      210  ruido
Avanzado              2723 ± 77        2792 ± 74       +70      213  ruido
------------------------------------------------------------------------
MEDIA (3)             2216 ± 41        2227 ± 41       +11      115  ruido
v2.1 es mejor contra 0 rivales, peor contra 0 y no se distingue contra 3.

== turnos por vida: v2.2 frente a v2.1 (menos es mejor) ==
rival                      v2.1             v2.2         D   2·ET_D
Basico                 709 ± 60         853 ± 66      +144      179  ruido
Intermedio            3178 ± 76        3148 ± 75       -30      214  ruido
Avanzado              2792 ± 74        2673 ± 75      -119      210  ruido
------------------------------------------------------------------------
MEDIA (3)             2227 ± 41        2225 ± 42        -2      116  ruido
v2.2 es mejor contra 0 rivales, peor contra 0 y no se distingue contra 3.

== fantasmas comidos: v2.1 frente a v2 (menos es mejor) ==
rival                        v2             v2.1         D   2·ET_D
Basico              2,25 ± 0,11      2,17 ± 0,11     -0,08     0,32  ruido
Intermedio          5,16 ± 0,25      5,62 ± 0,26     +0,46     0,72  ruido
Avanzado           14,08 ± 0,23     14,34 ± 0,22     +0,26     0,63  ruido
------------------------------------------------------------------------
MEDIA (3)           7,16 ± 0,12      7,38 ± 0,12     +0,21     0,33  ruido
v2.1 es mejor contra 0 rivales, peor contra 0 y no se distingue contra 3.

== fantasmas comidos: v2.2 frente a v2.1 (menos es mejor) ==
rival                      v2.1             v2.2         D   2·ET_D
Basico              2,17 ± 0,11      2,14 ± 0,11     -0,03     0,31  ruido
Intermedio          5,62 ± 0,26      5,42 ± 0,25     -0,20     0,73  ruido
Avanzado           14,34 ± 0,22     14,04 ± 0,23     -0,30     0,64  ruido
------------------------------------------------------------------------
MEDIA (3)           7,38 ± 0,12      7,20 ± 0,12     -0,18     0,34  ruido
v2.2 es mejor contra 0 rivales, peor contra 0 y no se distingue contra 3.
```
Conclusión

La nueva predicción parece ofrecer resultados ligeramente mejores en las tres métricas, especialmente en puntos frente a los rivales Intermedio y Avanzado. Sin embargo, ninguna diferencia supera el margen de incertidumbre estadística.

Por tanto, no podemos concluir que v2.2 sea mejor que v2.1. La modificación corrige el error de implementación y consigue una tendencia favorable, pero todavía no demuestra una mejora significativa en el rendimiento global.

## La IA, declarada

Durante el desarrollo de la práctica se ha utilizado ChatGPT como herramienta de apoyo para programar los controladores de los fantasmas. En su mayoría para trabajar con las reglas .clp y su conexión con Java.

### Sesión 1 – Versión v0: port de GhostsV0Me a reglas
Ficheros: ghosts-v0.clp, GhostsInput.java y LogicaFantasma.java.
Objetivo: Adaptar la máquina de estados del controlador GhostsV0Me de la práctica anterior a un sistema de reglas Jess/CLIPS.

Prompt utilizado:

Quiero adaptar mi controlador GhostsV0Me de la práctica anterior a esta práctica, que utiliza Jess y reglas CLIPS. Quiero mantener los comportamientos que ya tenía, pero trasladar las decisiones a reglas. Crea una estructura con reglas para huir cuando el fantasma sea comestible, perseguir a Ms. Pac-Man, emboscar, proteger las píldoras de poder y dispersar a los fantasmas cuando estén demasiado juntos. 

Cambios realizados:

Se organizó la lógica en un único archivo de reglas para los cuatro fantasmas, utilizando el hecho YO para identificar cuál estaba actuando. También se separaron los cálculos matemáticos de las reglas y se llevaron a métodos auxiliares de Java en LogicaFantasma.java. Se adaptaron las acciones a las clases que heredan de RulesAction.

### Sesión 2 – Versión v1: huida preventiva de las píldoras de poder
Fichero: ghosts-v1.clp.
Objetivo: Añadir una regla para evitar que los fantasmas se acerquen demasiado a Ms. Pac-Man cuando está cerca de una píldora de poder.

Prompt utilizado:
Quiero añadir una regla nueva al archivo ghosts-v1.clp. El problema es que los fantasmas siguen persiguiendo a Ms. Pac-Man cuando está muy cerca de una píldora de poder y después se los come fácilmente. Crea una regla llamada huirDeLaPPill que compruebe que Ms. Pac-Man está a menos de 15 pasos de una píldora de poder y que el fantasma que está actuando está a menos de 20 pasos de ella. Si se cumplen las condiciones y el fantasma no es comestible ni está en la cárcel, debe generar una acción de huida. 

Cambios realizados:

Se incorporó la regla huirDeLaPPill con prioridad 45, comprobando que Ms. Pac-Man estuviera a menos de 15 pasos de una píldora de poder y que el fantasma estuviera a menos de 20 pasos de ella. Posteriormente, al observar que provocaba huidas demasiado anticipadas y empeoraba el control del mapa, se decidió revisar esta estrategia para la siguiente versión.

### Sesión 3 – Versión v2: quince reglas
Fichero: ghosts-v2.clp.
Objetivo: Ampliar las reglas de comportamiento de los cuatro fantasmas, incorporando interceptación, control de comida, dispersión y persecución.

Prompt utilizado:
Quiero desarrollar una nueva versión del archivo ghosts-v2.clp a partir de las reglas anteriores. Necesito quince reglas para BLINKY, PINKY, INKY y SUE. Organiza las prioridades para que primero se compruebe la huida cuando somos comestibles, después el control de comida y la interceptación, y finalmente las estrategias de dispersión, protección de píldoras de poder, roles individuales y persecución. PINKY debe poder emboscar a Ms. Pac-Man, INKY debe proteger las píldoras de poder y colaborar en el control de comida, y BLINKY y SUE deben controlar las últimas píldoras normales. Añade también reglas para evitar que los fantasmas se agrupen cuando Ms. Pac-Man está lejos.

Cambios realizados:

Se organizaron las reglas mediante prioridades para distinguir entre huida, control de comida, interceptación, dispersión y persecución. Se mantuvieron comportamientos específicos para BLINKY, PINKY, INKY y SUE. También se ajustaron las condiciones para controlar cuándo debía actuar cada estrategia.

### Reentrega – Versión v3: simplificación de las reglas
Fichero: ghosts-v2.clp y versión posterior v3.
Objetivo: Corregir el solapamiento entre las reglas de interceptación y persecución y simplificar las reglas de dispersión.

Prompt utilizado: Revisa las reglas de mi controlador de fantasmas. Tengo un problema porque las reglas de interceptar y perseguir pueden activarse con las mismas condiciones, pero interceptar tiene mayor prioridad y termina eclipsando a perseguir. Quiero que interceptar solo se active cuando Ms. Pac-Man esté a más de diez unidades y el grupo de fantasmas no esté apretado. También quiero simplificar las cuatro reglas de separación, que actualmente son específicas para BLINKY, PINKY, INKY y SUE. Unifícalas en una sola regla usando la variable ?yo para identificar al fantasma. 

Cambios realizados:

Se añadió una condición propia a la interceptación: Ms. Pac-Man debía estar a más de diez unidades y el grupo no podía estar apretado. Se unificaron las cuatro reglas de separación en una única regla separar, utilizando la variable ?yo, y se eliminaron las reglas duplicadas interceptarPinky e interceptarSue.

### Reentrega – Versión v2.1: control de comida
Ficheros: GhostsInput2.java, ghostsv2.1.clp y Ghosts.java.
Objetivo: Conseguir que BLINKY, INKY y SUE controlasen correctamente las últimas píldoras normales del mapa.

Prompt utilizado: Revisa el control de comida de mi controlador de fantasmas. Necesito que SUE, BLINKY e INKY se encarguen de controlar las últimas píldoras normales del mapa según sus respectivos roles. Modifica las reglas R3, R4 y R5 para que se activen en los casos correspondientes. Utiliza GhostsInput2.java para preparar los datos que necesitan las reglas y adapta Ghosts.java para pasar correctamente esa información al motor. 

Cambios realizados:

Se adaptaron las reglas R3, R4 y R5 para que cada fantasma pudiera encargarse del control de comida en su situación correspondiente. Se modificó también Ghosts.java para conectar la nueva información de entrada con las reglas.

### Reentrega – Versión v2.2: corrección de la predicción de emboscada
Ficheros: GhostsInput2.java, ghostsv2.2.clp y Ghosts.java.
Objetivo: Corregir el cálculo de la posición futura de Ms. Pac-Man para mejorar la acción de emboscada.

Prompt utilizado:
Revisa la implementación de mi acción de emboscada porque la predicción de la posición futura de Ms. Pac-Man no funciona correctamente. El problema es que el cálculo de los pasos de predicción utiliza repetidamente la posición del fantasma en lugar de avanzar desde la posición actual de Ms. Pac-Man. Quiero que la nueva implementación siga la dirección actual de Ms. Pac-Man y calcule una posición objetivo situada hasta PASOS_PREDICCION nodos por delante. Mantén la acción antigua para poder comparar los resultados y crea una nueva implementación. 

Cambios realizados:

Se corrigió la predicción para que avanzase desde la posición y dirección de Ms. Pac-Man, en lugar de utilizar repetidamente la posición del fantasma. Se conservó la implementación antigua y se creó una nueva acción para poder comparar ambas versiones sin modificar el resto del comportamiento.