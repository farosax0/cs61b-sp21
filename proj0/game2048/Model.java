package game2048;

import java.util.Formatter;
import java.util.Observable;


/** The state of a game of 2048.
 *  @author TODO: YOUR NAME HERE
 */
public class Model extends Observable {
    /** Current contents of the board. */
    private Board board;
    /** Current score. */
    private int score;
    /** Maximum score so far.  Updated when game ends. */
    private int maxScore;
    /** True iff game is ended. */
    private boolean gameOver;

    /* Coordinate System: column C, row R of the board (where row 0,
     * column 0 is the lower-left corner of the board) will correspond
     * to board.tile(c, r).  Be careful! It works like (x, y) coordinates.
     */

    /** Largest piece value. */
    public static final int MAX_PIECE = 2048;

    /** A new 2048 game on a board of size SIZE with no pieces
     *  and score 0. */
    public Model(int size) {
        board = new Board(size);
        score = maxScore = 0;
        gameOver = false;
    }

    /** A new 2048 game where RAWVALUES contain the values of the tiles
     * (0 if null). VALUES is indexed by (row, col) with (0, 0) corresponding
     * to the bottom-left corner. Used for testing purposes. */
    public Model(int[][] rawValues, int score, int maxScore, boolean gameOver) {
        int size = rawValues.length;
        board = new Board(rawValues, score);
        this.score = score;
        this.maxScore = maxScore;
        this.gameOver = gameOver;
    }

    /** Return the current Tile at (COL, ROW), where 0 <= ROW < size(),
     *  0 <= COL < size(). Returns null if there is no tile there.
     *  Used for testing. Should be deprecated and removed.
     *  */
    public Tile tile(int col, int row) {
        return board.tile(col, row);
    }

    /** Return the number of squares on one side of the board.
     *  Used for testing. Should be deprecated and removed. */
    public int size() {
        return board.size();
    }

    /** Return true iff the game is over (there are no moves, or
     *  there is a tile with value 2048 on the board). */
    public boolean gameOver() {
        checkGameOver();
        if (gameOver) {
            maxScore = Math.max(score, maxScore);
        }
        return gameOver;
    }

    /** Return the current score. */
    public int score() {
        return score;
    }

    /** Return the current maximum game score (updated at end of game). */
    public int maxScore() {
        return maxScore;
    }

    /** Clear the board to empty and reset the score. */
    public void clear() {
        score = 0;
        gameOver = false;
        board.clear();
        setChanged();
    }

    /** Add TILE to the board. There must be no Tile currently at the
     *  same position. */
    public void addTile(Tile tile) {
        board.addTile(tile);
        checkGameOver();
        setChanged();
    }

