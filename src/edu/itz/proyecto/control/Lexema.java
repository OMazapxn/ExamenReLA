package edu.itz.proyecto.control;

public class Lexema {
    private String valor;
    private int token;
    
    public Lexema(String valor, int token) {
        this.valor = valor;
        this.token = token;
    }
    
    public String getValor() {
        return valor;
    }
    
    public int getToken() {
        return token;
    }
}