package model;

import almacenamiento.AlmacenCache;
import almacenamiento.EmptyCacheException;
import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import parser.FeedInvalidoException;
import parser.ParserNoticias;
import red.ClienteHttp;

public class NoticiasService {

    private final ClienteHttp cliente;
    private final AlmacenCache cache;
    private final ParserNoticias parser;
    private final String urlFeed;

    public NoticiasService(ClienteHttp cliente, AlmacenCache cache,
                           ParserNoticias parser, String urlFeed) {
        this.cliente = cliente;
        this.cache = cache;
        this.parser = parser;
        this.urlFeed = urlFeed;
    }

    public ResultadoCarga cargar() {
        try {
            String xml = cliente.descargar(urlFeed);
            List<Noticia> noticias = parser.parsear(xml);
            guardarEnCache(xml);
            return ResultadoCarga.enDirecto(ordenar(noticias));
        } catch (IOException | FeedInvalidoException e) {
            return usarCache("No se pudo descargar el feed: " + e.getMessage());
        }
    }

    private void guardarEnCache(String xml) {
        try {
            cache.guardar(xml);
        } catch (IOException e) {
            System.err.println("No se pudo guardar la caché: " + e.getMessage());
        }
    }

    private ResultadoCarga usarCache(String motivo) {
        try {
            String xml = cache.leer();
            List<Noticia> noticias = parser.parsear(xml);
            return ResultadoCarga.desdeCache(ordenar(noticias), motivo);
        } catch (EmptyCacheException e) {
            return ResultadoCarga.sinDatos(motivo + ". Tampoco hay caché guardada.");
        } catch (IOException | FeedInvalidoException e) {
            return ResultadoCarga.sinDatos(motivo + ". La caché guardada no se da leido.");
        }
    }

    private List<Noticia> ordenar(List<Noticia> noticias) {
        return noticias.stream()
                .sorted(Comparator.comparing(Noticia::fechaPublicacion).reversed())
                .toList();
    }
}