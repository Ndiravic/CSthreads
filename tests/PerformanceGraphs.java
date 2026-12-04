
package server;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

public class PerformanceGraphs {

    static final int[] WORKERS = {1, 2, 4, 8, 16};

    static final double[] LOCAL_LATENCY =
        {0.0077, 0.0078, 0.0033, 0.0005, 0.0005};

    static final double[] REMOTE_LATENCY =
        {0.6081, 0.2381, 1.0145, 0.4204, 0.3291};

    static final double[] LOCAL_THROUGHPUT =
        {112053.61, 194888.09, 908905.00, 2263916.01, 984560.86};

    static final double[] REMOTE_THROUGHPUT =
        {1640.84, 8279.66, 2784.49, 16279.13, 25720.18};

    public static void main(String[] args) throws Exception {

        Path folder = Path.of("evidence", "performance");
        Files.createDirectories(folder);

        createGraph(
            folder.resolve("latency.png").toFile(),
            "Mean Latency vs Worker Threads",
            "Mean Latency (ms)",
            LOCAL_LATENCY,
            REMOTE_LATENCY
        );

        createGraph(
            folder.resolve("throughput.png").toFile(),
            "Throughput vs Worker Threads",
            "Requests per Second",
            LOCAL_THROUGHPUT,
            REMOTE_THROUGHPUT
        );

        String csv =
            "Workers,Local Latency (ms),Remote Latency (ms)," +
            "Local Throughput (req/s),Remote Throughput (req/s)\n";

        for (int i = 0; i < WORKERS.length; i++) {
            csv += WORKERS[i] + "," +
                LOCAL_LATENCY[i] + "," +
                REMOTE_LATENCY[i] + "," +
                LOCAL_THROUGHPUT[i] + "," +
                REMOTE_THROUGHPUT[i] + "\n";
        }

        Files.writeString(folder.resolve("results.csv"), csv);

        System.out.println("Performance graphs and CSV created.");
        System.out.println("Location: evidence/performance/");
    }

    static void createGraph(
        File file,
        String title,
        String yLabel,
        double[] local,
        double[] remote
    ) throws Exception {

        int width = 1000;
        int height = 650;

        BufferedImage image = new BufferedImage(
            width, height, BufferedImage.TYPE_INT_RGB
        );

        Graphics2D g = image.createGraphics();
        g.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);

        int left = 110;
        int right = 70;
        int top = 90;
        int bottom = 110;

        int graphWidth = width - left - right;
        int graphHeight = height - top - bottom;

        double max = 0;
        for (double value : local) max = Math.max(max, value);
        for (double value : remote) max = Math.max(max, value);
        max *= 1.15;

        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 23));
        g.drawString(title, left, 45);

        g.setFont(new Font("Arial", Font.PLAIN, 15));
        g.drawString(yLabel, 20, 75);
        g.drawString("Worker Threads", width / 2 - 60, height - 25);

        for (int i = 0; i <= 5; i++) {
            int y = top + graphHeight -
                (i * graphHeight / 5);

            g.setColor(new Color(220, 220, 220));
            g.drawLine(left, y, width - right, y);

            g.setColor(Color.BLACK);
            String label = String.format("%.3g", max * i / 5);
            g.drawString(label, 35, y + 5);
        }

        int[] x = new int[WORKERS.length];

        for (int i = 0; i < WORKERS.length; i++) {
            x[i] = left + i * graphWidth / (WORKERS.length - 1);

            g.setColor(Color.BLACK);
            g.drawString(
                String.valueOf(WORKERS[i]),
                x[i] - 5,
                top + graphHeight + 25
            );
        }

        drawLine(g, x, local, max, top, graphHeight,
            new Color(30, 100, 210));

        drawLine(g, x, remote, max, top, graphHeight,
            new Color(220, 80, 50));

        g.setColor(new Color(30, 100, 210));
        g.fillRect(width - 250, 65, 18, 5);
        g.setColor(Color.BLACK);
        g.drawString("Local", width - 225, 72);

        g.setColor(new Color(220, 80, 50));
        g.fillRect(width - 150, 65, 18, 5);
        g.setColor(Color.BLACK);
        g.drawString("Remote RMI", width - 125, 72);

        g.dispose();
        ImageIO.write(image, "png", file);
    }

    static void drawLine(
        Graphics2D g,
        int[] x,
        double[] values,
        double max,
        int top,
        int graphHeight,
        Color color
    ) {
        g.setColor(color);
        g.setStroke(new BasicStroke(3));

        for (int i = 0; i < values.length - 1; i++) {
            int y1 = top + graphHeight -
                (int) (values[i] / max * graphHeight);

            int y2 = top + graphHeight -
                (int) (values[i + 1] / max * graphHeight);

            g.drawLine(x[i], y1, x[i + 1], y2);
        }

        for (int i = 0; i < values.length; i++) {
            int y = top + graphHeight -
                (int) (values[i] / max * graphHeight);

            g.fillOval(x[i] - 6, y - 6, 12, 12);
        }
    }
}
