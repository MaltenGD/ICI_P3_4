"""mide el coste de la heuristica con las mismas posiciones."""
import random
import time
import chess
from comparar import APERTURAS, fen_de
from grupoGIRM_OGA_LIN_LING.minimax import evaluar, Minimax
from grupoGIRM_OGA_LIN_LING.heuristica import evaluar_mia


def main():
    random.seed(9)
    posiciones = [chess.Board(fen_de(san)) for san in APERTURAS.values()]
    for nombre, funcion in [('material', evaluar), ('propia', evaluar_mia)]:
        inicio = time.perf_counter()
        for _ in range(500):
            for b in posiciones:
                funcion(b, b.turn)
        print(f'{nombre}: {(time.perf_counter()-inicio)*1e6/4000:.2f} microsegundos por evaluacion')
        jugador = Minimax(profundidad=2, evaluar=funcion)
        inicio = time.perf_counter()
        for b in posiciones:
            jugador.elegir(b.copy(), 1)
        print(f'{nombre}: {(time.perf_counter()-inicio)/len(posiciones):.4f} s por decision a profundidad 2')


if __name__ == '__main__':
    main()
