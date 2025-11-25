package textEditors.model;



public class BoundedBuffer {
    private final String[] buffer;
    private final BufferStatus[] status;
    private final int capacity;
    private int writePos = 0;
    private int modifyPos = 0;
    private int readPos = 0;
    private String find;
    private String replace;
    private boolean doneWriting = false;

    public BoundedBuffer(int capacity) {
        this.capacity = capacity;
        buffer = new String[capacity];
        status = new BufferStatus[capacity];

        for (int i = 0; i < capacity; i++) {
            status[i] = BufferStatus.Empty;
        }
    }

    public void setFindAndReplace(String find, String replace) {
        this.find = find;
        this.replace = replace;
    }

    public synchronized boolean writeData(String data) throws InterruptedException {
        while (status[writePos] != BufferStatus.Empty) {
            wait();
        }

        buffer[writePos] = data;
        status[writePos] = BufferStatus.New;

        writePos = (writePos + 1) % capacity;
        notifyAll();
        return true;
    }

    public synchronized int modifyData() throws InterruptedException {
        while (status[modifyPos] != BufferStatus.New) {
            wait();
        }

        int modifiedIndex = modifyPos;

        if (buffer[modifyPos] != null && buffer[modifyPos].contains(find)) {
            buffer[modifyPos] = buffer[modifyPos].replace(find, replace);
        }

        status[modifyPos] = BufferStatus.Checked;
        modifyPos = (modifyPos + 1) % capacity;
        notifyAll();
        return modifiedIndex;


    }

    // Kallas från Reader-tråden
    public synchronized String readData() throws InterruptedException {
        while (status[readPos] != BufferStatus.Checked) {
            wait();
        }

        String result = buffer[readPos];
        status[readPos] = BufferStatus.Empty;
        readPos = (readPos + 1) % capacity;
        notifyAll();
        return result;
    }

    // Writer säger till när det inte finns fler rader att skriva
    public synchronized void setDoneWriting() {
        this.doneWriting = true;
        notifyAll();
    }

    // Modifier-trådar får sluta om inget nytt skrivs
    public synchronized boolean continueModify() {
        return !(doneWriting && allStatusNotNew());
    }

    private boolean allStatusNotNew() {
        for (BufferStatus s : status) {
            if (s == BufferStatus.New) return false;
        }
        return true;
    }

    // Reader får sluta när allt är läst
    public synchronized boolean isDoneReading() {
        return doneWriting && allStatusNotChecked();
    }

    private boolean allStatusNotChecked() {
        for (BufferStatus s : status) {
            if (s == BufferStatus.Checked) return false;
        }
        return true;
    }

    public synchronized void resetBuffer() {
        for (int i = 0; i < capacity; i++) {
            buffer[i] = null;
            status[i] = BufferStatus.Empty;
        }
        writePos = 0;
        modifyPos = 0;
        readPos = 0;
        doneWriting = false;
    }

}

