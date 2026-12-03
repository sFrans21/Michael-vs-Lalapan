package Game;

import Picture.PictureFactory;
import PlantFactory.PlantFactory;
import Zombie.*;
import Plant.*;
import Plant.Bullets.Bullet;

import javax.swing.*;
import java.awt.*;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static Picture.Picture.*;

public class GameDrawingPanel extends JPanel {
    private GameManager gameManager;

    public GameDrawingPanel(GameManager gameManager) {
        this.gameManager = gameManager;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        GameMap<Object> gameMap = gameManager.getGameMap();
        int cellWidth = getWidth() / gameMap.getColumn();
        int cellHeight = getHeight() / gameMap.getRow();
        // Bullets and zombies hop whole tiles on ticks; draw them part-way to the next tile so they glide.
        double tickProgress = Math.min(1.0, (System.currentTimeMillis() - gameManager.lastTickAt) / (double) GameManager.TICK_MS);

        // Same lock as updateGameTick, so a frame never reads the map while a tick is changing it.
        synchronized (gameManager) {
        for (int row = 0; row < gameMap.getRow(); row++) {
            for (int col = 0; col < gameMap.getColumn(); col++) {
                List<Object> entities = gameMap.getEntities(row, col);
                for (Object entity : entities) {
                    if (entity instanceof Zombie) {
                        Zombie zombie = (Zombie) entity;
                        ImageIcon imageIcon = getZombieImage(zombie);
                        Image image = imageIcon.getImage();
                        int x = (int) ((col - zombie.walkProgress(tickProgress)) * cellWidth);
                        int y = (int) (row * cellHeight);
                        g.drawImage(image, x, y, cellWidth, cellHeight, null);
                        if (zombie.isDead()) {

                        }
                    } else if (entity instanceof Plant) {
                        Plant plant = (Plant) entity;
                        ImageIcon imageIcon = getPlantImage(plant);
                        Image image = imageIcon.getImage();
                        int x = (int) (col * cellWidth + 0.2 * cellWidth);
                        int y = (int) (row * cellHeight + 0.07 * cellHeight);
                        if (entity instanceof Lilypad) {
                            y += (int) (0.2 * cellHeight);

                        }
                        // Idle "breathing": stretch up and narrow slightly around the plant's base, each tile out of phase.
                        double breath = Math.sin(System.currentTimeMillis() / 400.0 + row * 1.3 + col * 0.7);
                        int w = (int) (cellWidth * 0.7 * (1 - 0.03 * breath));
                        int h = (int) (cellHeight * 0.7 * (1 + 0.05 * breath));
                        int baseX = x + (int) (cellWidth * 0.35), baseY = y + (int) (cellHeight * 0.7);
                        g.drawImage(image, baseX - w / 2, baseY - h, w, h, null);

                        // if (plant.getRange() == -1) {
                        // Iterator<Bullet> bulletIterator = plant.getBullets().iterator();
                        // while (bulletIterator.hasNext()) {
                        // Bullet bullet = bulletIterator.next();
                        // if (gameManager.checkBulletCollisions(Collections.singletonList(bullet))
                        // .contains(bullet)) {
                        // bulletIterator.remove();
                        // } else {
                        // ImageIcon bulletImageIcon;
                        // if (plant instanceof Peashooter) {
                        // bulletImageIcon = new ImageIcon(bullet.getPeaPath());
                        // } else if (plant instanceof SnowPea) {
                        // bulletImageIcon = new ImageIcon(bullet.getsnowPath());
                        // } else {
                        // continue;
                        // }
                        // Image bulletImage = bulletImageIcon.getImage();
                        // int bulletX = x + (int) (0.01 * cellWidth);
                        // int bulletMov = bullet.getPosition().x * (int) (0.7 * cellWidth);
                        // bulletX += bulletMov;
                        // int bulletY = y;
                        // g.drawImage(bulletImage, bulletX, bulletY, null);
                        // }
                        // }
                        // }
                    } else if (entity instanceof Bullet) {
                        Bullet bullet = (Bullet) entity;
                        Image image = bullet.slow ? bullet.getsnowPath() : bullet.getPeaPath();
                        int x = (int) ((col + 0.5 + tickProgress) * cellWidth);
                        int y = (int) (row * cellHeight + 0.5 * cellHeight);
                        g.drawImage(image, x, y, (int) (cellWidth * 0.3), (int) (cellHeight * 0.3), null);
                    }
                }
            }
        }
        }

    }

