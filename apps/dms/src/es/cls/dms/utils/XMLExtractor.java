package es.cls.dms.utils;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;

import org.jdom.Document;
import org.jdom.Element;
import org.jdom.input.SAXBuilder;
import org.jdom.output.XMLOutputter;

public class XMLExtractor
{
     
     public static void main(String[] args)
     {
          SAXBuilder builder = new SAXBuilder();
          
          XMLOutputter xmOut = new XMLOutputter();
          File folder = new File("C:\\Users\\ajd\\Desktop\\ExportedTables\\conf");
          File outFile = new File("C:\\Users\\ajd\\Desktop\\ExportedTables\\conf\\testFile.txt");
          FileOutputStream outStream = null;
          try
          {
               outStream = new FileOutputStream(outFile , true);
          }
          catch (FileNotFoundException e1)
          {
               e1.printStackTrace();
          }
          File[] listOfFiles = folder.listFiles();
          
          for (File file : listOfFiles)
          {
               if (file.isFile() && file.getName().endsWith(".xml"))
               {
                    
                    Document document;
                    try
                    {
                         document = (Document) builder.build(file);
                         
                         Element rootNode = document.getRootElement();
                         
                         Element table = (Element) rootNode.getChildren("TABLEDESC").get(0);
                         System.out.println(table.getChild("DBTABLE").getText());
                         xmOut.output(rootNode.getChildren("TABLEDESC") , outStream);
                         
                    }
                    catch (Exception e)
                    {
                         System.out.println(e.getMessage());
                    }
                    
               }
          }
     }
}
