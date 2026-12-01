# Truco

Trabajo Práctico Integrador – Programación Orientada a Objetos (11076 / 11276), UNLu 2026.
Autor: Santino Mataza Irrazabal.

Implementación del Truco argentino en Java, para 2 o 4 jugadores (siempre personas, sin jugador máquina),
con puntaje a 15 o 30 y flor opcional. Las reglas implementadas están en [REGLAS.md](REGLAS.md).

> **Estado:** prototipo para la regularización (Artículo 3): modelo completo, patrones MVC y Observer,
> interfaz de consola y diagrama de clases. Pendiente para el final: juego en red (RMI),
> interfaz gráfica (JavaFX) y persistencia (partidas guardadas y ranking TOP 5).

## Cómo ejecutarlo

Requisitos: JDK 21 y Maven (IntelliJ IDEA ya incluye Maven).

- **Jugar:** ejecutar la clase `ar.edu.unlu.poo.truco.App`.
  Al iniciar se elige la cantidad de jugadores, los puntos y si se juega con flor.
  En cada turno la consola pide pasarle la computadora al jugador que corresponde, para que nadie vea las cartas del otro.
- **Tests:** `mvn test`, o en IntelliJ clic derecho en `src/test/java` → *Run 'All Tests'* (60 tests de JUnit 5).

Comandos durante el juego:

| Tecla | Acción |
| --- | --- |
| 1, 2, 3 | Tirar esa carta |
| T | Cantar truco / subir (retruco, vale cuatro) |
| E / R / F | Envido / Real envido / Falta envido |
| FL | Flor (si la partida es con flor) |
| Q / N | Quiero / No quiero (responde al canto pendiente) |
| M | Irse al mazo |

## Diagrama de clases

![Diagrama de clases](docs/diagrama-de-clases.png)

También en PDF: [docs/diagrama-de-clases.pdf](docs/diagrama-de-clases.pdf) (fuente PlantUML en `docs/diagrama-de-clases.puml`).

## Estructura y patrones

```
ar.edu.unlu.poo.truco
├── App.java          punto de entrada: crea la vista y el controlador
├── modelo/           reglas del juego (no conoce a la vista ni al controlador)
├── controlador/      traduce las acciones del usuario en mensajes al modelo
├── vista/            interfaz de consola
└── observer/         implementación del patrón Observer
```

- **MVC:** la vista solo muestra y lee datos; el controlador traduce las acciones en mensajes al modelo;
  el modelo contiene y valida todas las reglas. El modelo no depende de ninguna vista,
  así que se puede agregar la interfaz gráfica sin modificarlo.
- **Observer:** `Partida` extiende `Observable` y notifica un `Evento` después de cada acción.
  El `Controlador` implementa `IObservador`, recibe el evento y consulta los datos para actualizar la vista
  (push del evento + pull de los datos).
- **Polimorfismo para la flor:** `ReglaFlor` es una interfaz con dos implementaciones (`ConFlor` y `SinFlor`).
  `Ronda` no tiene condicionales sobre la flor: la regla se elige una vez en `ConfiguracionPartida`
  y se inyecta por constructor.
- **Protección del modelo:** hacia afuera se exponen las interfaces `IJugador` e `IEquipo` (solo consultas),
  para que la vista no pueda modificar el estado salteándose las reglas.

## Responsabilidades de cada clase

| Clase | Responsabilidad |
| --- | --- |
| `Partida` | Fachada y modelo observable: agrega jugadores, arma los equipos alternados, recibe las acciones por id de jugador, avisa cada cambio y detecta el fin de ronda y de partida. |
| `ConfiguracionPartida` | Valida y guarda la configuración (2/4 jugadores, 15/30 puntos, flor) y crea la regla de flor correspondiente. |
| `Ronda` | Una mano completa: reparte, controla los turnos, juega las bazas, decide el ganador (incluidas las pardas) y coordina truco, envido y flor. |
| `Baza` | Las cartas tiradas en una vuelta; determina qué equipo la ganó o si fue parda. |
| `Jugada` | Qué carta tiró cada jugador en una baza (inmutable). |
| `EstadoTruco` | La apuesta del truco: qué se aceptó, qué está pendiente, quién puede subir y cuánto vale. |
| `EstadoEnvido` | La secuencia de cantos del envido, qué se puede cantar y cuánto vale querido o no querido. |
| `ResultadoEnvido` | El resultado de un envido querido: tanto de cada equipo, ganador y puntos (inmutable). |
| `ReglaFlor` / `ConFlor` / `SinFlor` | Si un jugador puede cantar flor según la configuración. |
| `Equipo` | Sus jugadores (1 o 2) y sus puntos. |
| `Jugador` | Sus cartas; sabe jugar una carta y calcular su envido y su flor. |
| `Mazo` | Las 40 cartas españolas: mezclar y sacar. |
| `Carta` | Número y palo (inmutable); sabe su valor para el truco y para el envido. |
| `Palo`, `NivelTruco`, `TipoEnvido`, `Evento` | Enumerados: palos, niveles del truco con sus puntos, cantos del envido y eventos que notifica el modelo. |
| `Controlador` | Observador del modelo: crea la partida, lleva el bucle de turnos, traduce las acciones de la vista y muestra los errores del modelo. |
| `IVista` / `VistaConsola` | Muestra el estado (marcador, mesa, cantos, cartas del jugador activo) y lee las jugadas por consola. |
| `IObservador` / `IObservable` / `Observable` | Patrón Observer: suscripción y notificación de eventos. |
