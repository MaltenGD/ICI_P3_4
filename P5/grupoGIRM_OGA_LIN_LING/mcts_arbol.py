"""mcts que guarda la parte del arbol que sigue siendo util."""
import random
import time
import chess
from .mcts import MCTS, MCTSRival, Nodo


class MCTSArbol(MCTS):
    def __init__(self, nombre="grupoGIRM_OGA_LIN_LING-arbol", reutilizar=True, **kwargs):
        super().__init__(nombre=nombre, **kwargs)
        self.reutilizar = reutilizar
        self.raiz = None
        self.historial = ()
        self.fen_anterior = None
        self.ultima_jugada = None
        self.color_anterior = None
        self.visitas_reutilizadas = 0
        self.fin = None

    def preparar_raiz(self, tablero):
        historial = tuple(tablero.move_stack)
        raiz = None
        # comprobar el historial evita usar un arbol de otra partida o de otro color
        if (self.reutilizar and self.raiz is not None
                and tablero.turn == self.color_anterior
                and len(historial) == len(self.historial) + 2
                and historial[:-2] == self.historial
                and historial[-2] == self.ultima_jugada):
            antes = tablero.copy()
            antes.pop()
            antes.pop()
            if antes.fen() == self.fen_anterior:
                hijo = next((h for h in self.raiz.hijos if h.jugada == historial[-2]), None)
                if hijo is not None:
                    raiz = next((h for h in hijo.hijos if h.jugada == historial[-1]), None)
        if raiz is None:
            raiz = Nodo(tablero)
        else:
            # asi la retropropagacion no vuelve al arbol que ya hemos descartado
            raiz.padre = None
        self.visitas_reutilizadas = raiz.visitas
        self.raiz = raiz
        self.historial = historial
        self.fen_anterior = tablero.fen()
        self.color_anterior = tablero.turn
        return raiz

    def simular(self, tablero):
        for _ in range(self.profundidad):
            if self.fin is not None and time.perf_counter() >= self.fin:
                break
            if tablero.is_game_over():
                break
            tablero.push(random.choice(list(tablero.legal_moves)))
        return self.recompensa(tablero, self.yo)

    def elegir(self, tablero, tiempo):
        inicio = time.perf_counter()
        self.fin = None if self.iteraciones is not None else inicio + max(0.0, tiempo) * 0.85
        self.yo = tablero.turn
        self.iteraciones_hechas = 0
        self.estadisticas = []
        raiz = self.preparar_raiz(tablero)
        legales = list(tablero.legal_moves)
        if not legales:
            self.ultima_jugada = None
            return None
        if len(legales) == 1:
            self.ultima_jugada = legales[0]
            return legales[0]

        n = 0
        while ((self.iteraciones is not None and n < self.iteraciones)
               or (self.iteraciones is None and time.perf_counter() < self.fin)):
            # guardamos tambien el historial para detectar repeticiones
            t = tablero.copy()
            nodo = raiz
            while not nodo.sin_probar and nodo.hijos and not t.is_game_over():
                nodo = self.seleccionar(nodo)
                t.push(nodo.jugada)
            if nodo.sin_probar and not t.is_game_over():
                nodo = self.expandir(nodo, t)
            r = self.simular(t)
            self.retropropagar(nodo, r)
            n += 1
            # con iteraciones fijas no se usa el reloj para cortar la prueba
            if self.parada and len(raiz.hijos) >= 2 and n % 32 == 0:
                primero, segundo = sorted((h.visitas for h in raiz.hijos), reverse=True)[:2]
                if self.iteraciones is not None:
                    restantes = self.iteraciones - n
                else:
                    ritmo = n / max(time.perf_counter() - inicio, 1e-6)
                    restantes = ritmo * max(0.0, self.fin - time.perf_counter())
                if segundo + restantes < 0.9 * primero:
                    break
        self.iteraciones_hechas = n
        self.estadisticas = sorted(
            ((h.jugada, h.visitas, h.valor / h.visitas) for h in raiz.hijos if h.visitas),
            key=lambda dato: -dato[1])
        # si el reloj era cero, aun devolvemos una jugada legal
        elegida = max(raiz.hijos, key=lambda h: h.visitas).jugada if raiz.hijos else legales[0]
        self.ultima_jugada = elegida
        return elegida


class MCTSArbolRival(MCTSArbol):
    """el arbol reutilizado con la seleccion del rival que ya hizo el grupo."""
    def seleccionar(self, nodo):
        return MCTSRival.seleccionar(self, nodo)
