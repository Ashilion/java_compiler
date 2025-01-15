package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.tools.SymbolTable;
import fr.ensimag.ima.pseudocode.Label;

/**
 * Class declaration.
 *
 * @author gl52
 * @date 01/01/2025
 */
public abstract class AbstractDeclClass extends Tree {
    protected AbstractIdentifier className;
    protected AbstractIdentifier superClass;
    protected ClassBody body;


    public AbstractDeclClass(AbstractIdentifier className, AbstractIdentifier superClass, ClassBody body) {
        this.className = className;
        this.superClass = superClass;
        this.body = body;
    }

    /**
     * Pass 1 of [SyntaxeContextuelle]. Verify that the class declaration is OK
     * without looking at its content.
     */
    protected abstract void verifyClass(DecacCompiler compiler)
            throws ContextualError;

    /**
     * Pass 2 of [SyntaxeContextuelle]. Verify that the class members (fields and
     * methods) are OK, without looking at method body and field initialization.
     */
    protected abstract void verifyClassMembers(DecacCompiler compiler)
            throws ContextualError;

    /**
     * Pass 3 of [SyntaxeContextuelle]. Verify that instructions and expressions
     * contained in the class are OK.
     */
    protected abstract void verifyClassBody(DecacCompiler compiler)
            throws ContextualError;

    protected void setIndex(int index){
        assert index>=0;
        this.className.getDefinition().setIndex(index);
    }

    protected int getIndex(){
        return this.className.getDefinition().getIndex();
    }


    protected abstract void codeGenMethodTable(DecacCompiler compiler);

    public static AbstractDeclClass createObject(DecacCompiler compiler) {
        /* On créé la définition de la class Object */
        SymbolTable.Symbol objectSymb = compiler.symbolTable.create("Object");
        TypeDefinition objectType = compiler.environmentType.getTypeDefinition(objectSymb);
        ClassType classType = (ClassType) objectType.getType();
        ClassDefinition object = classType.getDefinition();

        /* On créé la définition de la méthod equals */
        Signature equalsSignature = new Signature();
        equalsSignature.add(objectType.getType());
        SymbolTable.Symbol boolSymb = compiler.symbolTable.create("boolean");
        MethodDefinition equalsDef = new MethodDefinition(
                compiler.environmentType.getTypeDefinition(boolSymb).getType(),
                Location.BUILTIN,
                equalsSignature,
                1
        );
        equalsDef.setLabel(new Label("code.object.equals"));
        equalsDef.setLabelFin(new Label("fin.object.equals"));

        /* On ajoute la méthode à la class Object */
        object.getAllMethods().add(equalsDef);

        Identifier objectId = new Identifier(objectSymb);
        objectId.setDefinition(object);

        Identifier boolId = new Identifier(boolSymb);
        Identifier equalsId = new Identifier(compiler.createSymbol("equals"));

        Identifier otherId = new Identifier(compiler.symbolTable.create("other"));
        equalsId.setDefinition(equalsDef);
        Param other = new Param(objectId, otherId);
        ListParam parametres = new ListParam();
        parametres.add(other);
        DeclMethod equalsMethod = new DeclMethod(
                boolId,
                equalsId,
                parametres,

                // ToDo: le vrai code de equals
                new ListDeclVar(),
                new ListInst()
        );
        ListDeclMethod objectMethods = new ListDeclMethod();
        objectMethods.add(equalsMethod);
        ClassBody objectBody = new ClassBody(new ListDeclField(),objectMethods);
        return new DeclClass(objectId, null, objectBody);
    }

    protected abstract void codeGenInitMethode(DecacCompiler compiler);

}
