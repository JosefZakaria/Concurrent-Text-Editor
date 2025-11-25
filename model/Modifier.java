package textEditors.model;

import textEditors.main.Main;
import textEditors.view.MainFrame;

import javax.swing.*;

public class Modifier extends Thread {
    private final BoundedBuffer buffer;
    private final MainFrame view;
    private final String find;
    private final String replace;

    public Modifier(BoundedBuffer buffer, MainFrame view, String find, String replace) {
        this.buffer = buffer;
        this.view = view;
        this.find = find;
        this.replace = replace;
    }

    @Override
    public void run() {
        while (buffer.continueModify()) {
            try {
                int modifiedIndex = buffer.modifyData();

                SwingUtilities.invokeLater(() ->
                        view.setStatusText("Modifier: Ersatte \"" + find + "\" med \"" + replace + "\" i rad på pos " + modifiedIndex)
                );

                Thread.sleep(50);
            } catch (InterruptedException e) {
                e.printStackTrace();
                break;
            }
        }
    }

}
