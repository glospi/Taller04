package gui;

import dominio.Audio;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.sound.sampled.AudioFormat;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.Timer;
import logica.ProcesadorAudio;
import logica.ReproductorAudio;
import logica.SistemaReproductor;
import patrones.estrategia.EstrategiaReproduccion;
import patrones.visitante.VisitanteDetalle;

/**
 * Panel del reproductor: portada, visualizador, barra de progreso,
 * controles y modo de reproduccion.
 */
public class PanelReproductor extends JPanel
{
  /** Sistema compartido.  */
  private SistemaReproductor sistema;
  /** Reproductor de audio del sistema.  */
  private ReproductorAudio reproductor;
  /** Portada del audio actual.  */
  private PanelImagen portada;
  /** Grafico de decibeles.  */
  private PanelVisualizador visualizador;
  /** Barra de progreso del audio.  */
  private JProgressBar barra;
  /** Titulo del audio actual.  */
  private JLabel etiquetaTitulo;
  /** Artista o podcast del audio actual.  */
  private JLabel etiquetaDetalle;
  /** Boton de pausa y reanudacion.  */
  private JButton botonPausa;
  /** Combo de modos de reproduccion.  */
  private JComboBox<EstrategiaReproduccion> selectorModos;
  /** Timer que actualiza la interfaz.  */
  private Timer temporizador;
  /** Ultimo audio mostrado, para detectar cambios.  */
  private Audio ultimoAudio;

  /**
   * Crea el panel del reproductor.
   */
  public PanelReproductor ()
  {
    super (new BorderLayout ());

    sistema = SistemaReproductor.getInstancia ();
    reproductor = sistema.getReproductor ();
    ultimoAudio = null;

    construir ();
    actualizar ();
    temporizador = new Timer (50, new ActionListener ()
      {
        public void actionPerformed (ActionEvent evento)
        {
          actualizar ();
        }
      });
    temporizador.start ();
  }

  private void construir ()
  {
    JPanel info;
    JPanel centro;
    JPanel sur;
    JPanel controles;
    JPanel modos;
    JPanel grafico;

    etiquetaTitulo = new JLabel ("Sin reproduccion");
    etiquetaDetalle = new JLabel (" ");
    info = new JPanel ();
    info.setLayout (new BoxLayout (info, BoxLayout.Y_AXIS));
    info.add (etiquetaTitulo);
    info.add (etiquetaDetalle);

    portada = new PanelImagen ();
    visualizador = new PanelVisualizador ();
    grafico = new JPanel (new BorderLayout ());
    grafico.add (portada, BorderLayout.WEST);
    grafico.add (visualizador, BorderLayout.CENTER);

    barra = new JProgressBar (0, 100);
    barra.setStringPainted (true);

    controles = new JPanel ();
    controles.setLayout (new BoxLayout (controles, BoxLayout.X_AXIS));
    controles.add (crearBotonAnterior ());
    controles.add (crearBotonPausa ());
    controles.add (crearBotonSiguiente ());

    modos = new JPanel ();
    modos.setLayout (new BoxLayout (modos, BoxLayout.X_AXIS));
    selectorModos = new JComboBox<EstrategiaReproduccion> ();
    for (EstrategiaReproduccion estrategia : sistema.getModos ())
      {
        selectorModos.addItem (estrategia);
      }
    selectorModos.addActionListener (new ActionListener ()
      {
        public void actionPerformed (ActionEvent evento)
        {
          EstrategiaReproduccion estrategia;

          estrategia = (EstrategiaReproduccion)
                       selectorModos.getSelectedItem ();
          if (estrategia != null)
            {
              sistema.setEstrategia (estrategia);
            }
        }
      });
    modos.add (new JLabel ("Modo:"));
    modos.add (selectorModos);

    sur = new JPanel ();
    sur.setLayout (new BoxLayout (sur, BoxLayout.Y_AXIS));
    sur.add (barra);
    sur.add (controles);
    sur.add (modos);

    centro = new JPanel (new BorderLayout ());
    centro.add (info, BorderLayout.NORTH);
    centro.add (grafico, BorderLayout.CENTER);

    add (centro, BorderLayout.CENTER);
    add (sur, BorderLayout.SOUTH);
  }

  private JButton crearBotonAnterior ()
  {
    JButton boton = new JButton ("Anterior");

    boton.addActionListener (new ActionListener ()
      {
        public void actionPerformed (ActionEvent evento)
        {
          reproductor.anterior ();
        }
      });
    return boton;
  }

  private JButton crearBotonPausa ()
  {
    botonPausa = new JButton ("Pausar");
    botonPausa.addActionListener (new ActionListener ()
      {
        public void actionPerformed (ActionEvent evento)
        {
          reproductor.pausarReanudar ();
          actualizar ();
        }
      });
    return botonPausa;
  }

  private JButton crearBotonSiguiente ()
  {
    JButton boton = new JButton ("Siguiente");

    boton.addActionListener (new ActionListener ()
      {
        public void actionPerformed (ActionEvent evento)
        {
          reproductor.siguiente ();
        }
      });
    return boton;
  }

  private void actualizar ()
  {
    Audio actual;
    long duracion;
    long posicion;

    actual = reproductor.getActual ();
    if (actual != ultimoAudio)
      {
        ultimoAudio = actual;
        mostrarAudio (actual);
        visualizador.reiniciar ();
      }

    if (actual == null)
      {
        barra.setValue (0);
        barra.setString ("0:00 / 0:00");
        return;
      }

    duracion = reproductor.getDuracionMicros ();
    posicion = reproductor.getPosicionMicros ();
    if (duracion > 0)
      {
        barra.setValue ((int) (posicion * 100 / duracion));
      }
    else
      {
        barra.setValue (0);
      }
    barra.setString (formatear (posicion) + " / " + formatear (duracion));

    if (!reproductor.estaPausado ())
      {
        agregarDecibeles ();
      }

    if (reproductor.estaPausado ())
      {
        botonPausa.setText ("Reanudar");
      }
    else
      {
        botonPausa.setText ("Pausar");
      }
  }

  private void mostrarAudio (Audio actual)
  {
    if (actual == null)
      {
        etiquetaTitulo.setText ("Sin reproduccion");
        etiquetaDetalle.setText (" ");
        portada.cargar (null);
        return;
      }
    etiquetaTitulo.setText (actual.getTitulo ());
    etiquetaDetalle.setText (new VisitanteDetalle ()
                             .obtenerDetalle (actual));
    portada.cargar (actual.getRutaPortada ());
  }

  private void agregarDecibeles ()
  {
    byte[] datos;
    AudioFormat formato;
    double decibeles;

    datos = reproductor.getDatosEcualizados ();
    formato = reproductor.getFormato ();
    if (datos == null || formato == null)
      {
        return;
      }
    decibeles = ProcesadorAudio.calcularDecibeles (datos, formato,
                                            reproductor.getFrameActual ());
    visualizador.agregarNivel (decibeles);
  }

  private String formatear (long microsegundos)
  {
    long totalSegundos;
    long minutos;
    long segundos;

    if (microsegundos < 0)
      {
        microsegundos = 0;
      }
    totalSegundos = microsegundos / 1000000L;
    minutos = totalSegundos / 60;
    segundos = totalSegundos % 60;
    if (segundos < 10)
      {
        return minutos + ":0" + segundos;
      }
    return minutos + ":" + segundos;
  }
}
