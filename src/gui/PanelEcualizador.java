package gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import logica.SistemaReproductor;
import patrones.estrategia.Preset;

/**
 * Panel del ecualizador de tres bandas con ocho presets.
 *
 * <p>El combo cambia el preset del reproductor y los sliders muestran
 * los multiplicadores que aplica el preset elegido.</p>
 */
public class PanelEcualizador extends JPanel
{
  /** Valor del slider sin ganancia.  */
  private static final int CENTRO = 100;
  /** Valor maximo de cada slider.  */
  private static final int MAXIMO = 200;

  /** Sistema compartido.  */
  private SistemaReproductor sistema;
  /** Combo con los presets disponibles.  */
  private JComboBox<Preset> selector;
  /** Slider de graves.  */
  private JSlider deslizadorGraves;
  /** Slider de medios.  */
  private JSlider deslizadorMedios;
  /** Slider de agudos.  */
  private JSlider deslizadorAgudos;
  /** Descripcion del preset actual.  */
  private JLabel descripcion;

  /**
   * Crea el panel y selecciona el preset actual del sistema.
   */
  public PanelEcualizador ()
  {
    super (new BorderLayout ());

    sistema = SistemaReproductor.getInstancia ();
    construir ();
    seleccionarPresetActual ();
  }

  private void construir ()
  {
    JPanel superior;
    JPanel bandas;
    JPanel etiquetas;

    selector = new JComboBox<Preset> ();
    for (Preset preajuste : sistema.getPresets ())
      {
        selector.addItem (preajuste);
      }
    selector.addActionListener (new ActionListener ()
      {
        public void actionPerformed (ActionEvent evento)
        {
          Preset preajuste;

          preajuste = (Preset) selector.getSelectedItem ();
          if (preajuste != null)
            {
              sistema.setPreset (preajuste);
              mostrarPreset (preajuste);
            }
        }
      });

    superior = new JPanel ();
    superior.setLayout (new BoxLayout (superior, BoxLayout.X_AXIS));
    superior.add (new JLabel ("Preset:"));
    superior.add (selector);

    deslizadorGraves = crearSlider ();
    deslizadorMedios = crearSlider ();
    deslizadorAgudos = crearSlider ();
    bandas = new JPanel (new GridLayout (1, 3, 20, 0));
    bandas.add (crearBanda ("Graves", deslizadorGraves));
    bandas.add (crearBanda ("Medios", deslizadorMedios));
    bandas.add (crearBanda ("Agudos", deslizadorAgudos));

    descripcion = new JLabel (" ");
    etiquetas = new JPanel ();
    etiquetas.setLayout (new BoxLayout (etiquetas, BoxLayout.Y_AXIS));
    etiquetas.add (descripcion);

    add (superior, BorderLayout.NORTH);
    add (bandas, BorderLayout.CENTER);
    add (etiquetas, BorderLayout.SOUTH);
  }

  private JSlider crearSlider ()
  {
    JSlider deslizador;

    deslizador = new JSlider (JSlider.VERTICAL, 0, MAXIMO, CENTRO);
    deslizador.setMajorTickSpacing (50);
    deslizador.setMinorTickSpacing (10);
    deslizador.setPaintTicks (true);
    deslizador.setPaintLabels (true);
    deslizador.setEnabled (false);
    return deslizador;
  }

  private JPanel crearBanda (String nombre, JSlider deslizador)
  {
    JPanel banda;

    banda = new JPanel (new BorderLayout ());
    banda.add (new JLabel (nombre), BorderLayout.NORTH);
    banda.add (deslizador, BorderLayout.CENTER);
    return banda;
  }

  private void seleccionarPresetActual ()
  {
    Preset actual;
    int i;

    actual = sistema.getPreset ();
    for (i = 0; i < selector.getItemCount (); i++)
      {
        if (selector.getItemAt (i).getNombre ().equals (actual.getNombre ()))
          {
            selector.setSelectedIndex (i);
            mostrarPreset (actual);
            return;
          }
      }
  }

  private void mostrarPreset (Preset preajuste)
  {
    deslizadorGraves.setValue (aValor (preajuste.getGraves ()));
    deslizadorMedios.setValue (aValor (preajuste.getMedios ()));
    deslizadorAgudos.setValue (aValor (preajuste.getAgudos ()));
    descripcion.setText ("Preset activo: " + preajuste.getNombre ());
  }

  private int aValor (double multiplicador)
  {
    int valor;

    valor = (int) Math.round (multiplicador * 100);
    if (valor < 0)
      {
        return 0;
      }
    if (valor > MAXIMO)
      {
        return MAXIMO;
      }
    return valor;
  }
}
