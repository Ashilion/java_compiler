#!/usr/bin/python3

import subprocess
from pathlib import Path
from colorama import Fore, Style, init

# Initialisation colorama
init(autoreset=True)

# Paths du repertoire contenant les fichiers .deca
deca_dir = Path("src/test/deca/syntax/valid")  # Change this path if necessary

# Variables pour le résumé
success_count = 0
error_count = 0

# Verification de l'existence du répertoire
if not deca_dir.is_dir():
    print(f"{Fore.RED}Error: The directory {deca_dir} does not exist.")
    exit(1)

# Parcourir tous les fichiers deca
for deca_file in deca_dir.glob("*.deca"):
    try:
        # On execute le tes de syntax
        result = subprocess.run(
            ["src/test/script/launchers/test_synt", str(deca_file)],
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            text=True
        )

        # Verification de l'output ou du code de retour du test
        if result.returncode == 0 and "Exception" not in result.stderr:
            print(f"{Fore.GREEN}Success: {deca_file.name}")
            success_count += 1
        else:
            print(f"{Fore.RED}Error in {deca_file.name}:")
            # Afficher seulement une ligne de l'erreur
            first_error_line = result.stderr.strip().splitlines()[0]
            print(f"{Fore.YELLOW}{first_error_line}")
            error_count += 1

    except Exception as e:
        print(f"{Fore.RED}Unexpected error while testing {deca_file.name}: {e}")
        error_count += 1

# resumé des tests
print("\n" + "="*80)
print(f"{Fore.GREEN}Successes: {success_count}")
print(f"{Fore.RED}Errors: {error_count}")
print("="*80)