import java.util.ArrayList;
import java.util.Random;

/**
 * Project 2 - HER
 * @author Gael Soto
 */
public class Matchbox {
    //for storing moves of matchboxes (lazy loading)
    private ArrayList<Move> moves = new ArrayList<>();
    //beads for AI punishment
    private ArrayList<Integer> beads = new ArrayList<>();
    //random for matchbox choice

    //tutor suggested to use legal moves
    public Matchbox(ArrayList<Move> legalMoves){
        for (Move m : legalMoves){
            moves.add(m);
            beads.add(2);
        }
    }
    //adjust beads to punishment or reward of match

    public void adjustBeads(Move target, int change){
        for(int i = 0; i < moves.size();i++){
            //grab a move and make sure its the same as the targeted move to make changes
            Move m = moves.get(i);
            if(m.moveFromR == target.moveFromR && m.moveToR == target.moveToR &&
                    m.moveFromC == target.moveFromC && m.moveToC == target.moveToC){
                int newBeads = beads.get(i) + change;
                //if it resulted to being zero or less, REMOVE it
                if(newBeads <= 0){
                    beads.remove(i);
                    moves.remove(i);
                    //print it out for debugging
                    System.out.print(beads + " ");
                    System.out.println(" REMOVED: (" + m.moveFromR + "," + m.moveFromC +") -> " +
                            "(" + m.moveToR + "," + m.moveToC + ")");
                }
                //if it's not 0 or less, set the beads at THAT move to new beads.
                else{
                    beads.set(i, newBeads);
                }
                //we exit right after we found a match and the beads are adjusted
                return;
            }
        }
        System.out.println("NOT FOUND in Matchbox");
    }

    public Move getBestMove(Random rand){
        //if moves and beads are empty
        if(moves.isEmpty() || beads.isEmpty()){
            System.out.println("Matchbox is Empty (getBestMove)");
            return null;
        }
        //get all possible moves and get their bead count
        ArrayList<Move> possibleMoves = new ArrayList<>();
        for(int i = 0; i < moves.size(); i++) {
            Move move = moves.get(i);
            int beadCount = beads.get(i);
            //add the move based on the bead count, then in the end choose random
            for (int j = 0; j < beadCount; j++) {
                possibleMoves.add(move);
            }
            System.out.println(beadCount);
        }
        //now possible moves is made to hold moves based on beads, choose random
        int randIndex = rand.nextInt(possibleMoves.size());
        //return the move
        return possibleMoves.get(randIndex);
    }

    //make getter for moves
    public ArrayList<Move> getMoves(){
        return new ArrayList<>(moves);
    }
}
