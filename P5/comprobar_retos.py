"""pruebas de los dos retos nuevos. ejecutar desde la carpeta P5."""
import random
import time
import unittest
import chess
from grupoGIRM_OGA_LIN_LING.mcts import Nodo, retropropagar
from grupoGIRM_OGA_LIN_LING.mcts_arbol import MCTSArbol, MCTSArbolRival
from grupoGIRM_OGA_LIN_LING.heuristica import evaluar_mia, recompensa_mia, posicion
from grupoGIRM_OGA_LIN_LING.minimax import MATE
from grupoGIRM_OGA_LIN_LING.minimax_reloj import MinimaxConReloj


class Retos(unittest.TestCase):
    def setUp(self):
        random.seed(41)

    def arbol_preparado(self):
        b = chess.Board()
        jugador = MCTSArbol(iteraciones=1, parada=False)
        raiz = jugador.preparar_raiz(b)
        jugador.ultima_jugada = chess.Move.from_uci('e2e4')
        b.push(jugador.ultima_jugada)
        hijo = Nodo(b, raiz, jugador.ultima_jugada)
        raiz.hijos.append(hijo)
        b.push_uci('e7e5')
        nieto = Nodo(b, hijo, b.peek())
        hijo.hijos.append(nieto)
        retropropagar(nieto, 0.75)
        return jugador, b, raiz, nieto

    def test_reutiliza_visitas_y_valor(self):
        j, b, anterior, nieto = self.arbol_preparado()
        raiz = j.preparar_raiz(b)
        self.assertIs(raiz, nieto)
        self.assertEqual((raiz.visitas, raiz.valor), (1, 0.75))
        self.assertEqual(j.visitas_reutilizadas, 1)
        self.assertIsNone(raiz.padre)
        retropropagar(raiz, 0.5)
        self.assertEqual(anterior.visitas, 1)

    def test_respuesta_no_explorada(self):
        j, b, _, _ = self.arbol_preparado()
        b.pop(); b.push_uci('c7c5')
        self.assertEqual(j.preparar_raiz(b).visitas, 0)

    def test_otra_partida(self):
        j, _, _, _ = self.arbol_preparado()
        self.assertEqual(j.preparar_raiz(chess.Board()).visitas, 0)

    def test_sin_historial(self):
        j, b, _, _ = self.arbol_preparado()
        self.assertEqual(j.preparar_raiz(chess.Board(b.fen())).visitas, 0)

    def test_fen_distinto_mismo_historial(self):
        j, b, _, _ = self.arbol_preparado()
        b.root()  # dos tableros pueden tener jugadas iguales y empezar distintos
        otro = chess.Board('rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w - - 0 1')
        otro.push_uci('e2e4'); otro.push_uci('e7e5')
        self.assertEqual(j.preparar_raiz(otro).visitas, 0)

    def test_color_distinto(self):
        j, b, _, _ = self.arbol_preparado()
        j.color_anterior = chess.BLACK
        self.assertEqual(j.preparar_raiz(b).visitas, 0)

    def test_dos_objetos_no_comparten_arbol(self):
        a, b = MCTSArbol(iteraciones=5), MCTSArbol(iteraciones=5)
        a.elegir(chess.Board(), 1)
        self.assertIsNone(b.raiz)

    def test_iteraciones_fijas(self):
        j = MCTSArbol(iteraciones=30, parada=False)
        b = chess.Board(); fen = b.fen()
        self.assertIn(j.elegir(b, 0), b.legal_moves)
        self.assertEqual(j.iteraciones_hechas, 30)
        self.assertEqual(b.fen(), fen)

    def test_reutilizacion_en_busqueda_real(self):
        j = MCTSArbol(iteraciones=800, profundidad=2, parada=False)
        b = chess.Board(); propia = j.elegir(b, 1)
        hijo = next(h for h in j.raiz.hijos if h.jugada == propia)
        self.assertTrue(hijo.hijos)
        respuesta = hijo.hijos[0]
        visitas = respuesta.visitas
        b.push(propia); b.push(respuesta.jugada)
        j.iteraciones = 10
        j.elegir(b, 1)
        self.assertEqual(j.visitas_reutilizadas, visitas)
        self.assertIs(j.raiz, respuesta)
        self.assertEqual(j.raiz.visitas, visitas + 10)

    def test_heuristica_simetrica(self):
        b = chess.Board(); b.push_san('e4'); b.push_san('Nc6')
        self.assertAlmostEqual(evaluar_mia(b, True), -evaluar_mia(b, False))
        self.assertAlmostEqual(evaluar_mia(b, True), evaluar_mia(b.mirror(), False))
        self.assertAlmostEqual(recompensa_mia(b, True) + recompensa_mia(b, False), 1)

    def test_peon_avanzado(self):
        a = chess.Board('7k/8/8/8/8/8/1P6/K7 w - - 0 1')
        b = chess.Board('7k/1P6/8/8/8/8/8/K7 w - - 0 1')
        self.assertGreater(evaluar_mia(b, True), evaluar_mia(a, True))
        self.assertLess(evaluar_mia(b, True), 2)

    def test_pareja_alfiles(self):
        b = chess.Board('7k/8/8/8/8/8/8/K1B2B2 w - - 0 1')
        antes = posicion(b, True)
        b.remove_piece_at(chess.F1)
        self.assertGreater(antes, posicion(b, True))

    def test_terminales(self):
        mate = chess.Board('7k/6Q1/6K1/8/8/8/8/8 b - - 0 1')
        tablas = chess.Board('7k/5Q2/6K1/8/8/8/8/8 b - - 0 1')
        self.assertEqual(evaluar_mia(mate, True), MATE)
        self.assertEqual(recompensa_mia(mate, False), 0)
        self.assertEqual(recompensa_mia(tablas, True), 0.5)
        self.assertIsNone(MCTSArbol().elegir(mate, 0))

    def test_reloj_y_tablero(self):
        for j in [MCTSArbol(), MCTSArbolRival(), MinimaxConReloj(evaluar=evaluar_mia)]:
            for segundos in [0, 0.01, 0.05]:
                b = chess.Board(); fen = b.fen(); inicio = time.perf_counter()
                jugada = j.elegir(b, segundos)
                tardado = time.perf_counter() - inicio
                self.assertIn(jugada, b.legal_moves)
                self.assertEqual(b.fen(), fen)
                self.assertEqual(len(b.move_stack), 0)
                self.assertLess(tardado, segundos * 1.5 + 0.02)

    def test_una_jugada(self):
        b = chess.Board('7k/5K2/8/4Q3/8/8/8/8 b - - 0 1')
        self.assertEqual(len(list(b.legal_moves)), 1)
        j = MCTSArbol()
        self.assertIn(j.elegir(b, 0), b.legal_moves)
        self.assertEqual(j.iteraciones_hechas, 0)


if __name__ == '__main__':
    unittest.main(verbosity=2)
