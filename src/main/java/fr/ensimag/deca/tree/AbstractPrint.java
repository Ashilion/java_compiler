package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;

import java.io.PrintStream;
import java.util.ListIterator;

import org.apache.commons.lang.Validate;

/**
 * Print statement (print, println, ...).
 *
 * @author gl52
 * @date 01/01/2025
 */
public abstract class AbstractPrint extends AbstractInst {

    private boolean printHex;
    private ListExpr arguments = new ListExpr();
    
    abstract String getSuffix();

    public AbstractPrint(boolean printHex, ListExpr arguments) {
        Validate.notNull(arguments);
        this.arguments = arguments;
        this.printHex = printHex;
    }

    public ListExpr getArguments() {
        return arguments;
    }

    @Override
    protected void verifyInst(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass, Type returnType)
            throws ContextualError {
        for (AbstractExpr a : arguments.getList()) {
            /* Il faut vérifier le type des expressions affichées */
            Type typeExpr = a.verifyExpr(compiler, localEnv, currentClass);
            if (!(typeExpr.isInt() || typeExpr.isFloat() || typeExpr.isString())) {
                throw new ContextualError(
                        "Cannot print type: " + typeExpr.getName(),
                        a.getLocation()
                );
            }
        }
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        for (AbstractExpr a : getArguments().getList()) {
            a.codeGenPrint(compiler, printHex);
        }
    }

    @Override
    public void optimizeBasic(DecacCompiler compiler) {
        ListIterator<AbstractExpr> it = arguments.listIterator();
        while (it.hasNext()) {
            AbstractExpr a = it.next();
            AbstractExpr tmp = a.tryConstantFolding(compiler);
            if (tmp != null) {
                it.set(tmp);
            }
        }
    }

    private boolean getPrintHex() {
        return printHex;
    }

    @Override
    public void decompile(IndentPrintStream s) {
            String hexaString = getPrintHex() ? "x" : "";
            s.print("print" + getSuffix() + hexaString +  "(");
            getArguments().decompile(s);
            s.print(");");
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        arguments.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        arguments.prettyPrint(s, prefix, true);
    }

}
