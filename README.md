# 🎓 Java Quiz Application

A multiple-choice quiz application built using Java Swing with threading support.

## Features
- 10 Multiple choice questions on Java/OOP concepts
- 15-second countdown timer per question (uses Java Threads)
- Live score tracking
- Skip question option
- Color-coded answer feedback (green = correct, red = wrong)
- Full answer review screen at the end
- Grade calculation (A+, A, B, C, F)
- Retry option

## Concepts Used
- Java Swing (GUI)
- Threads and Daemon Threads
- Arrays
- JFrame, JPanel, JButton, JLabel
- Event Handling (ActionListener, MouseListener)
- Inner Classes

## How to Run

Make sure Java JDK 17 is installed.
```bash
javac QuizApp.java
java QuizApp
```

## Project Structure
```
QuizProject/
├── QuizApp.java     # Main application file
└── README.md        # Project documentation
```

## Screenshots
(Add your screenshot here)

## Author
Your Name  
College Name  
Subject: Java Programming Lab
```

Save the file.

Your folder should now look like:
```
QuizProject/
├── QuizApp.java
└── README.md
```

---

## STEP 6 — Upload to GitHub

Open Command Prompt **inside your QuizProject folder** (type `cmd` in the address bar of the folder).

Now type these commands **one by one**, pressing Enter after each:
```
git init
```
```
git add .
```
```
git commit -m "first commit - quiz app"
```

Now go back to the GitHub page that opened after you created the repo. Copy the line that looks like this:
```
git remote add origin https://github.com/YOURUSERNAME/QuizApp.git
```
Paste it in Command Prompt and press Enter.

Then type:
```
git branch -M main
```
```
git push -u origin main