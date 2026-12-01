"""compara los retos nuevos sin borrar los experimentos anteriores."""
import argparse
import csv
import random
import time
from collections import defaultdict
from concurrent.futures import ProcessPoolExecutor
from pathlib import Path
import chess
from ajedrez import Aleatorio, Voraz, AlfaBeta, jugar, puntos
from comparar import APERTURAS, fen_de, _porcentaje
from grupoGIRM_OGA_LIN_LING.mcts import MCTS, MCTSRival
from grupoGIRM_OGA_LIN_LING.mcts_arbol import MCTSArbol, MCTSArbolRival
from grupoGIRM_OGA_LIN_LING.heuristica import evaluar_mia, recompensa_mia
from grupoGIRM_OGA_LIN_LING.minimax import Minimax, MinimaxIterativo
from grupoGIRM_OGA_LIN_LING.minimax_reloj import MinimaxConReloj

# dos procesos evitan llenar todos los nucleos del ordenador
PROCESOS = 2
TIEMPO = 0.3
MAX_MEDIAS = 120


def crear(nombre):
    opciones = {
        'mcts': lambda: MCTS(parada=False),
        'mcts-rival': lambda: MCTSRival(),
        'arbol': lambda: MCTSArbol(parada=False),
        'sin-arbol': lambda: MCTSArbol(reutilizar=False, parada=False),
        'arbol-rival': lambda: MCTSArbolRival(parada=False),
        'arbol-heuristica': lambda: MCTSArbolRival(parada=False, recompensa=recompensa_mia),
        'ab2': lambda: Minimax(profundidad=2),
        'ab2-heuristica': lambda: Minimax(profundidad=2, evaluar=evaluar_mia),
        'iterativo-anterior': lambda: MinimaxIterativo(),
        'ab-reloj': lambda: MinimaxConReloj(),
        'ab-heuristica': lambda: MinimaxConReloj(evaluar=evaluar_mia),
        'Aleatorio': lambda: Aleatorio(),
        'Voraz': lambda: Voraz(),
        'AlfaBeta2': lambda: AlfaBeta(2),
    }
    return opciones[nombre]()


def una(tarea):
    version, rival, apertura, color, segundos, medias, reloj, semilla = tarea
    random.seed(semilla)
    yo, otro = crear(version), crear(rival)
    yo.nombre, otro.nombre = version, rival
    blancas, negras = (yo, otro) if color else (otro, yo)
    medidas = {'turnos': 0, 'segundos': 0.0, 'reusos': 0, 'visitas': 0,
               'iteraciones': 0, 'max_segundos': 0.0}

    def medir(tablero, jugada, jugador, duracion):
        if jugador is yo:
            medidas['turnos'] += 1
            medidas['segundos'] += duracion
            medidas['max_segundos'] = max(medidas['max_segundos'], duracion)
            visitas = getattr(yo, 'visitas_reutilizadas', 0)
            medidas['reusos'] += visitas > 0
            medidas['visitas'] += visitas
            medidas['iteraciones'] += getattr(yo, 'iteraciones_hechas', 0)

    resultado, motivo, _ = jugar(blancas, negras, segundos, medias,
                                fen_de(APERTURAS[apertura]), estricto=True,
                                reloj=reloj, al_mover=medir)
    return dict(version=version, rival=rival, apertura=apertura,
                color='blancas' if color else 'negras', puntos=puntos(resultado, color),
                motivo=motivo, semilla=semilla, **medidas)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--experimento', choices=['arbol', 'heuristica', 'concurso'], default='arbol')
    parser.add_argument('--tiempo', type=float)
    parser.add_argument('--aperturas', type=int, default=8)
    parser.add_argument('--medias', type=int)
    parser.add_argument('--procesos', type=int, default=PROCESOS)
    parser.add_argument('--salida', default='resultados_retos')
    args = parser.parse_args()
    if args.experimento == 'arbol':
        versiones = ['mcts', 'sin-arbol', 'arbol']
        rivales = ['Voraz', 'AlfaBeta2', 'mcts']
    elif args.experimento == 'heuristica':
        versiones = ['arbol-rival', 'arbol-heuristica', 'ab2', 'ab2-heuristica']
        rivales = ['Voraz', 'AlfaBeta2', 'mcts']
    else:
        versiones = ['mcts-rival', 'arbol-heuristica', 'ab-reloj', 'ab-heuristica']
        rivales = ['AlfaBeta2', 'mcts-rival']
    tiempo = args.tiempo if args.tiempo is not None else (1.0 if args.experimento == 'concurso' else TIEMPO)
    medias = args.medias or (200 if args.experimento == 'concurso' else MAX_MEDIAS)
    reloj = 60 if args.experimento == 'concurso' else None
    aperturas = list(APERTURAS)[:args.aperturas]
    trabajos = [(v, r, a, c, tiempo, medias, reloj, 1000 + 2*i + int(c))
                for v in versiones for r in rivales for i,a in enumerate(aperturas)
                for c in (chess.WHITE, chess.BLACK)]
    carpeta = Path(args.salida); carpeta.mkdir(exist_ok=True)
    inicio = time.perf_counter(); filas = []
    print(f'{len(trabajos)} partidas, {args.procesos} procesos, {tiempo} s, limite {medias}, reloj {reloj}', flush=True)
    with ProcessPoolExecutor(args.procesos) as pool:
        for fila in pool.map(una, trabajos):
            filas.append(fila)
            print(f"{len(filas)}/{len(trabajos)} | {fila['version']} vs {fila['rival']} | {fila['puntos']} | {fila['motivo']}", flush=True)
    with (carpeta / (args.experimento + '.csv')).open('w', newline='', encoding='utf-8') as archivo:
        escritor = csv.DictWriter(archivo, fieldnames=filas[0].keys()); escritor.writeheader(); escritor.writerows(filas)
    lineas = [f'{len(trabajos)} partidas, {tiempo} s por jugada, {medias} medias, reloj {reloj}',
              f'duracion: {(time.perf_counter()-inicio)/60:.2f} minutos',
              'version | rival | puntos y 2 errores tipicos | ganadas-tablas-perdidas']
    for v in versiones:
        for r in rivales + ['TOTAL']:
            ps = [f['puntos'] for f in filas if f['version']==v and (r=='TOTAL' or f['rival']==r)]
            lineas.append(f'{v} | {r} | {_porcentaje(ps)} | {ps.count(1.0)}-{ps.count(0.5)}-{ps.count(0.0)}')
    for v in versiones:
        fs = [f for f in filas if f['version']==v]; turnos=sum(f['turnos'] for f in fs)
        lineas.append(f"{v}: {sum(f['reusos'] for f in fs)}/{turnos} turnos reutilizados; "
                      f"{sum(f['visitas'] for f in fs)} visitas conservadas; "
                      f"{sum(f['segundos'] for f in fs)/max(1,turnos):.4f} s/turno")
    texto='\n'.join(lineas);print(texto)
    (carpeta/(args.experimento+'.txt')).write_text(texto+'\n',encoding='utf-8')


if __name__ == '__main__':
    main()
