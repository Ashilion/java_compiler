package fr.ensimag.deca.optim;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tree.KnownValue;
import fr.ensimag.deca.tree.Multiply;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.ADD;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.SHL;

public class UnfoldMulCodeOptim extends MulCodeOptim {
    private int knownValue;
    private boolean isPowerOf2;

    /*
     * Coût normal d'une multiplication entre une valeur n
     * connue et une sous-expression x inconnue à la compilation.
     * Le code est le suivant:
     * ; Générer la sous-expression x dans Rm
     * ; MUL #n, Rm
     *
     * Donc 20 cycles pour le MUL et 2 pour le #n
     */
    private static final int DFT_COST = 22;

    public UnfoldMulCodeOptim(Multiply node, DecacCompiler compiler) {
        super(node, compiler);
    }

    @Override
    public boolean canOptimize() {
        KnownValue<?> known = (KnownValue<?>) getKnownChild();

        /* Aucun des deux noeuds fils n'est connu, impossible d'optimiser */
        if (getKnownChild() == null) return false;

        /* Si c'est un float, on regarde si c'est également un int */;
        if (known.isFloat()) {
            float tmp = (float) known.getValue();

            /* On essaie de convertir, si c'est impossible on ne peut pas optimiser */
            if (tmp == (int) tmp) knownValue = (int) tmp;
            else return false;
        } else knownValue = (int) known.getValue();

        /*
         * Le MUL coûte 20 cycles à réaliser, et le ADD seulement 2.
         * Ainsi si on a x * 4 avec x une sous-expression dont la
         * valeur est inconnue à la compilation on a le programme
         * suivant en "pseudo-code" ima:
         *
         * ; Générer le code pour x, le résultat est dans Rm
         * MUL #4, Rm
         *
         * Analyse du coût:
         *  - 20 cycles pour le MUL
         *  - 2 cycles pour le #n
         *  - 0 cycles pour le Rm
         *  -----------------------------------------------
         *    22 cycles
         *
         * Peut se transformer en x + x + x + x
         * ; Générer le code pour x, le résultat est dans Rm
         * LOAD Rm, Rn      ; Copie de x dans Rn (Rn dispo)
         * ADD Rn, Rm
         * ADD Rn, Rm
         * ; ... n - 1 fois
         * ADD Rn, Rm
         *
         * Analyse du coût:
         *  - 2 cycles pour copier la valeur de x
         *  - n * 2 - 2 cycles pour les ADD
         * --------------------------------------
         *    2n cycles
         *
         * Ainsi la transformation du * en plusieurs + est rentable
         * ssi n < 11.
         *
         * On peut encore + optimiser ceci en réduisant le nombre
         * d'addition en utilisant le même principe que l'exponentiation
         * rapide.
         * Par exemple avec ce que nous venons de dire, on optimiserait pas
         * l'expression 13 * x (car 13 >= 11).
         *
         * Or 13 = 8 + 4 + 1 = 2^3 + 2^2 + 2^0
         * Donc 13 * x = 8 * x + 4 * x + x
         *
         * On pose:
         * x0 = x                       LOAD Rm, Rn ; Copie de x dans Rn
         * x1 = x0 + x0 = 2 * x
         * x2 = x1 + x1 = 4 * x
         * x3 = x2 + x2 = 8 * x
         * (en ima les shift coutent autant que les ADD, donc on peut utiliser
         * les 2 sans que cela ne change grand chose).
         *
         * Donc 13 = x0 + x2 + x3, réalisé en 5 additions, 5 < 11 donc rentable.
         *
         * Le nombre A d'addition nécessaire est:
         * A = w(n) - 1 + msb(n)
         * Avec w() le poids de Hamming et msb() le numéro du bit de poids
         * fort (en démarrant à 0).
         * Par exemple w(13) = 3 et msb(13) = 3
         *             w(17) = 2 et msb(17) = 4
         *
         * L'optimisation n'est donc pas rentable quand:
         * w(n) + msb(n) < 11
         *
         * Exemple en pseudocode ima pour 13 * x:
         * ; Générer le code pour x, le résultat est dans Rm
         *                          ; Début des calculs intermédiaires
         * LOAD Rm, Rm + 1          ;
         * SHL  Rm + 1              ; Rm + 1 <- x0 + x0 = x1
         *                          ; Pas besoin de stocker x1
         * SHL  Rm + 1              ; Rm + 1 <- x1 + x1 = x2
         * LOAD Rm + 1, Rm + 2      ; Rm + 2 <- x2;
         * SHL  Rm + 2              ; Rm + 2 <- x2 + x2 = x3
         *                          ; Fin des calculs intermédiaires
         *                          ; Calcul final
         * ADD Rm + 2, Rm + 1       ; Rm + 1 <- x3 + x2
         * ADD Rm + 1, Rm           ; Rm <- x3 + x2 + x0 = 13 * x
         *
         * Analyse du coût:
         *  - 2 * (w(n) - 1) pour les LOAD (valeurs intermédiaires à stocker)
         *  - 2 * msb(n) pour les SHL
         *  - 2 * (w(n) - 1) pour les ADD finaux
         * -------------------------------------
         *    4 * w(n) + 2 * msb(n) - 4 cycles au total
         *  On résout 4 * w(n) + 2 * msb(n) < 26
         *
         *  Donc rentable ssi:
         *  2 * w(n) + msb(n) < 13
         *
         *  Le coût pour 13 est donc de 2 * 3 + 3 = 9 < 10 !
         *
         *  L'entier le + grand pour lequel le cout est moindre
         *  que la multiplication est 1024, ce qui est logique
         *  car on remarque que lorsque le nombre est une puissance
         *  de 2, on ne fait que des SHL.
         *
         *  Les 10 plus grands entiers qui ne sont pas des puissances
         *  de 2 et pour lesquelles l'optimisation est rentable sont:
         *  160, 192, 257, 258, 260, 264, 272, 288, 320, 384
         */

        int w = Integer.bitCount(knownValue);
        int msb = Integer.SIZE - Integer.numberOfLeadingZeros(knownValue) - 1;
        this.isPowerOf2 = w == 1;

        /* Si c'est une puissance de 2: msb SHL */
        if (this.isPowerOf2) cycleCost = 2 * msb;
        else {
            /* Sinon cela dépend de si un registre est disponible ou non */
            int excess_cost = compiler.getRegisterManager().countAvailableRegisters() > 1 ? 0 : 6;
            cycleCost = 2 * (w + msb + 1) + excess_cost;
        }

        return cycleCost < DFT_COST;
    }

