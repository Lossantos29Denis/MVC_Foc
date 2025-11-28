# 🔥 Proyecto Fuego - Arquitectura MVC

Implementación del efecto de fuego procedural en Java usando arquitectura Modelo-Vista-Controlador.  

---

## 📁 Estructura del Proyecto

```
MVC_Foc6/
├── src/
│   └── fuego/
│       ├── Main.java                # Punto de entrada de la aplicación
│       ├── model/
│       │   └── FireModel.java       # MODELO: Lógica de simulación del fuego
│       ├── view/
│       │   └── FirePanel.java       # VISTA: Renderizado Swing con fondo
│       ├── controller/
│       │   └── FireController.java  # CONTROLADOR: Loop de animación
│       └── config/
│           └── FireConfig.java      # Configuración (posición, tamaño, FPS)
├── image/
│   └── chimenea.png                 # Imagen de fondo (opcional)
└── README.md
```

---

## 🔥 Algoritmo del Fuego

### Arquitectura MVC

#### **Modelo (`FireModel`)**
Contiene toda la lógica del efecto de fuego:
- **Buffers de efecto**: Arrays de índices de paleta (0-111) con altura extendida (+5) para convección
- **Generación de chispas**: Valores aleatorios en las 2 filas inferiores (máximo o cero)
- **Propagación de calor**: Media aritmética de 5 vecinos (arriba, abajo, izquierda, derecha, centro)
- **Buffer de enfriamiento**: Array aleatorio suavizado que resta calor con scroll vertical
- **Convección**: Las llamas ascienden (scroll hacia arriba del buffer)
- **Paleta de 112 colores**: Negro → Rojo → Naranja → Amarillo → Blanco con transparencia gradual

#### **Vista (`FirePanel`)**
JPanel que renderiza el efecto:
- Carga y dibuja imagen de fondo opcional
- Posiciona el fuego en coordenadas configurables desde la esquina inferior izquierda
- Convierte buffer de imagen del modelo a BufferedImage
- Fondo transparente para ver la imagen debajo

#### **Controlador (`FireController`)**
Gestiona el ciclo de animación:
- Usa `javax.swing.Timer` para mantener FPS constantes
- Llama a `model.step()` (calcular siguiente frame)
- Llama a `view.repaint()` (renderizar en pantalla)

---

## 🎨 Las 3 Fases del Algoritmo

### 1. **Generación de Chispas**
En las **2 filas inferiores** del buffer:
```java
// 80% máximo (111), 20% apagado (0)
p = random.nextInt(5) == 0 ? 0 : palette.length - 1;
// Se agrupan en clusters de 1-5 píxeles
```

### 2. **Propagación de Calor**
Para cada píxel (excepto primera y última fila):
```java
// Media aritmética de 5 vecinos
p = (buffer[i] + buffer[i+1] + buffer[i-1] + 
     buffer[i+width] + buffer[i-width]) / 5;

// Enfriamiento con buffer aleatorio (scroll)
p -= coolingBuffer[i + offset];
if (p < 0) p = 0;

// Convección: scroll hacia arriba (fuego asciende)
buffer[i - width] = p;
```

### 3. **Mapeo a Color**
Cada índice de paleta se convierte a color ARGB:
```
Paleta[0-15]:   Negro → Rojo oscuro (alpha 0-240, transparencia gradual)
Paleta[16-47]:  Rojo → Naranja (alpha 255)
Paleta[48-79]:  Amarillo → Blanco (alpha 255)
Paleta[80-111]: Blanco puro (alpha 255)
```

---

## 🚀 Compilar y Ejecutar

### Desde PowerShell:

```powershell
# Situarse en la carpeta del proyecto
cd "C:\Users\Denis\Documents\DAM-2n-Any\Serveis i Procesos\MVC_Foc6"

# Compilar todos los archivos organizados
javac -d out -sourcepath src src/fuego/Main.java src/fuego/*/*.java

# Ejecutar
java -cp out fuego.Main
```

### Desde VS Code:

1. Abrir `src/fuego/Main.java`
2. Click derecho → **"Run Java"**
3. O presionar `F5` para debug

---

## ⚙️ Configuración

Edita la sección de configuración en `Main.java` (líneas 14-30):

