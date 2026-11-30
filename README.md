# Ballon d'Or Predictor

A Java application that scores every top 5 league player each season, shows the predicted top 30 with Ballon d'Or win probabilities, and explains the factors behind each score.

## The Problem

The Ballon d'Or is soccer's most prestigious award meant to go to the best player of the season, but, its criteria are vague, as its unclear how much emphasis voters place the individual stats, the team trophies, or a player's overall story. This leads to fans debating if the winner really deserved it, or some other player did, and these debates are usually based on personal opinion. As a passionate soccer fan, I have always wondered if the award really goes to the best player or the best story, but there is no clear way to find out.

## How It Works

The program loads CSV files (FBref player stats for the 2017/18 to 2025/26 seasons, the Ballon d'Or top 30 with points for the award years 2018 to 2026 except 2020, and team-level trophies), joins them into one table with a row per player per season, and turns each row into 12 numbers (goals, assists, minutes, position, trophy flags, and trophies multiplied by goals plus assists). A linear model learns what share of a season's vote points a player receives from those numbers. The 30 highest scores become the predicted nominees, and their scores are converted into win probabilities. Each score is split into factors that add up exactly to it. To check the model, each test season is predicted by a model trained only on earlier seasons and compared with a baseline that ranks players by goals plus assists.


![System diagram](System-Diagram.drawio.png)

## Tech Stack

- **Language:** Java
- **Libraries:** SMILE (machine learning), Apache Commons CSV, JUnit (tests)
- **Build tool:** Maven
- **Data:** local CSV files in `data/`: FBref season exports into `data/raw`, the Ballon d'Or top 30 compiled by hand from Wikipedia, and a trophies table

## Setup

You need JDK 21 or newer, as well as either Maven or IntelliJ IDEA. The data is already in the repository.
```bash
git clone https://github.com/anirudhh-sriram/cs193-final-project
cd cs193-final-project
mvn test
```

`mvn test` runs the test and should end with `BUILD SUCCESS`. It may take a bit of time to finish.

Using IntelliJ instead: open the folder, wait for Maven to load, and run `src/main/java/ballondor/Main.java`.

## Usage
The program has two modes.

**Console mode:** asks for a season and prints the predicted top 30 with the factors behind the top scores.

```bash
mvn -q compile exec:java
```

This then prompts:

```
Enter a season's end year (2018, 2019, 2021, 2022, 2023, 2024, 2025, 2026) or q to quit: 2024
```
```
Season 2023/24 (award year 2024)
The model was trained on all the other seasons, so it has never seen this one.

Rank  Player                     Club               Win prob.  Real rank
   1  Jude Bellingham            Real Madrid            10.5%  3
   2  Vinicius Júnior            Real Madrid             8.0%  2
   3  Lautaro Martínez           Inter                   5.8%  7
   4  Rodrygo                    Real Madrid             5.6%  -
   5  Brahim Díaz                Real Madrid             5.2%  -
   6  Joselu                     Real Madrid             5.1%  -
   7  Kylian Mbappé              Paris SG                4.8%  6
   8  Erling Haaland             Manchester City         4.5%  5
   9  Álex Grimaldo              Leverkusen              4.3%  28
  10  Phil Foden                 Manchester City         3.6%  11
  11  Julián Álvarez             Manchester City         3.5%  -
  12  Lucas Vázquez              Real Madrid             3.4%  -
  13  Rodri                      Manchester City         2.9%  1
  14  Federico Valverde          Real Madrid             2.7%  17
  15  Toni Kroos                 Real Madrid             2.7%  9
  16  Victor Boniface            Leverkusen              2.5%  -
  17  Florian Wirtz              Leverkusen              2.5%  12
  18  Dani Carvajal              Real Madrid             2.4%  4
  19  Luka Modrić                Real Madrid             2.3%  -
  20  Marcus Thuram              Inter                   2.2%  -
  21  Hakan Çalhanoğlu           Inter                   1.9%  20
  22  Fran Garcia                Real Madrid             1.7%  -
  23  Paulo Dybala               Roma                    1.7%  -
  24  Jeremie Frimpong           Leverkusen              1.6%  -
  25  Gorka Guruzeta             Athletic Club           1.6%  -
  26  Álvaro Morata              Atlético Madrid         1.6%  -
  27  Borja Mayoral              Getafe                  1.4%  -
  28  Bernardo Silva             Manchester City         1.3%  -
  29  Iago Aspas                 Celta Vigo              1.3%  -
  30  Nicolás González           Fiorentina              1.3%  -

13 of the model's top 30 were real nominees (at most 30 could be found in the data).
The real winner was ranked #13 by the model.

Why the top 5 scored as they did (percentage points of vote share):

1. Jude Bellingham
     Baseline (average player)         +0.09 pts
     Goals and assists                 +0.53 pts
     Playing time                      -0.01 pts
     Position                          -0.14 pts
     Club won the league               +2.92 pts
     Club won the Champions League     +7.27 pts
     Nation won a tournament           +0.00 pts

2. Vinicius Júnior
     Baseline (average player)         +0.09 pts
     Goals and assists                 +0.41 pts
     Playing time                      -0.01 pts
     Position                          -0.28 pts
     Club won the league               +2.16 pts
     Club won the Champions League     +5.76 pts
     Nation won a tournament           +0.00 pts
```

An invalid year prints an error and asks again, and `q` quits.

**Web page mode:** writes a page you can open in a browser. It trains and explains all eight seasons, so it may take a bit of time to load.

```bash
mvn -q compile exec:java -Dexec.args="--web"
```

Then open `site/index.html`. Pick a season in the dropdown, and click a player's name to see the factors behind their score.

![Web page screenshot](docs/web-page.png)

## Results

The model is approximately on par with a simple goals-plus-assists baseline. On the final test seasons, which were 2025 and 2026, 
it found more real nominees (13.0 vs 10.5 on average) but ranked the winner higher in only one of the two seasons, so it did not meet the rule 
I set in advance for beating the baseline. The reason for this, from what I've observed, is that most of the score the model predicts comes from the club trophies, 
especially the Champions League. 

## Roadmap

- [x] Set up the Maven project with Smile and Commons CSV, and the folder structure
- [x] Download FBref season files and load them, merging mid-season transfers
- [x] Compile the Ballon d'Or top 30 with points for 2018 to 2026, with validation tests
- [x] Join stats to nominees by player name
- [x] Build the team-level trophies table and the feature table
- [x] Train a model on vote share and turn scores into probabilities that each player will win
- [x] Rank players and test against a goals + assists baseline
- [x] Show the factors behind each score
- [x] Command-line interface to pick a season
- [x] Build a GUI for a website (from the Schedule quadrant). It is only a static page, but still a GUI.
- [ ] Add advanced metrics like xG (FBref stopped publishing advanced stats in January 2026, so this needs another source)
- [ ] Account for exceptional players outside the top 5 leagues (e.g., Messi)

## Demo

[Watch the 3-4 minute video walkthrough](https://drive.google.com/file/d/1xTxzmZSkIyCrsIlzydZnrVxySwv6GQag/view?usp=sharing)

## Project Documents

- [Eisenhower Matrix](Eisenhower-Matrix.pdf)
- [System Diagram](System-Diagram.drawio.png)

## Author

Anirudh Sriram - [github.com/anirudhh-sriram](https://github.com/anirudhh-sriram)
