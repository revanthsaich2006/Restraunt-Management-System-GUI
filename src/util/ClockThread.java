package util;

import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

/**
 * A simple background worker that keeps the clock ticking on the screen.
 * It runs independently so the UI stays responsive while the time updates.
 */
public class ClockThread extends Thread {
    private JLabel clockLabel;
    private volatile boolean running = true; // 'volatile' ensures all threads see the stop signal immediately

    public ClockThread(JLabel label) {
        this.clockLabel = label;
    }

    @Override
    public void run() {
        // Define how we want the date and time to look
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss   dd-MM-yyyy");
        
        while (running) {
            try {
                String time = sdf.format(new Date());
                
                // Since we're in a background thread, we must tell Swing to 
                // update the text on the main UI thread to avoid glitches.
                SwingUtilities.invokeLater(() -> clockLabel.setText(time));
                
                // Wait for one second before the next tick
                Thread.sleep(1000);
            } catch (Exception e) {
                // If something goes wrong or the thread is interrupted, just stop.
                break;
            }
        }
    }

    // A clean way to shut down the clock when the window is closed
    public void stopClock() {
        running = false;
    }
}