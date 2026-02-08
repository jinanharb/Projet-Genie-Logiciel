# Script de Démo - Extension ARM (5-7 minutes)

## [Introduction - 30 secondes]

"Donc pour la démo, je vais vous montrer l'extension ARM en action. On a étendu le compilateur Deca pour cibler Raspberry Pi - architecture ARMv7. J'ai préparé 6 tests qui montrent les différentes fonctionnalités, du plus simple au plus avancé."

**[Préparation]**
"Je commence par compiler pour vous montrer que ca marche normalement"

---

## [Test 1: Hello ARM - 30 secondes]

```bash
qemu-arm -L /usr/arm-linux-gnueabihf /tmp/01_hello_arm
```

**Ce que je dis :**

"Le premier c'est juste un hello world pour vérifier que les bases fonctionnent. Vous voyez ça affiche, ça tourne sans problème sur l'émulateur ARM. Rien de compliqué mais ça prouve que le compilateur génère bien du code ARM valide qui s'exécute."

---

## [Test 2: Arithmétique - 40 secondes]

```bash
qemu-arm -L /usr/arm-linux-gnueabihf /tmp/02_mixed_types
```

**Ce que je dis :**

"Là on passe aux opérations arithmétiques - additions, soustractions, multiplications sur des entiers. Un point intéressant : ARM n'a pas d'instruction de division native sur les anciens processeurs. Mais avec ARMv7ve on a accès à SDIV, donc on peut faire des divisions entières directement en hardware. C'est pour ça qu'on spécifie `-march=armv7ve` pendant la compilation."

---

## [Test 3: Objets - 50 secondes]

```bash
qemu-arm -L /usr/arm-linux-gnueabihf /tmp/03_objects
```

**Ce que je dis :**

"Maintenant les objets. Celui-ci crée un Point avec des coordonnées, appelle des méthodes, modifie des champs. Au niveau implémentation, on utilise malloc pour l'allocation mémoire, et tous les accès aux champs se font avec les bons offsets calculés à la compilation. Vous voyez ça crée le Point(10, 20) et l'affiche correctement."

---

## [Test 4: Héritage - 1 minute]

```bash
qemu-arm -L /usr/arm-linux-gnueabihf /tmp/04_inheritance
```

**Ce que je dis :**

"Là ça devient plus intéressant - on teste l'héritage avec le dispatch virtuel. On a une classe Animal de base, puis Dog et Cat qui héritent et redéfinissent la méthode `speak()`. Chaque objet a un pointeur vers sa vtable, et à l'exécution, quand on appelle speak, le programme va chercher la bonne méthode dans la vtable. Du coup le chien fait 'Woof' et le chat fait 'Meow', même si techniquement tous les deux sont des Animals. C'est le mécanisme de vtable qui permet ça."

---

## [Test 5: Register Spilling - 50 secondes]

```bash
qemu-arm -L /usr/arm-linux-gnueabihf /tmp/05_register_spilling
```

**Ce que je dis :**

"Ce test là montre la gestion de la pression sur les registres. Sur ARM on n'a que 8 registres disponibles pour l'allocation - R4 à R11. Ce test utilise 8 variables en même temps dans des expressions assez complexes. Quand le compilateur n'a plus de registres libres, il fait du 'spilling' - il sauvegarde des registres sur la pile. Si vous regardez le fichier assembleur généré, vous verrez des instructions PUSH et POP qui gèrent ça. Mais au final ça marche parfaitement, le compilateur gère tout automatiquement."

---

## [Test 6: Gestion d'Erreurs - 40 secondes]

```bash
qemu-arm -L /usr/arm-linux-gnueabihf /tmp/06_error_handling
```

**Ce que je dis :**

"Dernier test - la gestion des erreurs à l'exécution. D'abord on fait une division normale qui marche bien, puis on tente une division par zéro. Le code ARM génère automatiquement des vérifications avant chaque division. Quand il détecte le zéro, il déclenche l'erreur et le programme s'arrête proprement. Vous voyez le message 'This should NOT appear' ne s'affiche jamais, parce que le programme a bien quitté avant."

---

## [Conclusion - 20 secondes]

"Voilà pour la démo de l'extension ARM. On a un support complet de Deca - objets, héritage, gestion d'erreurs, tout. Le compilateur génère du vrai assembleur ARMv7 qui tourne sur du matériel Raspberry Pi. On a validé avec 117 cas de test, tous passent."

---

## [Si on pose des questions...]

### Sur les limitations :
"Oui, on a quelques limitations. Pas de ramasse-miettes - il faut gérer la mémoire manuellement. On ne détecte pas les débordements sur les multiplications comme la version IMA. Le stack overflow n'est pas vérifié non plus. Mais toutes les fonctionnalités de base sont là."

### Sur les tests :
"On a testé sur l'émulateur QEMU et aussi sur du vrai matériel - Raspberry Pi 3. Le guide de test documente toutes les commandes. En gros : compilation avec decac -arm, assemblage avec la toolchain ARM, édition de liens, et après soit on exécute dans QEMU soit on transfère sur la Pi avec scp."

### Sur la performance :
"La compilation est assez rapide. Pour l'exécution, c'est du code natif ARM donc ça tourne à la vitesse du processeur. On n'a pas fait de benchmarks détaillés mais c'est comparable à du code C compilé pour ARM."

### Sur le choix d'ARMv7 :
"On a choisi ARMv7ve spécifiquement parce qu'on voulait l'instruction SDIV pour les divisions entières. C'est un bon compromis - assez récent pour avoir les instructions qu'on voulait, mais pas trop récent donc ça tourne sur du matériel accessible comme le Raspberry Pi 3."

---

## Récapitulatif du timing

- Test 1: 30s
- Test 2: 40s  
- Test 3: 50s
- Test 4: 1m
- Test 5: 50s
- Test 6: 40s
- **Total exécution: ~4m 30s**
- Intro + conclusion: ~50s
- **Total: ~5-6 minutes** (laisse du temps pour les questions)
