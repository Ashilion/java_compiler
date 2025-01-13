package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;

import java.io.PrintStream;

public class Return extends AbstractReturn{
    private AbstractExpr returnExpr;


    protected void verifyInst(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass, Type returnType) throws ContextualError {
        if(currentClass == null) {
            throw new ContextualError("Cant use return in main", getLocation());
        }
        else if(returnType.isVoid()) {
            //todo verifier que c'est bien une erreur
            throw new ContextualError("Cant use return in a void method", getLocation());
        }
        else {
            //todo refactor avec RValue
            //returnExpr.verifyRValue(compiler, localEnv, currentClass, returnType);
            Type expType = returnExpr.verifyExpr(compiler, localEnv, currentClass);
            Type.implicitCastIfNeeded(this, returnExpr, returnType, compiler, localEnv, currentClass);

            /* Cast si c'est un int float */
            if ((returnExpr.getType().isFloat() && returnType.isInt())){
                ConvInt newChild = new ConvInt(returnExpr);
                newChild.verifyExpr(compiler, localEnv, currentClass);
                this.replaceChildWith(returnExpr, newChild);
            }

            /* Car il a potentiellement changé à cause du cast implicite */
            expType = returnExpr.getType();

            /* On vérifie que les types matchent */
            if (!returnType.sameType(expType)) {
                throw new ContextualError(
                        "Le type de l'expression ne correspond pas à celui de l'identifiant "
                                + " (" + returnType + " <- " + expType + ")",
                        getLocation()
                );
            }

        }

    }

    public Return(AbstractExpr returnExpr) {
        this.returnExpr = returnExpr;
    }

    public AbstractExpr getReturnExpr() {
        return this.returnExpr;
    }
    @Override
    public void decompile(IndentPrintStream s) {
        s.print("return ");
        returnExpr.decompile(s);
        s.println(";");
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        returnExpr.prettyPrintChildren(s, prefix);
    }
}
