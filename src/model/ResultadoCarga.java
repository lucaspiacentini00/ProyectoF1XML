package model;

import java.util.List;

public record ResultadoCarga(
        List<Noticia> noticias,
        boolean desdeCache,
        String mensajeError
        ) {

    public ResultadoCarga {
        noticias = List.copyOf(noticias);
    }

    public static ResultadoCarga enDirecto(List<Noticia> noticias) {
        return new ResultadoCarga(noticias, false, null);
    }

    public static ResultadoCarga desdeCache(List<Noticia> noticias, String motivo) {
        return new ResultadoCarga(noticias, true, motivo);
    }

    public static ResultadoCarga sinDatos(String motivo) {
        return new ResultadoCarga(List.of(), false, motivo);
    }

    public boolean hayError() {
        return mensajeError != null;
    }
}
