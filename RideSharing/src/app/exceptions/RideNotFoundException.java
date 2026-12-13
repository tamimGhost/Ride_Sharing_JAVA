package app.exceptions;

public class  RideNotFoundException extends Exception{
    public RideNotFoundException(String message){
        super(message);
    }
}