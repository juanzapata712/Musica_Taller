package app; 

// Imports
import java.awt.BorderLayout;
import java.awt.Component; 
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
import javax.swing.plaf.multi.MultiScrollBarUI;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.DefaultTreeCellRenderer;


import entidades.Artista; 
import entidades.Cancion;  
import servicios.ArtistaServicio;
import servicios.MusicaServicio; 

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
        
        try {
            btnReproducir.setIcon(new ImageIcon(getClass().getResource("/iconos/Himno.png")));
        } catch (Exception e) {
            btnReproducir.setText("Reproducir");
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
        
        // Le dice al árbol que use nuestra clase  para dibujarse
        arbol.setCellRenderer(new MiRenderizadorArbol());
        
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

        setLocationRelativeTo(null);
        
        cargarDatosMusica();
    }
    
    private void cargarDatosMusica() {
        nodoRaiz.removeAllChildren();
        MusicaServicio.cargarDatos(); // Llama al servicio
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
        DefaultMutableTreeNode nodoSeleccionado = (DefaultMutableTreeNode) arbol.getLastSelectedPathComponent();

        if (nodoSeleccionado == null) {

            lblImagenArtista.setIcon(null);
            lblImagenArtista.setText("");
            return;
        }

        Object seleccion = nodoSeleccionado.getUserObject();

        if (seleccion instanceof Artista) {
            Artista artista = (Artista) seleccion;
            MusicaServicio.mostrarImagen(lblImagenArtista, artista.getNombre(), escala);
            
        } else if (seleccion instanceof Cancion) {
            DefaultMutableTreeNode nodoPadre = (DefaultMutableTreeNode) nodoSeleccionado.getParent();
            
            Artista artista = (Artista) nodoPadre.getUserObject();
            MusicaServicio.mostrarImagen(lblImagenArtista, artista.getNombre(), escala);
            
        } else {
            lblImagenArtista.setIcon(null);
            lblImagenArtista.setText("");
        }
    }
    private void reproducirCancion() {
        Object seleccion = getObjetoSeleccionado();

        if (seleccion instanceof Cancion) { 
            Cancion cancion = (Cancion) seleccion;
            MusicaServicio.reproducir(cancion.getTitulo());
        } else {
             JOptionPane.showMessageDialog(this, "Por favor, selecciona una CANCIÓN para reproducir.");
        }
    }


    
    class MiRenderizadorArbol extends DefaultTreeCellRenderer {
        
        @Override
        public Component getTreeCellRendererComponent(JTree tree, Object value,
                                                      boolean sel, boolean expanded,
                                                      boolean leaf, int row, boolean hasFocus) {
            
            super.getTreeCellRendererComponent(tree, value, sel, expanded, leaf, row, hasFocus);

            if (value instanceof DefaultMutableTreeNode) {
                Object obj = ((DefaultMutableTreeNode) value).getUserObject();

                if (obj instanceof Artista) {
                    setText(((Artista) obj).getNombre());
                } 
                else if (obj instanceof Cancion) {
                    setText(((Cancion) obj).getTitulo()); 
                }
            }
            
            return this;
        }
    }
}