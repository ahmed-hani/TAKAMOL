package es.cls;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.RenderedImage;
import java.awt.image.WritableRaster;
import java.awt.image.renderable.ParameterBlock;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileFilter;
import java.io.FileOutputStream;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.Hashtable;
import java.util.List;

import javax.imageio.ImageIO;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.json.JSONObject;

import com.google.common.base.Strings;
import com.itextpdf.text.Document;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfWriter;
import com.sun.media.jai.codec.FileSeekableStream;
import com.sun.media.jai.codec.ImageCodec;
import com.sun.media.jai.codec.ImageDecoder;
import com.sun.media.jai.codec.TIFFDecodeParam;

import boofcv.abst.fiducial.QrCodeDetector;
import boofcv.alg.fiducial.qrcode.QrCode;
import boofcv.factory.fiducial.ConfigQrCode;
import boofcv.factory.fiducial.FactoryFiducial;
import boofcv.io.image.ConvertBufferedImage;
import boofcv.struct.image.GrayU8;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.MultiValue;
import es.cls.dms.baseclass.DMSBaseClass;
import es.cls.dms.constants.ParameterNames;
import es.cls.dms.dbo.DmsSessionVariables;
import es.cls.dms.exception.DMSException;
import es.cls.dms.service.DMSService;
import es.srv.core.ESServlet;

public class DMSScanGetImages extends DMSBaseClass
{
     private File                            dir;
     public ArrayList<BufferedImage>         files              = null;
     private static final String[]           EXTENSIONS         = new String[] {
               "gif", "png", "bmp", "jpg", "jpeg"              };
     private Image                           img                = null;
     private BufferedImage                   imgResult          = null;
     private int                             h                  = 0;
     private int                             w                  = 0;
     String                                  idCheck            = null;
     // for pdf
     private final static int                PAGE_WIDTH         = 680;
     private final static int                PAGE_HEIGHT        = 772;
     
     private static PdfWriter                pdfwriter;
     
     private static String                   Disk_Tmp_File_Path = clsStaticData.getContextPath() + "/apps/dms/files/TIFFScan/SplitTemp/_tmp_";
     private static String                   Relative_path      = "apps/dms/files/TIFFScan/SplitTemp/_tmp_";
     private static String                   t                  = "PNGImages";
     private File                            GrpImages          = null;
     // private int t = 0;
     private static BufferedImage            separator          = null;
     private static ArrayList<BufferedImage> filesBeforeSep     = null;
     
     private int                             a                  = 0;
     private int                             r                  = 0;
     // for pdf
     private final static double             PAGE_RATIO         = (double) PAGE_WIDTH / (double) PAGE_HEIGHT;
     private static final File               separatorPath      = new File(clsStaticData.getContextPath() + "/apps/dms/files/TIFFScan/Separtor");
     
     public static FilenameFilter            IMAGE_FILTER       = new FilenameFilter()
                                                                {
                                                                     @Override
                                                                     public boolean accept(final File dir, final String name)
                                                                     {
                                                                          for (final String ext : EXTENSIONS)
                                                                          {
                                                                               if (name.endsWith("." + ext))
                                                                               {
                                                                                    return (true);
                                                                               }
                                                                          }
                                                                          return (false);
                                                                     }
                                                                };
     
     public static final FileFilter          directoryFilter    = new FileFilter()
                                                                {
                                                                     public boolean accept(File file)
                                                                     {
                                                                          return file.isDirectory();
                                                                     }
                                                                };
     
     public static final FileFilter          fileFilter         = new FileFilter()
                                                                {
                                                                     public boolean accept(File file)
                                                                     {
                                                                          return file.isFile();
                                                                     }
                                                                };
     
