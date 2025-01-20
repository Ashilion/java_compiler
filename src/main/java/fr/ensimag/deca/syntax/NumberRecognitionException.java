package fr.ensimag.deca.syntax;

import org.antlr.v4.runtime.ParserRuleContext;

public class NumberRecognitionException extends DecaRecognitionException{
    public NumberRecognitionException(DecaParser recognizer, ParserRuleContext ctx) {
        super(recognizer, ctx);
    }

    @Override
    public String getMessage() {
        return "The number specified is too large.";
    }
}
