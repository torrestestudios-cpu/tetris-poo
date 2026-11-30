# Tetris por consola — CC211, entrega final

Tetris jugable por consola, en Java 11, con modelo orientado a objetos y récords en archivo.
Tiene 20 clases en 3 paquetes y 41 casos de prueba.

## Jugar

    ejecutar.bat 7        (Windows; el 7 es la semilla de la demo y es opcional)
    ./ejecutar.sh 7       (Linux o macOS)

Órdenes: `a` y `d` mueven, `w` gira a la derecha, `e` gira a la izquierda, `x` deja caer la pieza,
Enter la baja una fila, `h` muestra la ayuda y `q` termina. Se pueden escribir varias en una línea (`aaax`).
Los récords se guardan en `records.txt`, en la carpeta desde donde se ejecuta el juego.

## Correr las pruebas

    pruebas.bat
    ./pruebas.sh

## Abrir en NetBeans

Crea un proyecto con «Java Project with Existing Sources», con `src` como carpeta de fuentes y `test`
como carpeta de pruebas. Para jugar, ejecuta `tetris.Main`; para las pruebas, `tetris.pruebas.EjecutarPruebas`.

## Estructura

    src/tetris/Main.java        punto de entrada (C)
    src/tetris/modelo/          piezas y generador (A), tablero (B) y partida (C)
    src/tetris/consola/         entrada y salida por texto (C)
    src/tetris/persistencia/    récords en archivo (B)
    test/tetris/pruebas/        los 41 casos de prueba
