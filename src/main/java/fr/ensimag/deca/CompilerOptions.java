package fr.ensimag.deca;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.apache.log4j.Level;
import org.apache.log4j.Logger;
import org.apache.commons.cli.*;

/**
 * User-specified options influencing the compilation.
 *
 * @author gl52
 * @date 01/01/2025
 */
public class CompilerOptions {
    public static final int QUIET = 0;
    public static final int INFO = 1;
    public static final int DEBUG = 2;
    public static final int TRACE = 3;
    private Options optionsInternes;

    public static int optimLevel = 0;

    public int getDebug() {
        return debug;
    }

    public boolean getParallel() {
        return parallel;
    }

    public boolean getPrintBanner() {
        return printBanner;
    }

    public boolean getNoCheck() {
        return nocheck;
    }

    public int getRegisters() {
        return registers;
    }

    public int getOptimLevel() {
        return optimLevel;
    }

    public boolean getParse() {
        return parse;
    }
    public boolean getVerification() {
        return verification;
    }

    public boolean getWarnings() {
        return warnings;
    }

    public List<File> getSourceFiles() {
        return Collections.unmodifiableList(sourceFiles);
    }

    public boolean getODecompile() {
        return oDecompile;
    }

    private boolean oDecompile = false;
    private boolean printBanner = false;
    private boolean parse = false;
    private boolean  verification = false;
    private boolean nocheck = false;
    private int registers =16;
    private int debug = 0;
    private boolean parallel = false;
    private boolean warnings = false;
    private final List<File> sourceFiles = new ArrayList<>();

    public void parseArgs(String[] args) throws CLIException {
        Logger logger = Logger.getRootLogger();

        /* Définition des options */
        Options options = new Options();
        this.optionsInternes= options;
        options.addOption("b", "banner", false, "Bannière indiquant l'équipe");
        // Options exclusives -p et -v
        OptionGroup exclusiveGroup = new OptionGroup();
        exclusiveGroup.addOption(new Option("p", "parse", false, "Arrête decac après l'étape de construction de l'arbre et affiche la décompilation de ce dernier"));
        exclusiveGroup.addOption(new Option("v", "verification", false, "Arrête decac après l'étape de validation"));
        exclusiveGroup.setRequired(false); // Ni -p ni -v ne sont obligatoires
        options.addOptionGroup(exclusiveGroup);
        options.addOption("n", "no-check", false, "Supprime les tests à l'exécution");
        options.addOption("r", "registers", true, "Limite les registres banalisés disponibles");
        options.addOption("d", "debug", false, "Active les traces de debug. Cumulable");
        options.addOption("P", "parallel", false, "Lance la compilation en parallèle");
        options.addOption("w", "warnings", false, "Permet d'afficher les warnings de la compilation");
        options.addOption("O", null, true, "Modifie le niveau d'optimisation (1 à 3)");
        options.addOption(null, "odecompile", false, "Arrête decac après les optimisations et affiche le programme décompilé correspondant");

        CommandLineParser parser = new DefaultParser();
        try {
            CommandLine cmd = parser.parse(options, args);

            /* Vérification pour -b */
            if (cmd.hasOption("b")) {
                if (cmd.getOptions().length > 1 || !cmd.getArgList().isEmpty()) {
                    throw new CLIException("L'option -b (ou --banner) doit être utilisée seule, sans autre option ni fichier.");
                }
                printBanner = true;
                return; // Rien d'autre à traiter si -b est activé
            }

            // Vérification des autres options
            parse = cmd.hasOption("p");
            verification = cmd.hasOption("v");
            nocheck = cmd.hasOption("n");
            try {
                int temp = Integer.parseInt(cmd.getOptionValue("registers")); // verifier que ça appartient à 4-16
                if(temp>16 || temp<4){throw new NumberFormatException();}
                registers = temp;
            }
            catch (NumberFormatException e) {
                registers = 16;
            }
            parallel = cmd.hasOption("P");
            warnings = cmd.hasOption("w");

            // Options cumulables pour -d (gestion personnalisée)
            for (String arg : args) {
                if (arg.matches("-d+")) debug += arg.length() - 1; // -1 pour le '-'
            }

            // Récupération des fichiers source
            for (String arg : cmd.getArgList()) {
                sourceFiles.add(new File(arg));
            }

            // Récupération du niveau d'optimisation
            if (cmd.hasOption("O")) {
                optimLevel = Integer.parseInt(cmd.getOptionValue("O"));

                if (optimLevel > 3) optimLevel = 3;
                if (optimLevel < 0) optimLevel = 0;
            }

            oDecompile = optimLevel > 0 && cmd.hasOption("odecompile");

            // Validation des options
            if (sourceFiles.isEmpty() && !printBanner) {
                throw new CLIException("Aucun fichier source fourni ou utilisez -b pour afficher la bannière");
            }

        } catch (ParseException e) {
            displayUsage(options);
            throw new CLIException("Erreur de parsing des options : " + e.getMessage());
        }

        // Mapping du niveau de debug vers Log4j
        switch (getDebug()) {
            case QUIET:
                break; // Niveau par défaut
            case INFO:
                logger.setLevel(Level.INFO);
                break;
            case DEBUG:
                logger.setLevel(Level.DEBUG);
                break;
            case TRACE:
                logger.setLevel(Level.TRACE);
                break;
            default:
                logger.setLevel(Level.ALL);
                break;
        }
        logger.info("Application-wide trace level set to " + logger.getLevel());

        // Vérification des assertions
        boolean assertsEnabled = false;
        assert assertsEnabled = true; // Effet de bord intentionnel
        if (assertsEnabled) {
            logger.info("Java assertions enabled");
        } else {
            logger.info("Java assertions disabled");
        }
    }

    protected void displayUsage(Options options) {
        String use = "decac [[-p | -v] [-n] [-r X] [-d]* [-P] [-w] <fichier deca>...] | [-b]";
        new HelpFormatter().printHelp(use, options);
    }
    protected void displayUsage() {
        String use = "decac [[-p | -v] [-n] [-r X] [-d]* [-P] [-w] <fichier deca>...] | [-b]";
        new HelpFormatter().printHelp(use, this.optionsInternes);
    }
}
