package gui;

import dominio.Cancion;
import dominio.Playlist;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import logica.SistemaReproductor;

/**
 * Panel para crear playlists, ver sus canciones y reproducirlas.
 */
public class PanelPlaylists extends JPanel
{
  /** Sistema compartido del que se leen los datos.  */
  private SistemaReproductor sistema;
  /** Panel de biblioteca al que se avisa al crear una playlist.  */
  private PanelBiblioteca panelBiblioteca;
  /** Lista visible de playlists.  */
  private JList<Playlist> lista;
  /** Modelo de la lista de playlists.  */
  private DefaultListModel<Playlist> modelo;
  /** Lista visible de canciones de la playlist elegida.  */
  private JList<Cancion> listaCanciones;
  /** Modelo de la lista de canciones.  */
  private DefaultListModel<Cancion> modeloCanciones;
  /** Mensaje de estado del panel.  */
  private JLabel estado;

  /**
   * Crea el panel de playlists.
   *
   * @param panelBiblioteca panel de biblioteca que se actualiza al crear
   *                        una playlist
   */
  public PanelPlaylists (PanelBiblioteca panelBiblioteca)
  {
    super (new BorderLayout ());

    this.sistema = SistemaReproductor.getInstancia ();
    this.panelBiblioteca = panelBiblioteca;
    this.modelo = new DefaultListModel<Playlist> ();
    this.lista = new JList<Playlist> (modelo);
    this.modeloCanciones = new DefaultListModel<Cancion> ();
    this.listaCanciones = new JList<Cancion> (modeloCanciones);

    construir ();
    lista.addMouseListener (new EscuchadorSeleccion ());
    refrescar ();
  }

  /**
   * Vuelve a cargar las playlists del sistema.
   */
  public void refrescar ()
  {
    modelo.clear ();
    for (Playlist listaReproduccion : sistema.getPlaylists ())
      {
        modelo.addElement (listaReproduccion);
      }
  }

  private void construir ()
  {
    JPanel izquierda;
    JPanel derecha;

    izquierda = new JPanel ();
    izquierda.setLayout (new BoxLayout (izquierda, BoxLayout.Y_AXIS));
    izquierda.add (new JLabel ("Playlists"));
    izquierda.add (new JScrollPane (lista));
    izquierda.add (crearBotonCrear ());
    izquierda.add (crearBotonReproducir ());

    derecha = new JPanel (new BorderLayout ());
    derecha.add (new JLabel ("Canciones de la playlist"),
                 BorderLayout.NORTH);
    derecha.add (new JScrollPane (listaCanciones),
                 BorderLayout.CENTER);

    estado = new JLabel (" ");

    add (izquierda, BorderLayout.WEST);
    add (derecha, BorderLayout.CENTER);
    add (estado, BorderLayout.SOUTH);
    lista.setPreferredSize (new Dimension (180, 250));
  }

  private JButton crearBotonCrear ()
  {
    JButton boton = new JButton ("Crear playlist");

    boton.addActionListener (new ActionListener ()
      {
        public void actionPerformed (ActionEvent evento)
        {
          crearPlaylist ();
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
          reproducirSeleccionada ();
        }
      });
    return boton;
  }

  private void crearPlaylist ()
  {
    String nombre;
    Playlist listaReproduccion;

    nombre = JOptionPane.showInputDialog (this,
                                          "Nombre de la playlist:");
    if (nombre == null)
      {
        return;
      }
    listaReproduccion = sistema.crearPlaylist (nombre);
    if (listaReproduccion == null)
      {
        JOptionPane.showMessageDialog (this,
                                       "El nombre esta vacio o ya existe.",
                                       "Aviso",
                                       JOptionPane.WARNING_MESSAGE);
        return;
      }
    modelo.addElement (listaReproduccion);
    panelBiblioteca.actualizarPlaylists ();
    estado.setText ("Playlist creada: " + listaReproduccion.getNombre ());
  }

  private void mostrarCanciones ()
  {
    Playlist listaReproduccion;

    listaReproduccion = lista.getSelectedValue ();
    modeloCanciones.clear ();
    if (listaReproduccion == null)
      {
        return;
      }
    for (Cancion cancion : listaReproduccion.getCanciones ())
      {
        modeloCanciones.addElement (cancion);
      }
    estado.setText (listaReproduccion.getNombre () + ": "
                    + listaReproduccion.getCantidadCanciones ()
                    + " canciones");
  }

  private void reproducirSeleccionada ()
  {
    Playlist listaReproduccion;

    listaReproduccion = lista.getSelectedValue ();
    if (listaReproduccion == null)
      {
        estado.setText ("Selecciona una playlist.");
        return;
      }
    if (listaReproduccion.estaVacia ())
      {
        estado.setText ("La playlist no tiene canciones.");
        return;
      }
    if (!sistema.reproducirPlaylist (listaReproduccion))
      {
        JOptionPane.showMessageDialog (this,
                                       "No se pudo reproducir la playlist.",
                                       "Error",
                                       JOptionPane.ERROR_MESSAGE);
        return;
      }
    estado.setText ("Reproduciendo: " + listaReproduccion.getNombre ());
  }

  private class EscuchadorSeleccion implements MouseListener
  {
    public void mouseClicked (MouseEvent evento)
    {
      mostrarCanciones ();
    }

    public void mousePressed (MouseEvent evento)
    {
    }

    public void mouseReleased (MouseEvent evento)
    {
    }

    public void mouseEntered (MouseEvent evento)
    {
    }

    public void mouseExited (MouseEvent evento)
    {
    }
  }
}
