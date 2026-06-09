package edu.itz.proyecto.control;

import java.util.List;

public class Sintatico {
    private AnalizadorLexico lexico;
    private List<Lexema> lexList;
    private int i = 0;
    private int tok;
    private StringBuilder res;
    private boolean mal = false;

    public Sintatico(AnalizadorLexico lexico) {
        this.lexico = lexico;
    }

    public String analizar() {
        if (lexico.total() == 0) return "Vacio";
        this.lexList = lexico.getTokens();
        this.i = 0;
        this.mal = false;
        this.res = new StringBuilder();
        
        prg();
        
        if (!mal) res.append("Compilacion Correcta");
        return res.toString();
    }

    private int sig() {
        if (i < lexList.size()) {
            Lexema actual = lexList.get(i);
            i++;
            return actual.getToken();
        }
        return -1;
    }

    private void err(String msj) {
        if (mal) return; 
        mal = true;
        String fallido = (i - 1 >= 0 && i - 1 < lexList.size()) ? lexList.get(i - 1).getValor() : "fin";
        res.append("Error sintactico: falta ").append(msj).append(", pero se leyo '").append(fallido).append("'");
    }

    // --- REGLAS DEL DIAGRAMA ---

    private void prg() {
        tok = sig();
        blq();
        if (mal) return;
        if (tok != 2) err("punto final '.'"); // 2 = "."
    }

    private void blq() {
        pConst();
        pVar();
        pProc();
        prop();
    }

    private void pConst() {
        if (tok == 28) { // const
            tok = sig();
            masConst();
            if (tok == 4) tok = sig(); // ;
            else err("';' en const");
        }
    }

    private void masConst() {
        if (tok == 100) { // id
            tok = sig();
            if (tok == 3) { // =
                tok = sig();
                if (tok == 99) { // num
                    tok = sig();
                    if (tok == 1) { // ,
                        tok = sig();
                        masConst(); 
                    }
                } else err("numero en const");
            } else err("'=' en const");
        } else err("id en const");
    }

    private void pVar() {
        if (tok == 29) { // var
            tok = sig();
            masVar();
            if (tok == 4) tok = sig(); // ;
            else err("';' en var");
        }
    }

    private void masVar() {
        if (tok == 100) { // id
            tok = sig();
            if (tok == 1) { // ,
                tok = sig();
                masVar(); 
            }
        } else err("id en var");
    }

    private void pProc() {
        if (tok == 19) { // proced
            tok = sig();
            if (tok == 100) { // id
                tok = sig();
                if (tok == 4) { // ;
                    tok = sig();
                    blq();
                    if (mal) return;
                    if (tok == 4) { // ;
                        tok = sig();
                        pProc(); 
                    } else err("';' al final del bloque proced");
                } else err("';' despues del nombre proced");
            } else err("nombre de proced");
        }
    }

    // --- PROPOSICIONES ---

    private void prop() {
        if (mal) return;
        
        if (tok == 20) prop1(); // begin
        else if (tok == 100) prop2(); // id =
        else if (tok == 22) prop3(); // write
        else if (tok == 23) prop4(); // read
        else if (tok == 24) prop5(); // call
        else if (tok == 31) prop6(); // if
        else if (tok == 33) prop7(); // while
        else if (tok == 30) prop8(); // for
        else if (tok == 80) prop9(); // try (examen)
        else err("proposicion valida");
    }

    private void prop1() { // begin
        tok = sig();
        prop();
        masProp();
        if (tok == 21) tok = sig(); // end
        else err("'end'");
    }

    private void masProp() {
        if (mal) return;
        if (tok == 4) { // ;
            tok = sig();
            prop();
            masProp();
        }
    }

    private void prop2() { // id = expresion
        tok = sig();
        if (tok == 3) { // =
            tok = sig();
            exp();
        } else err("'='");
    }

    private void prop3() { // write
        tok = sig();
        if (tok == 100 || tok == 99) tok = sig(); // id o num
        else err("id o num en write");
    }

    private void prop4() { // read
        tok = sig();
        if (tok == 100) tok = sig();
        else err("id en read");
    }

    private void prop5() { // call
        tok = sig();
        if (tok == 100) tok = sig();
        else err("id en call");
    }

    private void prop6() { // if
        tok = sig();
        cond();
        if (mal) return;
        if (tok == 25) { // then
            tok = sig();
            prop();
        } else err("'then'");
    }

    private void prop7() { // while
        tok = sig();
        cond();
        if (mal) return;
        if (tok == 32) { // do
            tok = sig();
            prop();
        } else err("'do'");
    }

    private void prop8() { // for
        tok = sig();
        if (tok == 100) { // id
            tok = sig();
            if (tok == 3) { // =
                tok = sig();
                exp();
                if (tok == 26 || tok == 27) tok = sig(); // to o down
                else err("'to' o 'down'");
                exp();
                if (mal) return;
                if (tok == 32) { // do
                    tok = sig();
                    prop();
                } else err("'do' en for");
            } else err("'=' en for");
        } else err("id en for");
    }

    private void prop9() { // try <PROP> catch NUM (Examen)
        tok = sig(); // se come el try
        prop();
        if (mal) return;
        if (tok == 81) { // catch
            tok = sig();
            if (tok == 99) tok = sig(); // forzosamente num
            else err("numero despues de catch");
        } else err("'catch'");
    }

    // --- CONDICIONES Y EXPRESIONES MATEMATICAS ---

    private void cond() {
        exp();
        if (tok >= 5 && tok <= 10) tok = sig(); // ==, !=, <, >, <=, >=
        else err("operador de comparacion");
        exp();
    }

    private void exp() {
        term();
        if (mal) return;
        masExp();
    }

    private void masExp() {
        if (tok == 11 || tok == 12) { // + o -
            tok = sig();
            exp();
        }
    }

    private void term() {
        fac();
        if (mal) return;
        masTerm();
    }

    private void masTerm() {
        if (tok == 13 || tok == 14) { // * o /
            tok = sig();
            term();
        }
    }

    private void fac() {
        if (tok == 100 || tok == 99) { // id o num
            tok = sig();
        } else if (tok == 15) { // (
            tok = sig();
            exp();
            if (tok == 16) tok = sig(); // )
            else err("')'");
        } else err("id, num o '('");
    }
}