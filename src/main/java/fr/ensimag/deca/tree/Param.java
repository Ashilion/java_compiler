package fr.ensimag.deca.tree;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.tools.IndentPrintStream;

import java.io.PrintStream;

public class Param extends Tree{


    private AbstractIdentifier type;
    private AbstractIdentifier identifier;

    public AbstractIdentifier getIdentifier() {
        return identifier;
    }

    public AbstractIdentifier getType() {
        return type;
    }

    public Param(AbstractIdentifier type, AbstractIdentifier identifier) {
        this.type = type;
        this.identifier = identifier;
    }

    public void verifyParamMember(DecacCompiler compiler, int offset) throws ContextualError {
        Type declaredType = type.verifyType(compiler);
        if(declaredType.isVoid()){
            throw new ContextualError("Type of parameters cannot be void",this.getLocation());
        }
        ParamDefinition def = new ParamDefinition(declaredType, getLocation());
        def.setOffset(offset);
        identifier.setDefinition(def);
    }

    public void verifyParam(DecacCompiler compiler , EnvironmentExp paramEnv) throws ContextualError {
        /*
         * On essaie d'ajouter le paramètre au contexte courant en vérifiant qu'un paramètre  du même nom
         * n'y est pas déjà déclarée.
         */
        try {
            paramEnv.declare(identifier.getName(), identifier.getExpDefinition());
        } catch (EnvironmentExp.DoubleDefException e) {
            throw new ContextualError(
                    "Le paramètre " + identifier.getName() + " est déjà déclaré !",
                    getLocation()
            );
        }

        //todo positionner l'offset au bon endroit
    }

    @Override
    public void decompile(IndentPrintStream s) {
        type.decompile(s);
        s.print(" ");
        identifier.decompile(s);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        type.prettyPrintChildren(s,prefix);
        identifier.prettyPrintChildren(s,prefix);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        type.iterChildren(f);
        identifier.iterChildren(f);
    }
}
