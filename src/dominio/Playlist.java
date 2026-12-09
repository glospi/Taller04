package dominio;

import java.util.ArrayList;
import java.util.List;

/**
 * Playlist con nombre formada solo por canciones.
 *
 * <p>El tipo del parametro impide que se agreguen episodios de podcast.</p>
 */
public class Playlist
{
  private String nombre;
  private List<Cancion> canciones;

  /**
   * Crea una playlist vacia.
   *
   * @param nombre nombre de la playlist
   */
  public Playlist (String nombre)
  {
    this.nombre = nombre;
    this.canciones = new ArrayList<Cancion> ();
  }

  /**
   * Agrega una cancion al final de la playlist.
   *
   * @param cancion cancion que se agrega
   * @return true si se agrego, false si la cancion es null
   */
  public boolean agregarCancion (Cancion cancion)
  {
    if (cancion == null)
      {
        return false;
      }
    canciones.add (cancion);
    return true;
  }

  /**
   * Indica si la cancion ya esta en la playlist.
   *
   * @param cancion cancion a buscar
   * @return true si la playlist la contiene
   */
  public boolean contiene (Cancion cancion)
  {
    return canciones.contains (cancion);
  }

  /**
   * Retorna el nombre de la playlist.
   *
   * @return nombre de la playlist
   */
  public String getNombre ()
  {
    return nombre;
  }

  /**
   * Cambia el nombre de la playlist.
   *
   * @param nombre nuevo nombre
   */
  public void setNombre (String nombre)
  {
    this.nombre = nombre;
  }

  /**
   * Retorna las canciones de la playlist.
   *
   * @return lista de canciones
   */
  public List<Cancion> getCanciones ()
  {
    return canciones;
  }

  /**
   * Retorna cuantas canciones tiene la playlist.
   *
   * @return cantidad de canciones
   */
  public int getCantidadCanciones ()
  {
    return canciones.size ();
  }

  /**
   * Indica si la playlist no tiene canciones.
   *
   * @return true si esta vacia
   */
  public boolean estaVacia ()
  {
    return canciones.isEmpty ();
  }

  @Override
  public String toString ()
  {
    return nombre;
  }
}
