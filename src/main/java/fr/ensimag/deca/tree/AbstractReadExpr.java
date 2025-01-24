package fr.ensimag.deca.tree;


import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.IoError;
import fr.ensimag.ima.pseudocode.NullaryInstruction;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.instructions.LOAD;

/**
 * read...() statement.
 *
 * @author gl52
 * @date 01/01/2025
 */
public abstract class AbstractReadExpr extends AbstractExpr {

    public AbstractReadExpr() {
        super();
    }

    public abstract NullaryInstruction getInstruction();

    @Override
    public boolean isRemovable() {
        return false;
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        compiler.addInstruction(getInstruction());
        compiler.getErrorManager().addBOV(IoError.getInstance(), compiler);

        /* On stocke dans un registre disponible */
        compiler.addInstruction(new LOAD(Register.R1, compiler.getRegisterManager().getAvailableRegister()));
    }

    @Override
    protected AbstractExpr tryConstantFolding(DecacCompiler compiler) {
        return null;
    }
}
