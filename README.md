# Paper Fold Stack Index

Track labeled paper panels through a stack of left and right simulated folds.

![Output from the bundled sample run](docs/demo.webp)

## Run

Use a Java 21 JDK or newer.

```sh
javac -d bin Main.java
java -cp bin Main sample.txt
```

Start with `panels N`, then enter `left K` or `right K` for each fold. K counts the current columns moved inward from that edge. Each fold reverses stack order, flips the face of all moved panels, and lays them on top of the stationary columns. Overhanging folds are rejected. A plus sign marks the original face up. The model assumes an ideal sheet of zero thickness.

Run `python check.py` with Python 3.11 or newer to verify the sample and invalid-input behavior.
