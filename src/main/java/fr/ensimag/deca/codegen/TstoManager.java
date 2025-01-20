package fr.ensimag.deca.codegen;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.instructions.TSTO;

public class TstoManager {
    private int compteur = 0;
    private int maxCompteur = 0;

    private int lineToInsertTsto ;

    private int tailleContextSwitch;

    public void setTailleContextSwitch(int tailleContextSwitch) {
        this.tailleContextSwitch = tailleContextSwitch;
    }

    public void start(DecacCompiler compiler) {
        lineToInsertTsto = compiler.getSizeProgram();
    }

    public void resetCompteur() {
        compteur = 0;
        maxCompteur = 0;
    }

    public void addPush() {
        compteur++;
        if (compteur > maxCompteur) {
            maxCompteur = compteur;
        }
    }

    public void addPush(int number) {
        compteur+=number;
        if (compteur > maxCompteur) {
            maxCompteur = compteur;
        }
    }

    public void addPop() {
        compteur--;
    }

    public void addPop(int number) {
        compteur-=number;
    }

    /**
     * Génère le code du TSTO avec le BOV avec le max de push au cours de la méthode (push ajoute 1,  pop retire un)
     * @param compiler
     */
    public void genCodeTsto(DecacCompiler compiler){
        if(maxCompteur+tailleContextSwitch == 0) return;
        compiler.insertInstruction(new TSTO(maxCompteur+tailleContextSwitch), lineToInsertTsto);
        compiler.getErrorManager().addBOV(StackOverflowError.getInstance(), compiler ,lineToInsertTsto+1);
        resetCompteur();
    }
}
