package es.esci.media;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;

import org.apache.commons.io.FileUtils;

import es.cls.core.clsStaticData;
import es.cls.core.schedule.ITask;

/**
 * This class implements ITask Interface. callFromSchudeler does all esci media operation:
 * scan local directory, send new media in database, send media from database to the media
 * server input directory, get back transcoded media from media server and get back xml from
 * stt server.
 * 
 */

public class Converter implements ITask {
    private String  name;

    private String  identity;

    private boolean init;

    private boolean lock;

    public Converter() {
        this.name = "ESCI Media Converter Class";
        this.identity = "ESCI Media Converter Class";
        init = false;
        lock = false;

    }

    /**
     * checkServerDirectories check and create directories in a specified path.
     * 
     * @param serverPath
     *            Initial path
     * @param checkAllDirectories
     *            if true, check IN/LANGS and OUT/LANGS. If false, check LANGS only
     * @return false if a directory doesn't exist and can not be created
     */

    private boolean checkServerDirectories(String serverPath, boolean checkAllDirectories) {
        boolean result = true;

        String langs = clsStaticData.getParamString("esci.stt.Langs");
        if (langs.length() == 0) {
            System.out.println("Absent mandatory global parameter : [esci.stt.Langs]");
        }
        if (checkAllDirectories) {
            File serverIn = new File(serverPath + "/IN");
            if (!serverIn.exists()) {
                if (!serverIn.mkdir()) {
                    System.out.println("Impossible to create directory : " + serverPath + "/IN");
                    result = false;
                }
            }
            for (String lang : langs.split("[ ]*,[ ]*")) {
                File langDir = new File(serverPath + "/IN/" + lang);
                if (!langDir.exists()) {
                    if (!langDir.mkdir()) {
                        System.out.println("Impossible to create directory : " + serverPath + "/IN/" + lang);
                        result = false;
                    }
                }
            }

            File serverOut = new File(serverPath + "/OUT");
            if (!serverOut.exists()) {
                if (!serverOut.mkdir()) {
                    System.out.println("Impossible to create directory : " + serverPath + "/OUT");
                    result = false;
                }
            }
            for (String lang : langs.split("[ ]*,[ ]*")) {
                File langDir = new File(serverPath + "/OUT/" + lang);
                if (!langDir.exists()) {
                    if (!langDir.mkdir()) {
                        System.out.println("Impossible to create directory : " + serverPath + "/OUT/" + lang);
                        result = false;
                    }
                }
            }
            File trash = new File(serverPath + "/OUT/TRASH");
            if (!trash.exists()) {
                if (!trash.mkdir()) {
                    System.out.println("Impossible to create directory : " + serverPath + "/OUT/TRASH");
                    result = false;
                }
            }
        }
        else {
            File serverOut = new File(serverPath);
            if (!serverOut.exists())
                result = serverOut.mkdir();
            for (String lang : langs.split("[ ]*,[ ]*")) {
                File langDir = new File(serverPath + "/" + lang);
                if (!langDir.exists()) {
                    if (!langDir.mkdir()) {
                        System.out.println("Impossible to create directory : " + serverPath + "/" + lang);
                        result = false;
                    }
                }
            }
        }

        return result;
    }

    @Override
    public void setArguments(String[] args) {

    }

    @Override
    public void callFromScheduler(String[] args) {
        if (!init)
            init = init();
        if (!lock) {
            lock = true;
            try {
                // Scan server to send new root media into database
                addFileInDataBase();

                // Send medias to encode
                for (Media mediaToEncode : Media.getMediasToSend()) {
                    put(mediaToEncode);
                    mediaToEncode.setSendToConvert(true);
                }

                // get back encoded medias
                getMedia();

                // get back XML
                getXML();
            }

            catch (Exception e) {
                e.printStackTrace();
            }
            finally {
                lock = false;
            }
        }

    }

