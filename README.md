# Mental Maths Simulator

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Java Swing](https://img.shields.io/badge/Java_Swing-007396?style=for-the-badge&logo=openjdk&logoColor=white)

A full-featured desktop mental arithmetic trainer built in **Java & Java Swing**, combining clean object-oriented design with real-time UI animations, procedurally generated vector graphics, and synthesized audio feedback.

---

## Features

### Game Modes & Progression
* **Player Profiles:** Choose between **Normal User** and **Student Mode** (requires a numeric student number).
* **Baseline Diagnostic:** An 8-question Level 1 diagnostic covering Addition, Subtraction, Multiplication, and Division—paired with an academic integrity pledge to establish your starting focus areas. (Normal users can skip; Student Mode completes it first.)
* **Standard Rounds:** 10 questions per round with scaling difficulty across levels. Score **7/10** or higher to clear a level and advance, with a 5-repeat limit per level to encourage forward progression.
* **Practice Mode:** Untimed drilling with step-by-step mental maths tips shown after incorrect answers.
* **Mixed Mode (Extreme):** Unlocked after clearing all four core operations. Features randomized operations with a strict **10-second per-question countdown bar**.

### Polish, Audio & Visuals
* **3 Switchable Themes:** Instant switching between **Light Blue**, **Dark Mode**, and **Emerald Green** via `ThemeManager`.
* **Procedural Vector Icons:** Custom anti-aliased infinity window icons drawn dynamically at 16px, 32px, 64px, and 128px using `Graphics2D` and cubic Bézier curves in `IconManager`.
* **Non-Blocking Synthesized Audio:** Real-time sine-wave sound effects (countdown ticks, GO! tone, correct/wrong cues, and win fanfare) generated via `javax.sound.sampled` on a background daemon thread with a fade-out envelope so the UI never freezes.
* **Swing Timer Animations:** Shrinking `3-2-1-GO!` countdown, green/red border flashes, wrong-answer shake effect, streak milestone pulses, and an animated end-of-round accuracy bar.

### Performance Analytics
* Tracks **rolling 5-question speed averages** using a `Queue<Double>`.
* Logs per-operation accuracy and average response times across a session.
* Automatically highlights your **focus area** with tailored mental-maths strategies on the end-of-round report.

---

## Project Structure

| File | Description |
| :--- | :--- |
| `Userwindow.java` | Application entry point launching the Swing GUI on the Event Dispatch Thread. |
| `window_attr.java` | Main `JFrame` managing the 8-screen `CardLayout`, quiz loop, timers, animations, and reporting. |
| `Question.java` | Abstract base class defining shared question state, level clamping, and answer validation. |
| `EasyQuestion.java` | Subclass generating level-scaled Addition, Subtraction, and Multiplication problems. |
| `DivisionQuestion.java` | Subclass generating exact whole-number Division problems via `quotient × divisor`. |
| `ThemeManager.java` | Defines color palettes (`LIGHT_BLUE`, `DARK_MODE`, `EMERALD`). |
| `IconManager.java` | Utility class that renders anti-aliased infinity icons with `Graphics2D`. |
| `SoundManager.java` | Utility class synthesizing non-blocking audio tones on a daemon thread. |
| `Userinfo.java` | Data model storing player name, surname, student number, and `UserMode`. |

---

## Getting Started

### Prerequisites
* **Java Development Kit (JDK) 8** or newer installed on your machine.

### Compile & Run
1. Clone the repository:
   ```bash
   git clone https://github.com/naledi-lawrence/mental-maths-simulator.git
   cd mental-maths-simulator
   ```
2. Compile all Java source files:
   ```bash
   javac *.java
   ```
3. Run the application:
   ```bash
   java Userwindow
   ```

---

## Built By
**Naledi Lawrence Namane** — BSc Physics Student at the University of the Western Cape (UWC)  
[GitHub](https://github.com/naledi-lawrence) · [4441721@myuwc.ac.za](mailto:4441721@myuwc.ac.za)