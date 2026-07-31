import javafx.css.Match;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

/**
 * Project 2 - HER
 * @author Gael Soto
 */
public class HER{
    //hashmap to allocate all moves into memory
    private HashMap<String, Matchbox> herMemory = new HashMap<>();
    //grab matchboxes and moves so HER can use them
    private final Random rand = new Random();
    //her mode, automatically true if mode isn't initially chosen
    private boolean smartMode = true;
    //for SLOW mode, we need both the match's board states and moves done on them to do punishments
    private ArrayList<String> statesOfMatch = new ArrayList<>();
    private ArrayList<Move> movesOfMatch = new ArrayList<>();


    //Initialize HER, this will store all HER information
    public HER(){
        herMemory = new HashMap<>();
    }

    //make HER choose a move
    public Move makeChoice(GameBoard boardState){
        //use encode from GameBoard.java
        String key = boardState.encodeGameBoard();
        //get matchbox
        Matchbox matchbox = herMemory.get(key);
        //make Move variable
        Move chosenMove;

        //check if null, input legal moves into matchbox
        if(matchbox == null){
            ArrayList<Move> legal = boardState.legalMovesForHer();
            //put it in matchbox
            matchbox = new Matchbox(legal);
            //put it in memory
            herMemory.put(key, matchbox);
        }
        //for fast mode she has to take a move randomly
        if(!smartMode){
            ArrayList<Move> moves = matchbox.getMoves();
            if(moves.isEmpty()){
                System.out.println("HER HAS NO MOVES");
                return null;
            }
            int rng = rand.nextInt(moves.size());
            chosenMove = moves.get(rng);
        }
        else{
            //this will be for SLOW MODE, make method to choose BEST move here
            chosenMove = matchbox.getBestMove(rand);
        }
        //if there has been moves, track them
        if(chosenMove!= null){
            statesOfMatch.add(key);
            movesOfMatch.add(chosenMove);
        }
        return chosenMove;
    }
    public void setSmartMode(boolean smart){
        smartMode = smart;
    }
    //learning method for HER
    public void learnFromOutcome(Status outcome) {
        //punish LOSS and if match states isnt empty
        if(outcome == Status.LOSS && !statesOfMatch.isEmpty()){
            //grab the last index of moves
            int lastMoveIndex = statesOfMatch.size() - 1;
            //last board state
            String lastBoard = statesOfMatch.get(lastMoveIndex);
            Move lastMove = movesOfMatch.get(lastMoveIndex);
            //grab that board state
            Matchbox matchbox = herMemory.get(lastBoard);
            //if it isnt null, remove a bead
            if(matchbox != null){
                //use adjustBeads method to punish the losing move.
                matchbox.adjustBeads(lastMove, -1);

            }
        }
        //clear after EVERY game because it will interfere with future games
        statesOfMatch.clear();
        movesOfMatch.clear();
    }

    //From the instructions, "HER automatically loses and you remove the bead from
    //HER’s second to last move and put all the other beads back", so make a method for that.
    //literally the SAME logic as the learnFromOutcome methods
    public void learnFromEmptyMatchbox(){
        //the match has to be equal or more than 2 moves to use
        if(statesOfMatch.size() >= 2){
            //grab 2nd to last index
            int secondToLastIndex = statesOfMatch.size() - 2;
            String secondLastBoard = statesOfMatch.get(secondToLastIndex);
            Move secondLastMove = movesOfMatch.get(secondToLastIndex);
            //get matchbox
            Matchbox matchbox = herMemory.get(secondLastBoard);
            //if not null -> change
            if(matchbox != null){
                matchbox.adjustBeads(secondLastMove, -1);
            }
        }
        //same thing as before, clear the match and moves done in match
        statesOfMatch.clear();
        movesOfMatch.clear();
    }

    //after switching to fast, we need to reset memory,
    //also realized I have to clear states and moves too
    public void resetMemory(){
        herMemory.clear();
        statesOfMatch.clear();
        movesOfMatch.clear();
    }

}