    private void addFileInDataBase() throws Exception {
        String serverInputPath = clsStaticData.getParamString("esci.esciServerInputPath");
        if (serverInputPath != "None") {
            if (serverInputPath.length() == 0) {
                throw new Exception(
                        "Absent mandatory global parameter : [esci.esciServerInputPath]");
            }
            File serverDir = new File(serverInputPath);
            if (!serverDir.exists()) {
                throw new Exception("Input media path doesn't exist : " + serverInputPath);
            }
            String sttLangs = clsStaticData.getParamString("esci.stt.Langs");
            for (String lang : sttLangs.split("[ ]*,[ ]*")) {
                File serverLangDir = new File(serverInputPath + "/" + lang);
                if (!serverLangDir.exists()) {
                    throw new Exception(
                            "Input lang path doesn't exist on this server : " + serverInputPath + "/" + lang);
                }
                for (File newFile : serverLangDir.listFiles()) {
                    Media media = new Media(newFile, lang);
                    media.getKey();
                    FileUtils.forceDelete(newFile);

                }
            }
        }
    }

    @Override
    public void cancel() {

    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getIdentity() {
        return identity;
    }

    private String put(Media media) throws Exception {
        String serverInputPath = clsStaticData.getParamString("esci.mediaServerPath") + "/IN";
        if (serverInputPath.length() == 0) {
            throw new Exception("Absent mandatory global parameter : [esci.mediaServerPath]");
        }
        File serverDir = new File(serverInputPath);
        if (!serverDir.exists()) {
            throw new Exception("The server input path doesn't exist : " + serverInputPath);
        }
        File file = media.getRootMedia();
        if (!file.exists()) {
            throw new Exception("This file doesn't exist : " + file.getPath());
        }
        File dest = new File(serverInputPath + "/" + media.getLang() + "/" + media.getKey());
        if (dest.exists())
            FileUtils.forceDelete(dest);
        FileUtils.copyFile(file, dest);

        return dest.getPath();
    }

    /**
     * Scan the esci.mediaServerOutputPath and send in database all new encoded files.
     * 
     * @return The number of new encoded files in database
     * @throws Exception
     */
    private int getMedia() throws Exception {
        String serverOutputPath = clsStaticData.getParamString("esci.mediaServerPath") + "/OUT";
        if (serverOutputPath.length() == 0) {
            throw new Exception("Absent mandatory global parameter : [esci.mediaServerPath]");
        }
        File serverDir = new File(serverOutputPath);
        if (!serverDir.exists()) {
            throw new Exception("The media server output path doesn't exist : " + serverOutputPath);
        }
        String sttLangs = clsStaticData.getParamString("esci.stt.Langs");
        int counter = 0;
        for (String lang : sttLangs.split("[ ]*,[ ]*")) {
            File serverLangDir = new File(serverDir + "/" + lang);
            if (!serverLangDir.exists()) {
                throw new Exception(
                        "Output lang path doesn't exist on media server : " + serverDir + "/" + lang);
            }
            for (File encodedFile : serverLangDir.listFiles()) {
                try {
                    int key = Integer.parseInt(encodedFile.getName().substring(0,
                                                                               encodedFile.getName().indexOf('.')));
                    Media media = Media.getMedia(key);
                    if (media.getKey() != null) {
                        String newName = serverOutputPath + "/" + lang + "/" + media.getName() + encodedFile.getName().substring(encodedFile.getName().lastIndexOf('.'));
                        File renamedFile = new File(newName);
                        encodedFile.renameTo(renamedFile);
                        media.attachFile(renamedFile);
                        FileUtils.forceDelete(renamedFile);
                    }
                    else
                        throw new Exception("Impossible to get media from key " + key);

                    counter++;
                }
                catch (Exception e) {
                    clsStaticData.tra.error(e.getMessage(),e);
                    System.out.println("Media file " + encodedFile.getName() + " will be saved in TRASH directory");
                    String newDest = serverOutputPath + "/TRASH/" + encodedFile.getName();
                    File newDestFile = new File(newDest);
                    if (encodedFile.exists() && !newDestFile.exists())
                        FileUtils.moveFile(encodedFile, newDestFile);
                }
            }
        }
        return counter;
    }

    private void getXML() throws Exception {
        String serverOutputPath = clsStaticData.getParamString("esci.sttServerPath") + "/OUT";
        if (serverOutputPath.length() == 0) {
            throw new Exception("Absent mandatory global parameter : [esci.sttServerPath]");
        }
        File serverDir = new File(serverOutputPath);
        if (!serverDir.exists()) {
            throw new Exception("The STT server output path doesn't exist : " + serverOutputPath);
        }
        String sttLangs = clsStaticData.getParamString("esci.stt.Langs");

        for (String lang : sttLangs.split("[ ]*,[ ]*")) {
            File serverLangDir = new File(serverDir + "/" + lang);
            if (!serverLangDir.exists()) {
                throw new Exception(
                        "Output lang path doesn't exist on stt server : " + serverDir + "/" + lang);
            }
            for (File xmlFile : serverLangDir.listFiles()) {
                InputStream is = new FileInputStream(xmlFile);
                InputStreamReader isr = new InputStreamReader(is, "utf-8");
                BufferedReader br = new BufferedReader(isr);
                String line;
                String xml = new String();
                while ((line = br.readLine()) != null) {
                    xml += line;
                }
                br.close();
                isr.close();
                is.close();
                try {
                    int key = Integer.parseInt(xmlFile.getName().substring(0,
                                                                           xmlFile.getName().indexOf('.')));
                    Media media = Media.getMedia(key);
                    if (media.getKey() != null)
                        media.setXml(xml);
                    else
                        throw new Exception("Impossible to get media from key " + key);
                    FileUtils.forceDelete(xmlFile);
                }
                catch (Exception e) {
                    clsStaticData.tra.error(e.getMessage(),e);
                    System.out.println("XML file " + xmlFile.getName() + " will be saved in TRASH directory");
                    String newDest = serverOutputPath + "/TRASH/" + xmlFile.getName();
                    File newDestFile = new File(newDest);
                    if (xmlFile.exists() && !newDestFile.exists())
                        FileUtils.moveFile(xmlFile, newDestFile);
                }
            }
        }
    }

    private boolean init() {
        boolean result = true;

        String sttServer = clsStaticData.getParamString("esci.sttServerPath");
        String mediaServer = clsStaticData.getParamString("esci.mediaServerPath");
        String inputPath = clsStaticData.getParamString("esci.esciServerInputPath");

        if (sttServer.length() == 0) {
            System.out.println("Absent mandatory global parameter : [esci.sttServerPath]");
            result = false;
        }
        File sttServerDir = new File(sttServer);
        if (!sttServerDir.exists()) {
            if (!sttServerDir.mkdir()) {
                System.out.println("Impossible to create stt server directory : " + sttServer);
                result = false;
            }
        }

        if (mediaServer.length() == 0) {
            System.out.println("Absent mandatory global parameter : [esci.mediaServerPath]");
        }
        File mediaServerDir = new File(mediaServer);
        if (!mediaServerDir.exists()) {
            if (!mediaServerDir.mkdir()) {
                System.out.println("Impossible to create media server directory : " + mediaServer);
                result = false;
            }
        }

        if (inputPath.length() == 0) {
            System.out.println("Absent mandatory global parameter : [esci.esciServerInputPath]");
        }
        File inputPathDir = new File(inputPath);
        if (!inputPathDir.exists()) {
            if (!inputPathDir.mkdir()) {
                System.out.println("Impossible to create media input directory : " + inputPath);
                result = false;
            }
        }

        result &= checkServerDirectories(inputPath, false);
        result &= checkServerDirectories(mediaServer, true);
        result &= checkServerDirectories(sttServer, true);
        result &= checkServerDirectories(mediaServer + "/OUT/TRASH", false);

        return result;
    }

    @Override
    public String getResult() {
        //
        return null;
    }
}