    private ImageIcon getZombieImage(Zombie zombie) {
        ImageIcon imageiconreturn;
        switch (zombie.name) {
            case "Normal Zombie":
                imageiconreturn = new ImageIcon(PictureFactory.getImageIcon(NORMALZOMBIECARD).getImage());
                break;
            case "Conehead Zombie":
                imageiconreturn = new ImageIcon(PictureFactory.getImageIcon(CONEHEADZOMBIECARD).getImage());
                break;
            case "Pole Vaulting Zombie":
                imageiconreturn = new ImageIcon(PictureFactory.getImageIcon(POLEVAULTINGZOMBIECARD).getImage());
                break;
            case "Buckethead Zombie":
                imageiconreturn = new ImageIcon(PictureFactory.getImageIcon(BUCKETHEADZOMBIECARD).getImage());
                break;
            case "Ducky Tube Zombie":
                imageiconreturn = new ImageIcon(PictureFactory.getImageIcon(DUCKYTUBEZOMBIECARD).getImage());
                break;
            case "Dolphin Rider Zombie":
                imageiconreturn = new ImageIcon(PictureFactory.getImageIcon(DOLPHINERIDERZOMBIECARD).getImage());
                break;
            case "Football Zombie":
                imageiconreturn = new ImageIcon(PictureFactory.getImageIcon(FOOTBALLZOMBIECARD).getImage());
                break;
            case "Gargantuar":
                imageiconreturn = new ImageIcon(PictureFactory.getImageIcon(GARGANTUARZOMBIECARD).getImage());
                break;
            case "Imp Zombie":
                imageiconreturn = new ImageIcon(PictureFactory.getImageIcon(IMPZOMBIECARD).getImage());
                break;
            case "Screen Door Zombie":
                imageiconreturn = new ImageIcon(PictureFactory.getImageIcon(SCREENDOORZOMBIECARD).getImage());
                break;
            default:
                System.out.println(String.format("Default case! %s", zombie.name));
                imageiconreturn = new ImageIcon(PictureFactory.getImageIcon(NORMALZOMBIECARD).getImage());
                break;

        }
        return imageiconreturn;
    }

    private ImageIcon getPlantImage(Plant plant) {
        ImageIcon imageiconreturn;
        PlantFactory plantFactory = new PlantFactory();
        switch (plantFactory.getPlantType(plant)) {
            case SUNFLOWERTYPE:
                imageiconreturn = new ImageIcon(PictureFactory.getImageIcon(SUNFLOWER).getImage());
                break;
            case CHERRYBOMBTYPE:
                imageiconreturn = new ImageIcon(PictureFactory.getImageIcon(CHERRYBOMB).getImage());
                break;
            case JALAPENOTYPE:
                imageiconreturn = new ImageIcon(PictureFactory.getImageIcon(JALAPENO).getImage());
                break;
            case LILYPADTYPE:
                imageiconreturn = new ImageIcon(PictureFactory.getImageIcon(LILY_PAD).getImage());
                break;
            case PEASHOOTERTYPE:
                imageiconreturn = new ImageIcon(PictureFactory.getImageIcon(PEASHOOTER).getImage());
                break;
            case REPEATERTYPE:
                imageiconreturn = new ImageIcon(PictureFactory.getImageIcon(REPEATER).getImage());
                break;
            case SNOWPEATYPE:
                imageiconreturn = new ImageIcon(PictureFactory.getImageIcon(SNOWPEA).getImage());
                break;
            case SQUASHTYPE:
                imageiconreturn = new ImageIcon(PictureFactory.getImageIcon(SQUASH).getImage());
                break;
            case TALLNUTTYPE:
                imageiconreturn = new ImageIcon(PictureFactory.getImageIcon(TALLNUT).getImage());
                break;
            case WALLNUTTYPE:
                imageiconreturn = new ImageIcon(PictureFactory.getImageIcon(WALLNUT).getImage());
                break;
            default:
                imageiconreturn = new ImageIcon(PictureFactory.getImageIcon(SUNFLOWER).getImage());
                break;
        }
        return imageiconreturn;
    }
}
