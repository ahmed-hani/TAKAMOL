package es.cls.ais.iptc;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.metadata.IIOMetadataNode;
import javax.imageio.stream.ImageInputStream;

import org.w3c.dom.Node;

import com.drew.metadata.Directory;
import com.drew.metadata.MetadataException;
import com.drew.metadata.Tag;
import com.drew.metadata.exif.ExifDirectory;
import com.drew.metadata.exif.ExifReader;
import com.drew.metadata.iptc.IptcDirectory;
import com.drew.metadata.iptc.IptcReader;

public class aisIPTC {

    /**
     * </br>
     * $Revision: 1.1 $
     * </br>
     * $Date: 2017/06/21 08:14:05 $
     */

    private HashMap<String, String> map;

    private String                  uri;

    public static int               EXIF     = 0xE1;

    public static int               IPTC     = 0xED;

    private static Set<String>      unwanted = new HashSet<String>();

    static {
        unwanted.add("com.sun.media.imageioimpl.plugins.jpeg.CLibJPEGImageReader");
        unwanted.add("com.sun.media.imageioimpl.plugins.jpeg.CLibJPEGImageWriter");
    }

    private final ImageReader iptcReader;

    public aisIPTC(String uri) throws IOException {
        map = new HashMap<String, String>();
        this.uri = uri;
        iptcReader = imageReader(new File(this.uri));
        if (iptcReader == null)
            throw new IOException("Can't find a image reader for " + uri + ".");
    }

    private String suffix(File file) {
        String s = file.getName();
        int i = s.lastIndexOf('.');
        return s.substring(i + 1);
    }

    public ImageReader imageReader(File file) throws IOException {
        ImageInputStream iis = ImageIO.createImageInputStream(file);
        for (Iterator<ImageReader> iterator = ImageIO.getImageReadersBySuffix(suffix(file)); iterator.hasNext();) {
            ImageReader reader = iterator.next();
            if (reader != null && !unwanted.contains(reader.getOriginatingProvider().getPluginClassName()) && reader.getOriginatingProvider().canDecodeInput(iis)) {
                reader.setInput(iis);
                return reader;
            }
        }
        return null;
    }

    public void setURI(String uri) {
        this.uri = uri;
    }

    public String getUri() {
        return uri;
    }

    public HashMap<String, String> getIPTCMap() {
        return map;
    }

    private Node readNativeMetadata() throws IOException {
        IIOMetadata metadata = iptcReader.getImageMetadata(0);
        if (metadata == null)
            return null;
        return metadata.getAsTree(metadata.getNativeMetadataFormatName());
    }

    private ExifDirectory getExifDirectory(Node node) {
        if (node.getNodeName() == "unknown") {
            if (Integer.parseInt(node.getAttributes().getNamedItem("MarkerTag").getNodeValue()) == EXIF) {
                byte[] data = (byte[]) ((IIOMetadataNode) node).getUserObject();
                return (ExifDirectory) new ExifReader(
                        data).extract().getDirectory(ExifDirectory.class);
            }
        }
        Node child = node.getFirstChild();
        while (child != null) {
            ExifDirectory directory = getExifDirectory(child);
            if (directory != null)
                return directory;
            child = child.getNextSibling();
        }
        return null;
    }

    private IptcDirectory getIptcDirectory(Node node) {
        if (node.getNodeName() == "unknown") {
            if (Integer.parseInt(node.getAttributes().getNamedItem("MarkerTag").getNodeValue()) == IPTC) {
                byte[] data = (byte[]) ((IIOMetadataNode) node).getUserObject();
                return (IptcDirectory) new IptcReader(
                        data).extract().getDirectory(IptcDirectory.class);
            }
        }
        Node child = node.getFirstChild();
        while (child != null) {
            IptcDirectory directory = getIptcDirectory(child);
            if (directory != null)
                return directory;
            child = child.getNextSibling();
        }
        return null;
    }

    private HashMap<String, String> getMetadata(Node node, int markerTag) throws MetadataException {
        Directory directory;
        if (markerTag == EXIF)
            directory = getExifDirectory(node);
        else if (markerTag == IPTC)
            directory = getIptcDirectory(node);
        else
            throw new RuntimeException("Unsuported marker tag");
        if (directory == null)
            return null;

        for (Iterator<?> tagIter = directory.getTagIterator(); tagIter.hasNext();) {
            Tag tag = (Tag) tagIter.next();
            map.put(tag.getTagName(), tag.getDescription());
        }
        return map;
    }

    public int extractIPTCFields() throws IOException, MetadataException {
        int retour = -1;
        Node node = readNativeMetadata();
        if (node != null) {
            /*
             * _map = getMetadata(node, IPTC);
             * we should not reinit _map here or next getMetadata calls will throw null pointer exception
             * when previous getMetadata return null.
             * This is possible when extractIPTC is called with aisIPTC.EXIF|aisIPTC.IPTC and non IPTC fields are availables.
             */
            if (getMetadata(node, IPTC) != null)
                retour = 0;
        }
        return retour;
    }

    public int extractIPTCMetadata() throws MetadataException, IOException {
        int retour = -1;
        Node node = readNativeMetadata();
        if (node != null) {
            /*
             * _map = getMetadata(node, EXIF);
             * we should not reinit _map here or next getMetadata calls will throw null pointer exception
             * when previous getMetadata return null.
             * This is possible when extractIPTC is called with aisIPTC.EXIF|aisIPTC.IPTC and non IPTC fields are availables.
             */
            if (getMetadata(node, EXIF) != null)
                retour = 0;
        }
        return retour;
    }

    public int extractIPTC(int value) throws IOException, MetadataException {
        int retour = -1;
        if ((value & IPTC) == IPTC) {
            retour = extractIPTCFields();
        }

        if ((value & EXIF) == EXIF) {
            retour = extractIPTCMetadata();
        }

        return retour;
    }

    public static void main(String[] args) {
        try {
            aisIPTC iptc = new aisIPTC("D:/dev/iptc/imageioMetadata/IMG_2406.jpg");
            HashMap<String, String> map;
            if (iptc.extractIPTC(aisIPTC.EXIF | aisIPTC.IPTC) == 0) {
                map = iptc.getIPTCMap();
                Set<String> set = map.keySet();
                Iterator<String> it = set.iterator();
                for (int i = 0; i < set.size(); i++) {
                    String cle = it.next();
                    System.out.println(cle + "=" + map.get(cle));
                }
            }
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(), e);
        }

    }

}
