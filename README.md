# RoboRally – Multiplayer Game in Java (Team "Knorrige Korrelate")

A digital, networked version of the board game **RoboRally**, developed by a team of five students in the **Software Development Practical (SEP) at LMU Munich** (winter semester 2024/25).

The original repository is hosted on the LMU GitLab of the course. It is published here with the agreement of the whole team.

**Tech stack:** Java 21 · JavaFX · Sockets / client–server architecture · JSON message protocol (Gson) · Maven · Git

## My contribution (Joody Elgarhi)

I worked mainly on the **server, the network communication and the game logic**:

- **Server & networking** – `GameServer`, `PlayerHandler` and the message protocol (`Message`, `MessageBody`)
- **Game logic** – checkpoints and checkpoint tokens, winner condition, turn priority based on the distance to the antenna
- **Player management** – only the agreed number of players can connect; the game continues for the remaining players if someone disconnects
- **AI client & ViewModel** – together with Kenzy Abbas, e.g. the rules for placing the "Again" card and clearer game notifications
- **Documentation** – Javadoc for the project

About 108 commits and 4,300 lines of code over the course of the project (November 2024 – February 2025).

---

## About the game



## What is RoboRally?

RoboRally is a tactical multiplayer board game that challenges players to maneuver their robots through various maps (factories) filled with obstacles, conveyor belts, and other dangers. Each player chooses cards in a specific order, selecting and sequencing command cards to control their robot's movements and actions on the game board in order to reach a set of checkpoints in the correct sequence. The difficulty arises from the unexpected. Players have predetermined the order of the cards they want to play but have no idea how their robots will interact with other robots and the ever-changing map settings. RoboRally is a game full of strategy and adaptability. It blends strategic planning, **unpredictability**, and player engagement to create a unique and enjoyable experience during each game.

## For who is RoboRally? 

RoboRally is designed for players who love **strategy, problem-solving, and fast-paced digital challenges**. Whether you're a fan of the original board game or new to the experience, our **laptop version** offers an exciting way to navigate chaotic racecourses, outmaneuver opponents, and test your programming skills. 
Perfect for:
- Strategy enthusiasts, 
- Tech-savvy gamers,
- Competitive multiplayer fans!
Whether you're playing solo or with friends, RoboRally delivers a thrilling experience full of unexpected twists and tactical depth.

## How to install RoboRally?
It's very simple!

### Step 1: Install Java Development Kit (JDK)  
First ensure you have the latest version of Java Developement Kit (JDK).

### Step 2: Build the Game
The JAR files are not included in this repository because of their size. Build them with Maven:
```sh
mvn clean package            # client JAR
mvn clean package -P server  # server JAR
```
You will then have two JAR files:
- 'knorrige-korrelate-1.0-SNAPSHOT-server.jar'
- 'knorrige-korrelate-1.0-SNAPSHOT-client.jar'


## How to start the Game

### Locate Your Files  
You now have the game installed and want to start the game, but don't know how. Follow the next steps to ensure a great start to your game.

Use your terminal to navigate to the folder where the JAR files are stored:  
```sh
cd Path/To/Your/Folder
```


### Running the server
Before starting the game, you **must start the server** first. Run the following command in your terminal:  
```sh
java -jar knorrige-korrelate-1.0-SNAPSHOT-server.jar
```
The server will prompt you to **enter the number of players (2-6)**. You must select a fixed number of players before starting the game.

### Running the Client
After starting the server, each player must run the following command:  
```sh
java -jar knorrige-korrelate-1.0-SNAPSHOT-client.jar
```
This will open the game’s user interface, where players can choose between:  
- **Client** (human player)  
- **RandomAI** (completely random moves)  
- **Bissi weniger random AI** (AI with a pathfinding algorithm for a more challenging game)  

![New Choose Client](images/NewChooseClient.png)
![NewClientOptions](images/NewChooseClientOption.png)
---


## How to play

### 1. Choose a name and a figure
Each player must choose a **unique** name and figure to represent them in the game.
![Log in Window](images/Log_in_window.png)

### 2. Entering the Lobby
Once inside, you can chat with all players publicly or send private messages using:  
```sh
@username: Your message here
```
Once ready, click the **"Ready"** button at the top of the screen. 
![Lobby Window](images/Lobby_window.png)

### 3️. Map Selection  
The first player to press **Ready** will choose a map from:  
- **Dizzy Highway**  
- **Extra Crispy**  
- **Lost Bearings**  
- **Death Trap**  
![Map Selection](images/Map_Selection_Window.png)

### 4️. Choose a Starting Point  
Players take turns selecting a **starting position** on the map.
This happens one after the other, depending on the order of the players who joined.
![Starting Point](images/Select_Starting_Point_window.png)

### 5. Choose your Cards
Each player receives **9 cards** and must choose **5**.  
This happens **simultaneously**. The first player to finish choosing starts a **30-second countdown** for the rest. If a player doesn’t pick in time, the first 5 cards in their deck will be auto-selected.
![Choose Card](images/Choose_Cards_window.png)


### 6. Play
After all players have choosen their cards, the fun can begin.
The round order is determined by **proximity to the Antenna**.  
To play a card, press **"Play"** in the top-right corner. This simulates discarding cards in a real board game. 
![Play](images/Press_play_Button_window.png)

### Disconnections
If a player disconnects, the game continues without them. If only **two** players remain and one disconnects, the remaining player **automatically wins**.

### Don't remember which Robot you are
If a player forgets which robot they selected, they can simply hover over any robot to see which player it belongs to.
![Remember](images/Remember.png)

---

### Rules
Not sure how to play? Visit our **Wiki** page under **"Regeln"** to learn the full game rules.

---

#### Have fun

## UI and Layout
- **Top of the screen:** Displays game updates (e.g., who played what card).  
- **Right side:** Chat window for public and private messages.  
- **Below chat:** List of all connected players, including:  
  - Name  
  - Figure  
  - Player ID  
  - Energy  
- **Bottom:** Displays the **current player** and **phase of the game**.
![UI and Layout](images/Press_play_Button_window.png)
---

## Authors & Programmers 

- **Felix Umar Leclare**  
- **Manuel Maximilian Steinkilberg**  
- **Keke Le**  
- **Joody Elgarhy**  
- **Kenzy Abbas**  

---

## Have fun!
We hope you enjoy playing **Knorrige Korrelate's RoboRally**! 