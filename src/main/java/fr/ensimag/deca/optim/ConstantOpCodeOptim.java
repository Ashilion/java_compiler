package fr.ensimag.deca.optim;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.deca.tree.AbstractExpr;
import fr.ensimag.deca.tree.AbstractOpArith;
import fr.ensimag.deca.tree.KnownValue;
import fr.ensimag.ima.pseudocode.*;

import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;

public class ConstantOpCodeOptim extends OpArithCodeOptim {
    protected Number knownValue;
    protected Class<? extends BinaryInstructionDValToReg> cls;

    protected ConstantOpCodeOptim(AbstractOpArith node, DecacCompiler compiler) {
        super(node, compiler);

        /* Pour calculer le coût */
        canOptimize();
    }

    @Override
    public boolean canOptimize() {
        /* Activée avec -O1 minimum */
        if (compiler.getCompilerOptions().getOptimLevel() < 1) return false;

        KnownValue<?> known = (KnownValue<?>) getKnownChild();

        /* Aucun des deux noeuds fils n'est connu, impossible d'optimiser */
        if (known == null) return false;

        /*
         * On ne peut optimiser que si le fils de droite est connu, à cause
         * de la non-commutativité de certains opérateurs.
         * (voir CommutativeOpArithCodeOptim pour les autres)
         * Par exemple:
         * x / 3 qui de base est généré en:
         * ; Rm <- valeur de x
         * LOAD #3, Rm + 1
         * DIV Rm + 1, Rm
         *
         * Devient
         * ; Rm <- x
         * DIV #3, Rm
         */
        if (known != getOpArithNode().getRightOperand()) return false;

        knownValue = (Number) known.getValue();

        /*
         * Le coût est simple à calculer:
         *  - Le coût de l'opérateur
         *  - 2 cycles pour le #n avec n la valeur
         */
        AbstractOpArith opArith = getOpArithNode();
        cls = opArith.getImaInstructionClass();

        int cost = 0;
        try {
            cost = (int) cls.getField("BASE_COST").get(null);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            throw new DecacInternalError(e.getMessage());
        }

        /* + 2 pour le #n */
        cycleCost = cost + 2;
        return true;
    }

    @Override
    public boolean perform(DecacCompiler compiler) {
        if (!canOptimize()) return false;

        /* On génère la valeur inconnue */
        AbstractOpArith opArith = getOpArithNode();
        AbstractExpr unknown = getUnknownChild();
        opArith.codeGenChild(unknown, compiler);
        GPRegister xReg = compiler.getRegisterManager().peekRegister();

        /* On applique directement l'opération sur le même registre */
        try {
            if (unknown.getType().isInt()) {
                ImmediateInteger val = new ImmediateInteger(knownValue.intValue());
                compiler.addInstruction(cls.getConstructor(DVal.class, GPRegister.class).newInstance(val, xReg));
            } else {
                ImmediateFloat val = new ImmediateFloat(knownValue.floatValue());
                compiler.addInstruction(cls.getConstructor(DVal.class, GPRegister.class).newInstance(val, xReg));
            }

        } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                 NoSuchMethodException e) {
            throw new DecacInternalError(Arrays.toString(e.getStackTrace()));
        }

        return true;
    }
}
