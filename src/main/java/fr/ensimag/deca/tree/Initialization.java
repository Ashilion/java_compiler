package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
import java.io.PrintStream;
import org.apache.commons.lang.Validate;

/**
 * @author gl52
 * @date 01/01/2025
 */
public class Initialization extends AbstractInitialization {

    public AbstractExpr getExpression() {
        return expression;
    }

    private AbstractExpr expression;

    public void setExpression(AbstractExpr expression) {
        Validate.notNull(expression);
        this.expression = expression;
    }

    public Initialization(AbstractExpr expression) {
        Validate.notNull(expression);
        this.expression = expression;
    }

    @Override
    protected void verifyInitialization(DecacCompiler compiler, Type t,
            EnvironmentExp localEnv, ClassDefinition currentClass)
            throws ContextualError {
        /* On vérifie que l'expression est du bon type (cast implicit si nécessaire) */
        Type expType = expression.verifyExpr(compiler, localEnv, currentClass);
        Type.implicitCastIfNeeded(this, expression, t, compiler, localEnv, currentClass);

        /* Si on a un int qui reçoit un float on fait un cast implicit */
        if ((expType.isFloat() && t.isInt())){
            ConvInt newChild = new ConvInt(expression);
            newChild.verifyExpr(compiler, localEnv, currentClass);
            this.replaceChildWith(expression, newChild);
        }

        if ((t.sameType(expression.getType()))) return;

        /* Si ça n'est pas le cas, on lève une erreur */
        throw new ContextualError(
                "L'initialisation n'a pas le même type que la variable",
                getLocation()
        );
    }

    @Override
    public boolean codeGenInitialization(DecacCompiler compiler) {
        expression.codeGenInst(compiler);
        return true;
    }

    @Override
    public void optimizeBasic(DecacCompiler compiler) {
        AbstractExpr expr = expression.tryConstantFolding(compiler);
        if (expr == null) return;

        replaceChildWith(expression, expr);
    }

    @Override
    public boolean exists() {
        return true;
    }

    @Override
    public void replaceChildWith(Tree child, Tree replacement) {
        if (child == expression) {
            expression = (AbstractExpr) replacement;
        }
    }


    @Override
    public void decompile(IndentPrintStream s) {
        this.expression.decompile(s);
    }

    @Override
    protected
    void iterChildren(TreeFunction f) {
        expression.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        expression.prettyPrint(s, prefix, true);
    }
}
