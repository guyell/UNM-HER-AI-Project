import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

/**
 * Project 2 - HER
 * @author Gael Soto
 *
 * THIS MAIN CLASS IS THE VISUAL. I was trying to tie in the
 * visual with logic when Game is its OWN thing without altering visual,
 * it is all done in here in terms of FX, logic is handled elsewhere.
 *
 */
public class Main extends Application {
    //set up 3x3 button
    private final Button[][] buttons = new Button[3][3];
    //initialize game
    GameBoard game = new GameBoard();
    //initialize the AI when UI finishes
    public void start(Stage stage) {
        //I need a boarder pane that can hold the gridpane and controls
        BorderPane root = new BorderPane();
        //create circle
        //googled how to make a 3x3 grid in FX and google recommended GridPane
        GridPane grid = new GridPane();
        //make gaps in grid
        grid.setHgap(10);
        grid.setVgap(10);

        for(int row = 0; row < 3; row++){
            for(int col = 0; col < 3; col++){
                Button tile = new Button();
                buttons[row][col] = tile;
                //after compiling the tile were too small, changing Scene(grid,200,200)
                //didn't work so change the tile size directly.
                tile.setPrefSize(100,100);
                //give each tile an action for their button
                final int r = row;
                final int c = col;

                tile.setOnAction(e->{
                    game.respondToClick(r,c);
                    //refresh after every tile action
                    refreshBoard();
                });
                //add onto grid
                grid.add(tile, col, row);
            }
        }
        //set onto main pane
        root.setCenter(grid);

        //grid onto border works, now the controls with space in between
        HBox panel = new HBox(5);
        //create buttons
        Button startButton = new Button("Start Game");
        Button endButton = new Button("End Game");
        Button slowButton = new Button("Slow Mode");
        Button fastButton = new Button("Fast Mode");
        //give actions
        startButton.setOnAction(e->{
            game.startGame();
        });
        endButton.setOnAction(e->{
            game.stopGame();
            System.out.println("Game Ended");
            stage.close();
        });
        slowButton.setOnAction(e->{
            System.out.println("Slow Mode Chosen");
            game.setAiMode(true);
            game.setUpBoard();
            refreshBoard();
        });
        fastButton.setOnAction(e->{
            System.out.println("Fast Mode Chosen");
            game.setAiMode(false);
            game.resetHERMemory();
            refreshBoard();
            System.out.println("* HER Memory Cleared *");
        });
        //set positions and set controls to HBox panel
        panel.setAlignment(Pos.CENTER);

        panel.getChildren().addAll(
                startButton,slowButton,fastButton, endButton);
        //set it to root
        root.setBottom(panel);
        //scene object with grid
        Scene scene = new Scene(root);
        //set the stage
        stage.setScene(scene);
        stage.setTitle("H.E.R. Game");
        stage.show();
        //check result
        refreshBoard();
    }
    //refresh board method will be used after every term.

    public void refreshBoard(){
        for(int row = 0; row < 3; row++){
            for(int col = 0; col < 3; col++) {
                //for each one, check what pawn type to make a circle
                Button button = buttons[row][col];
                //get pawn
                Pieces pawn = game.getPiece(row,col);
                //make black for player, red for AI
                if(pawn == Pieces.PLAYER){
                    Circle circle = new Circle(30);
                    circle.setFill(Color.BLACK);
                    circle.setStroke(Color.BLACK);
                    button.setGraphic(circle);
                }
                //if AI
                else if(pawn == Pieces.HER){
                    Circle circle = new Circle(30);
                    circle.setFill(Color.RED);
                    circle.setStroke(Color.RED);
                    button.setGraphic(circle);
                }
                //if empty
                else{
                    button.setGraphic(null);
                }
            }
        }
    }
    static void main(String[] args) {
        launch(args);
    }
}