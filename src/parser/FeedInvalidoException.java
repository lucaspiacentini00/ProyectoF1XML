/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package parser;

/**
 *
 * @author dam2_alu07@inf.ald
 */
public class FeedInvalidoException extends Exception{
    public FeedInvalidoException(String mensaje, Throwable causa){
        super(mensaje, causa);
    }
    
}
