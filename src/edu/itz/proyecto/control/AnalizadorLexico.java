package edu.itz.proyecto.control;

import java.util.ArrayList;
import java.util.List;

public class AnalizadorLexico {
    private List<Lexema> tokens = new ArrayList<>();
    
    public void agregar(Lexema l) {
        tokens.add(l);
    }
    
    public List<Lexema> getTokens() {
        return tokens;
    }
    
    public void limpiar() {
        tokens.clear();
    }
    
    public int total() {
        return tokens.size();
    }
}