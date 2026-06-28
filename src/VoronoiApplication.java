import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class VoronoiApplication extends JFrame {

    public VoronoiApplication() {
        setTitle("Interactive Voronoi Diagram");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        // Add the custom Voronoi panel to the frame
        VoronoiPanel voronoiPanel = new VoronoiPanel();
        add(voronoiPanel);
    }

    static void main() {
        SwingUtilities.invokeLater(() -> {
            VoronoiApplication app = new VoronoiApplication();
            app.setVisible(true);
        });
    }
}

class VoronoiPanel extends JPanel {

    // Internal class to represent a Voronoi site (seed)
    private static class Site {
        int x;
        int y;
        int color;

        public Site(int x, int y, int color) {
            this.x = x;
            this.y = y;
            this.color = color;
        }
    }

    private final List<Site> sites = new ArrayList<>();
    private final Random random = new Random();

    public VoronoiPanel() {
        // Generate 20 initial random sites
        for (int i = 0; i < 20; i++) {
            // We will temporarily assign positions; they will adapt if the window opens larger,
            // but for initialization, let's pick constraints within 800x600
            addRandomSite(random.nextInt(800), random.nextInt(600));
        }

        // Mouse listener to add new sites dynamically on click
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                addRandomSite(e.getX(), e.getY());
                repaint();
            }
        });
    }

    private void addRandomSite(int x, int y) {
        // Generate a random bright color for the new site
        int r = random.nextInt(256);
        int g = random.nextInt(256);
        int b = random.nextInt(256);
        int rgb = (r << 16) | (g << 8) | b;

        sites.add(new Site(x, y, rgb));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int width = getWidth();
        int height = getHeight();

        // Standard safety check if the panel has no size yet
        if (width <= 0 || height <= 0) return;

        // Use a BufferedImage for fast pixel-by-pixel rendering
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        // Iterate through every pixel on the screen
        for (int x = 0; x < width; x++)
            for (int y = 0; y < height; y++) {

                Site closestSite = getSite(x, y);

                // Color the pixel with the closest site's color
                if (closestSite != null)
                    image.setRGB(x, y, closestSite.color);
            }

        // Draw the computed Voronoi background image
        g.drawImage(image, 0, 0, null);

        // Draw the site points on top as black circles for visibility
        g.setColor(Color.BLACK);
        for (Site site : sites)
            g.fillOval(site.x - 4, site.y - 4, 8, 8);
    }

    private Site getSite(int x, int y) {
        Site closestSite = null;
        long minDistanceSq = Long.MAX_VALUE;

        // Find the closest site using squared distance to avoid expensive Math.sqrt() calls
        for (Site site : sites) {
            long dx = x - site.x;
            long dy = y - site.y;
            long distanceSq = dx * dx + dy * dy;

            if (distanceSq < minDistanceSq) {
                minDistanceSq = distanceSq;
                closestSite = site;
            }
        }
        return closestSite;
    }
}