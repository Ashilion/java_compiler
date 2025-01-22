package fr.ensimag.deca.optim;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tree.Plus;


public class AddCodeOptimManager extends CodeGenOptimManager {
    public AddCodeOptimManager(Plus node, DecacCompiler compiler) {
        super(node, compiler);

        /* ToDo: voir si on peut en faire d'autres */
        optims.add(new CommutativeOpArithCodeOptim(node, compiler));
    }
}
