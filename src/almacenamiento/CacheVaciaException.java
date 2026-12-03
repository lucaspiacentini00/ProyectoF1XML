/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package almacenamiento;

import java.io.IOException;

/**
 *
 * @author dam2_alu07@inf.ald
 */
public class CacheVaciaException extends IOException {
    public CacheVaciaException(String mensaje) {
        super(mensaje);
    }
    
}
