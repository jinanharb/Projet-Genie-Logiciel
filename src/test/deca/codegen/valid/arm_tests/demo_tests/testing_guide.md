# Guide de Test ARM - Raspberry Pi et QEMU

Ce guide présente les commandes pour tester les programmes Deca compilés en ARM, à la fois sur Raspberry Pi physique et avec l'émulateur QEMU.

---

## Prérequis

### Sur la machine de développement 
```bash
sudo apt-get install gcc-arm-linux-gnueabihf
sudo apt-get install qemu-user
```

### Sur Raspberry Pi 3
Aucun outil supplémentaire requis (gcc natif suffit).

---

## 1. Exécution d'un Fichier Unique

### 1.1 Sur QEMU (Émulateur)

#### Compilation et exécution d'un seul fichier :
```bash
# Étape 1 : Compilation Deca → ARM assembly
./src/main/bin/decac -arm src/test/deca/codegen/valid/arm_tests/demo_tests/FICHIER.deca

# Étape 2 : Assemblage
arm-linux-gnueabihf-as -march=armv7ve -mfpu=vfpv4 \
    src/test/deca/codegen/valid/arm_tests/demo_tests/FICHIER.s \
    -o /tmp/FICHIER.o

# Étape 3 : Édition des liens
arm-linux-gnueabihf-gcc -march=armv7ve -mfpu=vfpv4 \
    /tmp/FICHIER.o -o /tmp/FICHIER \
    -nostartfiles -e main

# Étape 4 : Exécution avec QEMU
qemu-arm -L /usr/arm-linux-gnueabihf /tmp/FICHIER

# Vérifier le code de sortie
echo $?
```

#### Exemple concret :
```bash
./src/main/bin/decac -arm src/test/deca/codegen/valid/arm_tests/demo_tests/test_hello.deca
arm-linux-gnueabihf-as -march=armv7ve -mfpu=vfpv4 \
    src/test/deca/codegen/valid/arm_tests/demo_tests/test_hello.s \
    -o /tmp/test_hello.o
arm-linux-gnueabihf-gcc -march=armv7ve -mfpu=vfpv4 \
    /tmp/test_hello.o -o /tmp/test_hello \
    -nostartfiles -e main
qemu-arm -L /usr/arm-linux-gnueabihf /tmp/test_hello
```

#### Script one-liner pour un fichier :
```bash
# Remplacer FICHIER par le nom sans extension
FICHIER="test_hello" && \
./src/main/bin/decac -arm src/test/deca/codegen/valid/arm_tests/demo_tests/${FICHIER}.deca && \
arm-linux-gnueabihf-as -march=armv7ve -mfpu=vfpv4 \
    src/test/deca/codegen/valid/arm_tests/demo_tests/${FICHIER}.s -o /tmp/${FICHIER}.o && \
arm-linux-gnueabihf-gcc -march=armv7ve -mfpu=vfpv4 \
    /tmp/${FICHIER}.o -o /tmp/${FICHIER} -nostartfiles -e main && \
qemu-arm -L /usr/arm-linux-gnueabihf /tmp/${FICHIER} && echo "Exit code: $?"
```

### 1.2 Sur Raspberry Pi 3 (Matériel Physique)

#### Méthode 1 : Compilation sur PC, transfert et exécution sur Raspberry Pi
```bash
# Sur PC : Compilation et assemblage (comme QEMU)
./src/main/bin/decac -arm src/test/deca/codegen/valid/arm_tests/demo_tests/FICHIER.deca
arm-linux-gnueabihf-as -march=armv7ve -mfpu=vfpv4 \
    src/test/deca/codegen/valid/arm_tests/demo_tests/FICHIER.s \
    -o /tmp/FICHIER.o
arm-linux-gnueabihf-gcc -march=armv7ve -mfpu=vfpv4 \
    /tmp/FICHIER.o -o /tmp/FICHIER \
    -nostartfiles -e main

# Transfert vers Raspberry Pi (via SCP)
scp /tmp/FICHIER pi@raspberrypi.local:/home/pi/tests/

# Sur Raspberry Pi : Exécution
ssh pi@raspberrypi.local "chmod +x /home/pi/tests/FICHIER && /home/pi/tests/FICHIER"
```


