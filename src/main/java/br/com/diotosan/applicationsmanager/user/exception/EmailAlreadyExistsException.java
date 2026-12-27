package br.com.diotosan.applicationsmanager.user.exception;

public class EmailAlreadyExistsException extends RuntimeException{
    public EmailAlreadyExistsException(){
        super("Email already registered");
    }

    public EmailAlreadyExistsException(Throwable cause){
        super("Email already registered", cause);
    }
}
