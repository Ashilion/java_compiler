package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.*;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.ImmediateString;
import fr.ensimag.ima.pseudocode.instructions.WSTR;
import java.io.PrintStream;
import org.apache.commons.lang.Validate;
import org.apache.log4j.Logger;

/**
 * String literal
 *
 * @author gl52
 * @date 01/01/2025
 */
public class StringLiteral extends AbstractStringLiteral {
    private static final Logger LOG = Logger.getLogger(StringLiteral.class);

    @Override
    public String getValue() {
        return value;
    }

    private String value;

    public StringLiteral(String value) {
        Validate.notNull(value);

        /*
         * Il faut supprimer le premier et le dernier double guillemets pour ne
         * pas les afficher.
         * On pourrait également mettre ce code dans l'action du lexer mais on
         * préfère le faire ici pour éviter de surcharger le lexer et le laisser
         * lisible.
         */
        this.value = value.substring(1, value.length() - 1);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {

        /* Rien à faire */
        this.setType(compiler.environmentType.STRING);
        return compiler.environmentType.STRING;
    }

    @Override
    protected void codeGenPrint(DecacCompiler compiler, boolean printHex) {
        //on utilise pas printHex car seulement utilisé dans codeGenPrint de abstractExpr
        compiler.addInstruction(new WSTR(new ImmediateString(value)));
    }

    @Override
    protected AbstractExpr tryConstantFolding(DecacCompiler compiler) {
        return null;
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print('"');
        s.print(value);
        s.print('"');
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        // leaf node => nothing to do
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        // leaf node => nothing to do
    }
    
    @Override
    String prettyPrintNode() {
        return "StringLiteral (" + getValue() + ")";
    }

}
