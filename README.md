# Mental Maths Simulator

A full-featured mental arithmetic trainer built as both a **Java & Java Swing desktop application** and a single-file **HTML/CSS/JS web soft-launch demo**—combining clean object-oriented design with real-time UI animations, procedurally generated vector graphics, and synthesized audio feedback.

## Live Web Demo

Try the soft-launch version directly in your browser (hosted via GitHub Pages):
**[Play the Mental Maths Simulator Web Demo](https://naledi-lawrence.github.io/mental-maths-simulator/)**

> **Note:** The web demo is a single-file soft-launch mirror of the desktop app. Use arbitrary info (do not enter real student numbers).

## Features

### Game Modes & Progression

* **Player Profiles:** Choose between **Normal User** and **Student Mode** (requires a numeric student number).
* **Baseline Diagnostic:** An 8-question Level 1 diagnostic covering Addition, Subtraction, Multiplication, and Division—paired with an academic integrity pledge to establish your starting focus areas. (Normal users can skip; Student Mode completes it first.)
* **Standard Rounds:** 10 questions per round with scaling difficulty across levels. Score **7/10** or higher to clear a level and advance, with a 5-repeat limit per level to encourage forward progression.
* **Practice Mode:** Untimed drilling with step-by-step mental maths tips shown after incorrect answers.
* **Mixed Mode (Extreme):** Unlocked after clearing all four core operations. Features randomized operations with a strict **10-second per-question countdown bar**.

### Polish, Audio & Visuals

* **3 Switchable Themes:** Instant switching between **Light Blue**, **Dark Mode**, and **Emerald Green** (`ThemeManager.java` on desktop, CSS custom properties on web).
* **Procedural Vector Icons:** Custom anti-aliased infinity window icons drawn dynamically at 16px, 32px, 64px, and 128px using `Graphics2D` and cubic Bézier curves in `IconManager.java`, mirrored as a dynamic SVG favicon on the web.
* **Non-Blocking Synthesized Audio:** Real-time sine-wave sound effects (countdown ticks, GO! tone, correct/wrong cues, and win fanfare) generated via `javax.sound.sampled` on a background daemon thread (desktop) and the **Web Audio API** (web).
* **Animations & Feedback:** Shrinking `3-2-1-GO!` countdown, green/red border flashes, wrong-answer shake effect, streak milestone pulses, and an animated end-of-round accuracy bar.
* **Web Extras:** Mobile-friendly `±` negate toggle for negative answers, inline toast notifications (no blocking browser alerts), and a responsive layout built with Tailwind CSS.

### Performance Analytics

* Tracks **rolling 5-question speed averages** (`Queue<Double>` in Java).
* Logs per-operation accuracy and average response times across a session.
* Automatically highlights your **focus area** with tailored mental-maths strategies on the end-of-round report.

## Project Structure

| File | Description |
| :--- | :--- |
| `index.html` | Single-file web soft-launch demo (HTML, Tailwind CSS, CSS theme variables, and Web Audio API). |
| `Userwindow.java` | Desktop entry point launching the Swing GUI on the Event Dispatch Thread. |
| `window_attr.java` | Main `JFrame` managing the 8-screen `CardLayout`, quiz loop, timers, animations, and reporting. |
| `Question.java` | Abstract base class defining shared question state, level clamping, and answer validation. |
| `EasyQuestion.java` | Subclass generating level-scaled Addition, Subtraction, and Multiplication problems. |
| `DivisionQuestion.java` | Subclass generating exact whole-number Division problems via `quotient × divisor`. |
| `ThemeManager.java` | Defines color palettes (`LIGHT_BLUE`, `DARK_MODE`, `EMERALD`). |
| `IconManager.java` | Utility class that renders anti-aliased infinity icons with `Graphics2D`. |
| `SoundManager.java` | Utility class synthesizing non-blocking audio tones on a daemon thread. |
| `Userinfo.java` | Data model storing player name, surname, student number, and `UserMode`. |

## Getting Started

### Option 1: Run the Web Demo Locally
Open `index.html` directly in any modern web browser—no build step or server required.

### Option 2: Compile & Run the Java Desktop App

#### Prerequisites
* **Java Development Kit (JDK) 8** or newer installed on your machine.

#### Compile & Run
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

## Built By

**Naledi Lawrence Namane** — BSc Physics Student at the University of the Western Cape (UWC)

[GitHub](https://github.com/naledi-lawrence) · [4441721@myuwc.ac.za](mailto:4441721@myuwc.ac.za)
