#!/usr/bin/python3

import subprocess
from pathlib import Path
import sys

invalid_dir = Path("src/test/deca/context/invalid")


expected_errors_count = 0
unexpected_success_count = 0
skipped_tests = 0


if not invalid_dir.is_dir():
    print(f"Error: The directory {invalid_dir} does not exist.")
    exit(1)

# parcourir tous les fichiers .deca
for deca_file in invalid_dir.glob("*.deca"):
    try:
        # Executer la commande
        result = subprocess.run(
            ["src/test/script/launchers/test_context", str(deca_file)],
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            text=True
        )

        # Test du résultat de la commande
        if result.returncode != 0 or "Exception" in result.stderr:
            print(f"Expected error detected for {deca_file.name}.")
            sys.stdout.flush()
            expected_errors_count += 1
        else:
            print(f"Unexpected success for {deca_file.name}!")
            unexpected_success_count += 1
            sys.stdout.flush()

    except Exception as e:
        print(f"Unexpected error while testing {deca_file.name}: {e}")
        skipped_tests += 1

# Afficher résumé
print("\n" + "="*80)
print(f"Tests with expected errors: {expected_errors_count}")
print(f"Unexpected successes: {unexpected_success_count}")
print(f"Skipped tests: {skipped_tests}")
print("="*80)