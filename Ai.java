public class Ai{
	private int h;
	private int w;

	public Ai(int w,int h){
		this.w=w;
		this.h=h;
	}
	public int movement(int selfY,int ballY){

		if(ballY+10 <=selfY+50 && (selfY)>=0 ){
			return selfY-2;
		}
		if(ballY+10>= selfY && (selfY+100)<=400){
			return selfY+2;
		}
		return selfY;
	}
public int advancedMovement(int ballX, int ballY, int velX, int velY, int fieldHeight, int aiX) {
    if (velX <= 0) return fieldHeight / 2 + 53; // Mitte des Paddles = aiY+50

    int time = (aiX - ballX);
    if (velX != 0) time = time / velX;

    int predictedY = ballY + velY * time;
    predictedY = simulateBounces(predictedY, fieldHeight);

    // Paddle so positionieren, dass die Mitte (aiY+50) den Ball trifft
    return predictedY + 53;
}

private int simulateBounces(int y, int fieldHeight) {
    if (fieldHeight <= 0) return y;

    int cycle = 2 * fieldHeight;
    y = y % cycle;
    if (y < 0) y += cycle;
    if (y > fieldHeight) y = cycle - y;

    return y;
}
}
