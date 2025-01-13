# Projet Génie Logiciel, Ensimag.
gl52, 01/01/2025.

<a href="./GLHF_Emote.png">
    <img style="vertical-align: top;" src="./GLHF_Emote.png" alt="logo" height="100px">
</a>

> Decac est un compilateur pour la machine abstraite `IMA`.

---

##  Docs
- [Manuel Utilisateur](./docs/)
- [Documentation de conception](./docs/)
- [Documentation de validation](./docs/)
- [Documentation de l'extension](./docs/)
- [Impact Energétique](./docs/)
- [Gestion d'équipe](./docs/)

## Exigences

- Vous devez avoir ima dans votre $PATH
- Vous devez avoir Maven (version > 3)
- Il est conseillé d'avoir decac dans votre $PATH pour les tests

## Construction

```bash
cd projet
mvn compile
```

## Utilisation
```
usage: decac [[-p | -v] [-n] [-r X] [-d]* [-P] [-w] <fichier deca>...] |
             [-b]
 -b,--banner            Bannière indiquant l'équipe
 -d,--debug             Active les traces de debug. Cumulable
 -n,--no-check          Supprime les tests à l'exécution
 -p,--parse             Arrête decac après l'étape de construction de
                        l'arbre et affiche la décompilation de ce dernier
 -P,--parallel          Lance la compilation en parallèle
 -r,--registers <arg>   Limite les registres banalisés disponibles
 -v,--verification      Arrête decac après l'étape de validation
 -w,--warnings          Permet d'afficher les warnings de la compilation

```
