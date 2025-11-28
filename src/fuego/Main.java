package fuego;

import fuego.model.FireModel;
import fuego.view.FirePanel;
import fuego.controller.FireController;
import fuego.config.FireConfig;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Clase principal - Punto de entrada de la aplicación
 * Configura el MVC y lanza la ventana del efecto de fuego
 */
public class Main {

    public static void main(String[] args) {
        // ============================================
        // CONFIGURACIÓN DEL FUEGO - MODIFICAR AQUÍ
        // ============================================
        FireConfig config = new FireConfig();
        
        // Posición del fuego (desde esquina inferior izquierda)
        config.setFireX(367);           // Posición X (horizontal) - ajustado para chimenea
        config.setFireY(265);           // Posición Y desde abajo - dentro de la chimenea
        
        // Tamaño del fuego - Ajustado al tamaño de la chimenea
        config.setFireWidth(620);       // Ancho del fuego 
        config.setFireHeight(600);      // Alto del fuego - llamas altas
        
        // FPS del efecto
        config.setFps(60);
        
        // Ruta de la imagen de fondo (opcional, dejar vacío o null para fondo transparente)
        config.setBackgroundImagePath("image/chimenea.png");
        
        // ============================================
        // FIN DE CONFIGURACIÓN
        // ============================================

        // Crear componentes MVC
        SwingUtilities.invokeLater(() -> {
            // Obtener tamaño de pantalla
            java.awt.Toolkit toolkit = java.awt.Toolkit.getDefaultToolkit();
            java.awt.Dimension screenSize = toolkit.getScreenSize();
            
            // MODELO: Lógica del fuego con el tamaño configurado (algoritmo de Luis)
            FireModel model = new FireModel(config.getFireWidth(), config.getFireHeight());
            
            // VISTA: Panel de renderizado con imagen de fondo
            FirePanel panel = new FirePanel(model, config);
            panel.setPreferredSize(screenSize);

            // Frame principal en pantalla completa
            JFrame frame = new JFrame("Proyecto Fuego - Arquitectura MVC");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setUndecorated(true);
            frame.getContentPane().add(panel);
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            frame.setVisible(true);

            // CONTROLADOR: Loop de animación
            FireController controller = new FireController(model, panel, config.getFps());
            controller.start();
        });
    }
}
