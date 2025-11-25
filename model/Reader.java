package textEditors.model;

import textEditors.view.MainFrame;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class Reader extends Thread {
    private final BoundedBuffer buffer;
    private final MainFrame view;
    private int lineCounter = 0;

    private final List<String> output = new ArrayList<>();

    public Reader(BoundedBuffer buffer, MainFrame view) {
        this.buffer = buffer;
        this.view = view;
    }

    @Override
    public void run() {
        while (true) {
            try {
                if (buffer.isDoneReading()) {
                    break;
                }

                String line = buffer.readData();
                output.add(line);

                int currentLine = lineCounter++;

                SwingUtilities.invokeLater(() -> {
                    view.setDestinationText(output);
                    view.setStatusText("Reader: Läste modifierad rad \"" + line + "\" från buffer");
                });

                Thread.sleep(30);
            } catch (InterruptedException e) {
                e.printStackTrace();
                break;
            }
        }
    }

}
