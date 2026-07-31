import java.util.ArrayList;

/**
 * Project 2 - HER
 * @author Gael Soto
 */
public class GameBoard {
    //since main grid is 3x3, we have to follow the same board structure
    //logic as well
    private final Pieces[][] gameBoard;
    //player goes first
    private boolean playerTurn = true;
    //make isGameActive to make sure it begins once everything is set, changes when turned on
    private boolean isGameActive;
    //I need private fields for 2-click system, set -1 because it won't interfere with other tiles
    private int selectR = -1;
    private int selectC = -1;
    //forgot to initialize HER in game since Main -> UI NOT logic
    //make boolean gameOver
    static boolean gameOver;
    static Status result;
    private final HER herAI;

    //construct it, public because we want all to use it
    public GameBoard(){
        //has to be 3x3
        gameBoard = new Pieces[3][3];
        //initialize HER, will use for AI move making later
        herAI = new HER();
        setUpBoard();
    }
    //getter method will be used to grab piece in setting up UI board
    public Pieces getPiece(int r, int c){
        return gameBoard[r][c];
    }

    //make a method that sets up all the board pieces
    //top is compPawns, middle is empty, bottom is playerPawn
    //public so all can use it
    public void setUpBoard(){
        //just iterate through columns because rows are fixed
        for(int col = 0; col < 3; col++){
            gameBoard[0][col] = Pieces.HER;
            gameBoard[1][col] = Pieces.EMPTY;
            gameBoard[2][col] = Pieces.PLAYER;
        }
        //make sure playerTurn is always true after board setup
        playerTurn = true;
    }
    //make functions to get activity of game for Main


    public void setAiMode(boolean aiMode) {
        herAI.setSmartMode(aiMode);
    }

    public void startGame() {
        isGameActive = true;
        gameOver = false;
        result = Status.ONGOING;
        setUpBoard();
        System.out.println("BEGINNING GAME");
        System.out.println("Initial Board:");
        printBoard();
    }
    public void stopGame(){
        isGameActive = false;
    }



    public void movePiece(Move m){
        //get moveTo
        gameBoard[m.moveToR][m.moveToC] = gameBoard[m.moveFromR][m.moveFromC];
        //the piece before it moved from is empty
        gameBoard[m.moveFromR][m.moveFromC] = Pieces.EMPTY;
        //printBoard();
    }

    //check legality of the move
    public boolean isLegal(Move m){
        //didnt add in bounds check
        if(m.moveToR < 0 || m.moveToR >= 3 || m.moveToC < 0 || m.moveToC >= 3){
            return false;
        }
        //grab piece and it's target
        Pieces p = gameBoard[m.moveFromR][m.moveFromC];
        Pieces target = gameBoard[m.moveToR][m.moveToC];


        //if selected is empty (not allowed)
        if(p == Pieces.EMPTY){
            return false;
        }

        //find differences of row and column to find direction (works with both opp and player)
        int diffInRow = m.moveToR - m.moveFromR;
        int diffInCol = m.moveToC - m.moveFromC;
        //check if moving forward correctly (? checks if it's player, it's -1 to move up, if it's not then it will =1 for
        //comp to move down.
        int forward = (p == Pieces.PLAYER) ? -1 : 1;

        //completely forgot about if the pawn is moving to an empty space
        if(diffInCol == 0 && diffInRow == forward){
            return (target == Pieces.EMPTY);
        }

        //capture diagonals, use OR for both -1 and 1 for both players (player and HER), but MUST move forward
        if((diffInCol == 1 || diffInCol == -1) && diffInRow == forward ){
            //if this piece eats HER
            if(p == Pieces.PLAYER){
                return target == Pieces.HER;
            }
            else{
                return target == Pieces.PLAYER;
            }
        }
        //if it doesn't pass all checks, then I assume it's illegal
        return false;
    }
    //now I have to generate legal moves for HER for her logic
    public ArrayList<Move> legalMovesForHer(){
        ArrayList<Move> legal = new ArrayList<>();
        //iterate each row and column
        for(int r = 0; r < 3; r++){
            for(int c = 0; c < 3; c++) {
                //focus on HER moving down (must always happen)
                int newR = r +1;
                if(gameBoard[r][c] == Pieces.HER){

                    //check if move foward is legal
                    Move mFoward = new Move(r,c,newR,c);
                    if(isLegal(mFoward)){
                        //add legal move to HER move
                        legal.add(mFoward);
                    }
                }
                //check diagonals
                Move mLeft = new Move(r,c,newR,c-1);
                if(isLegal(mLeft)){
                    legal.add(mLeft);
                }
                Move mRight = new Move(r,c,newR,c+1);
                if(isLegal(mRight)){
                    legal.add(mRight);
                }
            }
        }
        return legal;
    }

    //make HER move method for game loop
    public void makeHerMove(){
        Move herMove = herAI.makeChoice(this);
        //if she has no moves, punish empty matchbox
        if(herMove == null){
            System.out.println("HER has no more moves! Player wins!");
            result = Status.WIN;
            gameOver = true;
            //use empty matchbox method from HER
            herAI.learnFromEmptyMatchbox();
            return;
        }
        System.out.println("HER moves: (" + herMove.moveFromR + ", " + herMove.moveFromC +
                ") -> (" + herMove.moveToR + ", " + herMove.moveToC + ")");

        movePiece(herMove);

    }

