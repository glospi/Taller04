# SPOOtify

Reproductor de musica local hecho en Java con Swing para el Taller 04.
Carga una biblioteca desde `src/txt/biblioteca.txt`, permite armar
playlists de canciones, reproducir audios con portada, barra de progreso
y visualizador, aplicar un ecualizador de tres bandas y consultar un
resumen tipo Wrapped con las estadisticas de escucha.

## Integrantes

- glospi (lucasramirez01@proton.me)

## Funcionalidades

- Carga de canciones y episodios de podcast desde un archivo de texto.
  Las lineas o rutas invalidas se informan sin cortar la aplicacion.
- Biblioteca con busqueda por titulo, artista o genero.
- Playlists formadas solo por canciones: crear, ver y reproducir.
- Reproductor con portada, progreso, visualizador de decibeles y
  controles de pausa, anterior y siguiente.
- Tres modos de reproduccion: normal, aleatorio y por duracion.
- Ecualizador de tres bandas con ocho presets.
- Avance automatico entre episodios de un mismo podcast, reiniciando
  desde el primero al terminar el ultimo.
- Wrapped con minutos escuchados, cancion mas escuchada, cancion mas
  saltada, artista mas escuchado y Top 3 de canciones.

## Estructura

```
src/
  app/          Punto de entrada (App)
  dominio/      Audio, Cancion, EpisodioPodcast, Podcast, Playlist,
                Biblioteca
  gui/          Ventana principal y paneles de Swing
  logica/       Carga, reproduccion, ecualizacion, estadisticas y
                fachada del sistema
  patrones/
    fabrica/    Fabrica de audios
    estrategia/ Modos de reproduccion y presets del ecualizador
    visitante/  Visitantes de detalle y de estadisticas
  txt/          biblioteca.txt con los datos de la biblioteca
```

## Patrones usados

- **Singleton:** `SistemaReproductor` concentra biblioteca, playlists,
  reproductor y estadisticas en una sola instancia.
- **Factory:** `FabricaAudio` crea canciones o episodios a partir de los
  campos leidos del archivo.
- **Strategy:** `EstrategiaReproduccion` define los modos de
  reproduccion y `Preset` define los presets del ecualizador.
- **Visitor:** `VisitanteAudio` separa el detalle de cada audio y el
  calculo del Wrapped de las clases del dominio.

## Ejecucion

Requiere JDK 25 o superior.

Desde Eclipse: importar el proyecto y ejecutar `app.App`.

Desde una terminal, en la raiz del repositorio:

```
javac --release 25 -d bin $(find src -name '*.java')
java -cp bin app.App
```

El archivo de biblioteca se busca primero en la raiz del proyecto y
luego en `src/txt/biblioteca.txt`. Los audios y las portadas se leen de
las rutas indicadas en ese archivo; si no existen, la aplicacion sigue
funcionando y lo informa en pantalla.

## Diagrama de clases

El diagrama UML esta en [`diagrama-clases.pdf`](diagrama-clases.pdf).
