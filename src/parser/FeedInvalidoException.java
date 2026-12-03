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
