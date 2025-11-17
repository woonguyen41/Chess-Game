# Chess-Game
​
 A fully-featured Chess application for Android, built with Jetpack Compose. This project was created as a university assignment.
​
 ## Features
​
 *   **Complete Chess Rules**: Implements all standard chess rules, including:
     *   Basic piece movements (Pawn, Rook, Knight, Bishop, Queen, King).
     *   Special moves: Castling, Pawn Promotion, and En Passant.
     *   Game-ending conditions: Check, Checkmate, and Stalemate detection.
 *   **Game Modes**:
     *   **Player vs. Player (PvP)**: Play against a friend on the same device.
     *   **Player vs. Computer (PvC)**: Challenge a basic AI that makes random valid moves.
 *   **Score Tracking**: Keeps track of wins for both White and Black across matches.
 *   **Simple UI**: A clean and intuitive user interface for selecting game modes and playing the game.
​
 ## How to Play
​
 1.  **Launch the App**: When you open the application, you will be greeted with the main menu.
 2.  **Select a Game Mode**:
     *   Choose **"Player vs. Player"** to play with another person.
     *   Choose **"Player vs. Computer"** to play against the AI (you will play as White).
 3.  **Playing the Game**:
     *   The game follows standard chess rules. White always moves first.
     *   To move a piece, tap on it to select it (it will be highlighted with a yellow border).
     *   Tap on a valid destination square to move the piece. An invalid move will not be registered.
     *   The game automatically switches turns between players.
 4.  **Game End**:
     *   The game ends when a player is in **Checkmate**, or the game is a **Stalemate** (draw).
     *   A message will appear announcing the winner or a draw.
     *   Click **"Play Again"** to start a new match. The score will be preserved.
 5.  **Return to Menu**: You can click **"Back to Menu"** at any time during the game to return to the mode selection screen.
​
 ## Author
​
 *   **Name**: Nguyen Doan Duc Manh
