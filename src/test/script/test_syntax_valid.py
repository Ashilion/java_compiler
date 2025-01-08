#!/usr/bin/python3

import subprocess
from pathlib import Path
import sys

# Paths du repertoire contenant les fichiers .deca
deca_dir = Path("src/test/deca/syntax/valid")

# Variables pour le résumé
success_count = 0
error_count = 0

# Verification de l'existence du répertoire
if not deca_dir.is_dir():
    print(f"Error: The directory {deca_dir} does not exist.")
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
            print(f"Success: {deca_file.name}")
            sys.stdout.flush()
            success_count += 1
        else:
            print(f"Error in {deca_file.name}:")
            # Afficher seulement une ligne de l'erreur
            first_error_line = result.stderr.strip().splitlines()[0]
            print(f"{first_error_line}")
            sys.stdout.flush()
            error_count += 1

    except Exception as e:
        print(f"Unexpected error while testing {deca_file.name}: {e}")
        error_count += 1

# resumé des tests
print("\n" + "="*80)
print(f"Successes: {success_count}")
print(f"Errors: {error_count}")
print("="*80)