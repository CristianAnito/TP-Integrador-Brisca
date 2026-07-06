# Brisca 2026 - TP Integrador

## Descripción del Juego
La Brisca es un juego de cartas tradicional de origen español, jugado con una baraja de 40 cartas. El objetivo es reunir, en las bazas ganadas, más puntos que los adversarios. El juego se basa en el uso de un palo de triunfo que domina sobre los demás.

## Arquitectura
El proyecto sigue el patrón **MVC (Modelo-Vista-Controlador)** con una arquitectura distribuida basada en **RMI (Remote Method Invocation)** para permitir el juego en red (cliente-servidor).

*   **Modelo (`model`)**: Contiene la lógica del juego, las reglas (jerarquías, puntuación), el estado de la partida y la persistencia (serialización). Implementa `ObservableRemoto`.
*   **Vista (`view`)**: Implementa dos tipos de interfaz: **Consola** (`VistaConsola`) y **GUI** (`VistaGUI`). Ambas implementan la interfaz `IVista` y observan al controlador.
*   **Controlador (`controller`)**: Actúa como intermediario, gestiona las acciones del usuario, actualiza el modelo y notifica a las vistas.

### Diagrama de Clases (Resumen Conceptual)

```mermaid
classDiagram
    class Brisca {
        -List~Equipo~ equipos
        -List~Jugador~ jugadores
        -Baraja baraja
        +finalizarPartida()
        +jugarCarta(String, Carta)
    }
    class Jugador {
        -String nombre
        -List~Carta~ mano
        -boolean conectado
    }
    class Controlador {
        -IBrisca juego
        +jugarCarta(Jugador, Carta)
        +guardarPartida()
    }
    class IVista {
        <<interface>>
        +iniciar()
    }
    
    Brisca --|> ObservableRemoto
    Controlador --|> IControladorRemoto
    Controlador --> Brisca
    VistaConsola ..|> IVista
    VistaGUI ..|> IVista
```

## Reglas del Juego Brisca

### 1. Introducción

**Origen**: España  
**Baraja**: Española  
**Número de naipes**: 40  
**Jugadores**: 2 ó más (lo habitual es 2 parejas)  
**Duración de la partida**: Debe establecerla los jugadores  

La brisca es uno de los juegos de naipes que pueden integrarse dentro de la amplia familia del tute; es decir, un juego de bazas con un palo de triunfo en el que no se distribuyen todas las cartas al principio de la partida, sino que éstas se van tomando del mazo según se van jugando las bazas. En cierto modo, puede considerarse la brisca como una simplificación del tute y jugarse como entrenamiento de éste o con jugadores menos expertos. Por ello, la brisca es un perfecto juego familiar, para los que buscan en las cartas algo más que un simple desafío al azar.

### 2. Objetivo

Reunir en las bazas ganadas por un jugador o una pareja de jugadores más puntos que los adversarios.

### 3. Número de Jugadores

La brisca puede jugarse entre dos o más jugadores. Normalmente se juega entre dos, tres o cuatro jugadores; en este último caso se juega por parejas de compañeros. Es un buen juego para tres jugadores, que pueden sacar uno de los doses de la baraja o bien no tomar una de las últimas cuatro cartas. También pueden jugar seis jugadores (en este caso se quitarían los cuatro doses de la baraja) en dos equipos de tres. En estas partidas los jugadores se sientan alternados alrededor de la mesa.

### 4. Tipo de Baraja

La brisca se juega con la clásica baraja española de 40 cartas. Si sólo se dispone de una baraja francesa o inglesa, habrá que eliminar los dieces, los nueves y los ochos, y emplear las damas o reinas como caballos; el resto de naipes son equivalentes a los de la baraja española de 40 cartas.

### 5. Valor de las Cartas

El valor de las cartas es el mismo del tute. En todos los palos, el orden de las cartas, de mayor a menor, es el siguiente:

- **As**: 11 puntos
- **Tres**: 10 puntos
- **Rey**: 4 puntos
- **Caballo**: 3 puntos
- **Sota**: 2 puntos
- **Siete, Seis, Cinco, Cuatro, Dos**: Sin valor (cartas blancas)

