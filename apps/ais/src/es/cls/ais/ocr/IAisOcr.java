
package es.cls.ais.ocr;


public interface IAisOcr {
	
	public final static java.lang.String IAisOcr_csRevision = "$Revision: 1.1 $";
	public final static java.lang.String IAisOcr_csDate     = "$Date: 2017/06/21 08:12:11 $";

	public static int MAX_LNG_ENGLISH 			= 1;
	public static int MAX_LNG_GERMAN 			= 2;
	public static int MAX_LNG_FRENCH 			= 3;
	public static int MAX_LNG_SPANISH 			= 4;
	public static int MAX_LNG_ITALIAN 			= 5;
	public static int MAX_LNG_DUTCH 			= 6;
	public static int MAX_LNG_RUSSE 			= 7;
	public static int MAX_LNG_TURC 				= 8;
	public static int MAX_LNG_DIGITS 			= 9;
	public static int MAX_LNG_FRENCHENGLISH 	= 10;
	public static int MAX_LNG_EUROPE 			= 11;
	public static int MAX_LNG_WORLD1 			= 12;
	public static int MAX_LNG_GERMANNEW 		= 13;
	public static int MAX_LNG_GERMANOLDNEW 		= 14;
	public static int MAX_LNG_GREEK 			= 15;
	public static int MAX_LNG_FRENCHGREEK 		= 16;
	public static int MAX_LNG_CUSTOM 			= 99;
	
	public String aisDoOCR(String filePath);
	public String aisDoOCRtoPdf(String filePath);
	
	public void setTrace(boolean traceMode);
	public boolean getTrace();
}