    //win conditions for both players
    public Status resultChecker(){
        //if player wins (reaches top) loss for HER learning
        for(int c = 0; c < 3; c++){
            if(gameBoard[0][c] == Pieces.PLAYER){
                System.out.println("HER Loses");
                return Status.LOSS;
            }
        }
        //if HER wins
        for(int c = 0; c < 3; c++){
            if(gameBoard[2][c] == Pieces.HER){
                setUpBoard();
                System.out.println("HER Wins");
                return Status.WIN;
            }
        }
        //check if human will have moves after HER, if not then this means
        // they were left with no moves, resulting in HER winning.
        if(playerTurn) {
            boolean hasMoves = false;
            boolean hasPieces = false;
            for(int r = 0; r <3; r++){
                for(int c = 0; c < 3; c++){
                    if(gameBoard[r][c] == Pieces.PLAYER){
                        hasPieces = true;
                        //check directions
                        //fwd
                        Move m = new Move(r,c,r-1,c);
                        if(isLegal(m)){
                            //means they do have moves
                            hasMoves = true;
                            break;
                        }
                        //fwd left
                        m = new Move(r,c,r-1,c-1);
                        if(isLegal(m)){
                            hasMoves = true;
                            break;
                        }
                        //fwd right
                        m = new Move(r,c,r-1,c+1);
                        if(isLegal(m)){
                            hasMoves = true;
                            break;
                        }
                    }
                }
                if(hasMoves){
                    break;
                }
                //if not then winner
                if(!hasMoves){
                    return Status.WIN;
                }
                if(!hasPieces){
                    System.out.println("Player has no Pieces, HER WINS");
                    return Status.WIN;
                }
            }

        }
        //now HER
        else{
            if(legalMovesForHer().isEmpty()){
                System.out.println("HER has no moves, Player Wins!");
                return Status.LOSS;
            }
        }
        //if neither
        return Status.ONGOING;
    }
    //restart game after every finished match
    public void restart(){
        gameOver = false;
        result = Status.ONGOING;
        selectR = -1;
        selectC = -1;
        playerTurn = true;
        setUpBoard();
        System.out.println("-----New Game Made-----");
        printBoard();
    }

    //because HER is going to use a String key, we need to encode the board for HER
    public String encodeGameBoard(){
        StringBuilder sb = new StringBuilder(9);
        for(int r = 0; r < 3; r++){
            for(int c = 0; c < 3; c++){
                Pieces p = gameBoard[r][c];
                //set characters into string by positions
                if(p == Pieces.PLAYER){
                    sb.append('P');
                }
                else if(p == Pieces.HER){
                    sb.append('H');
                }
                else{
                    //empty is just anything but those 2
                    sb.append('.');
                }
            }
        }
        return sb.toString();
    }
    //wipe out HER memory for when she goes to fastMode, no memory -> reset board
    public void resetHERMemory(){
        herAI.resetMemory();
        if(isGameActive){
            //reset board
            setUpBoard();
        }
    }
    public void printBoard(){
        for(int r = 0; r < 3; r++){
            for(int c = 0; c < 3; c++){
                Pieces p = gameBoard[r][c];
                if(p == Pieces.PLAYER){
                    System.out.print("P");
                } else if (p == Pieces.HER){
                    System.out.print("H");
                }else{
                    System.out.print(".");
                }
            }
            System.out.println();
        }
    }
    //respond to click will control ALL game logic
    public void respondToClick(int row, int col) {
        playerTurn = true;
        //this must make sure that the game is NOT running or it's not player's turn yet. Ignore clicks
        if(!isGameActive){
            //do nothing if either it's not your turn or game isn't active.
            return;
        }

        if(selectR == -1){
            //only PLAYER PIECE can be selected
            if(gameBoard[row][col]== Pieces.PLAYER) {
                selectR = row;
                selectC = col;
                System.out.println("\n--- Player's Turn ---");
                System.out.println("Selected piece at (" + row + ", " + col + ")");
            }
            return;
        }
        //if selectR ISN'T -1, then it means we chose 1st click, so it proceeds to next click and that info is already
        //in, so use Move class
        Move m = new Move(selectR,selectC,row,col);
        //check legality
        if(isLegal(m)){
            movePiece(m);
            //reset selection variables for next use
            System.out.println("Moved piece to (" + row + ", " + col + ")");
            selectR = -1;
            selectC = -1;
            //after every move, check result
            if(result != Status.ONGOING){
                gameOver = true;
                herAI.learnFromOutcome(result);
                restart();
                //exit with return
                return;
            }
            playerTurn = false;
            //make HER move only if game isn't over.
            if(!gameOver) {
                //now HER turn right after
                System.out.println("---COMPUTER---");
                makeHerMove();
                printBoard();
                //check result after move
                result = resultChecker();
                if (result != Status.ONGOING) {
                    gameOver = true;
                    herAI.learnFromOutcome(result);
                    restart();
                    //exit here with return
                    return;
                }
                //revert back to player's turn
                playerTurn = true;
                }
            }
        else{

            //invalid move just resets selection
            System.out.println("INVALID MOVE");
            selectR = -1;
            selectC = -1;
        }
    }
}
