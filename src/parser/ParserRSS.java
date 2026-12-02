package parser;

import java.io.IOException;
import java.io.StringReader;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import model.Noticia;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

public class ParserRSS implements ParserNoticias {

    @Override
    public List<Noticia> parsear(String xml) throws FeedInvalidoException {
        Document documento = leerDocumento(xml);


        NodeList items = documento.getElementsByTagName("item");

        List<Noticia> noticias = new ArrayList<>();
        for (int i = 0; i < items.getLength(); i++) {

            Element item = (Element) items.item(i);
            noticias.add(convertirItem(item));
        }
        return noticias;
    }


    private Document leerDocumento(String xml) throws FeedInvalidoException {
        try {
            DocumentBuilderFactory fabrica = DocumentBuilderFactory.newInstance();

            fabrica.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);

            DocumentBuilder constructor = fabrica.newDocumentBuilder();

            return constructor.parse(new InputSource(new StringReader(xml)));

        } catch (ParserConfigurationException | SAXException | IOException e) {

            throw new FeedInvalidoException("No se pudo leer el XML del feed.", e);
        }
    }

    
    private Noticia convertirItem(Element item) throws FeedInvalidoException {
        String titulo = textoDe(item, "title");
        String descripcion = textoDe(item, "description");
        String enlace = textoDe(item, "link");
        ZonedDateTime fecha = parsearFecha(textoDe(item, "pubDate"));

        return new Noticia(titulo, descripcion, enlace, fecha);
    }


    
    private String textoDe(Element padre, String nombreEtiqueta) {
        NodeList hijos = padre.getElementsByTagName(nombreEtiqueta);
        if (hijos.getLength() == 0) {
            return "";
        }

        return hijos.item(0).getTextContent().trim();
    }


    private ZonedDateTime parsearFecha(String texto) throws FeedInvalidoException {
        try {
            return ZonedDateTime.parse(texto, DateTimeFormatter.RFC_1123_DATE_TIME);
        } catch (DateTimeParseException e) {
            throw new FeedInvalidoException("Fecha no válida en el feed: " + texto, e);
        }
    }
}