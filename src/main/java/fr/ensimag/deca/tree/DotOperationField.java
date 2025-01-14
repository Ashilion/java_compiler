package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable;
import fr.ensimag.ima.pseudocode.DAddr;

import java.io.PrintStream;

public class DotOperationField extends AbstractDotOperation {
    private AbstractExpr object;
    private AbstractIdentifier field;

    public DotOperationField(AbstractExpr object, AbstractIdentifier field) {
        this.object = object;
        this.field = field;
    }


    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass) throws ContextualError {
        //todo qu'est ce qu'il faut faire dans verifyExpr ou verifyType ?
        System.out.println("a");
        Type type = object.verifyExpr(compiler, localEnv, currentClass);
        if(!type.isClass()){
            //todo meilleur message d'erreur
            throw new ContextualError("Cannot use . for something else than a class", getLocation());
        }

//        field.verifyExpr(compiler, localEnv, currentClass);

        //verify que le field existe dans l'environnement
        ClassType classType = (ClassType) type;
        ClassDefinition classDefinition = classType.getDefinition();
        ExpDefinition fieldDef = classDefinition.getMembers().get(field.getName());

        if(fieldDef == null){
            throw new ContextualError("Cannot find field " + field.getName().getName() + " in class " + classDefinition.getType().getName().getName(), getLocation());
        }
        if (!fieldDef.isField()) {
            throw new ContextualError("Field " + field.getName().getName() + " is not a field", getLocation());
        }
        FieldDefinition fieldDefinition = (FieldDefinition) fieldDef;
        // Si la visibilité est protected et qu'on est pas dans une classe fille il y a un probleme
        // todo verifier ce qu'on fait si on est dans la classe elle meme
        if(fieldDefinition.getVisibility().equals(Visibility.PROTECTED) && (!currentClass.getType().isSubClassOf(classDefinition.getType()))){
            throw new ContextualError("Field " + field.getName().getName() + " is protected and cant be accessed here", getLocation());
        }

        setType(fieldDefinition.getType());
        return fieldDefinition.getType();
    }

    @Override
    protected void verifyInst(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass, Type returnType) throws ContextualError {
        verifyExpr(compiler, localEnv, currentClass);
    }

    @Override
    public void decompile(IndentPrintStream s) {
        object.decompile(s);
        s.print(".");
        field.decompile(s);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        object.prettyPrintChildren(s,prefix);
        field.prettyPrintChildren(s,prefix);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        object.iterChildren(f);
        field.iterChildren(f);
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
}
