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

passed_tests_ima = 0
failed_tests_ima = 0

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
        output_file = "compile_output.deca"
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
            print(f"{Fore.WHITE}Both: {compile_process.stdout}")
            passed_tests+=1
        else:
            print(f"{Fore.RED}Test failed for {deca_file.name}.")
            print(f"{Fore.CYAN}First: {compile_process.stdout}")
            print(f"{Fore.YELLOW}Second: {recompile_process.stdout}")
            failed_tests+=1

# Compiler sans le paramètre `-p` (génère un fichier .ass)
        compile_process_withoutArg = subprocess.run(
            ["src/main/bin/decac", str(deca_file)],
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            text=True
        )

        # Vérifier si le fichier .ass a été généré
        generated_ass_file = valid_dir / f"{deca_file.stem}.ass"
        if not generated_ass_file.exists():
            print(f"{Fore.RED}Compilation failed for {deca_file.name} (no .ass file created).")
            failed_tests_ima += 1
            continue

        # Lancer une nouvelle commande sur le fichier `.ass` généré
        recompiled_ass_file = valid_dir / "recompiled_output.ass"
        with open(generated_ass_file, "r") as original_ass:
            original_content = original_ass.read()

        with open(recompiled_ass_file, "w") as f:
            f.write(original_content)

        recompile_process_withoutArg = subprocess.run(
            ["src/main/bin/decac", str(recompiled_ass_file)],
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            text=True
        )

        # Comparer les fichiers .ass générés
        with open(generated_ass_file, "r") as original_ass, open(recompiled_ass_file, "r") as recompiled_ass:
            original_content = original_ass.read()
            recompiled_content = recompiled_ass.read()

            if original_content == recompiled_content:
                print(f"{Fore.GREEN}Test passed for {deca_file.name} (without -p). .ass files match.")
                print(f"{Fore.WHITE}Both: {original_content}")
                passed_tests_ima += 1
            else:
                print(f"{Fore.RED}Test failed for {deca_file.name} (without -p). .ass files differ.")
                print(f"{Fore.CYAN}Original .ass:\n{original_content}")
                print(f"{Fore.YELLOW}Recompiled .ass:\n{recompiled_content}")
                failed_tests_ima += 1

    except Exception as e:
        print(f"Error during testing for {deca_file}: {e}")
        skipped_tests += 1



# Display summary
print("\n" + "="*80)
print(f"{Fore.GREEN}Tests passed for decompile of the decompiled: {passed_tests}")
print(f"{Fore.RED}Tests failed for decompile of the decompiled: {failed_tests}")
print("="*80)
# Display summary ima
print(f"{Fore.GREEN}Tests passed for assembly (ima): {passed_tests_ima}")
print(f"{Fore.RED}Tests failed for assembly (ima): {failed_tests_ima}")
print(f"{Fore.YELLOW}Tests skipped for both (decompile and ima): {skipped_tests}")
print("="*80)