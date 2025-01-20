package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.instructions.ADDSP;
import fr.ensimag.ima.pseudocode.instructions.BSR;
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

        /*
         * IMPORTANT: on compte le nombre total de méthodes qui vont être ajouté, et on
         * augmente le ptr de pile en conséquence.
         * Sinon ce qui est chargé sera écrasé par les variables locales...
         */
        int nbMethods = getList().size();
        for (AbstractDeclClass decl : getList()) {
            nbMethods += decl.className.getClassDefinition().getAllMethods().size();
        }
        compiler.getTstoManager().start(compiler);
        compiler.addInstruction(new ADDSP(nbMethods));
        compiler.getTstoManager().addPush(nbMethods);

        for (AbstractDeclClass decl : getList()) {
            decl.codeGenMethodTable(compiler);
        }

        /*
         * Fix pour que la LB soit au bon endroit quand on arrive dans le main.
         * Impossible de modifier LB directement
         */
        compiler.getTstoManager().addPush(2);
        compiler.addInstruction(new BSR(new Label("main")));
        compiler.addLabel(new Label("main"));
    }

    public void codeGenInitMethode(DecacCompiler compiler) {
        for (AbstractDeclClass decl : getList()) {
            decl.codeGenInitMethode(compiler);
        }
    }
}