El valor total de las cartas de la baraja es de **120 puntos** (30 por palo). En cualquier palo, una carta de la serie gana a cualquiera de las siguientes y es ganada por cualquiera de las anteriores.

### 6. Inicio del Juego

Para empezar la partida entre dos o tres jugadores, cada uno de ellos toma una carta. El que ha tomado la más alta —sin importar el palo— elegirá el lugar en la mesa y será el primero que distribuirá las cartas. Si son tres, los otros dos se colocarán de acuerdo con el valor de las cartas que han sacado (de mayor a menor). 

Si fueran cuatro, formarían dos parejas. Los dos jugadores que han sacado las cartas más altas jugarían contra los otros dos. En este caso el que tuviera la carta más alta, que sería el primero en distribuir las cartas, elegiría sitio en la mesa; su compañero se sentaría frente a él, a su derecha lo haría el jugador contrario que hubiera sacado la carta mayor, y a la izquierda del dador se sentaría el cuarto jugador.

### 7. Desarrollo del Juego

El jugador al que le corresponde dar las cartas baraja bien el mazo y lo da a cortar al jugador de su izquierda. Este no puede tomar ni dejar cuando corta menos de cuatro cartas. 

Se dan **tres cartas a cada jugador**, de una en una y de derecha a izquierda (sentido antihorario). A continuación, se da la vuelta a la siguiente carta, que se coloca descubierta sobre la mesa, y sobre esta carta se coloca el resto del mazo de cartas sin repartir (baceta). La carta que ha quedado descubierta sirve para indicar el **palo de triunfo**.

En cada partida de brisca hay un palo privilegiado, llamado palo de triunfo, que domina sobre los otros palos, de modo que gana la baza quien juega la carta de triunfo más alta sin importar el palo de salida.

Repartidas las tres primeras cartas y conocido el palo de triunfo de la partida, el jugador mano (el situado a la derecha del repartidor) deja una de sus cartas descubiertas sobre la mesa. El palo de esta carta es el **palo de salida**. 

Los demás jugadores, al llegar su turno, pueden jugar una carta cualquiera de las tres de su mano, **sin obligación** de que sea del mismo palo de salida (no hay obligación de asistir), ni jugar triunfo ni superar el valor de las cartas jugadas. 

El grupo de cartas —igual al número de jugadores— que se juega sobre la mesa en cada ronda constituye una **baza**. Gana la baza la carta más alta del palo de triunfo. Si nadie ha jugado triunfo en esa ronda, resultará ganadora la carta más alta del palo de salida. 

El jugador que gana la baza toma las cartas y las coloca junto a sí boca abajo. Este jugador se convierte en el mano para la baza siguiente. 

Después de jugada una baza, cada jugador, comenzando por el que ha ganado la baza anterior, toma (roba) una carta —la superior— de la baceta. Una vez que todos los jugadores vuelven a tener tres cartas, cada uno de ellos, empezando por el mano, juega una de sus cartas del mismo modo que en la ronda inicial. 

El juego termina cuando ya no quedan cartas por robar de la baceta y ya se han jugado las tres últimas de la mano.

#### Sustitución de la Carta de Triunfo

Si la carta de triunfo es una carta de valor (as, tres, rey, caballo o sota), cualquier jugador, después de haber ganado una baza y antes de robar carta de la baceta, puede sustituirla por el siete del mismo palo. El siete o cualquier otra carta menor (seis, cinco, cuatro) puede sustituirse por el dos de triunfo. Este cambio no puede hacerse en el último turno de robo de cartas de la baceta.

### 8. Recuento, Tanteo y Puntuación

Una vez terminado el juego se procede al recuento de puntos de cada jugador. Para ello, basta sumar el valor total en puntos de las cartas de valor (ases, treses, reyes, caballos y sotas) ganadas por cada participante en el juego. 

Si los jugadores son dos o cuatro que se enfrentan dos a dos por parejas, basta con contar los puntos del montón que tenga menos. Para conocer los puntos ganados por el otro jugador o por la otra pareja habrá que restarlos de 120 (valor total en puntos de toda la baraja).

