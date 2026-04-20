import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Color;
import javax.swing.Timer;
import java.awt.Rectangle;
import java.awt.event.KeyListener;
import java.awt.event.KeyEvent;
import java.awt.*;




public class GamePanel extends JPanel implements KeyListener {

    // Window size
    private final int WIDTH = 700;
    private final int HEIGHT = 400;

    // Paddle positions am anfang
    private int playerY = 250;
    private int pShouldMove;
    private int aiY = 250;
    private int aiShouldMove;

    // Ball position
    private int ballX = 190;
    private int ballY = 290;
    private int rad=20;
    private int ballSpeedX;
    private int ballSpeedY;

    //public Player plr;
    public Ai ai;
    public int aiMode=1;
    public boolean aiNeedsCalc =false;

    public int score=0;
    public int pScore=0;
    public int aiScore=0;



    public GamePanel(int ballspeed) {
        setFocusable(true);
        requestFocusInWindow();
        addKeyListener(this);
        this.ballSpeedX=ballspeed;
        this.ballSpeedY=ballspeed;
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(0, 0, 0,20));
        this.ai =new Ai(WIDTH,HEIGHT);
        new Timer(16, e -> updateGame()).start();
        //      behandelt ablaufen des timers als event und ruft alle 
        //      16ms updateGame auf 
    }

    

    private void updateGame() {
        moveP(pShouldMove);
        if (aiMode==1){
            aiY=ai.movement(aiY,ballY);
        }else{
            if(aiNeedsCalc==true){
                aiY=ai.advancedMovement(aiY,ballY+10,ballX+10, ballSpeedX,ballSpeedY,WIDTH - 70);
                aiNeedsCalc=false;
            }
        }

            // Rechtecke erzeugen Quasi hitboxes
        Rectangle ballRect = new Rectangle(ballX, ballY,rad, rad);
        Rectangle playerRect = new Rectangle(50, playerY, 20, 100);
        Rectangle aiRect = new Rectangle(WIDTH - 70, aiY, 20, 100);
            // Kollision links
        if (ballRect.intersects(playerRect)) {
            ballSpeedX=-ballSpeedX;
            score+=1;
            aiNeedsCalc=true;
        }
        // Kollision rechts
        if (ballRect.intersects(aiRect)) {
            ballSpeedX=-ballSpeedX;
            score+=1;

        }
        moveBall();
        repaint();
    }


    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_W) pShouldMove=1;
        if (e.getKeyCode() == KeyEvent.VK_S) pShouldMove=2;
        if (e.getKeyCode() == KeyEvent.VK_SPACE){
            if(aiMode==2){
                aiMode=1;
            }else{
                aiMode=2;
            }
        }

    }
    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_W) pShouldMove=0;
        if (e.getKeyCode() == KeyEvent.VK_S) pShouldMove=0;
    }

    @Override
    public void keyTyped(KeyEvent e) {
        
    }

    private void moveP(int pShouldMove){

        if(pShouldMove==0){
            playerY=playerY;
        }

        if(pShouldMove==1 && (playerY)>=0 ){
            playerY-=4;
        }if(pShouldMove==2 && (playerY+100)<=HEIGHT ){
            playerY+=4;

        }

    }

    private void moveBall(){
        if(ballX>+WIDTH-rad||ballX<=rad){
            if(ballX<30){
                aiScore+=1;
            }else{
                pScore+=1;
            }
            ballX=WIDTH/2;
            ballY=HEIGHT/2;
        }
        if(ballY>+HEIGHT-rad||ballY<=rad){
            ballSpeedY=-ballSpeedY;
        }
        ballX+=ballSpeedX;
        ballY+=ballSpeedY;

    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.setColor(Color.BLUE);

        // Player paddle (left)
        g.fillRect(50, playerY, 20, 100);

        g.setColor(Color.RED);

        // AI paddle (right)
        g.fillRect(WIDTH - 70, aiY, 20, 100);

        // Ball (square for now)
        g.setColor(Color.WHITE);
        g.fillOval(ballX, ballY, rad, rad);


        g.setColor(new Color(0, 255, 255));
        g.setFont(new Font("Monospaced", Font.BOLD, 40));
        g.drawString(String.valueOf(score), WIDTH/2 - 40, 50);
        g.setColor(Color.BLUE);
        g.drawString(String.valueOf(pScore), 40, 50);
        g.setColor(Color.RED);
        g.drawString(String.valueOf(aiScore), WIDTH - 40, 50);
    }
}
