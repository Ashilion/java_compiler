package fr.ensimag.deca.tree;

import fr.ensimag.deca.codegen.CastError;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.instructions.BOV;
import fr.ensimag.ima.pseudocode.instructions.FLOAT;

/**
 * Conversion of an int into a float. Used for implicit conversions.
 * 
 * @author gl52
 * @date 01/01/2025
 */
public class ConvFloat extends AbstractUnaryExpr {
    public ConvFloat(AbstractExpr operand) {
        super(operand);
    }
    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) {

        /* Ne fonctionne que sur des expressions entières */
        if (!getOperand().getType().isInt()) {
            /* erreur interne */
            throw new DecacInternalError(
                    "appel d'un cast implicite sur autre chose qu'un int"
            );
        }
        setType(compiler.environmentType.FLOAT);

        return getType();
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        /* Il suffit de générer l'expression et de la convertir */
        getOperand().codeGenInst(compiler);

        GPRegister reg = compiler.getRegisterManager().peekRegister();
        compiler.addInstruction(new FLOAT(reg, reg));

        /* Si jamais il y a une erreur de cast */
        compiler.getErrorManager().addBOV(CastError.getInstance(), compiler);
    }

    /*
     * On peut suppress les warning car on utilse isKnownValue() dans le
     * tryConstantFolding pour être certain que val est un KnownValue.
     */
    @SuppressWarnings("unchecked")
    @Override
    public KnownValue<?> applyOp(AbstractExpr val) {
        /* Le type de la valeur ne peut que être entier */
        KnownValue<Integer> value = (KnownValue<Integer>) val;

        return new KnownValue<Float>((float) value.getValue());
    }


    @Override
    protected String getOperatorName() {
        return "/* conv float */";
    }

    @Override
    public boolean equals(Object obj) {
        System.out.print("equals convfloat");
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ConvFloat comp = (ConvFloat) obj;
        if (getOperatorName().equals(comp.getOperatorName())) {
            return this.getOperand().equals((comp.getOperand()));
        }
        return false;
    }

}
