# KEN Group 13 - Project 2-1 (KEN2300)

Welcome to the GitLab repository for Project 2-1!

### Useful links

- [Code](https://gitlab.maastrichtuniversity.nl/project-2-1-25-26/dsai/team_13)
- [Issue Board](https://gitlab.maastrichtuniversity.nl/project-2-1-25-26/dsai/team_13/-/boards)

### Running the project

##### From VSCode

Ensure the [Java Extension Pack](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack) is installed. Open the folder containing the project using VSCode, and wait for the Maven integration plugin to load. A tab called `Maven` will appear. Expand it, and navigate to `java > app > main > run` and click on the Play button next to it.

##### From Intellij Idea

Open the folder containing the project in Idea. In the top right corner, expand the dropdown, and select `Edit Configurations`. Click on the + in the top left to create a new Run Configuration, and select maven in the new dropdown. Once the run configuration has been created, give it a name you like. Under run, edit the `Command Line` field to say `javafx:run`. Press apply and OK. Select the run configuration from the dropdown, and press the green play button.

##### From the terminal

Ensure Java is installed on your system.

###### Windows

Open a terminal in the folder containing the project. Use the following command.

```bash
./mvnw.cmd javafx:run
```

###### MacOS & Linux

Open a terminal in the folder containing the project. Use the following command.

```bash
./mvnw javafx:run
```

### Game Rules

#### Overview
This implementation follows the classic rules of Hearts, a trick-taking card game for 2 or more players.

#### Setup
- A standard 52-card deck is used.
- Cards are shuffled and distributed evenly among players. If the number of cards isn't divisible by the number of players, some cards (starting from specific ones) are removed to ensure even distribution.
- Each player discards 3 cards, which are passed to the next player in a clockwise manner.

#### Gameplay
- The game consists of multiple rounds, each with several tricks.
- Each trick starts with the player who has the Two of Clubs leading the first trick.
- Players must follow suit if possible. If not, they can play any card.
- Hearts cannot be led (started a trick) unless Hearts have been "broken" (a Heart has been played in a previous trick).
- On the first trick, players cannot play Hearts or the Queen of Spades unless they have no other legal cards.

#### Trick Winning
- The player who plays the highest card of the leading suit wins the trick.
- Card ranking (from lowest to highest): 2, 3, 4, 5, 6, 7, 8, 9, 10, Jack, Queen, King, Ace.
- The trick winner collects all cards played in the trick and leads the next trick.

#### Penalties and Scoring
- Penalty points are assigned to cards collected in tricks:
  - Queen of Spades: 13 points
  - Each Heart: 1 point
  - Other cards: 0 points
- At the end of each round, players receive penalty points based on the cards they collected.
- Special rule - Shooting the Moon: If a player collects all 13 Hearts and the Queen of Spades, they score 0 points for the round, and every other player scores 26 points.

#### Game End
- The game continues until a player reaches 100 or more points.
- The player with the lowest score at the end of the game wins.
