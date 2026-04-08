# 🔢 Sorting Visualizer

A beginner-friendly JavaFX desktop application that lets you **see exactly how sorting algorithms work**, step by step. You type in numbers, pick an algorithm, and the program shows you every single swap and move it makes to sort your array — along with how long it took and the Big-O time complexity.

Built as a learning tool for Java interviews and DSA (Data Structures & Algorithms) preparation.

---

## 📸 What It Does (In Plain English)

1. You type comma-separated numbers into a text field (e.g. `5, 3, 1, 4, 2`), or click **Random Input** to generate 10 random large numbers.
2. You pick a sorting algorithm from the dropdown: **Bubble Sort**, **Selection Sort**, or **Insertion Sort**.
3. You click **Start Sorting**.
4. The app shows you:
   - The **initial unsorted array**
   - **Every single intermediate step** (each swap or insertion)
   - The **final sorted array**
   - The **execution time** in nanoseconds and milliseconds (measured with `System.nanoTime()`)
   - The **time complexity** in Big-O notation

---

## 🗂️ Project Structure

```
sorting visualizer/
│
├── pom.xml                                        ← Maven config (manages dependencies)
│
├── README.md                                      ← You are here
│
└── src/
    └── main/
        └── java/
            └── com/
                └── sorting/
                    ├── SortingAlgorithms.java      ← Pure sorting logic (no UI code)
                    └── SortingVisualizer.java       ← JavaFX UI (no sorting logic)
```

There are only **3 files that matter**. Let's break down each one.

---

## 📄 File-by-File Breakdown

### 1. `pom.xml` — The Project Configuration

**What it is:** This is a Maven configuration file. Maven is a build tool for Java — it downloads libraries you need (like JavaFX) and compiles your code.

**What's inside:**

| Section | What It Does |
|---|---|
| `<groupId>` / `<artifactId>` | Gives your project a unique identity (`com.sorting:sorting-visualizer`) |
| `<properties>` | Sets Java version to **17** and JavaFX version to **17.0.6** |
| `<dependencies>` | Tells Maven to download **javafx-controls** (buttons, text fields, etc.) and **javafx-fxml** (UI layout support) |
| `<build>` → `maven-compiler-plugin` | Configures the Java compiler to use Java 17 syntax |
| `<build>` → `javafx-maven-plugin` | Lets you run the app with `mvn javafx:run` and tells it the entry point is `com.sorting.SortingVisualizer` |

**Why we need this:** JavaFX was removed from the standard JDK after Java 10. Without Maven pulling it in as a dependency, `import javafx.*` would fail with "package not found" errors.

---

### 2. `SortingAlgorithms.java` — The Brain (Pure Logic)

**Location:** `src/main/java/com/sorting/SortingAlgorithms.java`

This class contains **only** the sorting algorithms. It has zero knowledge of buttons, text fields, or JavaFX. This is a deliberate design choice called **Separation of Concerns** — the logic doesn't care how it's displayed.

Every method:
- Takes an `int[]` array as input
- Sorts it **in-place** (modifies the original array)
- Returns a `String` containing every step it performed

#### `bubbleSort(int[] arr)` — Bubble Sort

**How it works:**
```
Pass 1: Compare arr[0] vs arr[1], arr[1] vs arr[2], ... swap if left > right
Pass 2: Same thing, but skip the last element (it's already the largest)
Pass 3: Skip last 2 elements
...repeat until no swaps happen in a pass
```

**The code does this:**
```java
for (int i = 0; i < n - 1; i++) {           // outer loop = number of passes
    boolean swapped = false;
    for (int j = 0; j < n - 1 - i; j++) {   // inner loop = compare adjacent pairs
        if (arr[j] > arr[j + 1]) {           // wrong order?
            // swap them
            int temp = arr[j];
            arr[j] = arr[j + 1];
            arr[j + 1] = temp;
            swapped = true;
        }
    }
    if (!swapped) break;  // optimization: if nothing swapped, array is sorted
}
```

**Key detail:** The `swapped` boolean is an optimization. If we go through an entire pass with zero swaps, the array is already sorted and we can stop early. Without it, Bubble Sort would always do `n-1` passes even on a sorted array.

**Time Complexity:** O(n²) average/worst, O(n) best (when array is already sorted, thanks to `swapped` flag)

---

#### `selectionSort(int[] arr)` — Selection Sort

**How it works:**
```
Step 1: Scan the entire array, find the smallest element, put it at index 0
Step 2: Scan from index 1 onward, find the smallest, put it at index 1
Step 3: Scan from index 2 onward...
...repeat
```

**The code does this:**
```java
for (int i = 0; i < n - 1; i++) {
    int minIdx = i;                         // assume current position has minimum
    for (int j = i + 1; j < n; j++) {       // scan the rest of the array
        if (arr[j] < arr[minIdx]) {
            minIdx = j;                     // found a smaller one
        }
    }
    if (minIdx != i) {                      // swap only if minimum is elsewhere
        int temp = arr[minIdx];
        arr[minIdx] = arr[i];
        arr[i] = temp;
    }
}
```

