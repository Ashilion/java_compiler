package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.NullDerefError;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable;
import fr.ensimag.ima.pseudocode.*;
import fr.ensimag.ima.pseudocode.instructions.*;

import java.io.PrintStream;

public class DotOperationMethod extends AbstractDotOperation {

    private AbstractExpr object;
    private AbstractIdentifier method;
    private ListExpr methodArgs;

    public DotOperationMethod(AbstractExpr object, AbstractIdentifier method, ListExpr methodArgs) {
        this.object = object;
        this.method = method;
        this.methodArgs = methodArgs;
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass) throws ContextualError {
        Type type = object.verifyExpr(compiler, localEnv, currentClass);
        if(!type.isClass()){
            //todo meilleur message d'erreur
            throw new ContextualError("Cannot use . for something else than an object", getLocation());
        }

        //on decore methode

        //verifier que la methode existe dans l'environnement de la classe
        ClassType classType = (ClassType) type;
        ClassDefinition classDefinition = classType.getDefinition();
        ExpDefinition methodDef = classDefinition.getMembers().get(method.getName());
        /* Pas de dead-code removal sur les dotOperation */
        methodDef.addUsage();

        method.setDefinition(methodDef);
        if(methodDef == null){
            throw new ContextualError("Cannot find method " + method.getName() + " in class " + classType.getName(), getLocation());
        }
        if(!methodDef.isMethod()){
            throw new ContextualError( method.getName() + "is not a method in class " + classType.getName(), getLocation());
        }

        MethodDefinition methodDefinition = (MethodDefinition) methodDef;

        //verifier la coherence de la signature et les types des paramètres passés
        if(methodArgs.getList().size() != methodDefinition.getSignature().size()){
            throw new ContextualError("Calling the function must have the same number of args", getLocation());
        }
        for (int i = 0; i < methodArgs.getList().size(); i++) {
            Type argType = methodArgs.getList().get(i).verifyExpr(compiler, localEnv, currentClass);
            Type otherType = methodDefinition.getSignature().getList().get(i);
            if(!otherType.canBeAssignedWith(argType)){
                throw new ContextualError(argType + " is not the same type (or subtype) as " + otherType, getLocation());
            }
        }
        //Tout est bon on peut set le type
        setType(methodDefinition.getType());
        return methodDefinition.getType();
    }

    @Override
    protected void verifyInst(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass, Type returnType) throws ContextualError {
        verifyExpr(compiler, localEnv, currentClass);
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        int nombreParam = methodArgs.getList().size()+1;
        compiler.addInstruction(new ADDSP(nombreParam));
        compiler.getTstoManager().addPush(nombreParam);
        object.codeGenInst(compiler);
        GPRegister reg = compiler.getRegisterManager().popRegister();
        compiler.addInstruction(new STORE(reg,new RegisterOffset(0, Register.SP)));
        compiler.getRegisterManager().switchPoppedRegisters();

        int compteur=-1;
        for(AbstractExpr arg : methodArgs.getList()){
            arg.codeGenInst(compiler);
            GPRegister argReg = compiler.getRegisterManager().popRegister();
            compiler.addInstruction(new STORE(argReg, new RegisterOffset(compteur, Register.SP)));
            compiler.getRegisterManager().switchPoppedRegisters();
            compteur--;
        }

        GPRegister registreSelf = compiler.getRegisterManager().getAvailableRegister();
        compiler.addInstruction(new LOAD(new RegisterOffset(0, Register.SP),registreSelf ));
        if (!compiler.getCompilerOptions().getNoCheck()) {
            compiler.addInstruction(new CMP(new NullOperand(), registreSelf));
            compiler.getErrorManager().addBEQ(NullDerefError.getInstance(), compiler);
        }
        compiler.addInstruction(new LOAD(new RegisterOffset(0, registreSelf),registreSelf));
        //registreSelf contient maintenant la table de méthode

        int offset = method.getMethodDefinition().getOffsetTable();
        compiler.getTstoManager().addPush(2);
        compiler.addInstruction(new BSR(new RegisterOffset(offset,registreSelf)));
        compiler.getTstoManager().addPop(2);
        compiler.addInstruction(new SUBSP(nombreParam));
        compiler.getTstoManager().addPop(nombreParam);
        compiler.addInstruction(new LOAD(Register.R0,registreSelf ));
        compiler.getRegisterManager().switchPoppedRegisters();
    }

    @Override
    public void decompile(IndentPrintStream s) {
        object.decompile(s);
        s.print('.');
        method.decompile(s);
        s.print('(');
        methodArgs.decompile(s);
        s.print(')');
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        object.prettyPrintChildren(s,prefix);
        method.prettyPrintChildren(s,prefix);
        methodArgs.prettyPrintChildren(s,prefix);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        object.iterChildren(f);
        method.iterChildren(f);
        methodArgs.iterChildren(f);
    }

    @Override
    protected AbstractExpr tryConstantFolding(DecacCompiler compiler) {
        return null;
    }

    @Override
    public DAddr getAdress() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ClassDefinition getClassDefinition() {
        return this.method.getClassDefinition();
    }

    @Override
    public Definition getDefinition() {
        return this.method.getDefinition();
    }

    @Override
    public FieldDefinition getFieldDefinition() {
        return this.method.getFieldDefinition();
    }

    @Override
    public MethodDefinition getMethodDefinition() {
        return (MethodDefinition) this.method.getDefinition();
    }

    @Override
    public SymbolTable.Symbol getName() {
        return this.method.getName();
    }

    @Override
    public ExpDefinition getExpDefinition() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public VariableDefinition getVariableDefinition() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void setDefinition(Definition definition) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Type verifyType(DecacCompiler compiler) throws ContextualError {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void gencodeAdress(DecacCompiler compiler) {

    }
}
