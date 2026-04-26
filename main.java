import javax.swing.*;
import java.awt.*;

class TimerTask implements Runnable {
    private JLabel label;
    private volatile boolean running = true;
    private int seconds = 0;

    public TimerTask(JLabel label) {
        this.label = label;
    }

    public void stop() {
        running = false;
    }

    public void reset() {
        seconds = 0;
        SwingUtilities.invokeLater(() -> {
            label.setText("Time: 0 sec");
        });
    }

    @Override
    public void run() {
        try {
            while (running) {
                Thread.sleep(1000);
                seconds++;

                SwingUtilities.invokeLater(() -> {
                    label.setText("Time: " + seconds + " sec");
                });
            }
        } catch (InterruptedException e) {
            System.out.println("Timer interrupted");
        }
    }
}

public class TimerApp {

    private TimerTask task;
    private Thread thread;

    public TimerApp() {

        JFrame frame = new JFrame("Multithreaded Timer");
        frame.setSize(300, 200);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new FlowLayout());

        JLabel label = new JLabel("Time: 0 sec");

        JButton start = new JButton("Start");
        JButton stop = new JButton("Stop");
        JButton reset = new JButton("Reset");

        frame.add(label);
        frame.add(start);
        frame.add(stop);
        frame.add(reset);

        // START
        start.addActionListener(e -> {
            if (thread == null || !thread.isAlive()) {
                task = new TimerTask(label);
                thread = new Thread(task);
                thread.start();
            }
        });

        // STOP
        stop.addActionListener(e -> {
            if (task != null) {
                task.stop();
                thread = null;   // ✅ important fix
            }
        });

        // RESET
        reset.addActionListener(e -> {
            if (task != null) {
                task.stop();
                task.reset();
                thread = null;   // ✅ allow restart
            }
        });

        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TimerApp());
    }
}