**Key detail:** Selection Sort always does O(n²) comparisons regardless of the input. Even if the array is already sorted, it still scans the unsorted portion every time. But it does at most `n-1` swaps, which makes it good when swap operations are expensive (e.g., writing to slow memory).

**Time Complexity:** O(n²) always (best, average, and worst)

---

#### `insertionSort(int[] arr)` — Insertion Sort

**How it works (think of sorting playing cards in your hand):**
```
Start with the 2nd card. Compare it to the 1st — insert it in the right spot.
Pick up the 3rd card. Slide it left until it's in the right place among the first 3.
Pick up the 4th card. Slide it left into the correct position.
...repeat for every card.
```

**The code does this:**
```java
for (int i = 1; i < n; i++) {
    int key = arr[i];                       // the "card" we picked up
    int j = i - 1;
    while (j >= 0 && arr[j] > key) {        // shift bigger elements right
        arr[j + 1] = arr[j];
        j = j - 1;
    }
    arr[j + 1] = key;                       // drop the card into position
}
```

**Key detail:** Insertion Sort is the fastest of the three on **nearly sorted** data. If the array is already sorted, the `while` loop never executes, and it finishes in O(n). This is why real-world hybrid algorithms (like Timsort, used in Python and Java's `Arrays.sort()`) use Insertion Sort for small subarrays.

**Time Complexity:** O(n²) worst (reverse-sorted), O(n) best (already sorted)

---

### 3. `SortingVisualizer.java` — The Face (UI)

**Location:** `src/main/java/com/sorting/SortingVisualizer.java`

This is the JavaFX application class. It builds the window, handles button clicks, and displays results. It contains **zero sorting logic** — it calls `SortingAlgorithms` for that.

#### How JavaFX Works (The Mental Model)

```
Stage (the window)
  └── Scene (the content inside the window)
        └── VBox (vertical container)
              ├── HBox (horizontal bar with controls)
              │     ├── Label ("Enter numbers...")
              │     ├── TextField (where you type numbers)
              │     ├── Button ("Random Input")
              │     ├── Label ("Select Algorithm:")
              │     ├── ComboBox (dropdown)
              │     └── Button ("Start Sorting")
              │
              └── TextArea (big output box showing steps)
```

Every JavaFX app extends `Application` and overrides the `start(Stage primaryStage)` method. The `Stage` is the window frame, and you put a `Scene` inside it. The `Scene` contains your layout.

#### The UI Elements

| Element | JavaFX Class | Purpose |
|---|---|---|
| Number input | `TextField` | User types comma-separated integers here |
| Algorithm picker | `ComboBox<String>` | Dropdown with 3 sorting options |
| Random Input button | `Button` | Generates 10 random numbers (1–1000) |
| Start Sorting button | `Button` | Triggers sorting + displays results |
| Output display | `TextArea` | Shows step-by-step output (read-only) |

#### The Layout System

| Layout | What It Does |
|---|---|
| `HBox` | Arranges children **horizontally** (left → right). Used for the top toolbar. |
| `VBox` | Arranges children **vertically** (top → bottom). Used as the main container. |
| `Insets` | Adds padding (spacing around the inside edges). |
| `Priority.ALWAYS` | Tells the `TextArea` to stretch and fill all available vertical space. |

#### The Button Logic

**Random Input** button (line 59–68):
```java
randomBtn.setOnAction(e -> {
    Random rand = new Random();
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < 10; i++) {
        sb.append(rand.nextInt(1000) + 1);     // random number 1-1000
        if (i < 9) sb.append(", ");
    }
    inputField.setText(sb.toString());           // put it in the text field
});
```

**Start Sorting** button calls `handleSort()`, which:
1. Reads text from `inputField`
2. Splits by comma and parses each piece into an integer (`Integer.parseInt`)
3. Wraps the sorting call in `System.nanoTime()` to measure execution time
4. Appends the time complexity string based on which algorithm was selected
5. Puts everything into `outputArea`

#### How Time Measurement Works

```java
long startTime = System.nanoTime();       // capture CPU clock BEFORE sorting
stepsText = SortingAlgorithms.bubbleSort(array);
long endTime = System.nanoTime();         // capture CPU clock AFTER sorting

long timeTakenNano = endTime - startTime; // difference = time spent sorting
double timeTakenMs = timeTakenNano / 1_000_000.0;  // convert to milliseconds
```

`System.nanoTime()` is more accurate than `System.currentTimeMillis()` for measuring short operations because it uses the CPU's high-resolution timer (nanosecond precision, not millisecond).

---

## 🔗 How Everything Is Connected

```
User clicks "Start Sorting"
         │
         ▼
SortingVisualizer.handleSort()
         │
         ├── 1. Read text from inputField
         ├── 2. Parse "5, 3, 1, 4" → int[] {5, 3, 1, 4}
         ├── 3. Check which algorithm is selected
         ├── 4. Start timer (System.nanoTime())
         │
         ├── 5. Call SortingAlgorithms.bubbleSort(array)  ← crosses into the other class
         │         │
         │         ├── Sort the array in-place
         │         ├── Record every step in a StringBuilder
         │         └── Return the steps as a String
         │
         ├── 6. Stop timer (System.nanoTime())
         ├── 7. Calculate elapsed time
         ├── 8. Append time complexity info
         └── 9. Display everything in outputArea
```

The two classes communicate through a simple contract:
- **`SortingVisualizer`** passes an `int[]` to **`SortingAlgorithms`**
- **`SortingAlgorithms`** returns a `String` with all the steps
- They share nothing else — no global state, no shared variables

---

## 🛠️ Tech Stack

| Technology | Version | Role |
|---|---|---|
| **Java** | 17 (LTS) | Core programming language |
| **JavaFX** | 17.0.6 | GUI framework for desktop applications |
| **Maven** | 3.9.6 | Build tool and dependency manager |
| **javafx-controls** | 17.0.6 | Provides Button, TextField, ComboBox, TextArea, etc. |
| **javafx-fxml** | 17.0.6 | XML-based UI layout support (included for future use) |

---

## ▶️ How to Run

### Option A: Using an IDE (Recommended for Beginners)

1. Open **IntelliJ IDEA** (or Eclipse / VS Code with Java Extension Pack)
2. Click **File → Open** and select the `sorting visualizer` folder
3. Wait for Maven to download dependencies (you'll see a progress bar)
4. Open `SortingVisualizer.java`
5. Click the green **Run** button (▶) next to `public static void main`

### Option B: Using the Terminal

```bash
# If you have Maven installed globally:
mvn clean javafx:run

# If you downloaded Maven locally (like we did):
.\maven\apache-maven-3.9.6\bin\mvn.cmd clean javafx:run
```

### Prerequisites

- **Java JDK 17** or higher installed ([download](https://adoptium.net/))
- **Maven 3.6+** installed, or use the local copy in the project
- `JAVA_HOME` environment variable set to your JDK installation path

---

## 🎯 Practical Uses & Why This Project Matters

### For Interviews
- **"Explain Bubble Sort"** → Run it, show the steps, explain what each pass does
- **"What's the time complexity?"** → Point to the real measured time AND the Big-O annotation
- **"How do these algorithms compare?"** → Run all 3 on the same random input and compare nanoseconds
- **"Show me your code structure"** → Demonstrate separation of concerns (logic vs UI)

### For Learning DSA
- You can **see** why Bubble Sort does so many swaps on reverse-sorted data
- You can **see** why Insertion Sort is fast on nearly-sorted data (fewer steps printed)
- You can **see** why Selection Sort always takes the same number of steps regardless of input

### For Java / OOP Understanding
- How to structure a real Java project (packages, Maven, separation of concerns)
- How to use JavaFX layout containers (`HBox`, `VBox`)
- How events work in GUI programming (button click → handler method)
- How to validate user input and handle errors gracefully

### Comparison Table

| Algorithm | Best Case | Average Case | Worst Case | Stable? | When to Use |
|---|---|---|---|---|---|
| Bubble Sort | O(n) | O(n²) | O(n²) | ✅ Yes | Educational purposes, small nearly-sorted data |
| Selection Sort | O(n²) | O(n²) | O(n²) | ❌ No | When memory writes are expensive |
| Insertion Sort | O(n) | O(n²) | O(n²) | ✅ Yes | Small arrays, nearly sorted data, online sorting |

> **Stable** means equal elements keep their original relative order. For example, if you sort `[3a, 1, 3b]` and get `[1, 3a, 3b]` (not `[1, 3b, 3a]`), the sort is stable.

---

## 🧩 Key Concepts Demonstrated

| Concept | Where You Can See It |
|---|---|
| **Separation of Concerns** | `SortingAlgorithms.java` has no UI imports; `SortingVisualizer.java` has no sorting logic |
| **Static Methods** | All three sort methods are `public static` — you call them without creating an object |
| **StringBuilder** | Used instead of `String +` concatenation for performance when building step logs |
| **Event-Driven Programming** | Button clicks trigger `setOnAction()` lambda handlers |
| **Input Validation** | Try-catch around `Integer.parseInt()` prevents crashes on bad input |
| **Performance Measurement** | `System.nanoTime()` wrapping shows real CPU time |
| **Early Termination** | Bubble Sort's `swapped` flag is a common optimization interview question |
| **Lambda Expressions** | `e -> handleSort()` is a Java 8+ shorthand for anonymous inner classes |

---

## 💡 Ideas for Extending This Project

If you want to keep building on this:

- [ ] Add **Merge Sort** and **Quick Sort** (recursive algorithms)
- [ ] Add a **bar chart visualization** using JavaFX `Canvas` or `Rectangle` shapes
- [ ] Add a **speed slider** to animate the sorting step by step with `Timeline`
- [ ] Add a **comparison mode** that runs all 3 algorithms on the same input and shows times side by side
- [ ] Add a **"Reverse Sorted"** button to generate worst-case input
- [ ] Export results to a `.txt` file using `FileWriter`

---

## 📝 License

This project is for educational purposes. Use it freely for learning, interviews, and coursework.
