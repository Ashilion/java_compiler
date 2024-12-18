package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.PUSH;


/**
 * Arithmetic binary operations (+, -, /, ...)
 * 
 * @author gl52
 * @date 01/01/2025
 */
public abstract class AbstractOpArith extends AbstractBinaryExpr {

    public AbstractOpArith(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        /* On décore les sous arbres */
        Type leftType = getLeftOperand().verifyExpr(compiler, localEnv, currentClass);
        Type rightType = getRightOperand().verifyExpr(compiler, localEnv, currentClass);

        /* On vérifie que les expressions sont des nombres */
        if (!(leftType.isFloat() || leftType.isInt())) {
            throw new ContextualError(
                    "L'expression " + getLeftOperand().decompile() + " n'est pas un nombre",
                    getLeftOperand().getLocation()
            );
        }

        if (!(rightType.isFloat() || rightType.isInt())) {
            throw new ContextualError(
                    "L'expression " + getRightOperand().decompile() + " n'est pas un nombre",
                    getRightOperand().getLocation()
            );
        }

        /*
         * Les instructions arithmétiques d'ima ne s'appliquent qu'à des nombres
         * du même type (i.e entier avec entier ou float avec float).
         * Si les expressions n'ont pas le même type, on convertit celle qui est
         * un entier en float.
         *
         * On remplace le noeud concerné par un noed ConvFloat, par exemple:
         *
         *              OpArith                                  OpArith
         *                 │               devient:                 │
         *        ┌────────┴────────┐                      ┌────────┴────────┐
         *        │                 │                      │                 │
         *   Exp(type int)    Exp(type float)           CONVFLOAT      Exp(type float)
         *                                                 │
         *                                            Exp(type int)
         */
        if (leftType.isFloat() && rightType.isInt()) {
            setRightOperand(new ConvFloat(getRightOperand()));
            getRightOperand().verifyExpr(compiler, localEnv, currentClass);
        } else if (leftType.isInt() && rightType.isFloat()) {
            setLeftOperand(new ConvFloat(getLeftOperand()));
            getLeftOperand().verifyExpr(compiler, localEnv, currentClass);
        }

        /* Les opérandes ont donc forcément le même type */
        setType(getLeftOperand().getType());

        return getType();
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        /*
         * Le patron est toujours le même pour les opérateurs
         * arithmétiques:
         *  1 - On génère le résultat de l'opérande droit
         *  2 - On l'empile
         *  3 - On génère le résultat de l'opérande gauche
         *  4 - On applique l'opération (donc dans la sous-classe fille)
         */
        getRightOperand().codeGenInst(compiler);
        compiler.addInstruction(new PUSH(GPRegister.R1));
        getLeftOperand().codeGenInst(compiler);

        // Chaque classe fille implémentera sa partie spécifique

    }
}
