package fr.ensimag.deca.optim;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tree.Multiply;


public class MulCodeOptimManager extends CodeGenOptimManager {
    public MulCodeOptimManager(Multiply node, DecacCompiler compiler) {
        super(node, compiler);

        /* Les différentes optimisations possible pour le MUL */
        optims.add(new UnfoldMulCodeOptim(node, compiler));
        optims.add(new CommutativeOpArithCodeOptim(node, compiler));
    }
}
