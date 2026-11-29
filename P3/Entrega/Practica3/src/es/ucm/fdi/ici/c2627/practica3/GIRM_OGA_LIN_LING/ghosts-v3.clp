
;;; Fantasmas v3: intercepcion selectiva y dispersion unificada.
;;; 10 reglas.
;;;
;;; Prioridades:
;;; huir 90 > controlar comida 70 > interceptar 60 >
;;; dispersar 40 > roles 20-25 > perseguir 10.

(deftemplate FANTASMA
  (slot nombre (type SYMBOL))
  (slot comestible (type SYMBOL))
  (slot enCarcel (type SYMBOL))
  (slot distPacman (type NUMBER))
  (slot distOtro (type NUMBER))
  (slot ventajaPPill (type NUMBER))
)

(deftemplate MSPACMAN
  (slot distPPill (type NUMBER))
)

(deftemplate GRUPO
  (slot apretado (type SYMBOL))
)

(deftemplate COMIDA
  (slot restantes (type NUMBER))
)

(deftemplate YO
  (slot nombre (type SYMBOL))
)

(deftemplate PACMAN_CERCA)

(deftemplate ACTION
  (slot id)
  (slot info (default ""))
  (slot priority (type NUMBER))
)

;; R1. Detectar si Pac-Man esta cerca.

(defrule pacmanCerca
  (declare (salience 10))
  (YO (nombre ?yo))
  (FANTASMA
    (nombre ?yo)
    (enCarcel false)
    (distPacman ?d&:(<= ?d 10))
  )
  =>
  (assert (PACMAN_CERCA))
)

;; R2. Huir si soy comestible.

(defrule huirComestible
  (YO (nombre ?yo))
  (FANTASMA
    (nombre ?yo)
    (comestible true)
    (enCarcel false)
  )
  =>
  (assert
    (ACTION
      (id huir)
      (info "R2: soy comestible")
      (priority 90)
    )
  )
)

;; R3. SUE controla la comida cuando quedan pocas.

(defrule controlarComidaSue
  (YO (nombre SUE))
  (FANTASMA
    (nombre SUE)
    (comestible false)
    (enCarcel false)
  )
  (COMIDA (restantes ?n&:(and (> ?n 0) (<= ?n 10))))
  =>
  (assert
    (ACTION
      (id controlarPills)
      (info "R3: SUE controla las pildoras restantes")
      (priority 70)
    )
  )
)

;; R4. BLINKY controla la comida cuando quedan muy pocas.

(defrule controlarComidaBlinky
  (YO (nombre BLINKY))
  (FANTASMA
    (nombre BLINKY)
    (comestible false)
    (enCarcel false)
  )
  (COMIDA (restantes ?n&:(and (> ?n 0) (<= ?n 5))))
  =>
  (assert
    (ACTION
      (id controlarPills)
      (info "R4: BLINKY ayuda a controlar las ultimas pildoras")
      (priority 70)
    )
  )
)

;; R5. INKY controla la comida si SUE esta en la carcel.

(defrule controlarComidaInky
  (YO (nombre INKY))
  (FANTASMA
    (nombre INKY)
    (comestible false)
    (enCarcel false)
  )
  (COMIDA (restantes ?n&:(and (> ?n 0) (<= ?n 5))))
  (FANTASMA (nombre SUE) (enCarcel true))
  =>
  (assert
    (ACTION
      (id controlarPills)
      (info "R5: INKY sustituye a SUE en el control de comida")
      (priority 70)
    )
  )
)

;; R6. Interceptar cuando Pac-Man esta lejos
;; y el grupo no esta apretado.
;;
;; Justificacion:
;; Si Pac-Man esta lejos, interesa anticipar su recorrido.
;; Si los fantasmas estan agrupados, es mejor dispersarlos.

(defrule interceptar
  (YO (nombre ?yo))
  (FANTASMA
    (nombre ?yo)
    (comestible false)
    (enCarcel false)
    (distPacman ?d&:(> ?d 10))
  )
  (GRUPO (apretado false))
  =>
  (assert
    (ACTION
      (id emboscar)
      (info "R6: interceptar a Pac-Man cuando esta lejos y el grupo esta disperso")
      (priority 60)
    )
  )
)

;; R7. BLINKY presiona cuando Pac-Man esta cerca.

(defrule presionBlinky
  (YO (nombre BLINKY))
  (FANTASMA
    (nombre BLINKY)
    (comestible false)
    (enCarcel false)
    (distPacman ?d&:(<= ?d 10))
  )
  =>
  (assert
    (ACTION
      (id perseguir)
      (info "R7: BLINKY presiona a Pac-Man")
      (priority 25)
    )
  )
)

;; R8. INKY protege una PPill ventajosa.

(defrule guardarPPillInky
  (YO (nombre INKY))
  (FANTASMA
    (nombre INKY)
    (comestible false)
    (enCarcel false)
    (ventajaPPill ?v&:(>= ?v 0))
    (distPacman ?d&:(<= ?d 10))
  )
  =>
  (assert
    (ACTION
      (id guardarPPill)
      (info "R8: INKY controla una PPill")
      (priority 20)
    )
  )
)

;; R9. Regla unica de dispersion para los cuatro fantasmas.

(defrule separar
  (GRUPO (apretado true))
  (YO (nombre ?yo))
  (FANTASMA
    (nombre ?yo)
    (comestible false)
    (enCarcel false)
  )
  (not (PACMAN_CERCA))
  =>
  (assert
    (ACTION
      (id dispersar)
      (info "R9: el grupo esta apretado y Pac-Man esta lejos")
      (priority 40)
    )
  )
)

;; R10. Perseguir como comportamiento de reserva.

(defrule perseguir
  (YO (nombre ?yo))
  (FANTASMA
    (nombre ?yo)
    (comestible false)
    (enCarcel false)
  )
  =>
  (assert
    (ACTION
      (id perseguir)
      (info "R10: perseguir")
      (priority 10)
    )
  )
)
