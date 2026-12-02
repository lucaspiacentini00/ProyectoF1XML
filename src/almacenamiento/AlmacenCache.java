package almacenamiento;

import java.io.IOException;
import java.util.Optional;

public interface AlmacenCache {

    //Recibe el xml a guardar y suelta una excepción si no se puede escribir en disco.
    void guardar (String contenido) throws IOException;
    
    //Recibe el contenido si existe y suelta una excepción si existe pero no se da leído.
    Optional<String> leer() throws IOException;
}
