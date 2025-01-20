package fr.ensimag.deca.tree;

import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.ima.pseudocode.DAddr;

public abstract class AbstractDotOperation extends AbstractIdentifier{
    @Override
    public boolean isDotOperation() {
        return true;
    }

    @Override
    public DAddr getAdress() {
        throw new DecacInternalError("Impossible de getAdress pour un DotOperation");
    }
}
