package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.RegisterManager;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.*;
import fr.ensimag.ima.pseudocode.instructions.*;

import java.io.PrintStream;

public class InstanceOf extends AbstractBinaryExpr {

    @Override
    public AbstractIdentifier getRightOperand() {
        // The cast succeeds by construction, as the right Operand has been set
        // as an AbstractIdentifier by the constructor.
        return (AbstractIdentifier)super.getRightOperand();
    }

    public InstanceOf(AbstractExpr leftOperand, AbstractIdentifier rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass) throws ContextualError {
        getLeftOperand().verifyExpr(compiler, localEnv, currentClass);
        Type typeInstance = getRightOperand().verifyType(compiler);
        TypeDefinition typeDefinition = (TypeDefinition) getRightOperand().getDefinition();
        if(typeInstance == null) {
            throw new ContextualError("\"" + getRightOperand().getType().getName().getName() + "\" is not a type", getLocation());
        }
        if(!typeDefinition.isClass()){
            throw new ContextualError("\"" + getRightOperand().getType().getName().getName() + "\" is not a class type", getLocation());
        }
        // todo verifier que c'est bien ca
        if(!getLeftOperand().getType().isClass()){
            throw new ContextualError("\"" + getLeftOperand().getType().getName().getName() + "\" is not a class object", getLocation());
        }

        setType(compiler.environmentType.BOOLEAN);
        return compiler.environmentType.BOOLEAN;
    }

    @Override
    public KnownValue<?> applyOp(AbstractExpr leftVal, AbstractExpr rightVal) {
        return null;
    }

    @Override
    protected AbstractExpr tryConstantFolding(DecacCompiler compiler) {
        return null;
    }

    @Override
    protected String getOperatorName() {
        return "instanceof";
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        /* On stocke à l'adresse de la l-value */
        if(getRightOperand().getType().getName().getName().equals("Object")) {
            compiler.addInstruction(new LOAD(new ImmediateInteger(1), compiler.getRegisterManager().getAvailableRegister()));
        } else if (getLeftOperand().getType().isNull() && getRightOperand().getType().isClassOrNull()) {
            compiler.addInstruction(new LOAD(new ImmediateInteger(1), compiler.getRegisterManager().getAvailableRegister()));
        }
        else{
            Label finTrueLabel = new Label("finTrue");
            Label finFalseLabel = new Label("finFalse");
            Label finLabel = new Label("fin");
            Label debutBoucle = new Label("debutBoucle");
            RegisterManager regManager = compiler.getRegisterManager();



            getLeftOperand().codeGenInst(compiler);
            /* Si null, true */
            GPRegister reg = regManager.popRegister();
            compiler.addInstruction(new CMP(new NullOperand(), reg));
            compiler.addInstruction(new BEQ(finTrueLabel));

            compiler.addInstruction(new LOAD(reg,Register.R1));

            // l'addresse avec laquelle je veux comparer
            RegisterOffset selfMethods = new RegisterOffset(getRightOperand().getClassDefinition().getIndex(), Register.GB);
            compiler.addInstruction(new LEA(selfMethods, Register.R0), "R0 <- table des méthodes de ");

            compiler.addLabel(debutBoucle);
            compiler.addInstruction(new CMP(Register.R1, Register.R0));
            compiler.addInstruction(new BEQ(finTrueLabel));
            compiler.addInstruction(new LOAD(new RegisterOffset(0, Register.R1), Register.R1));
            compiler.addInstruction(new CMP(new NullOperand(), Register.R1));
            compiler.addInstruction(new BEQ(finFalseLabel));
            compiler.addInstruction(new BRA(debutBoucle));

            compiler.addLabel(finFalseLabel);

            GPRegister regRes = compiler.getRegisterManager().getAvailableRegister();
            compiler.addInstruction(new LOAD(new ImmediateInteger(0),regRes ));
            compiler.addInstruction(new BRA(finLabel));
            compiler.addLabel(finTrueLabel);
            compiler.addInstruction(new LOAD(new ImmediateInteger(1), regRes));
            compiler.addLabel(finLabel);
        }

    }
}
