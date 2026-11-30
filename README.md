# Down-Week Bounce Checker

A Java command-line tool that checks, from Apple's weekly price history, whether the stock tends to bounce back the week after a down week, and whether that idea predicts better than just guessing "up" every week.

## The Problem

People who trade often say a stock "bounces back" after a bad week, so a down week is a good time to buy. I wanted to know if that is actually true for Apple, or if it just sounds true. Checking it by hand across 25+ years of weekly prices would take forever, so this program counts it for me and tells me whether the "bounce" rule is any better than a lazy guess.

## How It Works

1. **Load:** reads the CSV line by line, splits each line on commas, and keeps the date and the split-adjusted close price. Broken rows are skipped with a warning. Weeks are sorted oldest to newest.
2. **Label:** each week is marked UP if it closed higher than the week before, otherwise DOWN.
3. **Test the rule:** the program walks through history one week at a time. For each week it guesses using only the weeks before it (after a DOWN week, has UP or DOWN happened more often so far?), checks the guess against what really happened, and only then adds that week to the counts. It scores "always guess UP" on the same weeks.
4. **Streak mode:** counts what happened the week after 2 DOWN weeks in a row and compares it with a single DOWN week.
5. **Report:** prints the bounce rates, the streak result, how the rule did against "always UP", and a prediction for next week.

![System diagram](docs/system_diagram.png)

The editable diagram is [`docs/system_diagram.drawio`](docs/system_diagram.drawio) (open it at [app.diagrams.net](https://app.diagrams.net)).

### Code layout

| File | Job |
|---|---|
| `src/BounceChecker.java` | Entry point: reads the arguments, runs each step, prints the report, handles errors |
| `src/PriceLoader.java` | Reads the CSV into an `ArrayList<Week>` and skips broken rows |
| `src/Week.java` | One week: date + close price |
| `src/PatternCounter.java` | The four counters (UP/DOWN after UP/DOWN) and the prediction rule |
| `src/Backtest.java` | Scores the rule against "always UP" without peeking at future weeks |
| `src/StreakChecker.java` | Streak mode: the week after 2 DOWN weeks in a row |

## MVP Scope

Version 1.0 (the "Do" quadrant of my [Eisenhower Matrix](docs/Eisenhower_Matrix.docx)):

- Read Apple's weekly prices from a CSV file into an `ArrayList`
- Label each week UP or DOWN (this week's close vs. last week's close)
- Count how often an UP week followed a DOWN week, and followed an UP week
- Predict next week's direction from those counts
- Score the prediction rule on past weeks and compare it with simply "always guess UP"
- Handle errors: missing file, empty file, broken rows, too little data

## Tech Stack

- **Language:** Java 8 or newer (standard library only, no external libraries)
- **Java classes used:** `BufferedReader`, `FileReader`, `ArrayList`, `String.split`
- **Data storage:** a CSV file in `data/`
- **Data source:** [Alpha Vantage](https://www.alphavantage.co/) weekly adjusted prices for AAPL (Nov 1999 to Nov 2026), downloaded once and saved to `data/AAPL.csv`, so no API key or internet connection is needed to run it
- **Tools:** Git, GitHub, draw.io

## Setup & Usage

**You need:** Java (check with `java -version`) and Git.

```bash
git clone https://github.com/Abhinav2456/down-week-bounce-checker.git
cd down-week-bounce-checker
javac -d out src/*.java
java -cp out BounceChecker
```

To test a different stock, pass the path to its weekly CSV. Any file with a date in the first column and a `close`, `adj close` or `adjusted close` column works (Alpha Vantage and Yahoo Finance downloads both do):

```bash
java -cp out BounceChecker data/MSFT.csv
```

### Example output

```
$ java -cp out BounceChecker
Loaded 1412 weeks from data/AAPL.csv (1999-11-12 to 2026-11-27)
Overall: 57.3% of weeks were UP (808 of 1411)

What happened the week AFTER...
  a DOWN week:  UP 54.7% of the time (330 of 603)
  an UP week:   UP 59.1% of the time (477 of 807)

Streak mode: the week after 2 DOWN weeks in a row...
  was UP 53.5% of the time (146 of 273)
  compared with 54.7% after a single DOWN week

Testing the rule on past weeks (each week guessed using only earlier weeks):
  Weeks tested:           1410
  Bounce rule accuracy:   56.5%
  "Always UP" accuracy:   57.2%
  Result: the bounce rule did NOT beat always guessing UP (-0.8 points)

Next week (after the week of 2026-11-27, which was UP):
  Prediction: UP
```

**What this means:** for Apple, the "bounce back" idea doesn't hold up. After a down week the stock went up *less* often (54.7%) than after an up week (59.1%), and after two down weeks in a row it was even lower (53.5%). Apple simply goes up in most weeks, so "always guess UP" was slightly more accurate than the bounce rule.

### Error handling

```
$ java -cp out BounceChecker nope.csv
Error: file not found: nope.csv
Usage (from the project folder): java -cp out BounceChecker [path/to/prices.csv]
With no file given, it uses data/AAPL.csv
```

| Situation | What happens |
|---|---|
| File doesn't exist (or is a folder) | `Error: file not found` plus usage, exit code 1 |
| Empty file | `Error: the file is empty` |
| No close-price column | Says it doesn't look like a price file |
| Broken rows (missing columns, `null`, negative prices) | Skipped with a warning naming the line; the rest of the file is used |
| Fewer than 20 usable weeks | Says how many weeks it found and that 20 are needed |
| More than one argument | Error plus usage |

## Roadmap

- [x] Project setup, Eisenhower Matrix and system diagram
- [x] Read weekly prices from the CSV
- [x] Label weeks UP / DOWN
- [x] Count what happens after DOWN and after UP weeks
- [x] Predict next week
- [x] Test the rule on past weeks vs. "always guess UP"
- [x] Error handling
- [x] **Schedule feature:** streak mode, the week after 2 DOWN weeks in a row (branch `feature/streak-mode`)
- [x] **Schedule feature:** choose the CSV file from the command line to test other stocks (branch `feature/choose-file`)
- [ ] Let the user pick the streak length (2, 3, 4 weeks...)
- [ ] Split down weeks into "small drop" vs. "big drop" and compare bounce rates
- [ ] Run several stocks and rank which one bounces back most often

## Demo

[Watch the video walkthrough](https://youtu.be/ToOgfSjAtsM)

## AI Usage

I built this project with help from Claude (AI), which my TA allowed for this project. I planned the idea and the build steps, reviewed and ran the code, and I can explain how every part works.
