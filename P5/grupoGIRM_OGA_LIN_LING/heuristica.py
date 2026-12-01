"""material y pequeños premios por colocar mejor las piezas."""
import math
import chess
from ajedrez import material
from .minimax import MATE

# todos los pesos se miden en peones
PESO_AVANCE = 0.04
PESO_PASADO = 0.08
PESO_CABALLO = 0.06
PREMIO_ALFILES = 0.25
PESO_ESCUDO = 0.08
PESO_REY_FINAL = 0.06
TOPE_POSICION = 0.90


def posicion(tablero, color):
    total = 0.0
    peones_rival = tablero.pieces(chess.PAWN, not color)
    for casilla in tablero.pieces(chess.PAWN, color):
        fila = chess.square_rank(casilla)
        columna = chess.square_file(casilla)
        avance = fila - 1 if color == chess.WHITE else 6 - fila
        total += PESO_AVANCE * max(0, avance)
        # un peon pasado no tiene peones rivales delante, ni en las columnas vecinas
        pasado = not any(
            abs(chess.square_file(rival) - columna) <= 1
            and (chess.square_rank(rival) > fila if color else chess.square_rank(rival) < fila)
            for rival in peones_rival
        )
        if pasado:
            total += PESO_PASADO * max(0, avance)

    for casilla in tablero.pieces(chess.KNIGHT, color):
        # el caballo suele tener mas salidas lejos del borde
        total += PESO_CABALLO * (3.5 - max(
            abs(chess.square_file(casilla) - 3.5), abs(chess.square_rank(casilla) - 3.5)))
    if len(tablero.pieces(chess.BISHOP, color)) >= 2:
        total += PREMIO_ALFILES

    rey = tablero.king(color)
    if rey is not None:
        fila, columna = chess.square_rank(rey), chess.square_file(rey)
        if tablero.queens:
            delante = fila + (1 if color else -1)
            for peon in tablero.pieces(chess.PAWN, color):
                if chess.square_rank(peon) == delante and abs(chess.square_file(peon) - columna) <= 1:
                    total += PESO_ESCUDO
        else:
            # sin damas, acercar el rey al centro ayuda a acompañar los peones
            total += PESO_REY_FINAL * (3.5 - max(abs(fila - 3.5), abs(columna - 3.5)))
    return total


def evaluar_mia(tablero, color):
    fin = tablero.outcome()
    if fin is not None:
        if fin.winner is None:
            return 0.0
        return MATE if fin.winner == color else -MATE
    extra = posicion(tablero, color) - posicion(tablero, not color)
    # la colocacion por si sola no debe valer mas que un peon de ventaja
    extra = max(-TOPE_POSICION, min(TOPE_POSICION, extra))
    return material(tablero, color) + extra


def recompensa_mia(tablero, color):
    valor = evaluar_mia(tablero, color)
    if valor == MATE:
        return 1.0
    if valor == -MATE:
        return 0.0
    return 1.0 / (1.0 + math.exp(-valor / 3.0))
