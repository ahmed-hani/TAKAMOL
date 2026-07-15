package es.cls.img.tools.file;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;

public class FileTool {

    public static String getSuffix(File f) {
        return getSuffix(f.getName());
    }

    public static String getSuffix(String name) {
        int pos = name.lastIndexOf(".");
        if (pos == -1) {
            return "";
        }
        return name.substring(pos + 1).toLowerCase();
    }

    public static File setFileContent(File filename, String filecontent) throws IOException {
        FileOutputStream fos = new FileOutputStream(filename);
        fos.write(filecontent.getBytes("UTF-8"));
        fos.flush();
        fos.close();

        return filename;
    }

    public static void setFileContent(File filename, InputStream in) throws IOException {
        try (FileOutputStream fout = new FileOutputStream(filename)) {
            copyStream(in, fout);
        }
    }

    public static String getFileContent(File filename) throws IOException {
        String lineSep = System.getProperty("line.separator");
        StringBuffer sb = null;
        FileReader fr = null;
        BufferedReader br = null;
        if (filename == null || filename.length() < 1) {
            throw new IOException("FilePath cannot be null");
        }

        try {
            InputStreamReader r = new InputStreamReader(new FileInputStream(filename), "UTF-8");

            br = new BufferedReader(r);
            String nextLine = "";
            sb = new StringBuffer();
            boolean first = true;
            while ((nextLine = br.readLine()) != null) {

                if (!first) {
                    sb.append(lineSep);
                }
                first = false;
                sb.append(nextLine);
                //
                // note:
                // BufferedReader strips the EOL character.
                //
            }

        }
        finally {
            if (br != null) {
                br.close();
            }
            if (fr != null) {
                fr.close();
            }
        }

        return sb.toString();
    }

    public static void deleteDir(File dir) {
        File[] list = dir.listFiles();
        if (list != null) {
            for (int i = 0; i < list.length; i++) {
                if (list[i].isDirectory()) {
                    deleteDir(list[i]);
                }
                else {
                    list[i].delete();
                }
            }
        }
        dir.delete();
    }

    public static void copyStream(InputStream in, OutputStream out) throws IOException {

        byte[] array = new byte[1024];
        if ((in != null) && (out != null)) {
            int len = 0;
            while ((len = in.read(array)) > 0) {
                out.write(array, 0, len);
            }
        }
        out.flush();
    }

    public static KeyedFileOutputStream getProtectedFileOutputStream(File f, int keySize)
                                                                                         throws FileNotFoundException {
        return new FileTool().new KeyedFileOutputStream(f, keySize);
    }

    public static KeyedFileInputStream getProtectedFileInputStream(File f, byte[] key)
                                                                                      throws FileNotFoundException {
        return new FileTool().new KeyedFileInputStream(f, key);
    }

    public class KeyedFileOutputStream extends FileOutputStream {

        byte[] readKey;

        int    pos;

        public KeyedFileOutputStream(File file, int length) throws FileNotFoundException {
            super(file);
            readKey = new byte[length];
            pos = 0;
        }

        @Override
        public void write(byte[] b) throws IOException {
            if (pos < readKey.length) {
                for (int i = 0; i < b.length; i++) {
                    if (pos < readKey.length) {
                        readKey[pos] = b[i];
                        pos++;
                    }
                    else {
                        super.write(b[i]);
                    }
                }
            }
            else {
                super.write(b);
            }
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            if (pos < readKey.length) {
                for (int i = 0; i < len; i++) {
                    if (pos < readKey.length) {
                        readKey[pos] = b[i + off];
                        pos++;
                    }
                    else {
                        super.write(b[i + off]);
                    }
                }

            }
            else {
                super.write(b, off, len);
            }
        }

        @Override
        public void write(int b) throws IOException {
            if (pos < readKey.length) {
                readKey[pos] = (byte) b;
                pos++;
            }
            else {
                super.write(b);
            }
            //
            super.write(b);
        }

        public byte[] getReadKey() {
            return readKey;
        }
    }

    public class KeyedFileInputStream extends FileInputStream {

        byte[] readKey;

        int    pos;

        public KeyedFileInputStream(File arg0, byte[] readKey) throws FileNotFoundException {
            super(arg0);
            this.readKey = readKey;
            pos = 0;
        }

        @Override
        public int read() throws IOException {
            if (pos < readKey.length) {
                int ret = readKey[pos];
                pos++;
                return ret;
            }
            else {
                return super.read();
            }
        }

        @Override
        public int read(byte[] b) throws IOException {
            int ret = -1;
            if (pos < readKey.length) {
                for (int i = 0; i < b.length; i++) {
                    b[i] = (byte) read();
                    ret = i + 1;
                }

            }
            else {
                ret = super.read(b);
            }
            return ret;
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            int ret = -1;
            if (pos < readKey.length) {
                for (int i = 0; i < len; i++) {
                    b[i + off] = (byte) read();
                    ret = i + 1;
                }

            }
            else {
                ret = super.read(b, off, len);
            }
            return ret;
        }
    }

}
