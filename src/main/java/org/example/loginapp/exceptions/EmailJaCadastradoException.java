package org.example.loginapp.exceptions;

public class EmailJaCadastradoException extends RuntimeException{
    public EmailJaCadastradoException(String email) {
        super("Já existe um usuário cadastrado com este e-mail: " + email);
    }
}
