package Zombie;

import Character.Character;
import Exception.IllegalMoveException;
import Subscriber.EventChannel;

import java.awt.*;
import java.util.ArrayList;

public class Zombie extends Character {

    private static int id = 0;
    public int zombieId = 0;
    public boolean is_aquatic;
    private int doUpdate = 0;
    private boolean walk = true;

    private boolean slow = false;
    private int slowUpdate = 0;
    public Zombie(String name, int health, int attack_damage, int attack_speed, boolean is_aquatic, Point position) {
        super(name, health, attack_damage, attack_speed);
        this.is_aquatic = is_aquatic;
        this.position = new Point(position);
        EventChannel.getInstance().subscribe(this);
        this.zombieId = id;
        id += 1;
    }

    public void move(int x, int y) throws IllegalMoveException {
        int finalX = (position.x + x);
        int finalY = (position.y + y);
        if (finalX > 10 || finalX < 0 || finalY > 6 || finalY < 0) {
            throw new IllegalMoveException(String.format("Illegal move! want to move to %d, %d", finalX, finalY));
        }
        if (is_aquatic && (finalY < 2 || finalY > 4) ) {
            throw new IllegalMoveException(String.format("Illegal move! want to move to %d, %d", finalX, finalY));
        }
        if (!is_aquatic && (finalY > 1 && finalY < 4)) {
            throw new IllegalMoveException(String.format("Illegal move! want to move to %d, %d", finalX, finalY));
        }
        System.out.println(String.format("Zombie %d moved from %d, %d to %d, %d", zombieId, position.x, position.y, finalX, finalY));
        position.x = finalX;
        position.y = finalY;
        if (finalX == 0) walk = false;
    }

    @Override
    public void attack(Character character) {
        character.reduceHealth(attack_damage);
        System.out.println(String.format("Character %s is being attack by %s", character.name, this.name));
    }

    public void getAttacked(int attack_damage){
        reduceHealth(attack_damage);
    }

    // isDead() is health <= 0 but Character only flags dead below 0, which left 0-HP zombies frozen on the board.
    // Plants keep the old rule on purpose so their bite count (game balance) is unchanged.
    @Override
    public void reduceHealth(int damage) {
        super.reduceHealth(damage);
        if (health <= 0) dead = true;
    }

    public boolean isWalking() {
        return walk;
    }

    public void startWalk() {
        walk = true;
    }
    public void stopWalk() {
        walk = false;
    }
    @Override
    public void update(int gameTick) {
        super.update(gameTick);
        doUpdate += 1;
        if (slowUpdate <= 0) {
            slow = false;
        }
        if (doUpdate >= 10 + (slow? 5 : 0)) {
            doUpdate = 0;
            if (walk) {
                try {
                    move(-1, 0);
                } catch (IllegalMoveException e) {
                    System.out.println(e.getMessage());
                }
            }
        }
        slowUpdate -= 1;
    }

    // How far (0..1) a walking zombie is toward its next tile, so the board can slide it instead of hopping.
    // tickProgress is the fraction of the current game tick that has passed.
    public double walkProgress(double tickProgress) {
        if (!walk) return 0;
        return Math.min(1.0, (doUpdate + tickProgress) / (10 + (slow ? 5 : 0)));
    }

    public void getSlowed() {
        this.slow = true;
        this.slowUpdate = 3;
    }

public int getX() {
    return this.position.x;
}

public int getY(){
    return this.position.y;
}
}
