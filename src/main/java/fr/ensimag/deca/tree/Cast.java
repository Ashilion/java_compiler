package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.CastImpossibleError;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.*;
import fr.ensimag.ima.pseudocode.instructions.*;

public class Cast extends AbstractBinaryExpr {
    private Type exprType;
    private boolean isTrivial = false;

    public Cast(AbstractIdentifier leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
                           ClassDefinition currentClass) throws ContextualError {
        /* On vérifie que le type du cast existe */
        Type targetType = getLeftOperand().verifyType(compiler);

        AbstractExpr expr = getRightOperand();
        this.exprType = expr.verifyExpr(compiler, localEnv, currentClass);

        /* Si on fait (Foo) (new Foo()) par exemple */
        if (exprType.sameType(targetType)) {
            this.isTrivial = true;
            setType(targetType);
            return targetType;
        }

        /* Cas spécifiques pour les cast int/float */
        if (targetType.isInt() && exprType.isFloat()) {
            /* On remplace le noeud droit par un noeud ConvInt */
            ConvInt conv = new ConvInt(expr);
            conv.verifyExpr(compiler, localEnv, currentClass);
            replaceChildWith(expr, conv);
            this.isTrivial = true;

        } else if (targetType.isFloat() && exprType.isInt()) {
            ConvFloat conv = new ConvFloat(expr);
            conv.verifyExpr(compiler, localEnv, currentClass);
            replaceChildWith(expr, conv);
            this.isTrivial = true;

        } else if (targetType.isClass() && exprType.isClassOrNull()) {
            /* Si l'expression est "null" on peut faire le cast */
            if (exprType.isNull()) {
                this.isTrivial = true;
                setType(targetType);
                return targetType;
            }

            ClassDefinition targetDef = getLeftOperand().getClassDefinition();
            ClassType targetClsType = targetDef.getType();
            ClassType exprClsType = expr.getType().asClassType(
                    expr.decompile() + " is not a class",
                    expr.getLocation()
            );

            /*
             * Pour (Foo) bar, avec bar de type Bar, si Bar est une sous-classe
             * de Foo, il n'y a rien à faire.
             *
             * Sinon on a potentiellement quelque chose de cette forme:
             * avec les classes: class A, class B extends A, class C extends B
             *
             * A a = (A) new C();
             * A a2 = (B) a;        // ici type(a) (= A) n'est pas subtype de B
             */
            this.isTrivial = exprClsType.isSubClassOf(targetClsType);
            if(!this.isTrivial && !targetClsType.isSubClassOf(exprClsType)){
                throw new ContextualError(
                        "Cannot cast " + expr.decompile() + " to " + targetType,
                        getLocation()
                );
            }
        } else {
            throw new ContextualError(
                    "Cannot cast " + expr.decompile() + " to " + targetType,
                    getLocation()
            );
        }

        setType(targetType);
        return targetType;
    }

    @Override
    protected AbstractExpr tryConstantFolding(DecacCompiler compiler) {
        return null;
    }

    @Override
    public KnownValue<?> applyOp(AbstractExpr leftVal, AbstractExpr rightVal) {
        return null;
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        /* On génère l'expression */
        getRightOperand().codeGenInst(compiler);

        /* Rien à faire si le cast est trivial */
        if (this.isTrivial) {
            return;
        }

        GPRegister exprValue = compiler.getRegisterManager().peekRegister();

        /*
         * On copie la valeur de l'expression dans un registre temporaire.
         * On se permet d'utiliser R0 car il n'y a aucun appel de méthode
         * dans la boucle qui suit.
         */
        GPRegister exprMethodTable = Register.R0;
        compiler.addInstruction(new LOAD(exprValue, exprMethodTable));

        /*
         * Sinon on vérifie dynamiquement:
         * On accède à la table des méthodes et on compare avec
         * celle de target.
         */
        ClassDefinition targetDef = getLeftOperand().getClassDefinition();
        GPRegister targetMethTable = Register.R1;
        compiler.addInstruction(new LEA(new RegisterOffset(targetDef.getIndex(), Register.GB), Register.R1));

        /*
         * Boucle qui redescend à travers la table des méthodes pour déterminer
         * si l'expression est une sous-classe du type ou pas.
         * (Foo) (new Bar())
         */
        Label castStart = compiler.getLabelManager().getCastLabels().getCastStart();
        Label castValid = compiler.getLabelManager().getCastLabels().getCastValid();

        /* Début de la boucle */
        compiler.addLabel(castStart);
        RegisterOffset tmp = new RegisterOffset(0, exprMethodTable);
        compiler.addInstruction(new LOAD(tmp, exprMethodTable));

        /* On compare à la table des méthodes actuelles */
        compiler.addInstruction(new CMP(targetMethTable, exprMethodTable));
        compiler.addInstruction(new BEQ(castValid));

        /* On regarde si c'est null, si oui -> impossible de cast */
        compiler.addInstruction(new CMP(new NullOperand(), exprMethodTable));
        compiler.addInstruction(new BNE(castStart));

        /* On lève l'erreur */
        compiler.getErrorManager().addBRA(CastImpossibleError.getInstance(), compiler);

        compiler.addLabel(castValid);
    }

    @Override
    public AbstractIdentifier getLeftOperand() {
        return (AbstractIdentifier) super.getLeftOperand();
    }


    @Override
    protected String getOperatorName() {
        return "(" + getLeftOperand().getName().getName() + ")";
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print("(");
        getLeftOperand().decompile(s);
        s.print(")");
        s.print(" (");
        getRightOperand().decompile(s);
        s.print(")");
    }
}
