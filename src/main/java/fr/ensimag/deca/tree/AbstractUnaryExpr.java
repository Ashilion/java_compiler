package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tools.IndentPrintStream;
import java.io.PrintStream;
import org.apache.commons.lang.Validate;

/**
 * Unary expression.
 *
 * @author gl52
 * @date 01/01/2025
 */
public abstract class AbstractUnaryExpr extends AbstractExpr {

    public AbstractExpr getOperand() {
        return operand;
    }
    private AbstractExpr operand;
    public AbstractUnaryExpr(AbstractExpr operand) {
        Validate.notNull(operand);
        this.operand = operand;
    }

    public abstract KnownValue<?> applyOp(AbstractExpr val);

    @Override
    protected AbstractExpr tryConstantFolding(DecacCompiler compiler) {
        AbstractExpr operand = this.operand.tryConstantFolding(compiler);

        /* Si on connait la valeur de l'opérande */
        if (operand != null && operand.isKnownValue()) {
            return applyOp(operand);
        }

        /* Si on a réduit l'opérande, on le remplace */
        if (operand != null) this.operand = operand;

        /* On ne peut pas remplacer tout le noeud */
        return null;
    }


    protected abstract String getOperatorName();
  
    @Override
    public void decompile(IndentPrintStream s) {
        s.print(getOperatorName());
        getOperand().decompile(s);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        operand.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        operand.prettyPrint(s, prefix, true);
    }

}