```java
FireConfig config = new FireConfig();

// Posición del fuego (desde esquina inferior izquierda)
config.setFireX(367);           // Posición X horizontal
config.setFireY(265);           // Posición Y desde abajo

// Tamaño del fuego
config.setFireWidth(620);       // Ancho en píxeles
config.setFireHeight(600);      // Alto en píxeles

// Frames por segundo
config.setFps(60);

// Imagen de fondo (dejar null o "" para sin fondo)
config.setBackgroundImagePath("image/chimenea.png");
```

### Notas de Configuración:
- **fireX, fireY**: Coordenadas desde la esquina **inferior izquierda**
- **Imagen de fondo**: Formatos soportados: PNG, JPG, JPEG
- **Sin fondo**: Dejar `backgroundImagePath` vacío para pantalla negra
- **FPS**: 60 recomendado, reducir si hay lag (30-40)

---

## 🎯 Características
 
✅ **Arquitectura MVC**: Código organizado y mantenible  
✅ **Transparencia**: Fondo del fuego transparente (alpha gradual)  
✅ **Imagen de fondo**: Soporte para PNG/JPG configurable  
✅ **Posicionamiento flexible**: Coloca el fuego donde quieras  
✅ **Buffer de enfriamiento**: Variación natural en las llamas  
✅ **Paleta de 112 colores**: Transiciones suaves negro→rojo→amarillo→blanco  
✅ **60 FPS**: Animación fluida con javax.swing.Timer  

---

## 📝 Detalles Técnicos

### Buffer de Efecto
- **Tamaño**: `width × (height + 5)` - las 5 filas extra permiten la convección
- **Valores**: Índices de paleta (0-111), no temperaturas
- **Doble buffer**: `effectBuffer` y `effectBufferCopy` para evitar interferencias

### Buffer de Enfriamiento
- **Generación**: Valores aleatorios (1/8 probabilidad de 50-100, resto 0)
- **Suavizado**: 20 pasadas de media aritmética de 5 vecinos
- **Scroll**: Se desplaza verticalmente cada frame (`offset += width`)
- **Duplicado**: Buffer doble para hacer scroll cíclico sin copias

### Paleta con Transparencia
```java
// Primeros 16 colores: transparencia gradual
for (i = 0; i < 16; i++)
    palette[i] = RGB(16*i, 0, 0, 16*i);  // Alpha: 0→240

// Resto: alpha completo (255)
```

### Convección (Fuego Ascendente)
```java
// En lugar de copiar todo el buffer hacia arriba:
effectBuffer[i - width] = p;  // Escribe una fila arriba
```

---

## 🐛 Solución de Problemas

### El fuego no aparece
- Verifica que la ruta de la imagen sea correcta
- Asegúrate de que `fireX` y `fireY` estén dentro de la pantalla
- Revisa que `fireWidth` y `fireHeight` sean > 0

### El fuego tiene fondo negro
- Verifica que la paleta tenga transparencia en los primeros 16 colores
- Asegura que `FirePanel` tenga `setOpaque(false)`

### Errores de compilación
```powershell
# Limpiar y recompilar
Remove-Item -Recurse -Force out
javac -d out -sourcepath src src/fuego/Main.java src/fuego/*/*.java
```

### Performance bajo
- Reduce el FPS: `config.setFps(30);`
- Reduce el tamaño: `config.setFireWidth(400); config.setFireHeight(300);`

---

## 📄 Licencia

Proyecto educativo para el curso DAM 2º Año - Servicios y Procesos.

---

**Última actualización**: 26 de noviembre de 2025

## 🎨 Personalización

### Cambiar intensidad del fuego:
- Modifica probabilidades en `FireModel.step()` (línea de `random.nextInt(5)`)

### Ajustar enfriamiento:
- Cambia los parámetros `-1.8` y `/5.98569` en la fórmula de propagación

### Crear paleta custom:
```java
List<ColorTarget> miPaleta = new ArrayList<>();
miPaleta.add(new ColorTarget(0, pack(0, 0, 50)));      // Azul oscuro
miPaleta.add(new ColorTarget(512, pack(100, 100, 255))); // Azul claro
miPaleta.add(new ColorTarget(1023, pack(255, 255, 255))); // Blanco
```

## 📝 Notas Técnicas

- Usa array 1D para representar matriz 2D (mejor performance)
- Buffer de enfriamiento con scroll circular para variación temporal
- Filas extras en buffer para mejor convección visual
- Interpolación lineal ARGB para transiciones suaves
- Timer Swing en lugar de Thread.sleep para animación fluida

## 🔧 Requisitos

- Java 8 o superior
- Ninguna dependencia externa (solo bibliotecas estándar de Java)
