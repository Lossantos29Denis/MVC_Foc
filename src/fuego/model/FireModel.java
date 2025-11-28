package fuego.model;

import java.util.Random;

public class FireModel {
    private final int mAncho;
    private final int mAlto;
    private final int mAltoBufferEfecto;
    private final int mTamanio;
    private final int mTamanioBufferEfecto;

    private final int[] mBufferEfecto;
    private final int[] mCopiaBufferEfecto;
    private final int[] mBufferImagen;
    private final int[] mBufferEnfriamiento;
    private int mOffsetBufferEnfriamiento;

    private final int[] mPaleta;
    private final Random mRandom;

    /**
     * Constructor del modelo de fuego
     * @param ancho Ancho del efecto en píxeles
     * @param alto Alto del efecto en píxeles
     */
    public FireModel(int ancho, int alto) {
        mRandom = new Random();
        mAncho = ancho;
        mAlto = alto;
        mAltoBufferEfecto = alto + 5;
        mTamanio = ancho * alto;
        mTamanioBufferEfecto = ancho * mAltoBufferEfecto;
        mBufferEfecto = new int[mTamanioBufferEfecto];
        mCopiaBufferEfecto = new int[mTamanioBufferEfecto];
        mBufferImagen = new int[mTamanio];
        mBufferEnfriamiento = new int[2 * mTamanioBufferEfecto];

        // Generación de buffer de enfriamiento
        for (int i = 0; i < mTamanioBufferEfecto; i++) {
            mBufferEnfriamiento[i] = mRandom.nextInt(8) == 0 ? 50 + mRandom.nextInt(50) : 0;
            mBufferEnfriamiento[i + mTamanioBufferEfecto] = mBufferEnfriamiento[i];
        }
        suavizado(mBufferEnfriamiento, mAncho, 20);

        mOffsetBufferEnfriamiento = 0;

        // Generación de paleta de colores (112 colores) con transparencia
        mPaleta = new int[112];
        int i;
        // Negro a rojo (con transparencia gradual en los primeros 16 colores)
        for (i = 0; i < 16; i++)
            mPaleta[i] = RGB(16 * i, 0, 0, 16 * i); // Alpha de 0 a 240
        // Rojo a amarillo (pasando por naranja) - alpha completo
        for (i = 0; i < 32; i++)
            mPaleta[i + 16] = RGB(255, 8 * i, 0, 255);
        // Amarillo a blanco - alpha completo
        for (i = 0; i < 32; i++)
            mPaleta[i + 48] = RGB(255, 255, 8 * i, 255);
        // Resto de blanco - alpha completo
        i = 32 + 48;
        while (i < mPaleta.length)
            mPaleta[i++] = RGB(255, 255, 255, 255);
    }

    /**
     * Empaqueta componentes RGBA en un entero de 32 bits
     */
    private int RGB(int r, int g, int b, int a) {
        return ((a & 0xFF) << 24) | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
    }

    /**
     * Suavizado por media aritmética
     * @param buffer Buffer a suavizar
     * @param ancho Ancho del efecto
     * @param pasadas Cantidad de pasadas del suavizado
     */
    private void suavizado(int[] buffer, int ancho, int pasadas) {
        int[] copiaBuffer = new int[buffer.length];
        int[] delta = {0, -1, 1, -ancho, ancho};
        
        while (pasadas > 0) {
            System.arraycopy(buffer, 0, copiaBuffer, 0, buffer.length);
            for (int i = 0; i < buffer.length; i++) {
                int cnt = 0;
                int sum = 0;
                for (int j = 0; j < delta.length; j++)
                    if ((i + delta[j] >= 0) && (i + delta[j] < buffer.length)) {
                        sum += copiaBuffer[i + delta[j]];
                        cnt++;
                    }
                buffer[i] = sum / cnt;
            }
            pasadas--;
        }
    }

    /**
     * Generador de textura (step del algoritmo)
     * @return Buffer de imagen con colores ARGB
     */
    public int[] generarTextura() {
        int p;

        // Generación de fuego: rellenamos las dos líneas de abajo del buffer de efecto
        int i = mTamanioBufferEfecto - 2 * mAncho;
        while (i < mTamanioBufferEfecto) {
            p = mRandom.nextInt(5) == 0 ? 0 : mPaleta.length - 1;
            int rep = mRandom.nextInt(5) + 1;
            while ((i < mTamanioBufferEfecto) && (rep > 0)) {
                mCopiaBufferEfecto[i] = p;
                rep--;
                i++;
            }
        }

        // Propagación de calor, enfriamiento y convección
        for (i = mAncho; i < mTamanioBufferEfecto - mAncho; i++) {
            // Smooth (suavizado): media aritmética del píxel y sus vecinos
            p = (mCopiaBufferEfecto[i] + 
                 mCopiaBufferEfecto[i + 1] + 
                 mCopiaBufferEfecto[i - 1] + 
                 mCopiaBufferEfecto[i + mAncho] + 
                 mCopiaBufferEfecto[i - mAncho]) / 5;
            
            // Enfriamiento
            p -= mBufferEnfriamiento[i + mOffsetBufferEnfriamiento];
            if (p < 0)
                p = 0;
            
            // Convección: scroll hacia arriba (fuego ascendente)
            mBufferEfecto[i - mAncho] = p;
            
            // Buffer de imagen (solo la parte visible)
            if (i < mTamanio + mAncho)
                mBufferImagen[i - mAncho] = mPaleta[p];
        }
        
        // Scroll del buffer de enfriamiento (1 línea por ciclo)
        mOffsetBufferEnfriamiento += mAncho;
        mOffsetBufferEnfriamiento %= mTamanioBufferEfecto;
        
        // Guardar buffer de fuego en copia para el siguiente ciclo
        System.arraycopy(mBufferEfecto, 0, mCopiaBufferEfecto, 0, mTamanioBufferEfecto);
        
        return mBufferImagen;
    }

    /**
     * Método de conveniencia para MVC (llama a generarTextura)
     */
    public void step() {
        generarTextura();
    }

    /**
     * Obtener buffer de imagen
     */
    public int[] getImageBuffer() {
        return mBufferImagen;
    }

    /**
     * Obtener ancho del efecto
     */
    public int getWidth() {
        return mAncho;
    }

    /**
     * Obtener alto del efecto
     */
    public int getHeight() {
        return mAlto;
    }
}
