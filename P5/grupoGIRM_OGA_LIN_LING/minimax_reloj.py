"""profundizacion iterativa con el reloj dentro de la busqueda."""
import math
import time
from .minimax import Minimax, MATE, ordenar


class TiempoAgotado(Exception):
    pass


class MinimaxConReloj(Minimax):
    def __init__(self, nombre="grupoGIRM_OGA_LIN_LING-reloj", fraccion=0.55, **kwargs):
        super().__init__(nombre=nombre, **kwargs)
        # si hay cien turnos, gastar unos 0.55 s por turno cabe en los 60 s del concurso
        self.fraccion = fraccion
        self.profundidad_alcanzada = 0
        self.fin = 0.0

    def buscar(self, tablero, profundidad, color, alfa, beta):
        if time.perf_counter() >= self.fin:
            raise TiempoAgotado
        if profundidad == 0 or tablero.is_game_over():
            return self.evaluar(tablero, color)
        maximiza = tablero.turn == color
        mejor = -math.inf if maximiza else math.inf
        for jugada in ordenar(tablero, list(tablero.legal_moves)):
            tablero.push(jugada)
            try:
                valor = self.buscar(tablero, profundidad - 1, color, alfa, beta)
            finally:
                # incluso al agotarse el tiempo, el tablero queda como estaba
                tablero.pop()
            if maximiza:
                mejor = max(mejor, valor)
                alfa = max(alfa, mejor)
            else:
                mejor = min(mejor, valor)
                beta = min(beta, mejor)
            if alfa >= beta:
                break
        return mejor

    def elegir(self, tablero, tiempo):
        self.fin = time.perf_counter() + max(0.0, tiempo) * self.fraccion
        self.profundidad_alcanzada = 0
        self.mejor_valor = None
        orden = ordenar(tablero, list(tablero.legal_moves))
        if not orden:
            return None
        elegida = orden[0]
        if len(orden) == 1:
            return elegida
        color = tablero.turn
        for profundidad in range(1, 65):
            resultados = []
            try:
                for jugada in orden:
                    tablero.push(jugada)
                    try:
                        valor = self.buscar(tablero, profundidad - 1, color, -math.inf, math.inf)
                    finally:
                        tablero.pop()
                    resultados.append((valor, jugada))
            except TiempoAgotado:
                break
            # solo guardamos una profundidad si se han revisado todas las jugadas
            resultados.sort(key=lambda dato: dato[0], reverse=True)
            self.mejor_valor, elegida = resultados[0]
            self.profundidad_alcanzada = profundidad
            orden = [jugada for _, jugada in resultados]
            if abs(self.mejor_valor) >= MATE:
                break
        return elegida
