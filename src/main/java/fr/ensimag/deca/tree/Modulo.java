package fr.ensimag.deca.tree;

import fr.ensimag.deca.codegen.DivisionByZeroError;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.optim.ModCodeOptimManager;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.ima.pseudocode.BinaryInstructionDValToReg;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.REM;

import java.util.function.BiFunction;

/**
 *
 * @author gl52
 * @date 01/01/2025
 */
public class Modulo extends AbstractOpArith {

    public Modulo(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        /* Override ici car modulo n'est pertinent que sur des entiers */
        Type leftType = getLeftOperand().verifyExpr(compiler, localEnv, currentClass);
        Type rightType = getRightOperand().verifyExpr(compiler, localEnv, currentClass);

        if (!(leftType.sameType(rightType) && leftType.isInt())) {
            throw new ContextualError(
                    "Cannot use % operator between " + leftType.getName() + " and " + rightType.getName(),
                    getLocation()
            );
        }
        setType(compiler.environmentType.INT);

        return getType();
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        /* On essaie d'optimiser la génération de code */
        ModCodeOptimManager codeOptim = new ModCodeOptimManager(this, compiler);
        if (codeOptim.canOptimize() && codeOptim.perform(compiler)) return;

        /* On génère le code pour les opérandes droites et gauches */
        super.codeGenInst(compiler);

        // partie de droite le plus récent - libéré
        GPRegister rightReg = compiler.getRegisterManager().popRegister();
        // partie de gauche ou le resultat sera stocké - reste utilisé
        GPRegister leftReg = compiler.getRegisterManager().peekRegister();

        compiler.addInstruction(new REM(rightReg, leftReg));
        compiler.getErrorManager().addBOV(DivisionByZeroError.getInstance(), compiler);
        compiler.getRegisterManager().switchPoppedRegisters();
    }

    @Override
    public BiFunction<Integer, Integer, KnownValue<Integer>> getOperationInt() {
        return (a, b) -> new KnownValue<Integer>(a % b);
    }

    @Override
    public BiFunction<Float, Float, KnownValue<Float>> getOperationFloat() {
        throw new DecacInternalError(
                "[constant-folding] Impossible de faire un modulo entre deux floats"
        );
    }


    @Override
    protected String getOperatorName() {
        return "%";
    }

    /* On check avec le isKnownValue */
    @SuppressWarnings("unchecked")
    @Override       // Optimisation spécifique au Modulo, donc on override
    protected AbstractExpr tryConstantFolding(DecacCompiler compiler) {

        if (compiler.getCompilerOptions().getNoCheck()) { //seulement si on est en no check (car x peut etre égal à 0)
            if (getLeftOperand().equals(getRightOperand())) { // x%x=0
                return new KnownValue<Number>(0);
            }
        }
        AbstractExpr left = getLeftOperand().tryConstantFolding(compiler);
        AbstractExpr right = getRightOperand().tryConstantFolding(compiler);

        KnownValue<Integer> leftVal = null;
        KnownValue<Integer> rightVal = null;

        if (left != null && left.isKnownValue()) leftVal = (KnownValue<Integer>) left;
        if (right != null && right.isKnownValue()) rightVal = (KnownValue<Integer>) right;

        /* Si on connait les deux valeurs */
        if (leftVal != null && rightVal != null) {
            return applyOp(leftVal, rightVal);
        }


        /* Cas où seulement la valeur de la partie de droite est connue */
        if (rightVal != null) {
            /* Cas où la partie de droite est =1: la valeur sera donc celle de gauche */
            if (rightVal.getValue()==1) {
                return new KnownValue<>(0);
            }

        }

        if (left != null) {
            /* On remplace à gauche par la partie connue */
            replaceChildWith(getLeftOperand(), left);
        }

        if (right != null) {
            replaceChildWith(getRightOperand(), right);
        }

        /* On ne peut remplacer tout le noeud */
        return null;
    }

    @Override
    public Class<? extends BinaryInstructionDValToReg> getImaInstructionClass() {
        return REM.class;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Modulo comp = (Modulo) obj;
        if (getOperatorName().equals(comp.getOperatorName())) {
            return ((this.getLeftOperand().equals(comp.getLeftOperand()) && //d=d et g=g
                    this.getRightOperand().equals(comp.getRightOperand())));
        }
        return false;
    }
}
