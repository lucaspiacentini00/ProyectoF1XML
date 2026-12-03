package controller;

import java.util.List;
import javax.swing.SwingWorker;
import model.Noticia;
import model.NoticiasService;
import model.ResultadoCarga;

public class NoticiasController {

    private final NoticiasService servicio;
    private final VistaNoticias vista;

    public NoticiasController(NoticiasService servicio, VistaNoticias vista) {
        this.servicio = servicio;
        this.vista = vista;
    }

    public void cargarNoticias() {
        vista.mostrarCargando(true);

        new SwingWorker<ResultadoCarga, Void>() {

            @Override
            protected ResultadoCarga doInBackground() {
                return servicio.cargar();
            }

            @Override
            protected void done() {
                vista.mostrarCargando(false);
                try {
                    ResultadoCarga resultado = get();
                    procesarResultado(resultado);
                } catch (Exception e) {
                    vista.mostrarError("Error inesperado: " + e.getMessage());
                }
            }
        }.execute();
    }

    private void procesarResultado(ResultadoCarga resultado) {
        if (resultado.noticias().isEmpty() && resultado.hayError()) {
            vista.mostrarError(resultado.mensajeError());
            return;
        }

        vista.mostrarNoticias(resultado.noticias());

        if (resultado.hayError()) {
            vista.mostrarAviso(resultado.mensajeError());
        }
    }
}