package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.tools.IndentPrintStream;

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
        if (classDef == null) {
            throw new ContextualError(
                    "Le type " + className.getName() + " n'est pas déclaré",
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
}
