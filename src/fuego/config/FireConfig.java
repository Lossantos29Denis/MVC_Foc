package fuego.config;

/**
 * Configuración del efecto de fuego
 * Permite ajustar posición, tamaño y parámetros del fuego
 */
public class FireConfig {
    // Posición del fuego (esquina inferior izquierda)
    private int fireX = 0;
    private int fireY = 0;
    
    // Dimensiones del fuego
    private int fireWidth = 800;
    private int fireHeight = 400;
    
    // Parámetros del efecto
    private int fps = 60;
    
    // Imagen de fondo
    private String backgroundImagePath = "src/fuego/image/chimenea.png";
    
    public FireConfig() {
    }
    
    // Getters y Setters
    public int getFireX() {
        return fireX;
    }
    
    public void setFireX(int fireX) {
        this.fireX = fireX;
    }
    
    public int getFireY() {
        return fireY;
    }
    
    public void setFireY(int fireY) {
        this.fireY = fireY;
    }
    
    public int getFireWidth() {
        return fireWidth;
    }
    
    public void setFireWidth(int fireWidth) {
        this.fireWidth = fireWidth;
    }
    
    public int getFireHeight() {
        return fireHeight;
    }
    
    public void setFireHeight(int fireHeight) {
        this.fireHeight = fireHeight;
    }
    
    public int getFps() {
        return fps;
    }
    
    public void setFps(int fps) {
        this.fps = fps;
    }
    
    public String getBackgroundImagePath() {
        return backgroundImagePath;
    }
    
    public void setBackgroundImagePath(String backgroundImagePath) {
        this.backgroundImagePath = backgroundImagePath;
    }
}
