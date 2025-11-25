package textEditors.model;

import textEditors.view.MainFrame;

import javax.swing.*;
import java.util.List;

public class Writer extends Thread {
    private final List<String> linesToWrite;
    private final BoundedBuffer buffer;
    private static int currentIndex = 0; // Dela globalt index bland trådar
    private static final Object lock = new Object(); // Synka access till index
    private final MainFrame view;

    public Writer(List<String> linesToWrite, BoundedBuffer buffer, MainFrame view) {
        this.linesToWrite = linesToWrite;
        this.buffer = buffer;
        this.view = view;
    }


    public static void resetIndex() {
        currentIndex = 0;
    }

    @Override
    public void run() {
        while (true) {
            String line;
            int lineIndex;

            synchronized (lock) {
                if (currentIndex >= linesToWrite.size()) {
                    buffer.setDoneWriting();
                    break;
                }
                lineIndex = currentIndex;
                line = linesToWrite.get(currentIndex);
                currentIndex++;
            }

            try {
                buffer.writeData(line);

                int finalLineIndex = lineIndex;
                SwingUtilities.invokeLater(() ->
                        view.setStatusText("Writer: Skrev rad \"" + line + "\" till buffer-position")
                        );

                Thread.sleep(30);
            } catch (InterruptedException e) {
                e.printStackTrace();
                break;
            }
        }
    }

}
