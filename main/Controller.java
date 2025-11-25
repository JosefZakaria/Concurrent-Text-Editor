package textEditors.main;

import textEditors.model.*;
import textEditors.view.MainFrame;

import java.util.List;

public class Controller {
    private List<String> sourceStrings;
    private MainFrame view;
    private BoundedBuffer buffer;

    public Controller() {
        view = new MainFrame(this);
        buffer = new BoundedBuffer(20);
    }

    public void execute(String[] lines, String find, String replace) {
        view.markWord(find);

        buffer.resetBuffer();
        Writer.resetIndex();
        buffer.setFindAndReplace(find, replace);

        // Konvertera till lista
        List<String> linesList = List.of(lines);

        // Starta 3 writer-trådar
        for (int i = 0; i < 3; i++) {
            new Writer(linesList, buffer, view).start();
        }

        // Starta 4 modifier-trådar
        for (int i = 0; i < 4; i++) {
            new Modifier(buffer, view, find, replace).start();
        }

        // Starta 1 reader-tråd som uppdaterar GUI
        new Reader(buffer, view).start();
    }

    public void setSourceText(List<String> lines) {
        sourceStrings = lines;
        view.setSourceText(lines);
    }

    public void loadFileOnlyforTest() {
        FileManager fileManager = new FileManager();
        List<String> lines = fileManager.onLoadFile();

        if (lines != null && !lines.isEmpty()) {
            setSourceText(lines); // spara + visa
        }
    }
}
