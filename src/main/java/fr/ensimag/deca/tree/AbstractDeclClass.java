package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.StackOverflowError;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.tools.DecacInternalError;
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

        ListInst insts = new ListInst();
        Asm asmCode = new Asm(
                "\"; This ima code is part of the gl52 decac's source code\n" +
                        "\n    TSTO #2\n    " + (compiler.getCompilerOptions().getNoCheck() ? "\n" : "BOV stack_overflow_error\n" ) +
                        "; Context switch: on utilise que R2 et R3\n" +
                        "    PUSH R2\n" +
                        "    PUSH R3\n" +
                        "\n" +
                        "; R2 <- other \n" +
                        "    LOAD -3(LB), R2\n" +
                        "\n" +
                        "; R3 <- self\n" +
                        "    LOAD -2(LB), R3\n" +
                        "\n" +
                        "; On compare les deux et on met le résultat dans R0\n" +
                        "    CMP R2, R3\n" +
                        "    SEQ R0\n" +
                        "\n" +
                        "; On remet les registres dans leur état initial\n" +
                        "    POP R3\n" +
                        "    POP R2\n" +
                        "\n" +
                        "    RTS \""
        );
        insts.add(asmCode);

        if (!compiler.getCompilerOptions().getNoCheck()) {
            // Pour ajouter l'erreur à la fin
            StackOverflowError.getInstance();
        }

        DeclMethod equalsMethod = new DeclMethod(
                boolId,
                equalsId,
                parametres,

                // ToDo: le vrai code de equals
                new ListDeclVar(),
                insts
        );
        equalsMethod.setAsm();

        ListDeclMethod objectMethods = new ListDeclMethod();
        objectMethods.add(equalsMethod);
        ClassBody objectBody = new ClassBody(new ListDeclField(),objectMethods);

        DeclClass res = new DeclClass(objectId, null, objectBody);
        try {
            res.addMember(equalsId.getName(), equalsDef);
        } catch (EnvironmentExp.DoubleDefException e) {
            /* Impossible de lancer cette erreur ici */
            throw new DecacInternalError(e.getMessage());
        }

        return res;
    }

    protected abstract void codeGenInitMethode(DecacCompiler compiler);

}
