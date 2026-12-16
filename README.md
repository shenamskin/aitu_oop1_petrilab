# Petri Lab: Grow Your First Colony

OOP (Java) · Assignment 1

## 1. What the program does

The program simulates a small colony of microbes in a Petri dish. A `Microbe` has a name, a species, energy, a size, a generation and an alive flag; it can eat, burn energy every tick (`metabolism()` depends on its size), divide into two when its energy is 80 or more, and die when its energy reaches 0. A `PetriDish` stores microbes in a fixed-size array and moves time forward with `tick()`: every microbe lives, then every microbe that can divide does, and its daughter is put into the next free cell. The dish can also feed everyone, find the strongest microbe, compute the average energy and remove dead microbes without leaving gaps. Every field is private and every constructor and setter checks its input, so invalid values are replaced with defaults or rejected instead of crashing the program.

## 2. How to compile and run

Java 17 or newer. From the project root:

```bash
javac -d out src/*.java
java -cp out Main
java -cp out PetriTests
```

Project structure:

```
assignment1-petri-lab/
├── src/        Microbe.java, PetriDish.java, Main.java, PetriTests.java
├── docs/       classes.png (class diagram), screenshots/
├── README.md
└── .gitignore
```

Class diagram: [docs/classes.png](docs/classes.png)

![Class diagram](docs/classes.png)

## 3. Screenshots

`Main` output: validation of an invalid microbe, 10 ticks with a report after each one, divisions at ticks 1, 2 and 4, the death of `Giant` at tick 6, `removeDead()` after every tick and the final summary.

The output is long (159 lines), so it is shown in three parts.

Part 1: validation, the starting dish and ticks 1–3. `Yeasty` and `Spore` divide at tick 1, `Altynbek` divides at tick 2.

![Main output, part 1](docs/screenshots/main-output-1.png)

Part 2: ticks 4–7. The food stops after tick 4, `Giant` (size 6.0, metabolism 18) dies at tick 6 and `removeDead()` removes it.

![Main output, part 2](docs/screenshots/main-output-2.png)

Part 3: ticks 8–10 and the final summary (the dish, the strongest microbe and the average energy).

![Main output, part 3](docs/screenshots/main-output-3.png)

`PetriTests`: 55 checks (normal, boundary and invalid cases), 0 failed.

![All tests passing](docs/screenshots/tests-passing.png)

## 4. Questions

**Why is there no setter for `species`, `energy` and `generation`?**

`species` is `final`: a microbe can never turn into another species, so a setter would make no sense and would not even compile. `energy` must only change through the rules of the simulation: it grows with `eat()`, goes down with `live()` and is halved by `divide()`. A `setEnergy()` would let any code put 500 or -10 there, or bring a dead microbe back to life by giving it energy, and the class could no longer guarantee that energy is always 0–100. `generation` is set once, when a microbe is created: 1 for a new one and parent + 1 for a daughter (inside `divide()`, which can use the private field of another `Microbe` object). If someone could change it, the family history of the colony would be wrong. So the class keeps control of its own data, which is the point of encapsulation.

**Why does `tick()` save `before` even though a daughter could not divide in its first tick anyway?**

Because `count` changes inside the divide loop: every successful `add()` does `count++`. If the loop used `count` as its bound, the end of the loop would move while we are still looping, and the daughters added in this tick would be visited in the same tick. Today that gives the same result only by luck: a daughter has at most 50 energy, so `divide()` returns `null` for her. But the code should not depend on that number. If the rules change (a lower divide threshold, or some other action inside that loop), newborns would suddenly act in the tick they were born in. Saving `before` states the rule directly in the code: only the microbes that were in the dish when the tick started take part in it, and the daughters start living from the next tick.

**One bug I met and how I fixed it**

In the first version of `Main` the output did not show any death. My biggest microbe, `Giant`, had size 3.0, so its metabolism was only 9, and with food in the first 4 ticks it still had energy left after 10 ticks. I calculated the energy by hand tick by tick and saw that it needed a bigger metabolism, so I changed its size to 6.0 (metabolism 18). Now it gets 60 → 54 → 48 → 42 → 36 with food and then 18 → 0 without food, so it dies at tick 6 and `removeDead()` removes it. Another place where I was careful is `eat()`: `energy + food` overflows for `Integer.MAX_VALUE` and becomes negative, so I compare `food` with `100 - energy` instead, and there is a test for it.
