package controller;

import java.util.List;
import model.Noticia;

public interface VistaNoticias {

    void mostrarCargando(boolean cargando);

    void mostrarNoticias(List<Noticia> noticias);

    void mostrarAviso(String mensaje);

    void mostrarError(String mensaje);
}