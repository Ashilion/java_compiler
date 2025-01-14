package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.tools.IndentPrintStream;
import org.apache.log4j.Logger;

import java.io.PrintStream;

/**
 *
 * @author gl52
 * @date 01/01/2025
 */
public class ListDeclClass extends TreeList<AbstractDeclClass> {
    private static final Logger LOG = Logger.getLogger(ListDeclClass.class);
    
    @Override
    public void decompile(IndentPrintStream s) {
        for (AbstractDeclClass c : getList()) {
            c.decompile(s);
            s.println();
        }
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        for (AbstractDeclClass c : getList()) {
            c.prettyPrintChildren(s,prefix);
        }
    }

    /**
     * Pass 1 of [SyntaxeContextuelle]
     */
    void verifyListClass(DecacCompiler compiler) throws ContextualError {
        LOG.debug("verify listClass: start");
        for (AbstractDeclClass i : getList()) {
            i.verifyClass(compiler);
        }
//        LOG.debug("verify listClass: end");
    }

    /**
     * Pass 2 of [SyntaxeContextuelle]
     */
    public void verifyListClassMembers(DecacCompiler compiler) throws ContextualError {
        LOG.debug("verify listClassMembers: start");
        int cpt = 3; // 1 pour null / object ; 2 pour equals
        for (AbstractDeclClass i : getList()) {
            i.verifyClassMembers(compiler);
            i.setIndex(cpt);
            cpt+=i.className.getClassDefinition().getAllMethods().size()+1;
        }
        LOG.debug("verify listClassMembers: End");

    }
    
    /**
     * Pass 3 of [SyntaxeContextuelle]
     */
    public void verifyListClassBody(DecacCompiler compiler) throws ContextualError {
        for (AbstractDeclClass i : getList()) {
            i.verifyClassBody(compiler);
        }
    }

    public void codeGenMethodTable(DecacCompiler compiler) {
        addFirst(compiler.getObjectClass());
        for (AbstractDeclClass decl : getList()) {
            decl.codeGenMethodTable(compiler);
        }
    }

    public void codeGenInitMethode(DecacCompiler compiler) {
        for (AbstractDeclClass decl : getList()) {
            decl.codeGenInitMethode(compiler);
        }
    }
}
