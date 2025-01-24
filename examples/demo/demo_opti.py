#!/usr/bin/python3

import os


test_files = ('ln2.deca', 'syracuse42.deca')
opts = ('', '-O1', '-O2')

for file in test_files:
    print(f'####### OPTIM POUR ' + file.removesuffix('.deca').upper() + ' #######')
    for opt in opts:
        cmd = f'decac -n {file} {opt}'
        print(f'> {cmd}')
        os.system(cmd)
        
        cmd = 'ima -s ' + file.replace('.deca', '.ass')
        print(f'> {cmd}')
        os.system(cmd)
        print()
    print()