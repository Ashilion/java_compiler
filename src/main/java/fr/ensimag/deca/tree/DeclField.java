package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.tools.IndentPrintStream;
import org.apache.commons.lang.Validate;

import java.io.PrintStream;

public class DeclField extends AbstractDeclField{

    final private AbstractIdentifier type;
    final private AbstractIdentifier varName;
    final private AbstractInitialization initialization;
    final private Visibility visibility;

    public DeclField(AbstractIdentifier type, AbstractIdentifier varName, AbstractInitialization initialization, Visibility visibility) {
        Validate.notNull(type);
        Validate.notNull(varName);
        Validate.notNull(initialization);
        this.type = type;
        this.varName = varName;
        this.initialization = initialization;
        this.visibility = visibility;
    }

    @Override
    public void decompile(IndentPrintStream s) {
        // TODO : afficher la visibility
        type.decompile(s);
        s.print(" ");
        varName.decompile(s);
        if (this.initialization.exists()){
            s.print(" = ");
            initialization.decompile(s);
        }
        s.print(";");
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        // TODO : afficher la visibility
        type.prettyPrintChildren(s, prefix);
        varName.prettyPrintChildren(s, prefix);
        initialization.prettyPrintChildren(s, prefix);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        // TODO : afficher la visibility
        type.iterChildren(f);
        varName.iterChildren(f);
        initialization.iterChildren(f);
    }

    @Override
    protected void verifyDeclField(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass, int index) throws ContextualError {
        /* On créé la définition de l'attribut */
        Type declaredType = type.verifyType(compiler);

        if(declaredType.isVoid()){
            throw new ContextualError("Type of variable cannot be void",this.getLocation());
        }
        FieldDefinition def = new FieldDefinition(declaredType, getLocation(), visibility, currentClass,index);// index ???
        varName.setDefinition(def);

        /* On vérifie l'initialisation */
        initialization.verifyInitialization(compiler, declaredType, localEnv, currentClass);

        /* Pour les warnings */
        if (initialization.exists()) varName.setInitialized();

        /*
         * On essaie d'ajouter la variable au contexte courant en vérifiant qu'une variable du même nom
         * n'y est pas déjà déclarée.
         */
        try {
            localEnv.declare(varName.getName(), def);
        } catch (EnvironmentExp.DoubleDefException e) {
            throw new ContextualError(
                    "L'attribut " + varName.getName() + " est déjà déclaré !",
                    getLocation()
            );
        }
    }

    @Override
    public void codeGenDeclField(DecacCompiler compiler) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
