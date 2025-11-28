package fuego.view;

import fuego.model.FireModel;
import fuego.config.FireConfig;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

/**
 * Vista del fuego (MVC) - JPanel que renderiza la imagen de fondo y el efecto de fuego
 */
public class FirePanel extends JPanel {
    private final FireModel model;
    private final FireConfig config;
    private final BufferedImage fireImage;
    private BufferedImage backgroundImage;

    /**
     * Constructor del panel de visualización
     * @param model Modelo de fuego a visualizar
     * @param config Configuración del fuego (posición, tamaño, imagen)
     */
    public FirePanel(FireModel model, FireConfig config) {
        this.model = model;
        this.config = config;
        this.fireImage = new BufferedImage(model.getWidth(), model.getHeight(), BufferedImage.TYPE_INT_ARGB);
        
        // Hacer el panel transparente si no hay imagen de fondo
        setOpaque(false);
        
        // Cargar imagen de fondo
        loadBackgroundImage(config.getBackgroundImagePath());
    }
    
    /**
     * Carga la imagen de fondo desde el path especificado
     */
    private void loadBackgroundImage(String path) {
        if (path == null || path.isEmpty()) {
            System.out.println("Sin imagen de fondo - usando fondo transparente");
            return;
        }
        
        try {
            File imageFile = new File(path);
            if (imageFile.exists()) {
                backgroundImage = ImageIO.read(imageFile);
                System.out.println("Imagen cargada: " + path);
            } else {
                System.err.println("No se encontró la imagen: " + path);
            }
        } catch (IOException e) {
            System.err.println("Error al cargar imagen: " + e.getMessage());
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        // 1. Dibujar imagen de fondo si existe
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), null);
        }
        
        // 2. Dibujar efecto de fuego en la posición configurada
        int[] buffer = model.getImageBuffer();
        if (buffer != null) {
            // Volcar buffer a BufferedImage
            fireImage.setRGB(0, 0, model.getWidth(), model.getHeight(), buffer, 0, model.getWidth());
            
            // Calcular posición Y (desde abajo hacia arriba)
            int screenHeight = getHeight();
            int fireY = screenHeight - config.getFireHeight() - config.getFireY();
            
            // Dibujar fuego en la posición configurada
            g.drawImage(fireImage, 
                       config.getFireX(), fireY, 
                       config.getFireWidth(), config.getFireHeight(), 
                       null);
        }
    }
}
