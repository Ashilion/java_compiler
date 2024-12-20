package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import java.io.PrintStream;
import org.apache.commons.lang.Validate;

/**
 * Binary expressions.
 *
 * @author gl52
 * @date 01/01/2025
 */
public abstract class AbstractBinaryExpr extends AbstractExpr {

    public AbstractExpr getLeftOperand() {
        return leftOperand;
    }

    public AbstractExpr getRightOperand() {
        return rightOperand;
    }

    protected void setLeftOperand(AbstractExpr leftOperand) {
        Validate.notNull(leftOperand);
        this.leftOperand = leftOperand;
    }

    protected void setRightOperand(AbstractExpr rightOperand) {
        Validate.notNull(rightOperand);
        this.rightOperand = rightOperand;
    }

    private AbstractExpr leftOperand;
    private AbstractExpr rightOperand;

    public AbstractBinaryExpr(AbstractExpr leftOperand,
            AbstractExpr rightOperand) {
        Validate.notNull(leftOperand, "left operand cannot be null");
        Validate.notNull(rightOperand, "right operand cannot be null");
        Validate.isTrue(leftOperand != rightOperand, "Sharing subtrees is forbidden");
        this.leftOperand = leftOperand;
        this.rightOperand = rightOperand;
    }


    @Override
    public void decompile(IndentPrintStream s) {
        s.print("(");
        getLeftOperand().decompile(s);
        s.print(" " + getOperatorName() + " ");
        getRightOperand().decompile(s);
        s.print(")");
    }

    abstract protected String getOperatorName();

    @Override
    protected void iterChildren(TreeFunction f) {
        leftOperand.iter(f);
        rightOperand.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        leftOperand.prettyPrint(s, prefix, false);
        rightOperand.prettyPrint(s, prefix, true);
    }

    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
                           ClassDefinition currentClass) throws ContextualError {
        //cette fonction doit être appelée par les sous types pour pouvoir return le bon type(selon OpComp ou OpArith)
        /* On décore les sous arbres */
        Type leftType = getLeftOperand().verifyExpr(compiler, localEnv, currentClass);
        Type rightType = getRightOperand().verifyExpr(compiler, localEnv, currentClass);

        /* On vérifie que les expressions sont des nombres */
        if (!(leftType.isFloat() || leftType.isInt())) {
            throw new ContextualError(
                    "L'expression " + getLeftOperand().decompile() + " n'est pas un nombre",
                    getLeftOperand().getLocation()
            );
        }

        if (!(rightType.isFloat() || rightType.isInt())) {
            throw new ContextualError(
                    "L'expression " + getRightOperand().decompile() + " n'est pas un nombre",
                    getRightOperand().getLocation()
            );
        }

        /*
         * Les instructions arithmétiques d'ima ne s'appliquent qu'à des nombres
         * du même type (i.e entier avec entier ou float avec float).
         * Si les expressions n'ont pas le même type, on convertit celle qui est
         * un entier en float.
         *
         * On remplace le noeud concerné par un noed ConvFloat, par exemple:
         *
         *              OpArith                                  OpArith
         *                 │               devient:                 │
         *        ┌────────┴────────┐                      ┌────────┴────────┐
         *        │                 │                      │                 │
         *   Exp(type int)    Exp(type float)           CONVFLOAT      Exp(type float)
         *                                                 │
         *                                            Exp(type int)
         */
        if (leftType.isFloat() && rightType.isInt()) {
            setRightOperand(new ConvFloat(getRightOperand()));
            getRightOperand().verifyExpr(compiler, localEnv, currentClass);
        } else if (leftType.isInt() && rightType.isFloat()) {
            setLeftOperand(new ConvFloat(getLeftOperand()));
            getLeftOperand().verifyExpr(compiler, localEnv, currentClass);
        }
        return null;
    }

}
