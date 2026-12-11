package gui;

import dominio.Audio;
import dominio.Cancion;
import dominio.Playlist;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import logica.SistemaReproductor;

/**
 * Panel que lista la biblioteca, permite filtrarla, reproducir un audio
 * y agregar canciones a una playlist.
 */
public class PanelBiblioteca extends JPanel
{
  /** Sistema compartido del que se leen los datos.  */
  private SistemaReproductor sistema;
  /** Lista visible de audios.  */
  private JList<Audio> lista;
  /** Modelo de la lista de audios.  */
  private DefaultListModel<Audio> modelo;
  /** Texto usado para filtrar la biblioteca.  */
  private JTextField campoBusqueda;
  /** Campo por el que se filtra.  */
  private JComboBox<String> selectorFiltro;
  /** Playlist destino de las canciones agregadas.  */
  private JComboBox<Playlist> selectorListas;
  /** Mensaje de estado del panel.  */
  private JLabel estado;

  /**
   * Crea el panel de biblioteca y lo conecta al sistema.
   */
  public PanelBiblioteca ()
  {
    super (new BorderLayout ());

    sistema = SistemaReproductor.getInstancia ();
    modelo = new DefaultListModel<Audio> ();
    lista = new JList<Audio> (modelo);

    construir ();
    actualizarPlaylists ();
    filtrar ();
  }

  /**
   * Vuelve a cargar los audios de la biblioteca en la lista.
   */
  public void refrescarBiblioteca ()
  {
    filtrar ();
  }

  /**
   * Vuelve a cargar las playlists disponibles en el combo.
   */
  public void actualizarPlaylists ()
  {
    selectorListas.removeAllItems ();
    for (Playlist listaReproduccion : sistema.getPlaylists ())
      {
        selectorListas.addItem (listaReproduccion);
      }
  }

  private void construir ()
  {
    JPanel busqueda;
    JPanel acciones;
    JPanel sur;

    busqueda = new JPanel ();
    busqueda.setLayout (new BoxLayout (busqueda, BoxLayout.X_AXIS));
    campoBusqueda = new JTextField (20);
    selectorFiltro = new JComboBox<String> ();
    selectorFiltro.addItem ("Titulo");
    selectorFiltro.addItem ("Artista");
    selectorFiltro.addItem ("Genero");
    busqueda.add (new JLabel ("Buscar:"));
    busqueda.add (campoBusqueda);
    busqueda.add (selectorFiltro);
    busqueda.add (crearBotonFiltrar ());

    acciones = new JPanel ();
    acciones.setLayout (new BoxLayout (acciones, BoxLayout.X_AXIS));
    selectorListas = new JComboBox<Playlist> ();
    acciones.add (crearBotonReproducir ());
    acciones.add (new JLabel ("Playlist:"));
    acciones.add (selectorListas);
    acciones.add (crearBotonAgregar ());

    estado = new JLabel (" ");

    sur = new JPanel ();
    sur.setLayout (new BoxLayout (sur, BoxLayout.Y_AXIS));
    sur.add (acciones);
    sur.add (estado);

    add (busqueda, BorderLayout.NORTH);
    add (new JScrollPane (lista), BorderLayout.CENTER);
    add (sur, BorderLayout.SOUTH);
  }

  private JButton crearBotonFiltrar ()
  {
    JButton boton = new JButton ("Filtrar");

    boton.addActionListener (new ActionListener ()
      {
        public void actionPerformed (ActionEvent evento)
        {
          filtrar ();
        }
      });
    return boton;
  }

  private JButton crearBotonReproducir ()
  {
    JButton boton = new JButton ("Reproducir");

    boton.addActionListener (new ActionListener ()
      {
        public void actionPerformed (ActionEvent evento)
        {
          reproducirSeleccionado ();
        }
      });
    return boton;
  }

  private JButton crearBotonAgregar ()
  {
    JButton boton = new JButton ("Agregar a playlist");

    boton.addActionListener (new ActionListener ()
      {
        public void actionPerformed (ActionEvent evento)
        {
          agregarSeleccionado ();
        }
      });
    return boton;
  }

  private void filtrar ()
  {
    String texto;
    String criterio;

    texto = campoBusqueda.getText ().trim ().toLowerCase ();
    criterio = (String) selectorFiltro.getSelectedItem ();
    modelo.clear ();
    for (Audio audio : sistema.getBiblioteca ().getAudios ())
      {
        if (coincide (audio, texto, criterio))
          {
            modelo.addElement (audio);
          }
      }
  }

  private boolean coincide (Audio audio, String texto, String criterio)
  {
    String valor;

    if (texto.length () == 0)
      {
        return true;
      }
    if ("Artista".equals (criterio))
      {
        valor = audio.getArtistaOPodcast ();
      }
    else if ("Genero".equals (criterio))
      {
        if (audio instanceof Cancion)
          {
            valor = ((Cancion) audio).getGenero ();
          }
        else
          {
            valor = "Podcast";
          }
      }
    else
      {
        valor = audio.getTitulo ();
      }
    return valor.toLowerCase ().indexOf (texto) >= 0;
  }

  private void reproducirSeleccionado ()
  {
    Audio audio;

    audio = lista.getSelectedValue ();
    if (audio == null)
      {
        estado.setText ("Selecciona un audio de la lista.");
        return;
      }
    if (!sistema.reproducir (audio))
      {
        JOptionPane.showMessageDialog (this,
                                       "No se pudo abrir el archivo de"
                                       + " sonido:\n"
                                       + audio.getRutaSonido (),
                                       "Error",
                                       JOptionPane.ERROR_MESSAGE);
        return;
      }
    estado.setText ("Reproduciendo: " + audio.getTitulo ());
  }

  private void agregarSeleccionado ()
  {
    Audio audio;
    Playlist listaReproduccion;

    audio = lista.getSelectedValue ();
    if (audio == null)
      {
        estado.setText ("Selecciona una cancion de la lista.");
        return;
      }
    if (!(audio instanceof Cancion))
      {
        JOptionPane.showMessageDialog (this,
                                       "Los podcasts no se pueden agregar"
                                       + " a una playlist.",
                                       "Aviso",
                                       JOptionPane.WARNING_MESSAGE);
        return;
      }
    listaReproduccion = (Playlist) selectorListas.getSelectedItem ();
    if (listaReproduccion == null)
      {
        estado.setText ("Primero crea una playlist.");
        return;
      }
    if (sistema.agregarCancionAPlaylist (listaReproduccion, (Cancion) audio))
      {
        estado.setText ("Agregada a " + listaReproduccion.getNombre () + ": "
                        + audio.getTitulo ());
      }
    else
      {
        estado.setText ("No se pudo agregar la cancion.");
      }
  }
}
