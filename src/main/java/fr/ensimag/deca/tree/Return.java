package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.instructions.BRA;
import fr.ensimag.ima.pseudocode.instructions.LOAD;

import java.io.PrintStream;

public class Return extends AbstractReturn{
    private AbstractExpr returnExpr;

    private Label jumpLabel;
    protected void verifyInst(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass, Type returnType) throws ContextualError {
        if(currentClass == null) {
            throw new ContextualError("Cant use return in main", getLocation());
        }
        else if(returnType.isVoid()) {
            //todo verifier que c'est bien une erreur
            throw new ContextualError("Cant use return in a void method", getLocation());
        }
        else {
            jumpLabel = currentClass.getCurrentEndMethodLabel();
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
            if (!returnType.canBeAssignedWith(expType)) {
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
    public void replaceChildWith(Tree child, Tree replacement) {
        if(child == returnExpr){
            returnExpr = (AbstractExpr)replacement;
        }
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        returnExpr.prettyPrintChildren(s, prefix);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        returnExpr.iterChildren(f);
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        returnExpr.codeGenInst(compiler);
        //il faut charger la valeur de retour dans r0
        GPRegister reg  = compiler.getRegisterManager().popRegister();
        compiler.addInstruction(new LOAD(reg, Register.R0));
        compiler.getRegisterManager().switchPoppedRegisters();

        compiler.addInstruction(new BRA(jumpLabel));
    }

}
