package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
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
    protected void verifyDeclField(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass) throws ContextualError {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void codeGenDeclField(DecacCompiler compiler) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
