package fuego.controller;

import fuego.model.FireModel;
import fuego.view.FirePanel;
import javax.swing.Timer;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Controlador del fuego (MVC) - Gestiona el loop de animación
 * Utiliza javax.swing.Timer para ejecutar step() y repaint() periódicamente
 */
public class FireController {
    private final FireModel model;
    private final FirePanel view;
    private final Timer timer;

    /**
     * Constructor del controlador
     * @param model Modelo del fuego
     * @param view Vista del fuego
     * @param fps Frames por segundo deseados
     */
    public FireController(FireModel model, FirePanel view, int fps) {
        this.model = model;
        this.view = view;
        
        // Calcular delay en milisegundos
        int delay = Math.max(1, 1000 / Math.max(1, fps));
        
        // Timer que ejecuta el loop de animación
        this.timer = new Timer(delay, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                model.step(); // Actualizar simulación
                view.repaint(); // Repintar vista
            }
        });
    }

    /**
     * Inicia la animación
     */
    public void start() {
        timer.start();
    }

    /**
     * Detiene la animación
     */
    public void stop() {
        timer.stop();
    }
}
