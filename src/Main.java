
import almacenamiento.AlmacenCache;
import almacenamiento.CacheEnDisco;
import controller.NoticiasController;
import java.nio.file.Path;
import javax.swing.SwingUtilities;
import model.NoticiasService;
import parser.ParserNoticias;
import parser.ParserRSS;
import red.ClienteHttp;
import red.ClienteHttpJava;
import vista.VentanaPrincipal;

public class Main {

    private static final String URL_FEED = "https://feeds.bbci.co.uk/sport/formula1/rss.xml";

    private static final Path FICHERO_CACHE = Path.of("cache", "feed_f1.xml");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::iniciarAplicacion);
    }

    private static void iniciarAplicacion() {
        ClienteHttp cliente = new ClienteHttpJava();
        AlmacenCache cache = new CacheEnDisco(FICHERO_CACHE);
        ParserNoticias parser = new ParserRSS();
        NoticiasService servicio = new NoticiasService(cliente, cache, parser, URL_FEED);
        VentanaPrincipal ventana = new VentanaPrincipal();
        NoticiasController controlador = new NoticiasController(servicio, ventana);
        ventana.setAlActualizar(controlador::cargarNoticias);
        ventana.setVisible(true);
        controlador.cargarNoticias();
    }
}
