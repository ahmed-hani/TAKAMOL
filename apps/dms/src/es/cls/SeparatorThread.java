package es.cls;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Date;
import es.cls.core.tools.SqlTool;

public class SeparatorThread extends Thread  {
	private ArrayList<BufferedImage> files = null;
	private BufferedImage separator = null;
	private int a = 0;
	private int fileIndex = 0;
	private String pathTmpFolder = "";
	
	public void run()
    {
		System.out.println("run 1   ==== "+ a + " / "+ new Date());
		DMSScanGetImages sc = new DMSScanGetImages();
		double matching = 0;
		int value = 0;
        for (int j = 0; j < files.size(); j++)
        {
        	try
        	{
        		matching = 100 - sc.imageComparator(files.get(j) , separator);
        		value = a++;
        		SqlTool.execute("DMS","insert into DMS_SEPARATOR_MATCHING (PATH, NAME, MATCHING) values('" + this.pathTmpFolder + "','" + value + "','" + matching + "')");
        	}
        	catch (Exception e)
        	{
        		e.printStackTrace();
        	}
        }
        System.out.println("run 2  ==== "+ a + " / "+ new Date());
    }
	
	public SeparatorThread(ArrayList<BufferedImage> files, BufferedImage separator, int a, int fileIndex,String pathTmpFolder){
		this.files = files;
		this.separator = separator;
		this.a = a;
		this.fileIndex = fileIndex;
		this.pathTmpFolder = pathTmpFolder;
	}
}