import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class KolkoIKrzyzyk extends JFrame implements ActionListener {
    private enum State {UNFINISHED, WON_X, WON_O, DRAW}

    // Buttons for all boards
    private JButton[][] buttons = new JButton[9][9];
    // Changing label telling whose turn it is
    private JLabel turnLabel = new JLabel("Kolej gracza: X", SwingConstants.CENTER);
    // Panels holding 9 buttons each for each small board
    private JPanel[][] boardPanels = new JPanel[3][3];
    // Panel holding small boards
    private JPanel mainBoardPanel = new JPanel();

    // Table stores if a small board is won by x, won by y, came to a draw or is unfinished
    private State[][] finishedBoard = new State[3][3];
    // Stores last successful position of a click
    private Point lastPoint = new Point(0,0);
    // Stores if a player should be allowed to place on any unfinished board
    private boolean allowAnywhere;

    public KolkoIKrzyzyk() {
        allowAnywhere = true;
        for(int i = 0; i < 3; i++){
            for(int j = 0; j < 3; j++){
                finishedBoard[i][j]=State.UNFINISHED;
            }
        }

        setTitle("Kółko i Krzyżyk^2");
        setSize(600, 630);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        turnLabel.setFont(new Font("Arial", Font.BOLD, 30));
        turnLabel.setForeground(new Color(0,0,170));
        add(turnLabel, BorderLayout.NORTH);

        mainBoardPanel.setLayout(new GridLayout(3, 3, 5, 5));
        mainBoardPanel.setBackground(Color.BLACK);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                boardPanels[row][col] = new JPanel();
                boardPanels[row][col].setLayout(new GridLayout(3, 3));
                boardPanels[row][col].setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));

                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 3; j++) {
                        int globalRow = row * 3 + i;
                        int globalCol = col * 3 + j;
                        buttons[globalRow][globalCol] = new JButton("");
                        buttons[globalRow][globalCol].addActionListener(this);
                        buttons[globalRow][globalCol].setBackground(Color.white);
                        buttons[globalRow][globalCol].setFont(new Font("Arial", Font.BOLD, 25));
                        boardPanels[row][col].add(buttons[globalRow][globalCol]);
                    }
                }
                mainBoardPanel.add(boardPanels[row][col]);
            }
        }

        add(mainBoardPanel, BorderLayout.CENTER);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        JButton clickedButton = (JButton) e.getSource();

        // Position of NOW clicked button on a big board (0-2,0-2)
        Point positionOfClicked = getPositionOfClickedButton(clickedButton);
        // Position of board that the NOW clicked button is (0-2,0-2)
        Point boardPositionOfClicked = positionOfClicked.getBoardPosition();
        // Position of NOW clicked button on a small board (0-2,0-2)
        Point clickedPositionOnBoard = positionOfClicked.getPositionOnBoard();
        // Position of LAST clicked button on a small board (0-2,0-2)
        Point lastClickedPositionOnBoard = lastPoint.getPositionOnBoard();

        if(clickedButton.getText().isEmpty() &&
                (boardPositionOfClicked.equals(lastClickedPositionOnBoard) || allowAnywhere) &&
                finishedBoard[boardPositionOfClicked.getX()][boardPositionOfClicked.getY()] == State.UNFINISHED) {
            // Now we are sure the clicked button could be clicked (was white),
            // meaning:
            // it was on a board pointing by last click or allowAnywhere was true
            // it was on an unfinished board
            // it was empty

            // Changes white to gray
            clearColorOfPossibleSection(lastClickedPositionOnBoard);

            // Adds text to clicked button and changes turn
            if (turnLabel.getText().equals("Kolej gracza: X")) {
                clickedButton.setText("X");
                clickedButton.setForeground(new Color(0,0,170));
                turnLabel.setText("Kolej gracza: O");
                turnLabel.setForeground(new Color(0,170,0));
            } else {
                clickedButton.setText("O");
                clickedButton.setForeground(new Color(0,170,0));
                turnLabel.setText("Kolej gracza: X");
                turnLabel.setForeground(new Color(0,0,170));
            }

            // If the small board was finished - change its color
            if(checkIfFinished(boardPositionOfClicked))
                changeColorOfFinished(boardPositionOfClicked);

            // If clicked is pointing to a finished board, allow the next player to click anywhere
            allowAnywhere = finishedBoard[clickedPositionOnBoard.getX()][clickedPositionOnBoard.getY()] != State.UNFINISHED;

            // Changes buttons to white where next player is allowed clicking
            changeColorOfPossibleSection(clickedPositionOnBoard);

            // Check if game is finished
            State gameResult = checkIfGameIsFinished();
            if (gameResult != State.UNFINISHED) {
                handleGameOver(gameResult);
            }

            // Sets NOW clicked as LAST clicked
            lastPoint = new Point(positionOfClicked);
        }
    }

    private void handleGameOver(State result) {
        String message;
        if (result == State.WON_X) message = "Gracz X wygrał grę!";
        else if (result == State.WON_O) message = "Gracz O wygrał grę!";
        else message = "Remis! Nikt nie może już wygrać.";

        Object[] options = {"Zagraj ponownie", "Wyjdź"};
        int choice = JOptionPane.showOptionDialog(
                this,
                message,
                "Koniec gry",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choice == JOptionPane.YES_OPTION) {
            restartGame();
        } else {
            System.exit(0);
        }
    }

    private void restartGame() {
        // Reset of table with states
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                finishedBoard[i][j] = State.UNFINISHED;
            }
        }

        // Reset buttons on board
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                buttons[row][col].setText("");
                buttons[row][col].setBackground(Color.white);
            }
        }

        // Reset state of vars
        allowAnywhere = true;
        lastPoint = new Point(0, 0);
        turnLabel.setText("Kolej gracza: X");
        turnLabel.setForeground(new Color(0, 0, 170));
    }

    public void clearColorOfPossibleSection(Point boardPosition){
        if(!allowAnywhere) {
            changeColorOfBoardSection(boardPosition, new Color(190, 190, 190));
        } else {
            for(int row = 0; row < 3; row++){
                for(int col = 0; col < 3; col++){
                    if(finishedBoard[col][row] == State.UNFINISHED) {
                        changeColorOfBoardSection(new Point(col, row), new Color(190, 190, 190));
                    }
                }
            }
        }
    }

    public void changeColorOfPossibleSection(Point boardPosition){
        if(!allowAnywhere) {
            changeColorOfBoardSection(boardPosition, Color.white);
        } else {
            for(int row = 0; row < 3; row++){
                for(int col = 0; col < 3; col++){
                    if(finishedBoard[col][row] == State.UNFINISHED) {
                        changeColorOfBoardSection(new Point(col, row), Color.white);
                    }
                }
            }
        }
    }

    // Checks to which color the section should be changed to and forwards it to another method.
    public void changeColorOfFinished(Point boardPosition){
        if(finishedBoard[boardPosition.getX()][boardPosition.getY()] == State.WON_X)
            changeColorOfBoardSection(boardPosition, new Color(170,170,255));
        else if(finishedBoard[boardPosition.getX()][boardPosition.getY()] == State.WON_O)
            changeColorOfBoardSection(boardPosition, new Color(170,255,170));
        else if(finishedBoard[boardPosition.getX()][boardPosition.getY()] == State.DRAW)
            changeColorOfBoardSection(boardPosition, new Color(255,255,170));
    }

    public void changeColorOfBoardSection(Point boardPosition, Color color) {
        for(int yButton = boardPosition.getY()*3; yButton < boardPosition.getY()*3+3; yButton++){
            for(int xButton = boardPosition.getX()*3; xButton < boardPosition.getX()*3+3; xButton++){
                if (!buttons[yButton][xButton].getBackground().equals(color)) {
                    buttons[yButton][xButton].setBackground(color);
                }
            }
        }
    }

    public Point getPositionOfClickedButton(JButton button) {
        for(int y=0;y<9;y++){
            for(int x=0;x<9;x++){
                if(button==buttons[y][x]){
                    return new Point(x,y);
                }
            }
        }
        return null;
    }

    public boolean checkIfFinished(Point boardPosition) {
        int startingRow = boardPosition.getY() * 3;
        int startingCol = boardPosition.getX() * 3;

        // Checking LeftRight
        for (int i = 0; i < 3; i++) {
            if (!buttons[startingRow + i][startingCol].getText().isEmpty() &&
                    buttons[startingRow + i][startingCol].getText().equals(buttons[startingRow + i][startingCol + 1].getText()) &&
                    buttons[startingRow + i][startingCol].getText().equals(buttons[startingRow + i][startingCol + 2].getText())) {
                finishedBoard[boardPosition.getX()][boardPosition.getY()] = buttons[startingRow + i][startingCol].getText().equals("X") ? State.WON_X : State.WON_O;
                return true;
            }
        }

        // Checking UpDown
        for (int i = 0; i < 3; i++) {
            if (!buttons[startingRow][startingCol + i].getText().isEmpty() &&
                    buttons[startingRow][startingCol + i].getText().equals(buttons[startingRow + 1][startingCol + i].getText()) &&
                    buttons[startingRow][startingCol + i].getText().equals(buttons[startingRow + 2][startingCol + i].getText())) {
                finishedBoard[boardPosition.getX()][boardPosition.getY()] = buttons[startingRow][startingCol + i].getText().equals("X") ? State.WON_X : State.WON_O;
                return true;
            }
        }

        // Checking diag LeftUpRightDown
        if (!buttons[startingRow][startingCol].getText().isEmpty() &&
                buttons[startingRow][startingCol].getText().equals(buttons[startingRow + 1][startingCol + 1].getText()) &&
                buttons[startingRow][startingCol].getText().equals(buttons[startingRow + 2][startingCol + 2].getText())) {
            finishedBoard[boardPosition.getX()][boardPosition.getY()] = buttons[startingRow][startingCol].getText().equals("X") ? State.WON_X : State.WON_O;
            return true;
        }

        // Checking diag RightUpLeftDown
        if (!buttons[startingRow][startingCol + 2].getText().isEmpty() &&
                buttons[startingRow][startingCol + 2].getText().equals(buttons[startingRow + 1][startingCol + 1].getText()) &&
                buttons[startingRow][startingCol + 2].getText().equals(buttons[startingRow + 2][startingCol].getText())) {
            finishedBoard[boardPosition.getX()][boardPosition.getY()] = buttons[startingRow][startingCol + 2].getText().equals("X") ? State.WON_X : State.WON_O;
            return true;
        }

        // Checking if full
        for (int r = startingRow; r < startingRow + 3; r++) {
            for (int c = startingCol; c < startingCol + 3; c++) {
                if (buttons[r][c].getText().isEmpty()) {
                    return false;
                }
            }
        }
        finishedBoard[boardPosition.getX()][boardPosition.getY()] = State.DRAW;
        return true;
    }

    public boolean isLinePossible(State a, State b, State c){
        boolean hasX = (a == State.WON_X || b == State.WON_X || c == State.WON_X);
        boolean hasO = (a == State.WON_O || b == State.WON_O || c == State.WON_O);
        boolean hasDraw = (a == State.DRAW || b == State.DRAW || c == State.DRAW);

        return !hasDraw && !(hasX && hasO);
    }

    public State checkIfGameIsFinished() {
        // Checking LeftRight
        for (int i = 0; i < 3; i++) {
            if (finishedBoard[0][i] != State.UNFINISHED && finishedBoard[0][i] != State.DRAW &&
                    finishedBoard[0][i] == finishedBoard[1][i] &&
                    finishedBoard[0][i] == finishedBoard[2][i]) {
                return finishedBoard[0][i];
            }
        }

        // Checking UpDown
        for (int i = 0; i < 3; i++) {
            if (finishedBoard[i][0] != State.UNFINISHED && finishedBoard[i][0] != State.DRAW &&
                    finishedBoard[i][0] == finishedBoard[i][1] &&
                    finishedBoard[i][0] == finishedBoard[i][2]) {
                return finishedBoard[i][0];
            }
        }

        // Checking diag LeftUpRightDown
        if (finishedBoard[0][0] != State.UNFINISHED && finishedBoard[0][0] != State.DRAW &&
                finishedBoard[0][0] == finishedBoard[1][1] &&
                finishedBoard[0][0] == finishedBoard[2][2]) {
            return finishedBoard[0][0];
        }

        // Checking diag RightUpLeftDown
        if (finishedBoard[2][0] != State.UNFINISHED && finishedBoard[2][0] != State.DRAW &&
                finishedBoard[2][0] == finishedBoard[1][1] &&
                finishedBoard[2][0] == finishedBoard[0][2]) {
            return finishedBoard[2][0];
        }

        // Checking if there is possibility to still win
        // Lines
        for(int i = 0; i < 3; i++){
            if(isLinePossible(finishedBoard[i][0],finishedBoard[i][1],finishedBoard[i][2])) return State.UNFINISHED;
            if(isLinePossible(finishedBoard[0][i],finishedBoard[1][i],finishedBoard[2][i])) return State.UNFINISHED;
        }
        // Diagonals
        if(isLinePossible(finishedBoard[0][0],finishedBoard[1][1],finishedBoard[2][2])) return State.UNFINISHED;
        if(isLinePossible(finishedBoard[2][0],finishedBoard[1][1],finishedBoard[0][2])) return State.UNFINISHED;

        // There is no line where one of the players can win
        return State.DRAW;
    }

    public static void main(String[] args){
        new KolkoIKrzyzyk();
    }
}