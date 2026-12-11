package gui;

import dominio.Cancion;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import logica.SistemaReproductor;
import patrones.visitante.VisitanteEstadisticas;

/**
 * Panel con el Wrapped: minutos escuchados, cancion mas escuchada,
 * cancion mas saltada, artista mas escuchado y Top 3.
 */
public class PanelWrapped extends JPanel
{
  /** Sistema compartido.  */
  private SistemaReproductor sistema;
  /** Minutos totales escuchados.  */
  private JLabel minutos;
  /** Cancion mas escuchada.  */
  private JLabel masEscuchada;
  /** Cancion mas saltada.  */
  private JLabel masSaltada;
  /** Artista mas escuchado.  */
  private JLabel artista;
  /** Las tres canciones mas escuchadas.  */
  private JLabel tresMejores;

  /**
   * Crea el panel y muestra las estadisticas actuales.
   */
  public PanelWrapped ()
  {
    super (new BorderLayout ());

    sistema = SistemaReproductor.getInstancia ();
    construir ();
    actualizar ();
  }

  private void construir ()
  {
    JPanel datos;
    JPanel mejores;

    datos = new JPanel ();
    datos.setLayout (new BoxLayout (datos, BoxLayout.Y_AXIS));
    minutos = new JLabel (" ");
    masEscuchada = new JLabel (" ");
    masSaltada = new JLabel (" ");
    artista = new JLabel (" ");
    datos.add (minutos);
    datos.add (masEscuchada);
    datos.add (masSaltada);
    datos.add (artista);

    mejores = new JPanel ();
    mejores.setLayout (new BoxLayout (mejores, BoxLayout.Y_AXIS));
    mejores.add (new JLabel ("Top 3 canciones:"));
    tresMejores = new JLabel (" ");
    mejores.add (tresMejores);
    mejores.add (crearBotonActualizar ());

    add (datos, BorderLayout.NORTH);
    add (mejores, BorderLayout.CENTER);
  }

  private JButton crearBotonActualizar ()
  {
    JButton boton = new JButton ("Actualizar");

    boton.addActionListener (new ActionListener ()
      {
        public void actionPerformed (ActionEvent evento)
        {
          actualizar ();
        }
      });
    return boton;
  }

  /**
   * Recalcula las estadisticas y las muestra en el panel.
   */
  public void actualizar ()
  {
    VisitanteEstadisticas visitante;

    visitante = sistema.calcularEstadisticas ();
    minutos.setText ("Minutos escuchados: " + visitante.getMinutosTotales ()
                     + " min (" + visitante.getSegundosTotales () + " s)");
    masEscuchada.setText ("Mas escuchada: "
                          + describir (visitante.getMasEscuchada ()));
    masSaltada.setText ("Mas saltada: "
                        + describir (visitante.getMasSaltada ()));
    artista.setText ("Artista mas escuchado: "
                     + texto (visitante.getArtistaMasEscuchado ()));
    tresMejores.setText (describirTop (visitante.getTop3 ()));
  }

  private String describir (Cancion cancion)
  {
    if (cancion == null)
      {
        return "sin datos";
      }
    return cancion.getTitulo () + " (" + cancion.getArtista () + ")";
  }

  private String describirTop (List<Cancion> canciones)
  {
    String texto;

    if (canciones == null || canciones.isEmpty ())
      {
        return "sin datos";
      }
    texto = "";
    for (Cancion cancion : canciones)
      {
        if (texto.length () > 0)
          {
            texto = texto + " | ";
          }
        texto = texto + cancion.getTitulo ();
      }
    return texto;
  }

  private String texto (String valor)
  {
    if (valor == null)
      {
        return "sin datos";
      }
    return valor;
  }
}
