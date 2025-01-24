package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.NullDerefError;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable;
import fr.ensimag.ima.pseudocode.*;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.LOAD;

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
        //System.out.println("a");
        Type type = object.verifyExpr(compiler, localEnv, currentClass);
        if(!type.isClass()){
            //todo meilleur message d'erreur
            throw new ContextualError("Cannot use . for something else than an object", getLocation());
        }

//        field.verifyExpr(compiler, localEnv, currentClass);

        //verify que le field existe dans l'environnement
        ClassType classType = (ClassType) type;
        ClassDefinition classDefinition = classType.getDefinition();
        ExpDefinition fieldDef = classDefinition.getMembers().get(field.getName());

        /* Pas de dead-code removal sur les dotOperation */
        fieldDef.addUsage();

        if(fieldDef == null){
            throw new ContextualError("Cannot find field " + field.getName().getName() + " in class " + classDefinition.getType().getName().getName(), getLocation());
        }
        if (!fieldDef.isField()) {
            throw new ContextualError("Field " + field.getName().getName() + " is not a field", getLocation());
        }
        FieldDefinition fieldDefinition = (FieldDefinition) fieldDef;
        // Si la visibilité est protected et qu'on est pas dans une classe fille il y a un probleme
        // todo verifier ce qu'on fait si on est dans la classe elle meme
        if(fieldDefinition.getVisibility().equals(Visibility.PROTECTED) && currentClass == null){
            throw new ContextualError("Field " + field.getName().getName() + " is protected and cant be accessed in main", getLocation());
        }
        if(fieldDefinition.getVisibility().equals(Visibility.PROTECTED) && (!currentClass.getType().isSubClassOf(classDefinition.getType()))){
            throw new ContextualError(
                    "Field " + field.getName().getName() + " is protected and cant be accessed in "
                            + currentClass.getType().getName(),
                    getLocation()
            );
        }

        this.field.setDefinition(fieldDefinition);

        setType(fieldDefinition.getType());
        return fieldDefinition.getType();
    }

    @Override
    protected void verifyInst(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass, Type returnType) throws ContextualError {
        verifyExpr(compiler, localEnv, currentClass);
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        /* On charge l'adresse de l'objet dans le tas dans un registre */
        object.codeGenInst(compiler);

        /* reg est le registre qui contiendra l'adresse de l'objet. */
        GPRegister reg = compiler.getRegisterManager().peekRegister();

        if (!compiler.getCompilerOptions().getNoCheck()) {
            compiler.addInstruction(new CMP(new NullOperand(), reg));
            compiler.getErrorManager().addBEQ(NullDerefError.getInstance(), compiler);
        }

        /* On accède au field concerné */
        RegisterOffset fieldAdr = new RegisterOffset(field.getDefinition().getIndex(), reg);
        compiler.addInstruction(new LOAD(fieldAdr, reg));
    }

    @Override
    protected AbstractExpr tryConstantFolding(DecacCompiler compiler) {
        return null;
    }


    /**
     * Génère l'adresse de l'objet et la place dans un registre.
     * Par exemple pour:
     * Foo foo = new Foo();
     * foo.x = 3;
     * <p>
     * On va charger 1(LB) dans un registre.
     *
     * Pour:
     * this.x (avec x le premier champ de la classe)
     * On va charger 1(@self) dans un registre (avec @self = -2(LB))
     *
     * @param compiler
     */
    @Override
    public void gencodeAdress(DecacCompiler compiler) {
        if (object.isAffectable()) {
            AbstractLValue obId = (AbstractLValue) object;
            obId.gencodeAdress(compiler);
        } else {
            throw new DecacInternalError("Erreur: " + this.decompile() + " n'a pas été détecté en phase B");
        }
    }

    @Override
    public void decompile(IndentPrintStream s) {
        object.decompile(s);
        s.print(".");
        field.decompile(s);
    }

    @Override
    boolean isAffectable() {
        return object.isAffectable();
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

    public AbstractExpr getObject() {
        return object;
    }

    public AbstractIdentifier getField() {
        return field;
    }

    @Override
    public ClassDefinition getClassDefinition() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Definition getDefinition() {
        return field.getDefinition();
    }

    @Override
    public FieldDefinition getFieldDefinition() {
        return field.getFieldDefinition();
    }

    @Override
    public MethodDefinition getMethodDefinition() {
        throw new DecacInternalError("Impossible to get MethodDefinition for a field");
    }

    @Override
    public SymbolTable.Symbol getName() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ExpDefinition getExpDefinition() {
        return field.getExpDefinition();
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
