package fr.ensimag.deca.optim;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tree.Minus;

public class MinusCodeOptimManager extends CodeGenOptimManager {
    public MinusCodeOptimManager(Minus node, DecacCompiler compiler) {
        super(node, compiler);

        optims.add(new ConstantOpCodeOptim(node, compiler));
    }
}
