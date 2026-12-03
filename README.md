# Lector de noticias de Fórmula 1

Aplicación de escritorio en Java y Swing que descarga el feed RSS de Fórmula 1 de BBC Sport, lo guarda en caché local y muestra las noticias ordenadas por fecha.

Práctica de clase de 2.º de DAM (Acceso a Datos), pensada para aprender arquitectura en capas con MVC.

## Funcionalidades

- Descarga del feed XML mediante `java.net.http.HttpClient`.
- Guardado del último XML válido en disco (`cache/feed_f1.xml`).
- Parseo del XML con DOM y conversión de fechas a `ZonedDateTime`.
- Noticias ordenadas de la más reciente a la más antigua.
- Si la red falla y existe caché, se muestran los datos guardados con un aviso.
- Si la red falla y no hay caché, se muestra un mensaje de error.
- La descarga se ejecuta en segundo plano con `SwingWorker`, así la ventana no se congela.
- Botón para abrir cada noticia completa en el navegador.

## Requisitos

- JDK 11 o superior (`java.net.http` y `Files.readString` requieren Java 11; `Stream.toList()` requiere Java 16).
- NetBeans IDE (proyecto Ant o Maven, según se haya creado).
- Conexión a internet para la primera descarga.

## Ejecución

1. Abre el proyecto en NetBeans.
2. Pulsa **Run** (`F6`).
3. La caché se crea automáticamente en la carpeta `cache/` del proyecto.

Para probar el modo sin conexión, desactiva la red, ejecuta la aplicación y comprueba que aparecen los datos de la caché con el aviso correspondiente.

## Arquitectura

El proyecto sigue un patrón MVC con separación en capas. Las dependencias apuntan hacia interfaces, y solo `Main` conoce las implementaciones concretas.

```
es.tuapellido.lectorf1
├── Main.java               Punto de composición: crea y conecta las piezas
├── modelo/                 Lógica de negocio y datos
│   ├── Noticia             Record con los datos de una noticia
│   ├── ResultadoCarga      Resultado que recibe la vista (noticias, origen, error)
│   └── NoticiasService     Descarga, caché y fallback
├── red/                    Acceso HTTP
│   ├── ClienteHttp         Interfaz
│   └── ClienteHttpJava     Implementación con HttpClient
├── almacenamiento/         Persistencia en disco
│   ├── AlmacenCache        Interfaz
│   ├── CacheEnDisco        Implementación con Files
│   └── CacheVaciaException Aviso de "no hay caché"
├── parseo/                 Lectura del XML
│   ├── ParserNoticias      Interfaz
│   ├── ParserRss           Implementación con DOM
│   └── FeedInvalidoException
├── controlador/            Intermediario entre vista y modelo
│   ├── NoticiasController  Lanza la carga en SwingWorker
│   └── VistaNoticias       Interfaz que implementa la vista
└── vista/                  Solo Swing
    └── VentanaPrincipal    Ventana, tarjetas y barra de estado
```

### Flujo de una carga

1. La vista pulsa **Actualizar** y llama al controlador.
2. El controlador ejecuta `NoticiasService.cargar()` en un `SwingWorker`.
3. El servicio descarga el feed, lo parsea y, si es válido, lo guarda en caché.
4. Si algo falla, intenta leer la última caché.
5. El resultado vuelve al hilo de Swing y la vista lo muestra.

### Decisiones de diseño

- **El parseo se hace antes de guardar**: un XML roto no sobrescribe una caché válida.
- **Excepciones comprobadas**: `CacheVaciaException` y `FeedInvalidoException` obligan a tratar cada caso.
- **La vista no conoce la red, el disco ni el XML**: solo recibe datos ya preparados.

## Estructura del repositorio

```
LectorNoticiasF1/
├── src/es/tuapellido/lectorf1/   Código fuente
├── cache/                        Caché generada en ejecución (no se versiona)
├── nbproject/                    Configuración de NetBeans
└── README.md
```

Añade `cache/` a `.gitignore`.

## Autor

Proyecto de práctica de clase. Autor: Lucas Vincent José Piacentini.