     private static BufferedImage getScaledImage(Image srcImg, int w, int h)
     {
          // BufferedImage resizedImg = new BufferedImage(w, h, BufferedImage.TRANSLUCENT);
          BufferedImage resizedImg = new BufferedImage(w , h , BufferedImage.TYPE_INT_RGB);
          Graphics2D g2 = resizedImg.createGraphics();
          // g2.setColor(Color.WHITE);
          g2.setBackground(Color.WHITE);
          g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION , RenderingHints.VALUE_INTERPOLATION_BILINEAR);
          g2.drawImage(srcImg , 0 , 0 , w , h , null);
          g2.dispose();
          return resizedImg;
     }
     
     public DMSScanGetImages()
     {
     }
     
     
     public void uploadNewSeprator( String seprator) throws IOException
     {
          
          try
          {
               FileUtils.cleanDirectory(separatorPath);
               File newSep = new File(seprator);

               File newSeprator = new File(separatorPath.getAbsolutePath()+"/separator."+FilenameUtils.getExtension(newSep.getName()));
               
               Files.copy(newSep.toPath() ,newSeprator.toPath() ,StandardCopyOption.REPLACE_EXISTING);
              
               
               
          }
          catch (IOException e)
          {
               throw e;
          } 
          
          
          
          
     }
     public String getImages(String path, String fromSeparator) throws IOException, DMSException
     {
    	  boolean noDir = false;
          if (fromSeparator.equals("1"))
          {
               File parentDir = new File(clsStaticData.getContextPath()+File.separator +path);
               
               File[] files = parentDir.listFiles(directoryFilter);
               // for (File file2 : files) {
               if (files.length > 0)
               {
                    dir = files[0];
                    path += dir.getName() + "/";
               }
               else{//ssss
            	   dir = parentDir;
            	   path += dir.getName() + "/";
            	   noDir = true;
               }
          }
          else
          {
               dir = new File(clsStaticData.getContextPath()+File.separator +path);
          }
          
          String htmlRetVal = "";
          String pathFile;
          if (dir.isDirectory())
          {
               if (dir.listFiles(IMAGE_FILTER).length == 0)
               {
                    return "emptyfolder";
               }
               for (final File f : dir.listFiles(IMAGE_FILTER))
               {
                    // BuildTable();
                    htmlRetVal += "<tr>";
                    // idCheck = f.getPath();
                    pathFile = path + f.getName();
                    if(noDir){
                    	pathFile = pathFile.replace("/PNGImages/PNGImages/", "/PNGImages/");
                    }
                    htmlRetVal += "<td><input id=\"PreviewCheckbox-" + pathFile + "\" type=\"checkbox\"></td>";
                    htmlRetVal += "<td><img id=\"PreviewImage-" + pathFile + "\" src=\"" + pathFile
                              + "\" alt=\"image icon\" style=\"width:150px;height:150px\" \\></td>";
                    
                    htmlRetVal += "</tr>";
               }
          }
          else
          {
        	  throw new DMSException("");
          }
          return htmlRetVal;
     }
     
     public static boolean deleteDir(File dir)
     {
          if (dir.isDirectory())
          {
               String[] children = dir.list();
               for (int i = 0; i < children.length; i++)
               {
                    boolean success = deleteDir(new File(dir , children[i]));
                    if (!success)
                    {
                         return false;
                    }
               }
          }
          System.out.println("The directory is deleted.");
          return dir.delete();
     }
     
     public static boolean deleteDirectory(File path)
     {
          if (path.exists())
          {
               File[] files = path.listFiles();
               for (int i = 0; i < files.length; i++)
               {
                    if (files[i].isDirectory())
                    {
                         deleteDirectory(files[i]);
                    }
                    else
                    {
                         files[i].delete();
                    }
               }
          }
          System.out.println("The directory and all its contents are deleted.");
          return path.delete();
     }
     
     public JSONObject SaveToPDF(List<File> fileList, String path, String fileName, long listId, String userCodee, String imagesPath,
               String fromMultiple) throws Exception
     {
          dir = new File(clsStaticData.getContextPath() +"/"+path);
          File[] folders = dir.listFiles(new FileFilter()
          {
               @Override
               public boolean accept(File f)
               {
                    return f.isDirectory();
               }
          });
          System.out.println("Folders count: " + folders.length);
          
          if (files == null)
               files = new ArrayList<BufferedImage>();
          for (final File f : fileList)
          {
               try
               {
                    img = ImageIO.read(f);
                    h = img.getHeight(null);
                    w = img.getWidth(null);
                    imgResult = getScaledImage(img , w , h);
                    
                    // img = (BufferedImage) img.getScaledInstance(w, h, Image.SCALE_SMOOTH);
                    files.add(imgResult);
               }
               catch (final IOException e)
               {
                    e.printStackTrace();
               }
          }
          
          // to save in pdf
          Document pdfdoc = new Document(new Rectangle(PAGE_WIDTH , PAGE_HEIGHT) , 4 , 4 , 4 , 4);
          
          String pathDest = clsStaticData.getContextPath()+"/"+path + "/" + fileName + ".pdf";
          // OutputStream fileStream = new FileOutputStream(fileName + ".pdf");
          OutputStream fileStream = new FileOutputStream(pathDest);
          pdfwriter = PdfWriter.getInstance(pdfdoc , fileStream);
          pdfdoc.open();
          pdfwriter.setPageEmpty(true);
          for (int i = 0; i < files.size(); i++)
          {
        	  
               // BufferedImage image = ImageIO.read(new File(_image));
               BufferedImage image = files.get(i);
               com.itextpdf.text.Image image1 = com.itextpdf.text.Image.getInstance(image , null);
               image1.scaleToFit(PAGE_WIDTH , PAGE_HEIGHT);
               pdfdoc.newPage();
               pdfdoc.add(image1);
               fileList.get(i).delete();
          }
          /*
           * for (byte[] data : ConvertImage(image)) pdfdoc.add(new Jpeg(data, PAGE_WIDTH, PAGE_HEIGHT)); }
           */
          pdfwriter.flush();
          pdfdoc.close();
          fileStream.close();
          
          
          File attachment = new File(pathDest);
          CurrentESSession.setAttribute(DmsSessionVariables.UPLOAD_NV_CHECK , false);
          CurrentESSession.setAttribute(DmsSessionVariables.UPLOAD_FILE_PATH , attachment.getAbsolutePath());
          CurrentESSession.setAttribute(DmsSessionVariables.UPLOAD_COMMENT , "AddBatch");
          JSONObject retObj = new JSONObject();
          
          
          retObj.put("contentType" , clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME , ParameterNames.NODE_DEFAULT_CONTENT_TYPE , ""));
          retObj.put("fileName" , attachment.getName());
          retObj.put("extension" , FilenameUtils.getExtension(attachment.getName()));
          
          deleteDir(new File(clsStaticData.getContextPath() +"/"+imagesPath));
          if ((folders.length) - 1 < 1)
          {
               String rootDir = path.substring(0 , path.lastIndexOf("/"));
               //System.out.println("the root folder is: " + rootDir);
//               File root = new File(clsStaticData.getContextPath() +File.separator+rootDir);
//               deleteDirectory(root);
               
               retObj.put("lastFolder" , "emptyfolder");
          }
          return retObj;
     }
     
     public static double imageComparator(BufferedImage image1, BufferedImage image2) throws IOException
     {
          int width1 = image1.getWidth(null);
          int width2 = image2.getWidth(null);
          int height1 = image1.getHeight(null);
          int height2 = image2.getHeight(null);
          if ((width1 != width2) || (height1 != height2))
          {
               System.err.println("Error: Images dimensions mismatch");
               System.exit(1);
          }
          long diff = 0;
          
          int rgb1,rgb2,r1,g1,b1,r2,g2,b2;
          
          for (int y = 0; y < height1; y++)
          {
               for (int x = 0; x < width1; x++)
               {
                    rgb1 = image1.getRGB(x , y);
                    rgb2 = image2.getRGB(x , y);
                    r1 = (rgb1 >> 16) & 0xff;
                    g1 = (rgb1 >> 8) & 0xff;
                    b1 = (rgb1) & 0xff;
                    r2 = (rgb2 >> 16) & 0xff;
                    g2 = (rgb2 >> 8) & 0xff;
                    b2 = (rgb2) & 0xff;
                    diff += Math.abs(r1 - r2);
                    diff += Math.abs(g1 - g2);
                    diff += Math.abs(b1 - b2);
               }
          }
          // Total number of red pixels = width * height
          // Total number of blue pixels = width * height
          // Total number of green pixels = width * height
          // So total number of pixels = width * height * 3
          double total_pixels  = width1 * height1 * 3;
          // Normalizing the value of different pixels for accuracy
          // Note: Average pixels per color component
          double avg_different_pixels = diff / total_pixels;
          // There are 255 values of pixels in total
          double percentage = (avg_different_pixels / 255) * 100;
          System.out.println("ssss diff percent: " + percentage);
          return percentage;
     }
     
     private static String toString(long nanoSecs)
     {
          int minutes = (int) (nanoSecs / 60000000000.0);
          int seconds = (int) (nanoSecs / 1000000000.0) - (minutes * 60);
          int millisecs = (int) (((nanoSecs / 1000000000.0) - (seconds + minutes * 60)) * 1000);
          
          if (minutes == 0 && seconds == 0)
               return millisecs + "ms";
          else if (minutes == 0 && millisecs == 0)
               return seconds + "s";
          else if (seconds == 0 && millisecs == 0)
               return minutes + "min";
          else if (minutes == 0)
               return seconds + "s " + millisecs + "ms";
          else if (seconds == 0)
               return minutes + "min " + millisecs + "ms";
          else if (millisecs == 0)
               return minutes + "min " + seconds + "s";
          
          return minutes + "min " + seconds + "s " + millisecs + "ms";
     }
     
     private static ArrayList<byte[]> ConvertImage(BufferedImage bitmap) throws IOException
     {
          ArrayList<byte[]> listOStuff = new ArrayList<byte[]>();
          
          // Resize image to fit page //
          int oX = bitmap.getWidth();
          int oY = bitmap.getHeight();
          
          System.out.println(oX);
          
          int nX = Math.min(PAGE_WIDTH , oX);
          
          int pageCount = oY / PAGE_HEIGHT;
          
          // Spread images over multiple pages //
          for (int i = 0; i <= pageCount; i++)
          {
               Rectangle2D src = new Rectangle2D.Float(0 , i * PAGE_HEIGHT , bitmap.getWidth() , Math.min(PAGE_HEIGHT , bitmap.getHeight()
                         - (i * PAGE_HEIGHT)));
               
               BufferedImage img = bitmap.getSubimage((int) src.getX() , (int) src.getY() , (int) src.getWidth() , (int) src.getHeight());
               img = getScaledImage(img , nX , PAGE_HEIGHT);
               
               // img = (BufferedImage) img.getScaledInstance(nX, PAGE_HEIGHT,
               // Image.SCALE_SMOOTH);
               listOStuff.add(extractBytes(img));
          }
          
          return listOStuff;
     }
     
     private static byte[] extractBytes(BufferedImage bufferedImage) throws IOException
     {
          ByteArrayOutputStream baos = new ByteArrayOutputStream();
          ImageIO.write(bufferedImage , "jpg" , baos);
          byte[] bytes = baos.toByteArray();
          //
          return bytes;// //(data.getData());
     }
     
     public void uploadImages(String cacheGuid, clsParams params) throws Exception
     {
          File f = new File(ESServlet.getUploadedFilePath(params , ""));
          
          String tmpFile = clsStaticData.getContextPath() + File.separator +  Relative_path + cacheGuid + "/PNGImages/";
          // String tmpFile = Disk_Tmp_File_Path + strFileName + "/";
          File file = new File(tmpFile);
          file.mkdirs();
          File scannedImage = new File(tmpFile + f.getName().substring(0 , f.getName().lastIndexOf(".")) + ".png");
          f.renameTo(scannedImage);
          
          params.setSessionValue(CurrentESSession.getUserCode() , Relative_path + cacheGuid + "/PNGImages/");
     }
     
     public JSONObject skipScan(String cacheGuid, MultiValue<Object> itm, String pathFolder) throws Exception
     {
          File[] files = new File(pathFolder).listFiles(DMSScanGetImages.directoryFilter);
          // for (File file2 : files) {
          if (files.length > 0)
          {
               pathFolder += files[0].getName();
          }
          File SkipFolder = new File(pathFolder);
          DMSScanGetImages.deleteDir(SkipFolder);
          
          String retVal;
          
          String parentPath = pathFolder.substring(0 , pathFolder.lastIndexOf("/"));
          File dir = new File(parentPath);
          if (dir.listFiles(DMSScanGetImages.directoryFilter).length == 0)
               retVal = "emptyfolder";
          else
          {
               File nextFolder = dir.listFiles(DMSScanGetImages.directoryFilter)[0];
               retVal = nextFolder.getName();
          }
          return new JSONObject().put("d" , retVal);
     }
     
     public JSONObject scanMultiDocument(File f, String fromSeparator,String cacheGuid, String userCode, clsParams _params) throws Exception
     {
          System.out.println("========= scanMultiDocument ===== " + new Date());
          String tmpFile = Disk_Tmp_File_Path + cacheGuid + "/";
          String relativeTmpFile = Relative_path + cacheGuid + "/";
          File file = new File(tmpFile);
          file.mkdirs();
          File scannedTiff = new File(tmpFile + f.getName());
          f.renameTo(scannedTiff);
          
          FileSeekableStream ss = new FileSeekableStream(tmpFile + f.getName());
          ImageDecoder dec = ImageCodec.createImageDecoder("tiff" , ss , null);
          int count = dec.getNumPages();
          System.out.println("scanMultiDocument ===SEP=== " + count + " ============ " + new Date());
          TIFFDecodeParam param = new TIFFDecodeParam();
          param.setDecodePaletteAsShorts(true);
          ParameterBlock params = new ParameterBlock();
          params.add(ss);
          
				 
          String pathTmpFolder = tmpFile + t;
          File TmpImages = new File(pathTmpFolder);
          TmpImages.mkdirs();
          System.out.println(" befor for loop ============ " + new Date());

          GrayU8 gray = null;
          ConfigQrCode config = new ConfigQrCode();
          QrCodeDetector<GrayU8> detector = null;
          List<QrCode> detections = null;
          int countQR = 0;
          int qrExist = 0;
          String detectionQR = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, "detectionQR", "");
          
          for (int i = 0; i < count; i++)
          {
               RenderedImage page = dec.decodeAsRenderedImage(i);
               // byte[] imageBytes = ((DataBufferByte)
               // page.getData().getDataBuffer());
               // RenderedOp page = (RenderedOp) dec.decodeAsRenderedImage(i);
               // RenderedOp image11 = JAI.create("tiff", params);
               // BufferedImage img1 = ((PlanarImage) page).getAsBufferedImage();
               ColorModel cm = page.getColorModel();
               int width = page.getWidth();
               int height = page.getHeight();
               WritableRaster raster = cm.createCompatibleWritableRaster(width , height);
               boolean isAlphaPremultiplied = cm.isAlphaPremultiplied();
               Hashtable properties = new Hashtable();
               String[] keys = page.getPropertyNames();
               
               if (keys != null)
               {
                    for (int j = 0; j < keys.length; j++)
                    {
                         properties.put(keys[j] , page.getProperty(keys[j]));
                    }
               }
               System.out.println(" in for loop 1======"+i+"====== " + new Date());
               BufferedImage result = new BufferedImage(cm , raster , isAlphaPremultiplied , properties);
               page.copyData(raster);
               
               if (fromSeparator.equals("1")){
            	   System.out.println("~~~~~~~~~~~~~~~~~~before compare~~~~~~~~~~~~~~~~~~~~~" + new Date());
                   qrExist = 0;
                   gray = ConvertBufferedImage.convertFrom(result, (GrayU8)null);
       			
                   detector = FactoryFiducial.qrcode(config, GrayU8.class);
                   detector.process(gray);
                   detections = detector.getDetections();
       			
                   for (QrCode qr : detections) {
                	   if(!Strings.isNullOrEmpty(detectionQR) && qr.message.equals(detectionQR)) {
                		   //if the parameter is filled in DMS param.xml and the qr is equal to the paramter value
       						countQR++;
       						qrExist++;
                	   } else if(Strings.isNullOrEmpty(detectionQR)){
                		   //if no qr parameter entered any qr will be used as separator
                		   countQR++;
                		   qrExist++;
                	   }
                   }
                   System.out.println("~~~~~~~~~~~~~~~~~~after compare~~~~~~~~"+qrExist+"~~~~~~~~~~~~" + new Date());
       			
                   if (qrExist > 0 || i == 0){
                	   System.out.println("Separator");
                       a++;
                       GrpImages = new File(pathTmpFolder + "/" + a);
                       GrpImages.mkdir();
                   }
                   if(qrExist == 0) {
                	   File f3 = new File(GrpImages + "/" + i + ".jpg");
                	   ImageIO.write(result , "JPG" , f3);
                   }
                   System.out.println(" in sep loop match 2====" + i + "======== " + new Date());
               }else {
            	   File f3 = new File(pathTmpFolder + "/" + i + ".jpg");
            	   ImageIO.write(result , "JPG" , f3);
               }
               System.out.println(" in for loop 2======"+i+"====== " + new Date());
               
          }
          
          //scanned images appears in PNGImages
          ss.close();
          if (fromSeparator.equals("2"))
          {
//          		Separator sp = new Separator();
//          		File separatorFile = sp.getSeparatorFile();
//          		if(separatorFile != null) {
//                    separator = ImageIO.read(separatorFile);
//                    w = separator.getWidth();
//                    h = separator.getHeight();
//          		}
               // {for each image in the folder created, compare with the separator
               File PNGFiles = new File(pathTmpFolder);
               File[] fileOrdered = PNGFiles.listFiles(IMAGE_FILTER);
               files = new ArrayList<BufferedImage>();
               System.out.println(" in sep 1============ " + new Date());
               Arrays.sort(fileOrdered , new Comparator()
               {
                    public int compare(Object o1, Object o2)
                    {
                         
                         if (((File) o1).lastModified() < ((File) o2).lastModified())
                         {
                              return -1;
                         }
                         else if (((File) o1).lastModified() > ((File) o2).lastModified())
                         {
                              return +1;
                         }
                         else
                         {
                              return 0;
                         }
                    }
                    
               });
               for (File f1 : fileOrdered)
               {
                    
                    try
                    {
                    	 w=  2550; 
                    	 h= 4200;
                         img = ImageIO.read(f1);
                         imgResult = getScaledImage(img , w , h);
                         files.add(imgResult);
                    }
                    catch (final IOException e)
                    {}
               }
               System.out.println(" in sep 2============ " + new Date());
               long totalstartTime = System.nanoTime();
               
               //thread to get comparaison perc
//               SeparatorThread thread = null;
//               ArrayList<BufferedImage> filesPerThread = new ArrayList<BufferedImage>();
//               int nbFilesThread = Integer.parseInt(clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, "nbFilesThread", "8"));
//               for (int j = 0; j < files.size(); j++)
//               {
//            	   if(j%nbFilesThread == 0 && j > 0){
//            		   thread = new SeparatorThread(filesPerThread, separator, j-nbFilesThread,nbFilesThread,pathTmpFolder);
//            		   thread.setName("SeparatorThread"+j);
//            		   thread.start();
//            		   filesPerThread = new ArrayList<BufferedImage>();
//            		   filesPerThread.add(files.get(j));
//            	   }
//            	   else{
//            		   filesPerThread.add(files.get(j));
//            	   }
//            	   if(j == (files.size() -1)){
//            		   thread = new SeparatorThread(filesPerThread, separator, (j - (filesPerThread.size()) + 1) ,nbFilesThread,pathTmpFolder);
//            		   thread.setName("SeparatorThread"+j);
//            		   thread.start();
//            	   }
//               }
               
//               Set<Thread> threadList = thread.getAllStackTraces().keySet();
//               boolean threadActive = true;
//               
//               while(threadActive){
//            	   threadActive = false;
//            	   for (Thread t : threadList) {
//            		   if(t.getName().contains("SeparatorThread")){
//            			   if(t.getState().toString().equals("RUNNABLE")){
//            				   threadActive = true;
//            				   continue;
//            			   }
//            		   }
//                   }
//            	   if(threadActive){
//            		   thread.sleep(1000);
//            	   }
//               }

               String matchingStr = "";
               filesBeforeSep = new ArrayList<BufferedImage>();
               
               BufferedImage input = null;
//               GrayU8 gray = null;
//	       	   ConfigQrCode config = new ConfigQrCode();
//	       	   QrCodeDetector<GrayU8> detector = null;
//	       	   List<QrCode> detections = null;
//	       	   int countQR = 0;
//	       	   int qrExist = 0;
       		   
               for (int j = 0; j < files.size(); j++)
               {
                    double matching = 0;
//                    System.out.println(" in sep loop match 1============ " + new Date());
//                    matchingStr = SqlTool.selectOneString("DMS", " select matching from ( select  DKEY ,path, name, matching, " 
//                    		+ "ROW_NUMBER() OVER(PARTITION BY PATH, NAME ORDER BY DKEY DESC ) RN "
//                    		+ " from DMS_SEPARATOR_MATCHING where path = '"+ pathTmpFolder +"' and name='"+ j +"') tbl"
//                    		+ " where  RN = 1");
//                    matching = Double.parseDouble(matchingStr);
                    
//                    if(j == 1)
//                    	matching = 89;
                    
//                    try
//                    {
//                         long startTime = System.nanoTime();
//                         matching = 100 - imageComparator(files.get(j) , separator);
//                         System.out.println("matching images " + j + " is: " + matching + " / " + new Date());
//                         long endTime = System.nanoTime();
//                         System.out.println(String.format("%-2d: %s" , 0 , toString(endTime - startTime)));
//                    }
//                    catch (IOException e)
//                    {
//                         e.printStackTrace();
//                    }
                    System.out.println("~~~~~~~~~~~~~~~~~~before compare~~~~~~~~~~~~~~~~~~~~~" + new Date());
                    qrExist = 0;
                    input = files.get(j);
//        			input = UtilImageIO.loadImage(UtilIO.pathExample(images.get(i)));
        			gray = ConvertBufferedImage.convertFrom(input, (GrayU8)null);
        			
        			detector = FactoryFiducial.qrcode(config, GrayU8.class);
        			detector.process(gray);
        			detections = detector.getDetections();
//        			String detectionQR = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, "detectionQR", "");
        			
        			for (QrCode qr : detections) {
        				if(!Strings.isNullOrEmpty(detectionQR) && qr.message.equals(detectionQR)) 
        				{
        					//if the parameter is filled in DMS param.xml and the qr is equal to the paramter value
        					countQR++;
        					qrExist++;
        				}
        				else if(Strings.isNullOrEmpty(detectionQR)){
        					//if no qr parameter entered any qr will be used as separator
        					countQR++;
        					qrExist++;
        				}
        			}
        			System.out.println("~~~~~~~~~~~~~~~~~~after compare~~~~~~~~"+qrExist+"~~~~~~~~~~~~" + new Date());
        			
                    if (qrExist > 0)
//                	if (matching >= 88)
                    {
                         System.out.println("Separator");
                         if (!filesBeforeSep.isEmpty())
                         {
                              a++;
                              GrpImages = new File(pathTmpFolder + "/" + a);
                              GrpImages.mkdir();
                              
                              for (BufferedImage g : filesBeforeSep)
                              {
                                   r++;
                                   File f3 = new File(GrpImages + "/" + r + ".jpg");
                                   ImageIO.write(g , "JPG" , f3);
                              }
                              filesBeforeSep = new ArrayList<BufferedImage>();
                              // new DMSScanGetImages().getImages(filesBeforeSep);
                         }
                    }
                    else
                    {
                         System.out.println("less than 88");
                         // this.BuildTable(Path.GetFileName(file), file);
                         filesBeforeSep.add(files.get(j));
                    }
                    System.out.println(" in sep loop match 2====" + j + "======== " + new Date());
               } // end for
               System.out.println(" in sep  3============ " + new Date());
               if (!filesBeforeSep.isEmpty())
               {
                    a++;
                    GrpImages = new File(pathTmpFolder + "/" + a);
                    GrpImages.mkdir();
                    for (BufferedImage g : filesBeforeSep)
                    {
                         r++;
                         File f3 = new File(GrpImages + "/" + r + ".jpg");
                         ImageIO.write(g , "JPG" , f3);
                    }
               }
               System.out.println(" in sep  4============ " + new Date());
               long totalendTime = System.nanoTime();
               System.out.println(String.format("total timeee %-2d: %s" , 0 , toString(totalendTime - totalstartTime)));
               
//               SqlTool.execute("DMS", "delete from DMS_SEPARATOR_MATCHING where path = '"+ pathTmpFolder +"'");
               
          }// end separator
          System.out.println("the path tmp folder is:" + pathTmpFolder);
//          System.out.println("a is:" + a);
          return new JSONObject().put("d" , relativeTmpFile + t + "/");
     }
}
