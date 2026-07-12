/**
 * 
 */
package es.cls.dms.baseclass;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.apache.commons.lang.StringUtils;

import es.cls.core.db.TableDesc;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.dbo.DmsContentTypeObject;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocRecord;

/**
 * @author ara
 *
 */
public class ManagerUtils {

    /**
    * @param dbName
    * @param tableName
    * @param recordKey
    * @param categoryFilter
    * @return
    * @throws Exception
    */
   public static String getFirstDocURI(String dbName, String tableName, String recordKey, String categoryFilter) throws Exception
    {
         
         ESDocRecord record = new ESDocRecord(dbName , tableName , recordKey);
         ESDoc[] docs = ESDoc.fromRecord(record , categoryFilter);
         
         String uri = StringUtils.EMPTY;
         if (docs.length > 0)
         {
              uri = docs[0].getLatestRevision().getFileName(ESDoc.FILENAMETYPE_GETDOCS);
         }
         return uri;
    }     
   
   public static String getTableNameFromContentTypeId(String contentTypeId, String nodeId) throws Exception
   {

        
        DmsContentTypeObject dmsContentType = new DmsContentTypeObject(contentTypeId);
        ConcurrentHashMap<String, TableDesc> dmsTables = DmsStaticData.getInstance().getDmsTablesMap();
        TableDesc tableDesc = dmsTables.get(dmsContentType.getTableId());
        
        return tableDesc.getDBTable();
   }
   
   public static File zip(List<File> files, String filename)
   {
        File zipfile = new File(filename);
        // Create a buffer for reading the files
        byte[] buf = new byte[1024];
        try
        {
             // create the ZIP file
             ZipOutputStream out = new ZipOutputStream(new FileOutputStream(zipfile));
             // compress the files
             for (int i = 0; i < files.size(); i++)
             {
                  System.out.println("--i : " + i);
                  FileInputStream in = new FileInputStream(files.get(i).getCanonicalFile());
                  // add ZIP entry to output stream
                  out.putNextEntry(new ZipEntry(files.get(i).getName()));
                  // transfer bytes from the file to the ZIP file
                  int len;
                  while ((len = in.read(buf)) > 0)
                  {
                       out.write(buf , 0 , len);
                  }
                  // complete the entry
                  out.closeEntry();
                  in.close();
             }
             // complete the ZIP file
             out.close();
             return zipfile;
        }
        catch (IOException ex)
        {
             System.err.println(ex.getMessage());
        }
        return null;
   }
   
   public static File zipFolder(final Path sourceFolderPath, Path zipPath) throws Exception {
       final ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipPath.toFile()));
       Files.walkFileTree(sourceFolderPath, new SimpleFileVisitor<Path>() {
           public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
               zos.putNextEntry(new ZipEntry(sourceFolderPath.relativize(file).toString()));
               Files.copy(file, zos);
               zos.closeEntry();
               return FileVisitResult.CONTINUE;
           }
       });
       zos.close();
       return zipPath.toFile();
   }
}
