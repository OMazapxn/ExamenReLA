package edu.itz.proyecto.control;

import edu.itz.proyecto.vista.Ventana;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.JFileChooser;

public class Control {
    Ventana vista;
    private AnalizadorLexico lexico;
    
    public Control(Ventana vista) {
        this.vista = vista;
        this.lexico = new AnalizadorLexico();
    }
    
    public void AbrirArchivo() {
        JFileChooser selector = new JFileChooser();
        int estado = selector.showOpenDialog(vista);
        if (estado == JFileChooser.APPROVE_OPTION) {
            File archivo = selector.getSelectedFile();
            try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
                String linea;
                vista.getTxtCodigo().setText(""); 
                while ((linea = br.readLine()) != null) {
                    vista.getTxtCodigo().append(linea + "\n");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e);
            }
        }
    }
    
    public void encuentraTokens() {
        vista.getTxtSalida().setText(""); 
        lexico.limpiar();
        
        String texto = vista.getTxtCodigo().getText();
        
        // Expresión regular del Proyecto 1 (Motor correcto)
       String regex = "([a-zA-Z_][a-zA-Z0-9_]*)|(\\d+\\.\\d+|\\d+)|(==|!=|<=|>=)|([-+*/=<>])|([,\\.;():])|(\\s+)|(.)";
        Pattern pat = Pattern.compile(regex);
        Matcher mat = pat.matcher(texto);
        
        StringBuilder listaTokens = new StringBuilder();
        int contador = 0;
        
        while (mat.find()) {
            String token = mat.group();
            if (token.trim().isEmpty()) continue; // Ignorar espacios
            
            // Si coincide con el último grupo, es un caracter inválido
            if (mat.group(7) != null) {
                vista.getTxtSalida().setText("ERROR LÉXICO: Caracter [" + token + "] no pertenece al lenguaje");
                vista.getBtnSintaxis().setEnabled(false);
                lexico.limpiar();
                return;
            }
            
            int idToken = obtenerIdLexema(token);
            
            // Si no es palabra reservada o símbolo, verificar si es ID o NUM
            if (idToken == -1) {
                if (mat.group(1) != null) {
                    idToken = 100; // IDENTIFICADOR
                } else if (mat.group(2) != null) {
                    idToken = 99; // NUMERO
                }
            }
            
            lexico.agregar(new Lexema(token, idToken));
            listaTokens.append("Token: ").append(token).append(" (ID: ").append(idToken).append(")\n");
            contador++;
        }
        
        vista.getTxtSalida().setText(listaTokens.toString() + "\nTotal de Tokens: " + contador);
        vista.getBtnSintaxis().setEnabled(true);
    }
    
    public void analizarSintaxis() {
        Sintatico sin = new Sintatico(lexico);
        vista.getTxtSalida().setText(sin.analizar());
    }

    // Diccionario de IDs exacto del Proyecto 1
   private int obtenerIdLexema(String token) {
        switch (token.toLowerCase()) {
            case "const": return 28;
            case "var":   return 29;
            case "for":   return 30;
            case "if":    return 31;
            case "do":    return 32;
            case "while": return 33;
            case "proced":return 19;
            case "begin": return 20;
            case "end":   return 21;
            case "write": return 22;
            case "read":  return 23;
            case "call":  return 24;
            case "then":  return 25;
            case "to":    return 26;
            case "down":  return 27;
            case "case":  return 666;
            case "try":   return 80;  // <-- ¡Esto es lo que te falta!
            case "catch": return 81;  // <-- ¡Y esto también!
            case "==": return 5;
            case "!=": return 6;
            case "<=": return 10;
            case ">=": return 9;
            case "<":  return 8;
            case ">":  return 7;
            case "+":  return 11;
            case "-":  return 12;
            case "*":  return 13;
            case "/":  return 14;
            case "=":  return 3;
            case ",":  return 1;
            case ".":  return 2;
            case ";":  return 4;
            case "(":  return 15;
            case ")":  return 16;
            case ":":  return 777;
            default:   return -1;
        }
    
    }
}