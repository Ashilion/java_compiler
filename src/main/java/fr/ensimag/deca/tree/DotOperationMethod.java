package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable;
import fr.ensimag.ima.pseudocode.DAddr;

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
        //todo qu'est ce qu'il faut faire dans verfiyExpr ou verifyType ?
        Type type = object.verifyExpr(compiler, localEnv, currentClass);
        if(!type.isClass()){
            //todo meilleur message d'erreur
            throw new ContextualError("Cannot use . for something else than a class", getLocation());
        }

//        method.verifyExpr(compiler, localEnv, currentClass);

        //verifier que la methode existe dans l'environnement de la classe
        ClassType classType = (ClassType) type;
        ClassDefinition classDefinition = classType.getDefinition();
        ExpDefinition methodDef = classDefinition.getMembers().get(method.getName());

        if(methodDef == null){
            throw new ContextualError("Cannot find method " + method.getName() + " in class " + classType.getName(), getLocation());
        }
        if(!methodDef.isMethod()){
            throw new ContextualError( method.getName() + "is not a method in class " + classType.getName(), getLocation());
        }

        MethodDefinition methodDefinition = (MethodDefinition) methodDef;

        //verifier la coherence de la signature et les types des paramètres passés
        Signature signature = new Signature();
        for (AbstractExpr e : methodArgs.getList()){
            Type argType = e.verifyExpr(compiler, localEnv, currentClass);
            signature.add(argType);
        }
        if(!signature.equals(methodDefinition.getSignature())){
            throw new ContextualError("Signature do not match for class " + classType.getName(), getLocation());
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
    public DAddr getAdress() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ClassDefinition getClassDefinition() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Definition getDefinition() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public FieldDefinition getFieldDefinition() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public MethodDefinition getMethodDefinition() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public SymbolTable.Symbol getName() {
        throw new UnsupportedOperationException("Not supported yet.");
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
