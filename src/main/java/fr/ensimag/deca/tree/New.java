package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.HeapOverflowError;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.*;

import java.io.PrintStream;

public class New extends AbstractExpr {
    AbstractIdentifier className;
    public New(AbstractIdentifier className) {
        this.className = className;
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass)
            throws ContextualError {
        /* On vérifie que la classe est déclarée */
        TypeDefinition classDef = compiler.environmentType.getTypeDefinition(className.getName());
        if(!classDef.getType().isClass())
        {
            throw new ContextualError("Ce type n'est pas une classe", getLocation());
        }
        if (classDef == null) {
            throw new ContextualError(
                    "Type " + className.getName() + " is not declared.",
                    getLocation()
            );
        }

        Type classType = classDef.getType();
        className.setDefinition(classDef);

        /* Le type de l'expression est celui de la classe */
        setType(classType);
        return classType;
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler){

        ClassDefinition classDef = className.getClassDefinition();

        /* +1 pour la self reference */
        int allocSize = classDef.getTotalNumberOfFields() + 1;
        GPRegister resReg = compiler.getRegisterManager().getAvailableRegister();

        compiler.addInstruction(new NEW(allocSize, resReg));

        if (!compiler.getCompilerOptions().getNoCheck()) {
            compiler.getErrorManager().addBOV(HeapOverflowError.getInstance(), compiler);
        }

        RegisterOffset selfMethods = new RegisterOffset(classDef.getIndex(), Register.GB);
        compiler.addInstruction(new LEA(selfMethods, Register.R0), "R0 <- table des méthodes de " + className.getName());

        RegisterOffset selfAdress = new RegisterOffset(0, resReg);
        compiler.addInstruction(new STORE(Register.R0, selfAdress));

        // On sauvegarde l'adresse
        compiler.addInstruction(new PUSH(resReg));
        compiler.getTstoManager().addPush(3);
        if (classDef.getTotalNumberOfFields() > 0) {
            compiler.addInstruction(new BSR(classDef.getInitLabel()));
        }

        compiler.addInstruction(new POP(resReg));
        compiler.getTstoManager().addPop(3);
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print("new " + this.className.getName().toString() + "()");
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        className.prettyPrint(s);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        className.iterChildren(f);
    }

    @Override
    protected AbstractExpr tryConstantFolding(DecacCompiler compiler) {
        return null;
    }
}
