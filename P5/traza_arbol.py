"""muestra las visitas conservadas sin imprimir dentro del jugador."""
import random
import chess
from grupoGIRM_OGA_LIN_LING.mcts_arbol import MCTSArbol


def main():
    random.seed(73)
    tablero = chess.Board()
    jugador = MCTSArbol(iteraciones=1200, profundidad=4, parada=False)
    for turno in range(1, 13):
        if tablero.is_game_over():
            break
        jugada = jugador.elegir(tablero, 1)
        print(f'turno {turno}: {jugador.visitas_reutilizadas} visitas al empezar, '
              f'{jugador.iteraciones_hechas} nuevas, juega {jugada}')
        tablero.push(jugada)
        if tablero.is_game_over():
            break
        tablero.push(random.choice(list(tablero.legal_moves)))


if __name__ == '__main__':
    main()
