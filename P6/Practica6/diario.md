# Notas · Práctica 6 (Juegos por turnos) · Grupo GIRM_OGA_LIN_LING

**Integrantes:** Guillermo Isaac Ramos Medina, Óliver García Aguado, Lin Ling, Liling Chen  
**Grupo:** GIRM_OGA_LIN_LING  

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

## 2. 

## 3. Retos


