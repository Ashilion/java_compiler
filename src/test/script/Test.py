#!/usr/bin/python3

import os
import subprocess
from pathlib import Path
from colorama import Fore, Style, init
import re

init(autoreset=True)

valid_dir = Path("src/test/deca/codegen/valid")
output_dir = Path("src/test/deca/milestones/no-obj-lang/output")

# Variables pour le resume
passed_tests = 0
failed_tests = 0
skipped_tests = 0


if not valid_dir.is_dir():
    print(f"{Fore.RED}Error: {valid_dir} does not exist.")
    exit(1)

def extract_results(text):
    if "Resultats:" not in text:
        return None

    lines = text.split('\n')
    results = []
    in_results = False

    for line in lines:
        line = line.strip()

        if "Resultats:" in line:
            in_results = True
            continue

        if in_results and ("Historique:" in line or not line.startswith("//")):
            break

        if in_results:
            clean_line = line.replace("//", "").strip()
            if clean_line:
                results.append(clean_line)

    return "" if not results else "\n".join(results)

# parcourir tous les fichiers deca du dossier correspondant
for deca_file in valid_dir.glob("*.deca"):
    try:
        # Fichier ass correspondant
        ass_file = valid_dir / deca_file.with_suffix(".ass").name

        # Compiler le fichier avec la commande decac
        compile_process = subprocess.run(
            ["src/main/bin/decac", str(deca_file)],
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            text=True
        )

        # Verifie qu'il n'y a pas d'erreur a la compilation
        if compile_process.returncode != 0:
            print(f"{Fore.RED}Compilation failed for {deca_file.name}:")
            print(f"{Fore.YELLOW}{compile_process.stderr}")
            skipped_tests += 1
            continue

        # Executer .ass avec `ima` commande
        ima_process = subprocess.run(
            ["ima", str(ass_file)],
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            text=True
        )

        # Capturer la sortie de la commande ima
        actual_output = ima_process.stdout

        # Vérifie que la commande ima marche
        if ima_process.returncode != 0:
            print(f"{Fore.RED}Execution failed for {ass_file.name}:")
            print(f"{Fore.YELLOW}{ima_process.stderr}")
            failed_tests += 1

            # Supprimer le .ass généré
            ass_file.unlink()
            continue



#         # Lire le fichier output
#         expected_file = output_dir / deca_file.with_suffix(".output").name
#         if not expected_file.is_file():
#             # Compare output to "ok" if no expected file exists
#             if actual_output.strip() == "ok":
#                 print(f"{Fore.GREEN}Test passed for {deca_file.name}. Output matches 'ok'.")
#                 passed_tests += 1
#             else:
#                 print(f"{Fore.RED}Test failed for {deca_file.name}.")
#                 print(f"{Fore.CYAN}Expected: 'ok'")
#                 print(f"{Fore.YELLOW}Actual: {actual_output}")
#                 failed_tests += 1
#             # Supprimer le .ass généré
#             ass_file.unlink()
#             continue
#
#
#         with expected_file.open("r", encoding="utf-8") as f:
#             expected_output = f.read().strip()

        with open(deca_file, 'r') as f:
            content = f.read()

        expected_val = extract_results(content)

        if expected_val is None:
            if actual_output.strip() == "ok":
                print(f"{Fore.GREEN}Test passed for {deca_file.name}. Output matches 'ok'.")
                passed_tests += 1
            else:
                print(f"{Fore.RED}Test failed for {deca_file.name}.")
                print(f"{Fore.CYAN}Expected: 'ok'")
                print(f"{Fore.YELLOW}Actual: {actual_output}")
                failed_tests += 1



        # Comparer les sorties
        if actual_output.strip() == expected_val:
            print(f"{Fore.GREEN}Test passed for {deca_file.name}.")
            passed_tests += 1
        else:
            print(f"{Fore.RED}Test failed for {deca_file.name}.")
            print(f"{Fore.CYAN}Expected:")
            print(f"{Fore.YELLOW}{expected_val}")
            print(f"{Fore.CYAN}Actual:")
            print(f"{Fore.YELLOW}{actual_output}")
            failed_tests += 1

        # Supprimer le .ass généré
        ass_file.unlink()

    except Exception as e:
        print(f"Error during testing for {deca_file}: {e}")
        skipped_tests += 1

# Display summary
print("\n" + "="*80)
print(f"{Fore.GREEN}Tests passed: {passed_tests}")
print(f"{Fore.RED}Tests failed: {failed_tests}")
print(f"{Fore.YELLOW}Tests skipped: {skipped_tests}")
print("="*80)