    @Override
    public boolean perform(DecacCompiler compiler) {
        if (!canOptimize()) return false;

        compiler.addComment(
                "début de l'optimisation MUL to ADDs pour x * " + knownValue
        );

        GPRegister resReg = null;
        if (!this.isPowerOf2) {
            resReg = compiler.getRegisterManager().getAvailableRegister();
            compiler.addInstruction(new LOAD(0, resReg), "res = 0");
        }

        /* On génère le code pour la sous-expression inconnue */
        getOpArithNode().codeGenChild(getUnknownChild(), compiler);

        /*
         * Il ne faut pas pop si c'est une puissance de 2.
         * En effet, on travaille directement sur le registre contenant
         * la valeur de x dans ce cas là.
         */
        GPRegister xReg;
        if (this.isPowerOf2) xReg = compiler.getRegisterManager().peekRegister();
        else xReg = compiler.getRegisterManager().popRegister();

        /* Pour les commentaires seulement */
        int i = 1;
        String xVal = "x";

        /* On fast-exp x jusqu'au premier bit à 1 */
        int n = knownValue;
        while ((n & 1) == 0) {
            i <<= 1;
            xVal = i + "x";
            compiler.addInstruction(new SHL(xReg), "x = " + xVal);
            n >>= 1;
        }

        /* Si c'est une puissance de 2, plus rien à faire */
        if (this.isPowerOf2) {
            compiler.addComment("fin de l'optimisation MUL to ADDs pour x * " + knownValue);
            return true;
        }

        /* Coeur de l'algorithme */
        while (n > 0) {
            if ((n & 1) == 1) {
                compiler.addInstruction(new ADD(xReg, resReg), "res += " + xVal);
            }

            i <<= 1;
            xVal = i + "x";
            compiler.addInstruction(new SHL(xReg), "x = " + xVal);
            n >>= 1;
        }

        compiler.addComment("fin de l'optimisation MUL to ADDs pour x * " + knownValue);

        /* On libère le registre utilisé si nécessaire */
        compiler.getRegisterManager().switchPoppedRegisters();

        return true;
    }
}
