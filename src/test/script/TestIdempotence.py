#!/usr/bin/python3

import os
import subprocess
from pathlib import Path
from colorama import Fore, Style, init

init(autoreset=True)

valid_dir = Path("src/test/deca/milestones/no-obj-lang/valid")
output_dir = Path("src/test/deca/milestones/no-obj-lang/output")

# Variables pour le resume
passed_tests = 0
failed_tests = 0
skipped_tests = 0


if not valid_dir.is_dir():
    print(f"{Fore.RED}Error: {valid_dir} does not exist.")
    exit(1)

# parcourir tous les fichiers deca du dossier correspondant
for deca_file in valid_dir.glob("*.deca"):
    try:

        # Compiler le fichier avec la commande decac
        compile_process = subprocess.run(
            ["src/main/bin/decac","-p", str(deca_file)],
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            text=True
        )

        # Sauvegarder la sortie dans un fichier
        output_file = "compile_output.txt"
        with open(output_file, "w") as f:
            f.write(compile_process.stdout)

        recompile_process = subprocess.run(
            ["src/main/bin/decac", "-p",str(output_file)],
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            text=True
        )

        # Comparer les résultats des deux exécutions
        if recompile_process.stdout == compile_process.stdout:
            print(f"{Fore.GREEN}Test passed for {deca_file.name}. Output matches")
            print(f"{Fore.WHITE}First: {compile_process.stdout}")
            passed_tests+=1
        else:
            print(f"{Fore.RED}Test failed for {deca_file.name}.")
            print(f"{Fore.CYAN}First: {compile_process.stdout}")
            print(f"{Fore.YELLOW}Second: {recompile_process.stdout}")
            failed_tests+=1


    except Exception as e:
        print(f"Error during testing for {deca_file}: {e}")
        skipped_tests += 1

# Display summary
print("\n" + "="*80)
print(f"{Fore.GREEN}Tests passed: {passed_tests}")
print(f"{Fore.RED}Tests failed: {failed_tests}")
print(f"{Fore.YELLOW}Tests skipped: {skipped_tests}")
print("="*80)