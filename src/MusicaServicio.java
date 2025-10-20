// SIN "package servicios;"

// Imports de Java
import java.awt.Component;
import java.awt.Image;
import java.io.File;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.tree.DefaultMutableTreeNode;

// Import de Jackson (la librería JSON)
import com.fasterxml.jackson.databind.ObjectMapper;

// NO HAY "import entidades.*" porque están en la misma carpeta

public class MusicaServicio {
    
    private static Artistas miMusiteca;

    public static void cargarDatos() {
        // Esta ruta debe ser la misma que usa tu PaisServicio
        String nombreArchivo = System.getProperty("user.dir") + "/src/datos/Musiteca.json";
        ObjectMapper mapeador = new ObjectMapper();

        try {
            miMusiteca = mapeador.readValue(new File(nombreArchivo), Artistas.class);
            System.out.println("Musiteca cargada.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "No se pudieron cargar los datos de música." + e.getMessage());
        }
    }

    public static void mostrar(DefaultMutableTreeNode nodoRaiz) {
        if (miMusiteca == null) {
            cargarDatos();
        }
        
        if (miMusiteca != null && miMusiteca.getArtistas() != null) {
            for (Artista artista : miMusiteca.getArtistas()) {
                DefaultMutableTreeNode nodoArtista = new DefaultMutableTreeNode(artista);
                nodoRaiz.add(nodoArtista);
                if (artista.getCanciones() != null) {
                    for (Cancion cancion : artista.getCanciones()) {
                        DefaultMutableTreeNode nodoCancion = new DefaultMutableTreeNode(cancion);
                        nodoArtista.add(nodoCancion);
                    }
                }
            }
        }
    }

    public static void mostrarImagen(JLabel lblImagen, String nombreArtista, double escala) {
        String rutaImagen = "src/imagenes/" + nombreArtista + ".jpg";
        File archivoImagen = new File(rutaImagen);
        
        if (archivoImagen.exists()) {
            ImageIcon imgIcon = new ImageIcon(rutaImagen);
            int ancho = (int)(imgIcon.getIconWidth() * escala);
            int alto = (int)(imgIcon.getIconHeight() * escala);
            ImageIcon imgEscalada = new ImageIcon(imgIcon.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH));
            lblImagen.setIcon(imgEscalada);
            lblImagen.setText("");
        } else {
            lblImagen.setIcon(null);
            lblImagen.setText("Imagen no disponible");
            System.err.println("Imagen no encontrada: " + rutaImagen);
        }
    }

    public static void reproducir(String nombreCancion) {
        String rutaMusica = "src/musica/" + nombreCancion + ".mp3";
        File archivoMusica = new File(rutaMusica);
        
        if (archivoMusica.exists()) {
            System.out.println("Reproduciendo: " + rutaMusica);
            // Si copiaste tu archivo ReproductorAudio.java a src/, descomenta la línea de abajo
            // ReproductorAudio.reproducir(rutaMusica);
        } else {
             JOptionPane.showMessageDialog(null, "Archivo de canción no encontrado: " + rutaMusica);
        }
    }
}