package es.esci.media;

import java.io.File;
import java.net.URL;
import java.net.URLConnection;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;

import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecordAPI;
import es.cls.doc.ext.ExtractorFactory;
import es.cls.doc.ext.TextExtractor;

/**
 * This class implements functions to handle media file. A rootMediaFile is needed for the creation
 * of a new record. Setters and attach functions update the database.
 * 
 * 
 */

public class Media {
    private Integer      key;

    private String       name;

    private String       data;

    private String       xml;

    private String       lang;

    private boolean      sendToConvert;

    private List<String> encodedType;

    private String       type;

    /**
     * Create a new record from a media file
     * 
     * @param rootMedia
     * @param lang
     */
    public Media(File rootMedia, String lang) {
        DBUtil db = null;

        try {
            String dbName = clsStaticData.getParamString("esci.media.DBName");
            String tableName = clsStaticData.getParamString("esci.media.TableName", "MEDIA");
            String fileNameField = clsStaticData.getParamString("esci.media.FileNameField",
                                                                "MD_FILENAME");
            String dataField = clsStaticData.getParamString("esci.media.DataField", "MD_DATA");
            String langField = clsStaticData.getParamString("esci.media.LangField", "MD_LANG");
            String transcodeField = clsStaticData.getParamString("esci.media.TranscondingIndicatorField",
                                                                 "MD_SENDTOTRANSCODE");
            String xmlField = clsStaticData.getParamString("esci.media.XMLField", "MD_XML");
            String typeField = clsStaticData.getParamString("esci.media.TypeField", "MD_TYPE");

            db = new DBUtil(dbName);
            TextExtractor extractor = new ExtractorFactory().getExtractor(rootMedia.getPath());
            this.data = extractor.getString();
            this.lang = lang;
            this.sendToConvert = false;
            this.encodedType = new ArrayList<String>();
            this.xml = "";
            this.type = getTypeFromFile(rootMedia);

            String fileName = rootMedia.getName();
            Hashtable<String, Object> ht = new Hashtable<String, Object>();
            ht.put(tableName + "." + langField, lang);
            ht.put(tableName + "." + dataField, data);
            ht.put(tableName + "." + transcodeField, String.valueOf(sendToConvert));
            ht.put(tableName + "." + fileNameField, fileName);
            ht.put(tableName + "." + xmlField, "");
            ht.put(tableName + "." + typeField, type);

            int recordKey = db.updateRecord(new HashtableParams(), ht, tableName);
            fileName = fileName.substring(0, fileName.lastIndexOf('.')) + "-" + recordKey + fileName.substring(fileName.lastIndexOf('.'));

            this.key = recordKey;
            this.name = fileName;

            ht.put(tableName + "." + fileNameField, fileName);
            ht.put("#ukvalue#", Integer.toString(recordKey));

            db.updateRecord(new HashtableParams(), ht, tableName);

            ESDocAPI docAPI = new ESDocAPI();
            docAPI.attach(new ESDocRecordAPI(dbName, tableName, Integer.toString(recordKey)),
                          new ESDocParams(rootMedia));
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.close(db);
        }
    }

