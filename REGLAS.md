# Truco – Reglas implementadas

Trabajo Práctico Integrador – Programación Orientada a Objetos (UNLu 2026)

Truco argentino tradicional para 2 o 4 jugadores, sin jugador máquina.

## Configuración (se elige al iniciar)

| Opción | Valores |
| --- | --- |
| Cantidad de jugadores | 2 (uno contra uno) o 4 (dos parejas) |
| Puntos para ganar | 15 o 30 |
| Flor | Con flor o sin flor |

Con 4 jugadores, los compañeros se sientan alternados.

## Cartas

Mazo español de 40 cartas (sin 8, 9 ni comodines). Se reparten 3 cartas
a cada jugador, empezando por el mano. El mano rota en cada ronda.

Jerarquía para el truco (de mayor a menor):
1 de espada · 1 de basto · 7 de espada · 7 de oro · los 3 · los 2 ·
1 de copa y 1 de oro · los 12 · los 11 · los 10 · 7 de copa y 7 de basto ·
los 6 · los 5 · los 4.

## Bazas y ganador de la ronda

- Cada baza la gana el equipo que tiró la carta más alta.
- Si empatan cartas de equipos distintos, la baza es parda.
  Si empatan dos compañeros, gana su equipo.
- La siguiente baza la empieza quien tiró la carta ganadora.
  Después de una parda, empieza el mano.

| 1.ª baza | 2.ª baza | 3.ª baza | Gana |
| --- | --- | --- | --- |
| A | A | – | A |
| Parda | A | – | A |
| A | Parda | – | A |
| A | B | A | A |
| A | B | Parda | A (ganó la primera) |
| Parda | Parda | A | A |
| Parda | Parda | Parda | El equipo mano |

## Truco

| Canto | Querido vale | No querido da |
| --- | --- | --- |
| (sin cantar) | 1 | – |
| Truco | 2 | 1 |
| Retruco | 3 | 2 |
| Vale cuatro | 4 | 3 |

- Se canta en el propio turno.
- Solo puede subir la apuesta el equipo que tiene "el quiero" (el último que aceptó).
- Se puede responder subiendo (por ejemplo, contestar el truco con retruco):
  equivale a querer lo anterior y cantar lo siguiente.
- Con un canto sin responder no se puede tirar carta.
- Irse al mazo: el otro equipo gana lo que valía la ronda hasta ese momento.

## Envido

Valor del envido: con dos cartas del mismo palo, 20 + la suma de ambas
(las figuras valen 0). Si no hay dos del mismo palo, vale la carta más alta.

- Solo se canta en la primera baza, una vez por ronda, y no después de aceptado el truco.
- "El envido va primero": si cantan truco, se puede responder con envido;
  se resuelve el envido y después hay que responder el truco.
- Secuencias válidas: envido, envido-envido, real envido, y falta envido después de cualquiera.
- Querido: gana el equipo con mejor envido (en empate, el mano).
  Con 4 jugadores cuenta el mejor envido de la pareja.
- Puntos querido: suma de los cantos (envido 2, real envido 3).
  Falta envido: lo que le falta para ganar al equipo que va ganando.
- Puntos no querido: la suma de todos los cantos menos el último (mínimo 1).
- Los puntos se suman en el momento: el envido puede hacer ganar la partida a mitad de una ronda.

### Limitaciones conocidas del prototipo

- Jugando de a 4, cualquier jugador puede cantar envido en su turno.
  En el truco tradicional solo pueden cantarlo los "pies" (los dos últimos en jugar).
  Se corregirá para la versión final.

## Flor (solo si está activada)

- Flor: las 3 cartas del mismo palo. Vale 20 + la suma de las 3.
- Quien tiene flor no puede cantar envido: debe cantar flor. La flor anula el envido.
- Flor sola: 3 puntos.
- Flor contra flor (el otro equipo también tiene): gana la más alta (en empate, el mano) y suma 6.
- No se implementan "contraflor al resto".

## Fin de la partida

Gana el primer equipo que llega a los puntos configurados (15 o 30).