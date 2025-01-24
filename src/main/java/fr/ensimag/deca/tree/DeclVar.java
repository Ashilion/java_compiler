package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.*;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tools.IndentPrintStream;
import java.io.PrintStream;

import fr.ensimag.ima.pseudocode.GPRegister;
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
            throw new ContextualError(
                    "Type of variable" + varName.getName() + "cannot be void",
                    this.getLocation()
            );
        }
        VariableDefinition def = new VariableDefinition(declaredType, getLocation());
        varName.setDefinition(def);

        /* On vérifie l'initialisation */
        initialization.verifyInitialization(compiler, declaredType, localEnv, currentClass);

        /* Pour les warnings */
        if (initialization.exists()) def.setInitialized();

        /*
         * On essaie d'ajouter la variable au contexte courant en vérifiant qu'une variable du même nom
         * n'y est pas déjà déclarée.
         */
        try {
            localEnv.declare(varName.getName(), def);
        } catch (EnvironmentExp.DoubleDefException e) {
            throw new ContextualError(
                    "Variable " + varName.getName() + " is already declared.",
                    getLocation()
            );
        }

        currentEnv = localEnv;
    }

    @Override
    public void codeGenDeclVar(DecacCompiler compiler) {
        /*
         * Si les optimisations sont activées et que le variable n'est jamais utilisée,
         * on peut supprimer sa déclaration.
         */
        if (compiler.getCompilerOptions().getOptimLevel() > 0 && !varName.getExpDefinition().isUsed()) {
            if (initialization.exists()) {
                Initialization init = (Initialization) initialization;
                if (init.getExpression().isRemovable()) return;
            }
        }

        /*
         * Toutes les variables seront forcément locales : deca n'autorise pas de variable globale.
         * Ainsi, elles seront toutes stockées sur la pile. On stockera simplement le décalage par rapport
         * à la local-base du bloc contenant la variable.
         */
        VariableDefinition def = varName.getVariableDefinition();
        if (!def.hasOffset()) def.setOffset(currentEnv.getVarOffset());
        // varName.getVariableDefinition().setOffset(currentEnv.getVarOffset());

        /*
         * Il faut quoi qu'il arrive incrémenter le pointeur de pile.
         * Si la déclaration contient une initialisation, on la stocke à la bonne adresse.
         */
        compiler.addInstruction(new ADDSP(1));
        compiler.getTstoManager().addPush();

        if (initialization.codeGenInitialization(compiler)) {
            GPRegister reg = compiler.getRegisterManager().popRegister();

            RegisterOffset varAdr = (RegisterOffset) varName.getAdress();
            compiler.addInstruction(new STORE(reg, varAdr));
            compiler.getRegisterManager().switchPoppedRegisters();
        }
    }

    EnvironmentExp currentEnv;


    protected void optimizeBasic(DecacCompiler compiler) {
        if (!initialization.exists()) return;
        initialization.optimizeBasic(compiler);

        AbstractExpr initExpr = ((Initialization) initialization).getExpression();
        if (initExpr.isKnownValue()) {
            KnownValue<?> value = (KnownValue<?>) initExpr;
            varName.getExpDefinition().setConstantValue(value);
        }
    }

    @Override
    public ListInst deadCodeRemoval(DecacCompiler compiler) {
        /* On doit supprimer l'instruction donc liste vide */
        boolean cond = !varName.getExpDefinition().isUsed();

        if (initialization.exists()) {
            Initialization init = (Initialization) initialization;
            cond &= init.getExpression().isRemovable();
        }
        return cond ? new ListInst() : null;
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
