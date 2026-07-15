package es.cls.img.tools.tool;

public abstract class KeyedDestination extends Destination {

    protected byte[] readKey;

    public int       curKey;

    public void setReadKey(byte[] readKey) {
        this.readKey = readKey;
    }

    public byte[] getReadKey() {
        return readKey;
    }

}
