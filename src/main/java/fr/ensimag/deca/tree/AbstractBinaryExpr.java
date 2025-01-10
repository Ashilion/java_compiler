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
    public void replaceChildWith(Tree child, Tree replacement) {
        if (leftOperand == child) {
            setLeftOperand((AbstractExpr) replacement);
        } else if (rightOperand == child) {
            setRightOperand((AbstractExpr) replacement);
        }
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

        Type.implicitCastIfNeeded(this, getLeftOperand(), rightType, compiler, localEnv, currentClass);
        Type.implicitCastIfNeeded(this, getRightOperand(), leftType, compiler, localEnv, currentClass);
        return null;
    }

    public abstract KnownValue<?> applyOp(AbstractExpr leftVal, AbstractExpr rightVal);

    @Override
    protected AbstractExpr tryConstantFolding(DecacCompiler compiler) {
        AbstractExpr left = leftOperand.tryConstantFolding(compiler);
        AbstractExpr right = rightOperand.tryConstantFolding(compiler);

        if (left != null && left.isKnownValue() && right != null && right.isKnownValue()) {
            return applyOp(left, right);
        }

        /* Cas où seulement la partie de gauche est connue */
        if (left != null) {
            replaceChildWith(getLeftOperand(), left);
        }

        if (right != null) {
            replaceChildWith(getRightOperand(), right);
        }

        /* On ne peut pas remplacer tout le noeud */
        return null;
    }

}
