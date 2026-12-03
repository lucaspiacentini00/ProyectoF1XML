package model;

import java.time.ZonedDateTime;

public record Noticia(
        String titulo, // = title
        String descripcion, // = description
        String enlace, // = link
        ZonedDateTime fechaPublicacion // = pubDate
) {

}
