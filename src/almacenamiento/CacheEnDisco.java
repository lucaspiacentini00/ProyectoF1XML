package almacenamiento;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public class CacheEnDisco implements AlmacenCache{
    private final Path ficheroCache;

    public CacheEnDisco(Path ficheroCache) {
        this.ficheroCache = ficheroCache;
    }
    
    @Override
    public void guardar(String contenido) throws IOException {
        Path carpeta = ficheroCache.toAbsolutePath().getParent();
        if(carpeta != null) {
            Files.createDirectories(carpeta);
        }
        
        Files.writeString(ficheroCache, contenido, StandardCharsets.UTF_8);
    }

    @Override
    public String leer() throws IOException {
        if (!Files.exists(ficheroCache)) {
            throw new CacheVaciaException("No hay caché guardada en " + ficheroCache);
        }
        return Files.readString(ficheroCache, StandardCharsets.UTF_8);
    }
    
}
