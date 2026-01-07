import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class KolkoIKrzyzyk extends JFrame implements ActionListener {
    private JButton[][] buttons = new JButton[9][9];
    private JLabel turnLabel = new JLabel("Kolej gracza: X", SwingConstants.CENTER);
    private JLabel resultLabel = new JLabel(" ", SwingConstants.CENTER);
    private JPanel[][] boardPanels = new JPanel[3][3];
    private JPanel mainBoardPanel = new JPanel();

    // Table stores chars: 'X', 'O' - when won, ' ' - when unfinished, 'D' - when draw
    private char[][] finishedBoard = new char[3][3];
    private Point lastPoint = new Point(0,0);
    private boolean allowAnywhere;

    public KolkoIKrzyzyk() {
        allowAnywhere = true;
        for(int i = 0; i < 3; i++){
            for(int j = 0; j < 3; j++){
                finishedBoard[i][j]=' ';
            }
        }

        setTitle("Kółko i Krzyżyk^2");
        setSize(600, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        turnLabel.setFont(new Font("Arial", Font.BOLD, 18));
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
                        boardPanels[row][col].add(buttons[globalRow][globalCol]);
                    }
                }
                mainBoardPanel.add(boardPanels[row][col]);
            }
        }

        add(mainBoardPanel, BorderLayout.CENTER);
        add(resultLabel, BorderLayout.SOUTH);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        JButton clickedButton = (JButton) e.getSource();

        Point positionOfClicked = getPositionOfClickedButton(clickedButton);
        Point boardPositionOfClicked = positionOfClicked.getBoardPosition();
        Point lastClickedPositionOnBoard = lastPoint.getPositionOnBoard();

        if(clickedButton.getText().isEmpty() && (boardPositionOfClicked.equals(lastClickedPositionOnBoard) || allowAnywhere)){
            if(turnLabel.getText().equals("Kolej gracza: X")){
                clickedButton.setText("X");
                turnLabel.setText("Kolej gracza: O");
            } else {
                clickedButton.setText("O");
                turnLabel.setText("Kolej gracza: X");
            }
            lastPoint = new Point(positionOfClicked);
        }
    }

    public Point getPositionOfClickedButton(JButton button) {
        for(int x=0;x<9;x++){
            for(int y=0;y<9;y++){
                if(button==buttons[x][y]){
                    Point out = new Point(x,y);
                    return out;
                }
            }
        }
        return null;
    }

    public static void main(String[] args){
        new KolkoIKrzyzyk();
    }
}