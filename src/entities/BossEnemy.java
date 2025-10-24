package entities;

import java.util.List;
import java.util.Random;
import javafx.geometry.Bounds;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
// import javafx.scene.media.Media;
// import javafx.scene.media.MediaPlayer;
// import javafx.util.Duration;

/**
 * Skeleton for BossEnemy.
 */
public class BossEnemy extends Enemy {

    // Health points of the boss
    public int health;

    // Hitbox dimensions
    private static final int WIDTH = 100;
    private static final int HEIGHT = 100;
    int phase;

    // Media dead = new Media(getClass().getResource("/explosion.mp3").toExternalForm());
    // Horizontal movement speed
    private double FireRate=60;
    static final Image BOSS_IMAGE = new Image(BossEnemy.class.getResourceAsStream("/boss.png"));
    /**
     * Constructs a BossEnemy at the given coordinates.
     * @param x initial X position
     * @param y initial Y position
     */
    public BossEnemy(double x, double y) {
        super(x, y);
        setHealth(50);
        setDead(false);
        phase = 0;
        centerX = x;
        centerY = y;
        this.dashCooldown = 240 + random.nextInt(240);
    }

    /**
     * Update boss's position and behavior each frame.
     */
    private enum State {
        ORBITING,
        DASHING,
        RETURNING // Add this new state
    }

    private State currentState = State.ORBITING; 
    private double dashCooldown;                  
    private double dashTargetX;                   
    private double dashTargetY;                   
    Random random = new Random();
    double time=0;
    double frequency = 0.05;   
    double centerX; 
    double centerY;
    double amplitudeX = 150.0; 
    double amplitudeY = 75.0;  
    @Override
    public void update(Player player) {
        if (!exploding) {
            if (currentState == State.DASHING) {
                // DASHING BEHAVIOR 
                double dirX = this.dashTargetX - this.x;
                double dirY = this.dashTargetY - this.y;
                double distance = Math.sqrt(dirX * dirX + dirY * dirY);

                if (distance < 8.0) { 
                    this.currentState = State.RETURNING; 
                } else {
                    this.x += (dirX / distance) * 8.0; 
                    this.y += (dirY / distance) * 8.0;
                }

            } else if (currentState == State.RETURNING) {
                double dirX = this.centerX - this.x;
                double dirY = this.centerY - this.y;
                double distance = Math.sqrt(dirX * dirX + dirY * dirY);

                if (distance < 4.0) { // returnSpeed is 4.0
                    this.currentState = State.ORBITING;
                } else {
                    this.x += (dirX / distance) * 4.0; 
                    this.y += (dirY / distance) * 4.0;
                }

            } else { 

                this.time += frequency;
                double targetX = player.getX();
                this.centerX += (targetX - this.centerX) * 0.01; 
                this.centerY += (160.0 - this.centerY) * 0.01;   
                this.centerX = Math.max(this.amplitudeX, Math.min(this.centerX, 450 - this.amplitudeX));
                
                this.amplitudeX = 
                    (200.0 / 2.0) + 
                    (200.0 / 2.0) * Math.sin(this.time * 0.02); 
                
                this.x = this.centerX + this.amplitudeX * Math.cos(this.time);
                this.y = this.centerY + this.amplitudeY * Math.sin(this.time);
                
                FireRate--;
                dashCooldown--;
                if (dashCooldown <= 0) {
                    this.currentState = State.DASHING;
                    this.dashTargetX = Math.max(0, Math.min(player.getX(), 450));
                    this.dashTargetY = Math.max(0, Math.min(player.getY(), 800));
                    this.dashCooldown = 240 + random.nextInt(240);
                }
            }

            this.x = Math.max(0, Math.min(this.x, 450));
            this.y = Math.max(0, Math.min(this.y, 800)); 
        }
        
        // --- Death Condition Check ---
        setDead(explosionStep >= 30);
    }


    /**
     * Inflicts damage to the boss.
     */
    public void takeDamage() {
        health--;
        if (health <= 0) {
            setExploding(true);

        }

    }
    @Override
    public void setExploding(boolean exploding) {
        // MediaPlayer dead1 = new MediaPlayer(dead);
        // dead1.seek(Duration.millis(0));
        // dead1.play();
        this.exploding = exploding;
        explosionStep = 0;
    }

    /**
     * Boss fires bullets towards the player.
     * @param newObjects list to which new bullets are added
     */
    public void shoot(List<EnemyBullet> newObjects) {
        if (FireRate <= 0) {
            double angle = (new Random().nextInt(10)+10)/10;
            newObjects.add( new EnemyBullet(centerX() + new Random().nextInt(50)+50 * Math.cos(time*angle + Math.PI), centerY() + new Random().nextInt(50)+50 * Math.sin(time*angle + Math.PI)));
            newObjects.add(new EnemyBullet(centerX() + new Random().nextInt(50)+50 * Math.cos(time*angle + Math.PI / 2), centerY() + new Random().nextInt(50)+50 * Math.sin(time*angle + Math.PI / 2)));
            newObjects.add(new EnemyBullet(centerX() + new Random().nextInt(50)+50 * Math.cos(time*angle + Math.PI * 3 / 2), centerY() + new Random().nextInt(50)+50 * Math.sin(time*angle + Math.PI * 3 / 2)));
            newObjects.add(new EnemyBullet(centerX() + new Random().nextInt(50)+50 * Math.cos(time*angle), centerY() + new Random().nextInt(50)+50 * Math.sin(time*angle)));
            FireRate = new Random().nextInt(50)+100;
        }
    }

    public void phase(List<Satellite> moon,int count) {
        moon.clear();
        for (int i = 0; i < count; i++) {
                double angle = 2 * Math.PI * i / count - Math.PI / 2; 
                double x = centerX() + 180 * Math.cos(angle);
                double y = centerY() + 180 * Math.sin(angle);
                moon.add(new Satellite(x, y,angle));
                System.out.println( x + ", " + y);
        }
    }

    /**
     * Render the boss on the canvas.
     * @param gc graphics context
     */
    @Override
    public void render(GraphicsContext gc) {
        if (exploding&&explosionStep<=30) {
            gc.drawImage(EXPLOSION_IMAGE, (explosionStep/2) % 3 * 128, (explosionStep / 2)%3 * 128 + 1, 128, 128, x, y, WIDTH+100,
                    HEIGHT+100);
            explosionStep += 1;
        } 
        else
            gc.drawImage(BOSS_IMAGE, x, y,WIDTH,HEIGHT);
    }
    public int getHealth() {
        return health;
    }
    public void setHealth(int health) {
        this.health = health;
    }
    @Override
    public double getHeight() {
        return HEIGHT;
    }
    @Override
    public double getWidth() {
        return WIDTH;
    }

    public double centerX() {
        return x + WIDTH / 2;
    }
    public double centerY() {
        return y + HEIGHT / 2;
    }
    @Override
    public Bounds getBounds() {
        // TODO Auto-generated method stub
        return new javafx.scene.shape.Rectangle(
            x+11,
            y+20,
            getWidth()-38,
            getHeight()-50
        ).getBoundsInLocal();
    }
}