#### Exemple concret avec transfert et exécution :
```bash
# Sur PC
FICHIER="test_hello"
./src/main/bin/decac -arm src/test/deca/codegen/valid/arm_tests/demo_tests/${FICHIER}.deca
arm-linux-gnueabihf-as -march=armv7ve -mfpu=vfpv4 \
    src/test/deca/codegen/valid/arm_tests/demo_tests/${FICHIER}.s -o /tmp/${FICHIER}.o
arm-linux-gnueabihf-gcc -march=armv7ve -mfpu=vfpv4 \
    /tmp/${FICHIER}.o -o /tmp/${FICHIER} -nostartfiles -e main
scp /tmp/${FICHIER} pi@raspberrypi.local:/home/pi/tests/

# Exécution distante
ssh pi@raspberrypi.local "chmod +x /home/pi/tests/${FICHIER} && /home/pi/tests/${FICHIER}"
```

---

## 2. Exécution de Tous les Fichiers du Dossier

### 2.1 Sur QEMU - Compilation puis exécution manuelle

#### Étape 1 : Compilation de tous les tests
```bash
for test_file in src/test/deca/codegen/valid/arm_tests/demo_tests/*.deca; do
    filename=$(basename "$test_file" .deca)
    echo "Compiling $filename..."
    
    # Compilation Deca → ARM assembly
    ./src/main/bin/decac -arm "$test_file"
    
    # Assemblage
    asm_file="${test_file%.deca}.s"
    arm-linux-gnueabihf-as -march=armv7ve -mfpu=vfpv4 "$asm_file" -o /tmp/${filename}.o
    
    # Édition des liens
    arm-linux-gnueabihf-gcc -march=armv7ve -mfpu=vfpv4 \
        /tmp/${filename}.o -o /tmp/${filename} -nostartfiles -e main
done
```

#### Étape 2 : Exécution individuelle des tests
```bash
# Exécuter chaque test un par un
qemu-arm -L /usr/arm-linux-gnueabihf /tmp/01_hello_arm
qemu-arm -L /usr/arm-linux-gnueabihf /tmp/02_mixed_types
qemu-arm -L /usr/arm-linux-gnueabihf /tmp/03_objects
qemu-arm -L /usr/arm-linux-gnueabihf /tmp/04_inheritance
qemu-arm -L /usr/arm-linux-gnueabihf /tmp/05_register_spilling
qemu-arm -L /usr/arm-linux-gnueabihf /tmp/06_error_handling
```

### 2.2 Sur Raspberry Pi - Boucle For

```bash
for test_file in src/test/deca/codegen/valid/arm_tests/demo_tests/*.deca; do
    filename=$(basename "$test_file" .deca)
    echo "=== Testing $filename ==="
    
    # Compilation
    ./src/main/bin/decac -arm "$test_file"
    
    # Assemblage
    asm_file="${test_file%.deca}.s"
    arm-linux-gnueabihf-as -march=armv7ve -mfpu=vfpv4 "$asm_file" -o /tmp/${filename}.o
    
    # Édition des liens
    arm-linux-gnueabihf-gcc -march=armv7ve -mfpu=vfpv4 \
        /tmp/${filename}.o -o /tmp/${filename} -nostartfiles -e main
    
    # Transfert vers Raspberry Pi
    scp /tmp/${filename} pi@raspberrypi.local:/home/pi/tests/
    
    # Exécution distante
    ssh pi@raspberrypi.local "chmod +x /home/pi/tests/${filename} && /home/pi/tests/${filename}"
    echo "Exit code: $?"
    echo ""
done
```

---

## Notes

**Flags ARM importants :**
- `-march=armv7ve` : Active l'instruction SDIV (division entière)
- `-mfpu=vfpv4` : Active le coprocesseur VFP pour les flottants
- `-nostartfiles -e main` : Point d'entrée direct sans runtime C standard (incompatible avec `-static`)
- `-L /usr/arm-linux-gnueabihf` (QEMU) : Spécifie le chemin des bibliothèques ARM pour l'émulation

**Configuration Raspberry Pi :**
Adaptez `ssh pi@raspberrypi.local` selon votre configuration (utilisateur et hostname/IP).

---