package red;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ClienteHttpJava implements ClienteHttp {

    private static final Duration TIMEOUT_CONEXION = Duration.ofSeconds(10);
    private static final Duration TIMEOUT_RESPUESTA = Duration.ofSeconds(15);

    private final HttpClient cliente;

    public ClienteHttpJava() {
        this.cliente = HttpClient.newBuilder()
                .connectTimeout(TIMEOUT_CONEXION)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    @Override
    public String descargar(String url) throws IOException {
        HttpRequest peticion = HttpRequest.newBuilder(URI.create(url))
                .timeout(TIMEOUT_RESPUESTA)
                .GET()
                .build();

        try {
            HttpResponse<String> respuesta =
                    cliente.send(peticion, HttpResponse.BodyHandlers.ofString());

            if (respuesta.statusCode() / 100 != 2) {
                throw new IOException("El servidor respondió con código HTTP " + respuesta.statusCode());
            }

            return respuesta.body();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("La descarga fue interrumpida", e);
        }
    }
}