"""El paquete de vuestro grupo. Cambiad YY por vuestra letra en el nombre de la carpeta."""
from .mcts import MCTS, MCTSRival, MCTSCapturas, MCTSRivalCapturas
from .minimax import Minimax
from .heuristica import evaluar_mia
from .minimax_reloj import MinimaxConReloj


def jugador():
    """La versión que entregáis como la vuestra: sin argumentos, y con el nombre de vuestro grupo.
    Puede ser un MCTS, un Minimax o lo vuestro: lo que mejor os haya ido en comparar.py."""

    return MinimaxConReloj(nombre="grupoGIRM_OGA_LIN_LING", evaluar=evaluar_mia)
    """ return MCTSRival(nombre="grupoGIRM_OGA_LIN_LING")"""
