package almacenamiento;

import java.io.IOException;
import java.util.Optional;

public interface AlmacenCache {

    //Recibe el xml a guardar y suelta una excepción si no se puede escribir en disco.
    void guardar (String contenido) throws IOException;
    
    //Devuelve el contenido dentro de la caché y suelta excepciones.
    String leer() throws IOException;
}
