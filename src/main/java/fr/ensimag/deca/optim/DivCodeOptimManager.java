package fr.ensimag.deca.optim;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tree.Divide;

public class DivCodeOptimManager extends CodeGenOptimManager {
    public DivCodeOptimManager(Divide node, DecacCompiler compiler) {
        super(node, compiler);

        // ToDo: optims sur les divisions par des puissances de 2
        optims.add(new ConstantOpCodeOptim(node, compiler));
        optims.add(new DivByPow2CodeOptim(node, compiler));
    }
}
