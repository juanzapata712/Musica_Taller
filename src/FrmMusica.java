// SIN "package presentacion;"

// Imports de Java AWT y Swing
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JToolBar;
import javax.swing.JTree;
import javax.swing.WindowConstants;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;

// NO HAY "import entidades.*" NI "import servicios.*"

public class FrmMusica extends JFrame {

    private JTree arbol;
    DefaultMutableTreeNode nodoRaiz;
    JLabel lblImagenArtista;
    private double escala = 1.0;

    public FrmMusica() {
        setSize(700, 500);
        setTitle("Musiteca 🎵");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE); 

        JToolBar tbMusica = new JToolBar();
        JButton btnReproducir = new JButton();
        
        // Carga el icono (asumiendo que tienes esa carpeta de iconos)
        try {
            btnReproducir.setIcon(new ImageIcon(getClass().getResource("/iconos/Himno.png")));
        } catch (Exception e) {
            btnReproducir.setText("Reproducir");
            System.err.println("No se encontró el icono /iconos/Himno.png");
        }
        
        btnReproducir.setToolTipText("Reproducir Canción Seleccionada");
        btnReproducir.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                reproducirCancion();
            }
        });
        tbMusica.add(btnReproducir);

        nodoRaiz = new DefaultMutableTreeNode("Mi Musiteca");
        arbol = new JTree(new DefaultTreeModel(nodoRaiz));
        JScrollPane spArbol = new JScrollPane(arbol);

        arbol.addTreeSelectionListener(new TreeSelectionListener() {
            @Override
            public void valueChanged(TreeSelectionEvent e) {
                actualizarPanelDerecho();
            }
        });

        lblImagenArtista = new JLabel();
        lblImagenArtista.setHorizontalAlignment(JLabel.CENTER);
        lblImagenArtista.addMouseWheelListener(new MouseWheelListener() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                if (e.getWheelRotation() < 0) {
                    escala *= 1.1;
                } else {
                    escala /= 1.1;
                }
                actualizarPanelDerecho();
            }
        });

        JScrollPane spImagen = new JScrollPane(lblImagenArtista);
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, spArbol, spImagen);
        splitPane.setDividerLocation(250);

        getContentPane().add(tbMusica, BorderLayout.NORTH);
        getContentPane().add(splitPane, BorderLayout.CENTER);

        // Centrar la ventana
        setLocationRelativeTo(null);
        
        cargarDatosMusica();
    }

    private void cargarDatosMusica() {
        nodoRaiz.removeAllChildren();
        MusicaServicio.cargarDatos(); // Llama a la clase directamente
        MusicaServicio.mostrar(nodoRaiz);
        ((DefaultTreeModel) arbol.getModel()).reload();
    }

    private Object getObjetoSeleccionado() {
        DefaultMutableTreeNode nodoSeleccionado = (DefaultMutableTreeNode) arbol.getLastSelectedPathComponent();
        if (nodoSeleccionado == null) {
            return null;
        }
        return nodoSeleccionado.getUserObject(); 
    }

    private void actualizarPanelDerecho() {
        Object seleccion = getObjetoSeleccionado();

        // Usa "instanceof" para saber si el objeto es un Artista
        if (seleccion instanceof Artista) {
            Artista artista = (Artista) seleccion;
            MusicaServicio.mostrarImagen(lblImagenArtista, artista.getNombre(), escala);
        } else {
            lblImagenArtista.setIcon(null);
            lblImagenArtista.setText("");
        }
    }

    private void reproducirCancion() {
        Object seleccion = getObjetoSeleccionado();

        // Usa "instanceof" para saber si el objeto es una Cancion
        if (seleccion instanceof Cancion) {
            Cancion cancion = (Cancion) seleccion;
            MusicaServicio.reproducir(cancion.getTitulo());
        } else {
             JOptionPane.showMessageDialog(this, "Por favor, selecciona una CANCIÓN para reproducir.");
        }
    }
}