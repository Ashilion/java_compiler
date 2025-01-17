package fr.ensimag.deca.codegen;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.POP;
import fr.ensimag.ima.pseudocode.instructions.PUSH;
import org.apache.log4j.Logger;

import java.util.LinkedList;

public class RegisterManager {
    private static final Logger log = Logger.getLogger(RegisterManager.class);
    private GPRegister[] registers; // tous les registres existant

    /*
     * usedRegisters sera utilisé comme remplacement de la pile:
     * Tant qu'il y a des registres disponibles, on les utilise pour simuler une pile
     * (on met dans R2, puis R3, etc.)
     *
     * Une fois que tous les registre sont utilisés, on applique une politique LRU
     * pour déplacer un registre dans la vraie pile. Ce registre est donc re-disponible
     * et est réempilé au sommet de la "fausse" pile. Une fois qu'il est libéré, si nécessaire
     * on remet la valeur qui avait été empilée dans le bon registre, puis on replace ce registre tout
     * en bas de la pile (usedRegisters est à la fois une pile et une file de priorité).
     *
     * │          │
     * │          │
     * ├──────────┤ ◄──── head / nouveau
     * │   RMAX   │
     * ├──────────┤
     * │          │
     * │   ....   │
     * │          │
     * ├──────────┤
     * │    R3    │
     * ├──────────┤
     * │    R2    │
     * └──────────┘ ◄────tails / ancien
     */
    public LinkedList<GPRegister> usedRegisters;
    private int nbPushed; // nombre de registres mis dans la stack
    private final DecacCompiler compiler; // compiler pour l
    private LinkedList<GPRegister> poppedRegisters;

    public RegisterManager(int nbRegisters, DecacCompiler compiler) {
        registers = new GPRegister[nbRegisters];
        nbPushed = 0;
        this.compiler = compiler;
        this.usedRegisters = new LinkedList<>();
        this.poppedRegisters = new LinkedList<>();

        /* R0 et R1 ne sont pas gérés ici */
        registers[0] = null;
        registers[1] = null;

        /* On créé les registres de R2 à RMAX */
        for (int i = 2; i < nbRegisters; i++) {
            registers[i] = new GPRegister("R" + i, i);
        }
    }

    /**
     * @return le registre le plus récent
     */
    public GPRegister popRegister() {
        GPRegister res = usedRegisters.pop();

        /* Il faudra remettre la bonne valeur dans le registre */
        if (nbPushed > 0) {
            /*
             * Si on a du push des valeurs dans la pile, il faudra remettre
             * cette valeur dans le registre que l'on est entrain de libérer
             * On ne le fait pas tout de suite (sinon la valeur actuelle du registre
             * serait immédiatement perdue). Une fois que la valeur du registre
             * retourné a été "consommée", il faudra y remettre sa valeur originelle
             * (qui est dans la pile) en utilisant `switchPoppedRegisters`
             */
            usedRegisters.add(res);
            poppedRegisters.add(res);
            nbPushed--;
        } else res.setIsUsed(false);

        return res;
    }


    public void switchPoppedRegisters() {
        if (!poppedRegisters.isEmpty()) {
            GPRegister reg = poppedRegisters.pop();
            compiler.addInstruction(new POP(reg));
            compiler.getTstoManager().addPop();
        }
    }

    public GPRegister peekRegister() {
        return usedRegisters.isEmpty() ? getAvailableRegister() : usedRegisters.peek();
    }

    public GPRegister getAvailableRegister() {
        /*
         * On cherche parmi les registres utilisés pour stocker des sous-expression.
         * Si on en trouve un libre, on le marque comme utilisé et on le retourne.
         */
        for (int i = 2; i < registers.length; i++) {
            GPRegister reg = registers[i];
            if (!reg.isUsed()) {
                reg.setIsUsed(true);
                usedRegisters.push(reg);

                return reg;
            }
        }

        /*
         * Si on a pas trouvé de registre , on trouve le plus ancien on le push
         * dans la pile puis on renvoie le registre qui vient d'être libéré.
         * Le registre le + ancien est simplement le + bas dans la pile.
         */
        GPRegister ancien = usedRegisters.removeLast();
        compiler.addInstruction(new PUSH(ancien));
        compiler.getTstoManager().addPush();
        ancien.setIsUsed(true);
        usedRegisters.push(ancien);
        nbPushed++;

        return ancien;
    }

    private void setAllAvailable() {
        for (int i = 2; i < registers.length; i++) {
            GPRegister reg = registers[i];
            reg.setIsUsed(false);
        }
        usedRegisters.clear();
    }

    public int countUsedRegisters() {
        return usedRegisters.size();
    }


    public void contextSwitchStart() {
        /*
         * Pour l'instant on sauvegarde tous les registres afin de ne
         * pas avoir à modifier notre code existant en distinguant le
         * cas où nous sommes dans une fonction ou pas.
         */
        for (int i = 2; i < registers.length; i++) {
            compiler.addInstruction(new PUSH(registers[i]));
            compiler.getTstoManager().addPush();
        }

        /* Plus aucun registre n'est utilisé */
        setAllAvailable();
    }

    public void contextSwitchEnd() {
        for (int i = registers.length - 1; i >= 2; i--) {
            compiler.addInstruction(new POP(registers[i]));
            compiler.getTstoManager().addPop();
        }
    }

    public boolean checkNoLeak(String scopeName) {
        Logger logger = Logger.getLogger(RegisterManager.class);
        if (usedRegisters.isEmpty()) {
            logger.info("All registers are freed for scope " + scopeName);
            return true;
        }

        logger.info(usedRegisters.size() + " registers aren't freed in scope " + scopeName + " -> " + usedRegisters);
        return false;
    }

    public boolean checkNoLeak() {
        Logger logger = Logger.getLogger(RegisterManager.class);
        if (usedRegisters.isEmpty()) {
            logger.info("All registers are freed");
            return true;
        }

        logger.info(usedRegisters.size() + " registers aren't freed -> " + usedRegisters);
        return false;
    }
}
