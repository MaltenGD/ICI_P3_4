"""candidato nuevo, separado del jugador que eligieron los compañeros."""
from .heuristica import evaluar_mia
from .minimax_reloj import MinimaxConReloj


def jugador():
    return MinimaxConReloj(nombre="grupoGIRM_OGA_LIN_LING", evaluar=evaluar_mia)
