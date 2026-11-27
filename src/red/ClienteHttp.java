package red;

import java.io.IOException;

public interface ClienteHttp {

    String descargar(String url) throws IOException;
}
