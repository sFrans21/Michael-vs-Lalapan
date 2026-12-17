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

    // Set by GameFrem: the deck plant currently picked, and the tile under the mouse, for a placement preview.
    public volatile Plant preview;
    public volatile int hoverRow = -1, hoverCol = -1;

    private static final int DEATH_MS = 600, SPLASH_MS = 300;

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        GameMap<Object> gameMap = gameManager.getGameMap();
        int cellWidth = getWidth() / gameMap.getColumn();
        int cellHeight = getHeight() / gameMap.getRow();
        long now = System.currentTimeMillis();
        // Bullets and zombies hop whole tiles on ticks; draw them part-way to the next tile so they glide.
        double tickProgress = Math.min(1.0, (now - gameManager.lastTickAt) / (double) GameManager.TICK_MS);

        Plant ghostPlant = preview;
        int hr = hoverRow, hc = hoverCol;
        if (ghostPlant != null && hr >= 0 && hc >= 0) {
            Composite old = g.getComposite();
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
            drawPlant(g, ghostPlant, hr, hc, cellWidth, cellHeight, 1, 1, 0);
            g.setComposite(old);
        }

        // Same lock as updateGameTick, so a frame never reads the map while a tick is changing it.
        synchronized (gameManager) {
        for (int row = 0; row < gameMap.getRow(); row++) {
            for (int col = 0; col < gameMap.getColumn(); col++) {
                for (Object entity : gameMap.getEntities(row, col)) {
                    if (entity instanceof Plant) {
                        Plant plant = (Plant) entity;
                        // Idle "breathing": stretch up and narrow slightly around the base, each tile out of phase.
                        double breath = Math.sin(now / 400.0 + row * 1.3 + col * 0.7);
                        double sx = 1 - 0.03 * breath, sy = 1 + 0.05 * breath;
                        // Recoil when it fires: squash wide and short, leaning back.
                        double recoil = fade(plant.shotAt, now, 220);
                        sx *= 1 + 0.15 * recoil;
                        sy *= 1 - 0.12 * recoil;
                        // Pop in with a small overshoot right after planting.
                        double pop = easeOutBack(Math.min(1, (now - plant.plantedAt) / 320.0));
                        // Shake while a zombie is biting it.
                        int dx = (int) (-6 * recoil + 4 * fade(plant.hitAt, now, 250) * Math.sin(now / 18.0));
                        drawPlant(g, plant, row, col, cellWidth, cellHeight, sx * pop, sy * pop, dx);
                    }
                }
            }
        }
        for (int row = 0; row < gameMap.getRow(); row++) {
            for (int col = 0; col < gameMap.getColumn(); col++) {
                for (Object entity : gameMap.getEntities(row, col)) {
                    if (entity instanceof Zombie) {
                        Zombie zombie = (Zombie) entity;
                        double x = (col - zombie.walkProgress(tickProgress)) * cellWidth;
                        // Knocked back a few pixels when a pea lands.
                        x += 10 * fade(zombie.hitAt, now, 160);
                        // Chewing: rock back and forth around the feet while stopped at a plant.
                        double tilt = zombie.isWalking() ? 0 : 0.07 * Math.sin(now / 110.0);
                        drawZombie(g, getZombieImage(zombie).getImage(), x, row * cellHeight, cellWidth, cellHeight, tilt, 1f);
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

        // Things that just died: zombies fall back and fade, plants shrink away, peas burst into droplets.
        for (java.util.Iterator<GameManager.Ghost> it = gameManager.ghosts.iterator(); it.hasNext();) {
            GameManager.Ghost ghost = it.next();
            long age = now - ghost.at;
            if (age > DEATH_MS) {
                it.remove();
                continue;
            }
            double t = age / (double) DEATH_MS;
            if (ghost.entity instanceof Zombie) {
                drawZombie(g, getZombieImage((Zombie) ghost.entity).getImage(), ghost.col * cellWidth,
                        ghost.row * cellHeight, cellWidth, cellHeight, 1.3 * (1 - (1 - t) * (1 - t)), (float) (1 - t * t));
            } else if (ghost.entity instanceof Plant) {
                Composite old = g.getComposite();
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) (1 - t)));
                drawPlant(g, (Plant) ghost.entity, ghost.row, (int) ghost.col, cellWidth,
                        cellHeight, 1 + 0.2 * t, 1 - t, 0);
                g.setComposite(old);
            } else if (ghost.entity instanceof Bullet && age < SPLASH_MS) {
                double st = age / (double) SPLASH_MS;
                double cx = (ghost.col + 0.65) * cellWidth, cy = (ghost.row + 0.65) * cellHeight;
                boolean snow = ((Bullet) ghost.entity).slow;
                int alpha = (int) (255 * (1 - st));
                // Bright droplets with a dark rim so they read on the green lawn.
                Color fill = snow ? new Color(215, 245, 255, alpha) : new Color(205, 255, 90, alpha);
                Color rim = snow ? new Color(40, 110, 170, alpha) : new Color(40, 95, 10, alpha);
                for (int k = 0; k < 7; k++) {
                    double a = k * Math.PI * 2 / 7 + ghost.at % 7;
                    double r = 6 + 24 * st;
                    int d = (int) (12 * (1 - 0.6 * st)) + 3;
                    int px = (int) (cx + Math.cos(a) * r) - d / 2, py = (int) (cy + Math.sin(a) * r) - d / 2;
                    g.setColor(fill);
                    g.fillOval(px, py, d, d);
                    g.setColor(rim);
                    g.drawOval(px, py, d, d);
                }
            }
        }
        }
    }

    /** 1 right at {@code at}, falling linearly to 0 after {@code ms}; 0 if it never happened. */
    private static double fade(long at, long now, int ms) {
        return at == 0 ? 0 : Math.max(0, 1 - (now - at) / (double) ms);
    }

    // 0 → 1 with a small overshoot past 1 before settling (the "pop").
    private static double easeOutBack(double t) {
        double c1 = 1.70158, c3 = c1 + 1, u = t - 1;
        return 1 + c3 * u * u * u + c1 * u * u;
    }

    // Plants are scaled around the middle of their base, so they stretch upward and squash into the ground.
    private void drawPlant(Graphics2D g, Plant plant, int row, int col, int cellWidth, int cellHeight, double sx, double sy, int dx) {
        int w = (int) (cellWidth * 0.7 * sx), h = (int) (cellHeight * 0.7 * sy);
        if (w <= 0 || h <= 0) return;
        int baseX = (int) (col * cellWidth + 0.55 * cellWidth) + dx;
        int baseY = (int) (row * cellHeight + 0.77 * cellHeight);
        if (plant instanceof Lilypad) baseY += (int) (0.2 * cellHeight);
        g.drawImage(getPlantImage(plant).getImage(), baseX - w / 2, baseY - h, w, h, null);
    }

    // Zombies rotate around their feet: small tilts for chewing, a big one for falling over.
    private void drawZombie(Graphics2D g, Image image, double x, int y, int cellWidth, int cellHeight, double tilt, float alpha) {
        Graphics2D g2 = (Graphics2D) g.create();
        if (alpha < 1) g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0, alpha)));
        if (tilt != 0) g2.rotate(tilt, x + cellWidth / 2.0, y + cellHeight);
        g2.drawImage(image, (int) x, y, cellWidth, cellHeight, null);
        g2.dispose();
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
