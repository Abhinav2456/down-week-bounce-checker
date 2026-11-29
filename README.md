# Down-Week Bounce Checker

A Java command-line tool that checks, from Apple's weekly price history, whether the stock tends to bounce back the week after a down week, and whether that idea predicts better than just guessing "up" every week.

## The Problem

People who trade often say a stock "bounces back" after a bad week, so a down week is a good time to buy. I wanted to know if that is actually true for Apple, or if it just sounds true. Checking it by hand across 25+ years of weekly prices would take forever, so this program counts it for me and tells me whether the "bounce" rule is any better than a lazy guess.

## MVP Scope

Version 1.0 (the "Do" quadrant of my Eisenhower Matrix):

- Read Apple's weekly prices from a CSV file into an `ArrayList`
- Label each week UP or DOWN (this week's close vs. last week's close)
- Count how often an UP week followed a DOWN week, and followed an UP week
- Predict next week's direction from those counts
- Score the prediction rule on past weeks and compare it with simply "always guess UP"
- Handle errors: missing file, empty file, broken rows, too little data

## Future Plans

From the "Schedule" quadrant:

- Streak mode: what happens after 2 DOWN weeks in a row (feature branch)
- Let the user choose the CSV file from the command line to test other stocks
- Let the user pick the streak length (2, 3, 4 weeks...)
- Split down weeks into "small drop" vs. "big drop" and compare bounce rates
- Run several stocks and rank which one bounces back most often

The full matrix is in [`docs/Eisenhower_Matrix.docx`](docs/Eisenhower_Matrix.docx) and the system diagram is in [`docs/`](docs/).

## Tech Stack

- **Language:** Java (standard library only)
- **Java classes used:** `BufferedReader`, `FileReader`, `ArrayList`, `String.split`
- **Data storage:** a CSV file in `data/`
- **Data source:** Alpha Vantage weekly adjusted prices for AAPL, downloaded once and saved to `data/AAPL.csv`
- **Tools:** Git, GitHub, draw.io
