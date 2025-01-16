package fr.ensimag.deca.tree;

import fr.ensimag.deca.codegen.RegisterManager;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;

/**
 * 
 * @author gl52
 * @date 01/01/2025
 */
public class ListInst extends TreeList<AbstractInst> {

    /**
     * Implements non-terminal "list_inst" of [SyntaxeContextuelle] in pass 3
     * @param compiler contains "env_types" attribute
     * @param localEnv corresponds to "env_exp" attribute
     * @param currentClass 
     *          corresponds to "class" attribute (null in the main bloc).
     * @param returnType
     *          corresponds to "return" attribute (void in the main bloc).
     */    
    public void verifyListInst(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass, Type returnType)
            throws ContextualError {
        for (AbstractInst i : getList()) {
            i.verifyInst(compiler, localEnv, currentClass, returnType);
        }
    }

    public void codeGenListInst(DecacCompiler compiler) {
        for (AbstractInst i : getList()) {
            i.codeGenInst(compiler);

            /*
             * Pour éviter les "fuites" de registres.
             * Par exemple pour l'instruction suivante:
             * 2 + 3;
             *
             * Si on ne détecte pas que le résultat de 2 + 3; n'est pas utilisé on
             * va indéfiniment considérer le registre qui contient le résultat comme utilisé.
             * -> Donc "fuite mémoire" de registres.
             */
            RegisterManager regManager = compiler.getRegisterManager();
            if (i.isExpression() && regManager.countUsedRegisters() > 0) {
                regManager.popRegister();
                regManager.switchPoppedRegisters();
            }
        }
    }

    @Override
    public void decompile(IndentPrintStream s) {
        for (AbstractInst i : getList()) {
            i.decompileInst(s);
            s.println();
        }
    }

//    @Override
//    protected void prettyPrintChildren(PrintStream s, String prefix) {
//        for (AbstractInst i : getList()) {
//            i.prettyPrintChildren(s,prefix);
//        }
//    }
}
