package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.*;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tools.IndentPrintStream;
import java.io.PrintStream;

import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.ADDSP;
import fr.ensimag.ima.pseudocode.instructions.STORE;
import org.apache.commons.lang.Validate;

/**
 * @author gl52
 * @date 01/01/2025
 */
public class DeclVar extends AbstractDeclVar {

    
    final private AbstractIdentifier type;
    final private AbstractIdentifier varName;
    final private AbstractInitialization initialization;

    public DeclVar(AbstractIdentifier type, AbstractIdentifier varName, AbstractInitialization initialization) {
        Validate.notNull(type);
        Validate.notNull(varName);
        Validate.notNull(initialization);
        this.type = type;
        this.varName = varName;
        this.initialization = initialization;
    }

    @Override
    protected void verifyDeclVar(DecacCompiler compiler,
            EnvironmentExp localEnv, ClassDefinition currentClass)
            throws ContextualError {
        /* On créé la définition de la variable */
        Type declaredType = type.verifyType(compiler);
        if(declaredType.isVoid()){
            throw new ContextualError("Type of variable cannot be void",this.getLocation());
        }
        VariableDefinition def = new VariableDefinition(declaredType, getLocation());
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
                    "La variable " + varName.getName() + " est déjà déclarée !",
                    getLocation()
            );
        }

        /*
         * Toutes les variables seront forcément locales : deca n'autorise pas de variable globale.
         * Ainsi, elles seront toutes stockées sur la pile. On stockera simplement le décalage par rapport
         * à la local-base du bloc contenant la variable.
         */
        def.setOffset(localEnv.getVarOffset());
    }

    @Override
    public void codeGenDeclVar(DecacCompiler compiler) {
        /*
         * Il faut quoi qu'il arrive incrémenter le pointeur de pile.
         * Si la déclaration contient une initialisation, on la stocke à la bonne adresse.
         */
        compiler.addInstruction(new ADDSP(1));

        if (initialization.codeGenInitialization(compiler)) {
            GPRegister reg = compiler.getRegisterManager().popRegister();
            compiler.addInstruction(new STORE(reg, varName.getAdress()));
            compiler.getRegisterManager().switchPoppedRegisters();
        }
    }


    @Override
    public void decompile(IndentPrintStream s) {
        this.type.decompile(s);
        s.print(" ");
        this.varName.decompile(s);
        if (this.initialization.exists()) {
            s.print(" = ");
            this.initialization.decompile(s);
        }
        s.println(";");
    }

    @Override
    protected
    void iterChildren(TreeFunction f) {
        type.iter(f);
        varName.iter(f);
        initialization.iter(f);
    }
    
    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        type.prettyPrint(s, prefix, false);
        varName.prettyPrint(s, prefix, false);
        initialization.prettyPrint(s, prefix, true);
    }
}