    /** Tilt the board toward SIDE. Return true iff this changes the board.
     *
     * 1. If two Tile objects are adjacent in the direction of motion and have
     *    the same value, they are merged into one Tile of twice the original
     *    value and that new value is added to the score instance variable
     * 2. A tile that is the result of a merge will not merge again on that
     *    tilt. So each move, every tile will only ever be part of at most one
     *    merge (perhaps zero).
     * 3. When three adjacent tiles in the direction of motion have the same
     *    value, then the leading two tiles in the direction of motion merge,
     *    and the trailing tile does not.
     * */
    public boolean tilt(Side side) {
        boolean changed;
        changed = false;

        // TODO: Modify this.board (and perhaps this.score) to account
        /* for the tilt to the Side SIDE. If the board changed, set the
         changed local variable to true.
         */
         // init needed vars
        Board b = this.board;
        int boardSize = b.size();
        // core logic starts here
        /*
                            col0 col1 col2 col3
            after[0]  ->   {  0,   0,   4,   2 }   <- board row 3 (top)
            after[1]  ->   {  0,   0,   0,   0 }   <- board row 2
            after[2]  ->   {  0,   0,   0,   0 }   <- board row 1
            after[3]  ->   {  0,   0,   0,   0 }   <- board row 0 (bottom)
         */
        // col is fixed and row will iterate
        b.setViewingPerspective(side);
        boolean isChanged = false;
        for (int col = 0; col < boardSize; col++){
            // int topEmptyIndex = 0;
            int topEmptyIndex = giveFirstEmptyIndex(b, boardSize, col);
            // find fist valid tile
            int firstValidRow = giveFirstValidRow(b, boardSize, col);
            if (firstValidRow == -1) { // then no valid tile in this column, no operations needed
                isChanged = false;
                continue;
            }
            Tile firstValidTile = b.tile(col, firstValidRow);
            // at this point, there is at least one valid tile
            Tile secondValidTile = nearestTileNotNull(b, firstValidRow, col);
            if (secondValidTile == null){ // then only one value exist here "firstValidTile", move it
                isChanged = moveNoMerge(topEmptyIndex, col);
                if (isChanged){
                    changed = true;
                }
            }
            // if 1st valid tile equals 2nd one, merge them and then move normally
            else if (firstValidTile.value() == secondValidTile.value()){
               isChanged = moveWithMerge(col);
                if (isChanged){
                    changed = true;
                }
            } else { // this means that first valid value not equal to the second one, move them normally
                isChanged = moveNoMerge(topEmptyIndex, col);
                if (isChanged){
                    changed = true;
                }
            }

        }
        b.setViewingPerspective(Side.NORTH);

        checkGameOver();
        if (changed) {
            setChanged();
        }
        return changed;
    }
     /** Returns the top empty place in a given column, if no empty space, it returns -1*/
    public static int giveFirstEmptyIndex(Board b, int boardSize, int col){
        /*
                           col0 col1 col2 col3
            after[0]  ->   {  0,   0,   4,   2 }   <- board row 3 (top)
            after[1]  ->   {  0,   0,   0,   0 }   <- board row 2
            after[2]  ->   {  0,   0,   0,   0 }   <- board row 1
            after[3]  ->   {  0,   0,   0,   0 }   <- board row 0 (bottom)
         */
        int topEmptyIndex = 3;
        for (int row = boardSize-1; row >= 0; row--){ // start always at row=3
            Tile myTile = b.tile(col, row);
            if (myTile == null){
                if (topEmptyIndex >= row){ // for col=2, is 3 >= 2 -> yes, then assign topEmptyIndex to 2
                    topEmptyIndex = row;
                    return topEmptyIndex;
                }
            }
        }
        return -1;
    }
    /** Returns the first not null tile in a given column, if all are null it returns null*/
    public static int giveFirstValidRow(Board b, int boardSize, int col){
        /*
                            col0 col1 col2 col3
            after[0]  ->   {  0,   0,   4,   2 }   <- board row 3 (top)
            after[1]  ->   {  0,   0,   0,   0 }   <- board row 2
            after[2]  ->   {  0,   0,   0,   0 }   <- board row 1
            after[3]  ->   {  0,   0,   0,   0 }   <- board row 0 (bottom)
         */
        for (int row = boardSize-1; row >= 0; row--){
            Tile firstValidTile = b.tile(col, row);
            if (firstValidTile != null){
                return row;
            }
        }
        return -1;
    }
    /**
     Returns the nearest valid tile, if didn't find, it sends null
     */
    public static Tile nearestTileNotNull(Board b, int firstValidRow, int col){
        int boardSize = b.size();
        // if firstValidColIndex is the last index in board func will crash, handle
        if (firstValidRow == 0) {
            // nothing under it. return null
            Tile nullTile = null;
            return nullTile;
        }
        // if nothing is valid send null
        for (int row = firstValidRow-1; row >= 0; row--){
            Tile myTile = b.tile(col, row);
            if (myTile != null){
                return myTile;
            }
        }
        Tile nullTile = null;
        return nullTile;
    }

    public boolean moveNoMerge(int topRowIndex, int col){
        Board b = this.board;
        int boardSize = b.size();
        int emptyIndex = topRowIndex;
        boolean isMoved = false;
        /*
                            col0 col1 col2 col3
            after[0]  ->   {  0,   0,   4,   0 }   <- board row 3 (top)
            after[1]  ->   {  0,   0,   0,   2 }   <- board row 2
            after[2]  ->   {  0,   0,   0,   0 }   <- board row 1
            after[3]  ->   {  0,   0,   0,   0 }   <- board row 0 (bottom)
         */
        for (int row = topRowIndex-1; row >= 0; row--){
            Tile tileToMove = b.tile(col, row);
            if (tileToMove != null) {
                b.move(col, emptyIndex, tileToMove);
                emptyIndex--;
                isMoved = true;
            }
        }
        return isMoved;
    }

