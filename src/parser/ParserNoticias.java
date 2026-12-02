package parser;

import java.util.List;
import model.Noticia;

public interface ParserNoticias {
    List<Noticia> parsear(String xml) throws FeedInvalidoException;
}
