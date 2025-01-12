package fr.ensimag.deca.optim;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tree.Multiply;

public abstract class MulCodeOptim extends OpArithCodeOptim {
    public MulCodeOptim(Multiply node, DecacCompiler compiler) {
        super(node, compiler);
    }
}
