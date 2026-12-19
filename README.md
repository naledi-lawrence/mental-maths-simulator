# Mental Maths Simulator

A Java Swing desktop application built as a mental maths practice simulator.

## Current Features (Phase 1)
- Welcome screen with live theme switching (**Light Blue**, **Dark Mode**, **Emerald Green**)
- Student details form (Name, Surname, Student Number) with input validation
- Keyboard navigation (`Enter` moves between fields and submits the form)

## Project Files
- `Userwindow.java` — App entry point
- `window_attr.java` — Main GUI window and screen navigation (`CardLayout`)
- `ThemeManager.java` — Color theme definitions
- `Userinfo.java` — Student details model

## How to Run
Make sure you have Java (JDK) installed, then run:

```bash
javac *.java
java Userwindow 
``` 