    public boolean moveWithMerge(int col){
        Board b = this.board;
        int boardSize = b.size();
        int target = boardSize - 1;     // recomputed here, so topRowIndex isn't used
        boolean canMerge = false;  // can the tile above target still merge?
        boolean moved = false;

        for (int row = boardSize - 1; row >= 0; row--) {
            Tile tile = b.tile(col, row);
            if (tile == null) {
                continue;
            }
            if (canMerge && b.tile(col, target + 1).value() == tile.value()) {
                b.move(col, target + 1, tile);
                score += b.tile(col, target + 1).value();
                canMerge = false;  // a merged tile can't merge again
                moved = true;
            } else {
                if (row != target) {
                    b.move(col, target, tile);
                    moved = true;
                }
                target--;
                canMerge = true;
            }
        }
        return moved;
        }

    /** Checks if the game is over and sets the gameOver variable
     *  appropriately.
     */
    private void checkGameOver() {
        gameOver = checkGameOver(board);
    }

    /** Determine whether game is over. */
    private static boolean checkGameOver(Board b) {
        return maxTileExists(b) || !atLeastOneMoveExists(b);
    }

    /** Returns true if at least one space on the Board is empty.
     *  Empty spaces are stored as null.
     * */
    public static boolean emptySpaceExists(Board b) {
        /* loop on the board by tile
            if tile is null then return true, else return false
             {
                {0, 0, 0, 0},
                {2, 4, 2, 4},
                {4, 2, 4, 2},
                {2, 4, 2, 4},
             }
        */
        int boardSize = b.size();
        for(int col = 0; col < boardSize; col++){
            for(int row = 0; row < boardSize; row++){
                Tile currentTile = b.tile(col, row);
                if (currentTile == null){
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Returns true if any tile is equal to the maximum valid value.
     * Maximum valid value is given by MAX_PIECE. Note that
     * given a Tile object t, we get its value with t.value().
     */
    public static boolean maxTileExists(Board b) {
        int boardSize = b.size();
        for(int col = 0; col < boardSize; col++){
            for(int row = 0; row < boardSize; row++){
                Tile currentTile = b.tile(col, row);
                if (currentTile == null){
                    continue;
                }
                int currentValue = currentTile.value();
                if (currentValue == Model.MAX_PIECE){
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Returns true if there are any valid moves on the board.
     * There are two ways that there can be valid moves:
     * 1. There is at least one empty space on the board.
     * 2. There are two adjacent tiles with the same value.
     */
    public static boolean atLeastOneMoveExists(Board b) {
        if(Model.emptySpaceExists(b) || Model.maxTileExists(b)) {return true;}
        // use the same loop to compare between two adjacent tiles
        int boardSize = b.size();
        for (int col = 0; col < boardSize; col++) {
            for (int row = 0; row < boardSize; row++) {
                int currentTileVal = b.tile(col, row).value();
                // check by direction
                /*
                 First: Right direction
                    available if  NOT row+1 == boardSize
                 Second: Left direction
                    available if  NOT row-1 < 0
                 Third: Up direction
                     available if NOT col-1 < 0
                 Fourth: Down direction
                     available if NOT col+1 == boardSize
                 */
                if (!(row+1 == boardSize)){
                    int rightTileVal = b.tile(col, row+1).value();
                    if (currentTileVal == rightTileVal){return true;}
                }
                if (!(row-1 < 0)) {
                    int leftTileVal = b.tile(col, row-1).value();
                    if (currentTileVal == leftTileVal){return true;}
                }
                if (!(col-1 < 0)) {
                    int upperTileVal = b.tile(col-1, row).value();
                    if (currentTileVal == upperTileVal){return true;}
                }
                if (!(col+1 == boardSize)) {
                    int lowerTileVal = b.tile(col+1, row).value();
                    if (currentTileVal == lowerTileVal){return true;}
                }
            }
                }
        return false;
            }


    @Override
     /** Returns the model as a string, used for debugging. */
    public String toString() {
        Formatter out = new Formatter();
        out.format("%n[%n");
        for (int row = size() - 1; row >= 0; row -= 1) {
            for (int col = 0; col < size(); col += 1) {
                if (tile(col, row) == null) {
                    out.format("|    ");
                } else {
                    out.format("|%4d", tile(col, row).value());
                }
            }
            out.format("|%n");
        }
        String over = gameOver() ? "over" : "not over";
        out.format("] %d (max: %d) (game is %s) %n", score(), maxScore(), over);
        return out.toString();
    }

    @Override
    /** Returns whether two models are equal. */
    public boolean equals(Object o) {
        if (o == null) {
            return false;
        } else if (getClass() != o.getClass()) {
            return false;
        } else {
            return toString().equals(o.toString());
        }
    }

    @Override
    /** Returns hash code of Model’s string. */
    public int hashCode() {
        return toString().hashCode();
    }
}