    /**
     * Load a record from database.
     * 
     * @param recordKey
     */
    public static Media getMedia(int recordKey) {
        DBUtil db = null;
        ResultSet rs = null;
        Media result = new Media();
        try {
            String dbName = clsStaticData.getParamString("esci.media.DBName");
            String tableName = clsStaticData.getParamString("esci.media.TableName", "MEDIA");
            String fileNameField = clsStaticData.getParamString("esci.media.FileNameField",
                                                                "MD_FILENAME");
            String keyField = clsStaticData.getParamString("esci.media.KeyField", "MD_KEY");
            String dataField = clsStaticData.getParamString("esci.media.DataField", "MD_DATA");
            String langField = clsStaticData.getParamString("esci.media.LangField", "MD_LANG");
            String transcodeField = clsStaticData.getParamString("esci.media.TranscondingIndicatorField",
                                                                 "MD_SENDTOTRANSCODE");
            String xmlField = clsStaticData.getParamString("esci.media.XMLField", "MD_XML");
            String typeField = clsStaticData.getParamString("esci.media.TypeField", "MD_TYPE");
            db = new DBUtil(dbName);

            List<Field> vFields = new Vector<Field>(1);
            vFields.add(new Field(keyField, recordKey));
            String request = "select * from " + tableName + " where " + keyField + "=?";
            rs = db.execQueryPrepareStatement(tableName, request, vFields);

            if (rs.next()) {
                result.name = rs.getString(fileNameField);
                result.key = recordKey;
                result.data = rs.getString(dataField);
                if (result.data == null)
                    result.data = "";
                result.lang = rs.getString(langField);
                result.sendToConvert = rs.getBoolean(transcodeField);
                result.encodedType = new ArrayList<String>();
                result.xml = rs.getString(xmlField);
                if (result.xml == null)
                    result.xml = "";
                result.type = rs.getString(typeField);
            }
            else {
                throw new Exception(
                        "Media " + result.key + " doesn't exist in table " + tableName + ". Impossible to create a Media object.");
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(db);
        }
        return result;
    }

    /**
     * Load a record from database
     * 
     * @param rootMediaName
     */
    private Media() {
        encodedType = new ArrayList<String>();
    }

    public static Media getMedia(String rootMediaName) {
        DBUtil db = null;
        ResultSet rs = null;
        Media result = new Media();
        try {
            String dbName = clsStaticData.getParamString("esci.media.DBName");
            String tableName = clsStaticData.getParamString("esci.media.TableName", "MEDIA");
            String fileNameField = clsStaticData.getParamString("esci.media.FileNameField",
                                                                "MD_FILENAME");
            String keyField = clsStaticData.getParamString("esci.media.KeyField", "MD_KEY");
            String dataField = clsStaticData.getParamString("esci.media.DataField", "MD_DATA");
            String langField = clsStaticData.getParamString("esci.media.LangField", "MD_LANG");
            String transcodeField = clsStaticData.getParamString("esci.media.TranscondingIndicatorField",
                                                                 "MD_SENDTOTRANSCODE");
            String xmlField = clsStaticData.getParamString("esci.media.XMLField", "MD_XML");
            String typeField = clsStaticData.getParamString("esci.media.TypeField", "MD_TYPE");

            db = new DBUtil(dbName);
            List<Field> vFields = new Vector<Field>(1);
            vFields.add(new Field(fileNameField, rootMediaName));
            String request = "select * from " + tableName + " where " + fileNameField + "=?";
            rs = db.execQueryPrepareStatement(tableName, request, vFields);

            if (rs.next()) {
                result.name = rootMediaName;
                result.key = rs.getInt(keyField);
                result.data = rs.getString(dataField);
                if (result.data == null)
                    result.data = "";
                result.lang = rs.getString(langField);
                result.sendToConvert = rs.getBoolean(transcodeField);
                result.encodedType = new ArrayList<String>();
                result.xml = rs.getString(xmlField);
                if (result.xml == null)
                    result.xml = "";
                result.type = rs.getString(typeField);
            }
            else {
                throw new Exception(
                        "Media " + rootMediaName + " doesn't exist in table " + tableName + ". Impossible to create a Media object.");
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(db);
        }
        return result;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        update();
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
        update();
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
        update();
    }

    public String getXml() {
        return xml;
    }

    public void setXml(String xml) {
        this.xml = xml;
        update();
    }

    public boolean isSendToConvert() {
        return sendToConvert;
    }

    public void setSendToConvert(boolean sendToConvert) {
        this.sendToConvert = sendToConvert;
        update();
    }

    public List<String> getListEncodedType() {
        return encodedType;
    }

    public String getStringEncodedType() {
        String result = new String();
        for (Iterator<String> iterator = encodedType.iterator(); iterator.hasNext();) {
            result += iterator.next();
            if (iterator.hasNext())
                result += ",";
        }
        return result;
    }

    public Integer getKey() {
        return key;
    }

    public String getLang() {
        return lang;
    }

    public void setLang(String lang) {
        this.lang = lang;
        update();
    }

    /**
     * 
     * @return File return the original root media
     * @throws Exception
     */

    public File getRootMedia() throws Exception {
        String dbName = clsStaticData.getParamString("esci.media.DBName");
        String tableName = clsStaticData.getParamString("esci.media.TableName", "MEDIA");

        return ESDocAPI.fromRecordsToVector(dbName,
                                            tableName,
                                            String.valueOf(key),
                                            ESDocAPI.RIGHT_VIEW).firstElement().getFile();
    }

    private void update() {
        String dbName = clsStaticData.getParamString("esci.media.DBName");
        String tableName = clsStaticData.getParamString("esci.media.TableName", "MEDIA");
        String fileNameField = clsStaticData.getParamString("esci.media.FileNameField",
                                                            "MD_FILENAME");
        String dataField = clsStaticData.getParamString("esci.media.DataField", "MD_DATA");
        String langField = clsStaticData.getParamString("esci.media.LangField", "MD_LANG");
        String transcodeField = clsStaticData.getParamString("esci.media.TranscondingTaskIndicator",
                                                             "MD_SENDTOTRANSCODE");
        String xmlField = clsStaticData.getParamString("esci.media.XMLField", "MD_XML");
        String typeField = clsStaticData.getParamString("esci.media.TypeField", "MD_TYPE");

        DBUtil db = null;
        try {
            db = new DBUtil(dbName);
            Hashtable<String, Object> ht = new Hashtable<String, Object>();
            ht.put(tableName + "." + fileNameField, name);
            ht.put(tableName + "." + langField, lang);
            ht.put(tableName + "." + dataField, data);
            ht.put(tableName + "." + transcodeField, String.valueOf(sendToConvert));
            ht.put(tableName + "." + xmlField, xml);
            ht.put(tableName + "." + typeField, type);
            ht.put("#ukvalue#", String.valueOf(key));

            db.updateRecord(new HashtableParams(), ht, tableName);
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.close(db);
        }
    }

    /**
     * Attach an encoded file to record. Use this function if Media object is already created.
     * 
     * @param encodedFile
     * @throws Exception
     */

    public void attachFile(File encodedFile) throws Exception {
        String dbName = clsStaticData.getParamString("esci.media.DBName");
        String tableName = clsStaticData.getParamString("esci.media.TableName", "MEDIA");

        ESDocAPI docAPI = new ESDocAPI();
        docAPI.attach(new ESDocRecordAPI(dbName, tableName, String.valueOf(key)), new ESDocParams(
                encodedFile));

        String ext = encodedFile.getName().substring(encodedFile.getName().lastIndexOf('.') + 1);

        encodedType.add(ext);
        if (ext.equals("mp3") || ext.equals("wav"))
            type = "audio";
        else if (ext.equals("webm") || ext.equals("ogv") || ext.equals("mp4"))
            type = "video";
        update();
    }

    static List<Media> getMediasToSend() {
        DBUtil db = null;
        ResultSet rs = null;
        List<Media> mediasToSend = new ArrayList<Media>();
        try {
            String dbName = clsStaticData.getParamString("esci.media.DBName");
            String tableName = clsStaticData.getParamString("esci.media.TableName", "MEDIA");
            String transIndicator = clsStaticData.getParamString("esci.media.TranscondingIndicators",
                                                                 "MD_SENDTOTRANSCODE");
            String keyField = clsStaticData.getParamString("esci.media.KeyField", "MD_KEY");
            db = new DBUtil(dbName);

            List<Field> vFields = new Vector<Field>(1);
            vFields.add(new Field(transIndicator, false));
            String request = "select " + keyField + " from " + tableName + " where " + transIndicator + "=?";
            rs = db.execQueryPrepareStatement(tableName, request, vFields);

            while (rs.next()) {
                mediasToSend.add(getMedia(rs.getInt(keyField)));
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(db);
        }
        return mediasToSend;
    }

    public File getEncodedMedia(String extension) {
        File encodedFile = null;
        if (encodedType.contains(extension)) {
            String dbName = clsStaticData.getParamString("esci.media.DBName");
            String tableName = clsStaticData.getParamString("esci.media.TableName", "MEDIA");
            try {
                Vector<ESDocAPI> vector = ESDocAPI.fromRecordsToVector(dbName,
                                                                       tableName,
                                                                       String.valueOf(key),
                                                                       ESDocAPI.RIGHT_VIEW);
                for (ESDocAPI esDocAPI : vector) {
                    if (esDocAPI.getDocName().endsWith("." + extension))
                        encodedFile = esDocAPI.getFile();
                }
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }

        return encodedFile;
    }

    public String getEncodedMediaURI(String extension) {
        String uri = null;
        if (encodedType.contains(extension)) {
            String dbName = clsStaticData.getParamString("esci.media.DBName");
            String tableName = clsStaticData.getParamString("esci.media.TableName", "MEDIA");
            try {
                Vector<ESDocAPI> vector = ESDocAPI.fromRecordsToVector(dbName,
                                                                       tableName,
                                                                       String.valueOf(key),
                                                                       ESDocAPI.RIGHT_VIEW);
                for (ESDocAPI esDocAPI : vector) {
                    if (esDocAPI.getDocName().endsWith("." + extension))
                        uri = esDocAPI.getRecord().getUri();
                }
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }

        return uri;
    }

    private String getTypeFromFile(File file) {
        String sType = "unknown";

        try {
            URL url = file.toURI().toURL();
            URLConnection connection;
            connection = url.openConnection();
            String mime = connection.getContentType().toLowerCase();

            if (mime.contains("video"))
                sType = "video";
            if (mime.contains("audio"))
                sType = "audio";
        }
        catch (Exception e) {
        }

        return sType;
    }

}
