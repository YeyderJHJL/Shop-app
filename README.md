# Shop-app 🛒🍕

Una aplicación móvil premium de comercio electrónico (E-commerce) enfocada en la venta de alimentos frescos y bebidas. Diseñada bajo un enfoque de desarrollo ágil y premium utilizando tecnologías modernas de Android.

---

## 🚀 Características Clave

### 📶 Arquitectura Offline-First
- **Persistencia Local (Room)**: Almacenamiento local estructurado para usuarios, productos y carritos de compra, permitiendo un funcionamiento fluido sin conexión a Internet.
- **Sincronización Bidireccional**: Envío automático de registros/compras locales al servidor y descarga en segundo plano del catálogo remoto de alimentos desde la API REST.

### 🍱 Catálogo de Productos y Ofertas Dinámicas
- **Sincronización Automática**: El catálogo local se actualiza automáticamente consumiendo endpoints remotos, reemplazando datos de prueba por productos reales.
- **Visualización Premium**: Integración con **Coil** para la carga asíncrona de imágenes de alta resolución mediante URLs remotas de Unsplash con fallbacks redondeados.
- **Stock Reactivo**: El stock disponible de cada producto disminuye en tiempo real a medida que se agregan artículos al carrito de compras.

### 💳 Formulario de Pago y Métodos Dinámicos
- **Validaciones de Seguridad**:
  - Filtro y comprobación estricta de **Direcciones de Envío** válidas (evita spams de puros símbolos como `"//////"`).
  - Entrada restrictiva de **Teléfonos de Contacto** (solo admite exactamente 9 dígitos numéricos).
  - Filtro en tiempo real para el **Nombre del Titular** de la tarjeta (solo letras y espacios, longitud mínima de 3 letras).
- **Sub-formulario de Tarjeta de Crédito**: Entrada interactiva con validación de máscara de expiración (`MM/YY`) y códigos de seguridad (`CVV`).
- **Pago Contra Entrega**: Flujo rápido e intuitivo para pagos en efectivo a la entrega.
- **Pago Efectivo**: Generación dinámica de códigos de pago de 6 dígitos (Código CIP) con instrucciones guiadas para billeteras digitales (Yape, Plin, etc.).

---

## 🛠️ Stack Tecnológico

- **Lenguaje**: Kotlin 1.9+
- **IU**: Jetpack Compose (Declarativa & Moderna)
- **Base de Datos**: Room (SQLite ORM)
- **Redes**: Retrofit 2 & OkHttpClient (Con soporte extendido de 60s para *Cold Starts* en planes gratuitos como Render)
- **Inyección de Dependencias**: Contenedores manuales y factorías personalizadas (`AppContainer` / `ViewModelFactory`)
- **Carga de Imágenes**: Coil Compose

---

## ⚙️ Cómo Ejecutar el Proyecto

1. **Clonar el Repositorio** y abrir la carpeta raíz en **Android Studio**.
2. Asegurar que las dependencias de Gradle estén resueltas.
3. Compilar el proyecto ejecutando la siguiente tarea en la terminal:
   ```powershell
   ./gradlew assembleDebug
   ```
4. Conectar un emulador o dispositivo Android real y presionar **Run**.
