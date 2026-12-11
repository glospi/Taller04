package gui;

import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import logica.ResultadoCarga;
import logica.SistemaReproductor;

/**
 * Ventana principal con las cinco pestañas de la aplicacion.
 */
public class VentanaPrincipal extends JFrame
{
  /** Sistema compartido por todos los paneles.  */
  private SistemaReproductor sistema;
  /** Pestanas de la ventana.  */
  private JTabbedPane pestanas;
  /** Panel de biblioteca.  */
  private PanelBiblioteca panelBiblioteca;
  /** Panel de playlists.  */
  private PanelPlaylists panelListas;
  /** Panel del reproductor.  */
  private PanelReproductor panelReproductor;
  /** Panel del ecualizador.  */
  private PanelEcualizador panelEcualizador;
  /** Panel del Wrapped.  */
  private PanelWrapped panelWrapped;

  /**
   * Crea la ventana, carga la biblioteca y arma las pestañas.
   */
  public VentanaPrincipal ()
  {
    super ("SPOOtify");

    sistema = SistemaReproductor.getInstancia ();
    setDefaultCloseOperation (JFrame.EXIT_ON_CLOSE);
    setLayout (new BorderLayout ());
    setSize (900, 620);
    setLocationRelativeTo (null);

    construir ();
    cargarBiblioteca ();
  }

  private void construir ()
  {
    panelBiblioteca = new PanelBiblioteca ();
    panelListas = new PanelPlaylists (panelBiblioteca);
    panelReproductor = new PanelReproductor ();
    panelEcualizador = new PanelEcualizador ();
    panelWrapped = new PanelWrapped ();

    pestanas = new JTabbedPane ();
    pestanas.addTab ("Biblioteca", panelBiblioteca);
    pestanas.addTab ("Playlists", panelListas);
    pestanas.addTab ("Reproductor", panelReproductor);
    pestanas.addTab ("Ecualizador", panelEcualizador);
    pestanas.addTab ("Wrapped", panelWrapped);
    pestanas.addChangeListener (new EscuchadorPestana ());

    add (pestanas, BorderLayout.CENTER);
    addWindowListener (new WindowAdapter ()
      {
        public void windowClosing (WindowEvent evento)
        {
          sistema.getReproductor ().detener ();
        }
      });
  }

  private void cargarBiblioteca ()
  {
    ResultadoCarga resultado;

    resultado = sistema.cargarBiblioteca ();
    panelBiblioteca.refrescarBiblioteca ();
    panelBiblioteca.actualizarPlaylists ();
    if (resultado != null && !resultado.getErrores ().isEmpty ())
      {
        JOptionPane.showMessageDialog (this,
                                       "Algunas lineas de biblioteca.txt no"
                                       + " se pudieron cargar:\n"
                                       + resumir (resultado),
                                       "Aviso de carga",
                                       JOptionPane.WARNING_MESSAGE);
      }
  }

  private String resumir (ResultadoCarga resultado)
  {
    String texto;
    int i;

    texto = "";
    i = 0;
    while (i < resultado.getErrores ().size () && i < 10)
      {
        texto = texto + "- " + resultado.getErrores ().get (i) + "\n";
        i++;
      }
    if (resultado.getErrores ().size () > 10)
      {
        texto = texto + "... y "
                + (resultado.getErrores ().size () - 10) + " mas";
      }
    return texto;
  }

  private class EscuchadorPestana implements ChangeListener
  {
    public void stateChanged (ChangeEvent evento)
    {
      if (pestanas.getSelectedComponent () == panelListas)
        {
          panelListas.refrescar ();
          panelBiblioteca.actualizarPlaylists ();
        }
      else if (pestanas.getSelectedComponent () == panelWrapped)
        {
          panelWrapped.actualizar ();
        }
    }
  }
}
