#!/usr/bin/python3

import subprocess
from pathlib import Path
from colorama import Fore, Style, init
import json

# Initialisation colorama
init(autoreset=True)

# Path du repertoire contenant les fichiers .deca
deca_dir = Path("src/test/deca/context/valid")

# fichier ou les résultats sont stockés pour les tests de régression, puis charge les précédents résultats si il y en a
results_file = Path("src/test/result/valid_tests_results.json")

previous_results = {}
if results_file.is_file():
    with open(results_file, "r") as f:
        previous_results = json.load(f)

# Variables pour le résumé
current_results = {}
success_count = 0
error_count = 0
regression_count = 0

# Verification de l'existence du répertoire
if not deca_dir.is_dir():
    print(f"{Fore.RED}Error: The directory {deca_dir} does not exist.")
    exit(1)

# Parcourir tous les fichiers deca
for deca_file in deca_dir.glob("*.deca"):
    try:
        # On execute le tes de syntax
        result = subprocess.run(
            ["src/test/script/launchers/test_context", str(deca_file)],
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            text=True
        )

        # Verification de l'output ou du code de retour du test
        if result.returncode == 0 and "Exception" not in result.stderr:
            print(f"{Fore.GREEN}Success: {deca_file.name}")
            current_results[deca_file.name] = "success"
            success_count += 1
        else:
            print(f"{Fore.RED}Error in {deca_file.name}:")
            # Afficher seulement une ligne de l'erreur
            first_error_line = result.stderr.strip().splitlines()[0]
            print(f"{Fore.YELLOW}{first_error_line}")
            current_results[deca_file.name] = "error"
            error_count += 1

        # Régression ?
        if deca_file.name in previous_results:
            if previous_results[deca_file.name] == "success" and current_results[deca_file.name] == "error":
                print(f"{Fore.YELLOW}Warning: Regression detected for {deca_file.name}!")
                regression_count += 1

    except Exception as e:
        print(f"{Fore.RED}Unexpected error while testing {deca_file.name}: {e}")
        error_count += 1

#on enregistre les résultats
with open(results_file, "w") as f:
    json.dump(current_results, f, indent=4)

# resumé des tests
print("\n" + "="*80)
print(f"{Fore.GREEN}Successes: {success_count}")
print(f"{Fore.RED}Errors: {error_count}")
print(f"{Fore.YELLOW}Regressions: {regression_count}")
print("="*80)