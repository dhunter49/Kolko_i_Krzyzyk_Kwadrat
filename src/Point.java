public class Point {
    private int x;
    private int y;

    Point(int x, int y){
        this.x = x;
        this.y = y;
    }

    Point(Point obj){
        this.x = obj.x;
        this.y = obj.y;
    }

    public int getX() {
        return this.x;
    }
    public int getY() {
        return this.y;
    }

    public boolean equals(Point obj) {
        if(this.x == obj.x && this.y == obj.y)
            return true;
        else
            return false;
    }

    public Point getPositionOnBoard(){
        return new Point(x%3,y%3);
    }

    public Point getBoardPosition(){
        return new Point(x/3, y/3);
    }
}