Si cada jugador o cada pareja obtiene el mismo número de puntos hay un **empate** y no hay vencedor. 

Al iniciar el juego habrá que convenir la duración de la partida, si se juega hasta alcanzar un cierto número de puntos (500, por ejemplo) o bien un cierto número de partidas (6 a 8, por ejemplo).

### 9. Vocabulario Específico

- **Arrastrar**: Salir de carta de triunfo.
- **Asistir**: Jugar una carta del palo de salida.
- **Baceta**: Montón de cartas que quedan sin distribuir tras el reparto inicial y del que los jugadores van robando cartas para recomponer el grupo de tres cartas después de jugada cada baza.
- **Baza**: Grupo de cartas, una de cada jugador, jugadas en cada turno del juego.
- **Brisca**: As o rey de cualquier palo que no sea el de triunfo.
- **Salida (palo de)**: Palo de la carta jugada por el mano. Si no se juega triunfo gana la baza la carta más alta del palo de salida.
- **Triunfo (palo de)**: Palo privilegiado cuyas cartas ganan a todas las de los otros palos. Si en una baza aparece más de una carta de triunfo, gana la baza la carta de mayor valor.

### 10. Señas (Para Parejas)

Cuando en una partida se enfrentan dos parejas de jugadores no se permite decir ni enseñar al compañero las cartas que se tienen. No obstante, los compañeros podrán entenderse por medio de señas, ya que el interés está en ocultar a sus contrarios las cartas que tiene cada uno y ayudarse recíprocamente durante el juego.

Las señas más generalmente admitidas son:

- **Alzar los ojos**: As de triunfo.
- **Guiñar un ojo**: Tres de triunfo.
- **Extender los labios hacia adelante**: Rey de triunfo.
- **Torcer los labios hacia la derecha**: Caballo de triunfo.
- **Sacar un poco la lengua**: Sota de triunfo.
- **Torcer la cabeza hacia un lado**: Briscas (ases y treses de palo distinto del de triunfo).
- **Cerrar un momento los ojos**: Indica que no se tiene triunfo.
- **Soplar un poco**: Pide al compañero que juegue carta de valor que no sea brisca ni triunfo.
- **Mirar fijamente al compañero**: Para preguntar las cartas que tiene.

### 11. Variantes de La Brisca

#### Brisca al Revés
Todos los juegos de bazas pueden jugarse a la recíproca, es decir, gana quien menos bazas o tantos consigue. En la brisca al revés se juega invirtiendo las condiciones normales del juego, procurando ganar lo menos posible, con el objeto de que se proclame ganador el jugador que acumuló menos tantos. En esta modalidad se procurará regalar al contrario el mayor número de cartas de valor, escatimando aquellas que no han de facilitar la posibilidad de ganancia.

#### Brisca a Ciegas
Se jugará sin ver las cartas, al azar, sin que varíen las demás reglas.

## Instrucciones para Probar el Juego

### Requisitos
*   Java JDK instalado.

### Ejecución
1.  **Servidor**: Ejecutar la clase `ar.edu.unlu.brisca.servidor.AppServidor`.
2.  **Cliente**: Ejecutar la clase `ar.edu.unlu.brisca.cliente.AppCliente` (puede ejecutar múltiples instancias para simular jugadores).

### Persistencia
*   **Guardado Automático**: Si la aplicación se cierra bruscamente, se intenta guardar la partida automáticamente mediante un *shutdown hook*.
*   **Guardado Manual**: Se ha añadido un botón/opción "Guardar Partida" para permitir al usuario guardar en cualquier momento.

### Reglas Técnicas
*   Se utiliza **MVC** y **Observer** para desacoplar la lógica de la UI.
*   Los estados se persisten utilizando `Serializador`.
*   Se implementó la **sustitución de la carta de triunfo** (Siete/Dos) según las reglas oficiales.
*   Se incluyó un estado de conexión (`conectado`) en el `Jugador` para manejar desconexiones de red.
