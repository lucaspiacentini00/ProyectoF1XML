# Lector de noticias de Fórmula 1

Aplicación de escritorio en Java y Swing que descarga el feed RSS de Fórmula 1 de BBC Sport, lo guarda en caché local y muestra las noticias ordenadas por fecha.

Tarea "Creación de una APP que lee info de Internet en XML".

## Funcionalidades

- Descarga del feed XML mediante `java.net.http.HttpClient`.
- Guardado del último XML válido en disco (`cache/feed_f1.xml`).
- Parseo del XML con DOM y conversión de fechas a `ZonedDateTime`.
- Noticias ordenadas de la más reciente a la más antigua.
- Si la red falla y existe caché, se muestran los datos guardados con un aviso.
- Si la red falla y no hay caché, se muestra un mensaje de error.
- La descarga se ejecuta en segundo plano con `SwingWorker`, evitando que se congele la app.
- Botón para leer cada noticia en el navegador.

## Ejecución

1. Abrir el .jar
2. Creación automática de la caché en la carpeta `cache/` del proyecto.
3. Visualización del feed con botones para abrir las URLs.

## Modo sin conexión
- Con la red desactivada: ejecutar la aplicación y comprobar que aparecen los datos de la caché con el aviso correspondiente.

## Arquitectura

El proyecto sigue un patrón MVC con separación en capas: las dependencias apuntan hacia interfaces, y solo el `Main` conoce las implementaciones.

```
├── Main.java               Punto de composición: crea y conecta las piezas
├── model/                 Lógica de negocio y datos
│   ├── Noticia             Record con los datos de una noticia
│   ├── ResultadoCarga      Resultado que recibe la vista (noticias, origen, error)
│   └── NoticiasService     Descarga, caché y fallback
├── red/                    Acceso al HTTP
│   ├── ClienteHttp         Interfaz
│   └── ClienteHttpJava     Implementación con HttpClient
├── almacenamiento/         Persistencia en disco
│   ├── AlmacenCache        Interfaz
│   ├── CacheEnDisco        Implementación con Files
│   └── CacheVaciaException Excepción para avisar en caso de que no haya caché
├── parser/                 Lectura del XML
│   ├── ParserNoticias      Interfaz
│   ├── ParserRSS           Implementación con DOM
│   └── FeedInvalidoException  Excepción para avisar en caso de feed inválido
├── controller/            Controlador
│   ├── NoticiasController  Lanza la carga en SwingWorker
│   └── VistaNoticias       Interfaz que implementa la vista
└── vista/                  Solo Swing
    └── VentanaPrincipal    Ventana, tarjetas y barra de estado
```

### Flujo de una carga del feed

1. La vista pulsa **Actualizar** y llama al controlador.
2. El controlador ejecuta `NoticiasService.cargar()` en un `SwingWorker`.
3. El servicio descarga el feed, lo parsea y, si es válido, lo guarda en caché.
4. Si algo falla, intenta leer la última caché.
5. El resultado vuelve al hilo de Swing y la vista lo muestra.