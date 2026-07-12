package es.cls.img.tools.file;

import java.io.OutputStream;

public class FileSourceInfo implements AutoCloseable {

    OutputStream out;

    String       filename;

    public FileSourceInfo(String filename, OutputStream out) {
        this.filename = filename;
        this.out = out;
    }

    public OutputStream getOut() {
        return out;
    }

    public String getFilename() {
        return filename;
    }

    public String getSuffix() {
        return FileTool.getSuffix(filename);
    }

    @Override
    public void close() throws Exception {
        if (out != null) {
            try {
                out.flush();
                out.close();
            }
            catch (Exception e) {}
        }
    }

}
