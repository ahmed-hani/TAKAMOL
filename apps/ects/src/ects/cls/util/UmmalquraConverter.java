package ects.cls.util;

import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.github.msarhan.ummalqura.calendar.UmmalquraCalendar;

public class UmmalquraConverter {
	
	public static void main(String[] args) {
		
		System.out.println(convertFromHG("1439/06/15"));
		
	}
	
	
	public static Date convertFromHG(String hDate){
		if(hDate == null || hDate.equals("")){
			return null;
		}
		String [] dateParts = hDate.split("-");
		Calendar uCal = new UmmalquraCalendar(Integer.parseInt(dateParts[0]), Integer.parseInt(dateParts[1]) - 1 , Integer.parseInt(dateParts[2]));
		GregorianCalendar gCal = new GregorianCalendar();
		gCal.setTime(uCal.getTime());

		gCal.get(Calendar.YEAR);         // 2012
		gCal.get(Calendar.MONTH);        // 1
		gCal.get(Calendar.DAY_OF_MONTH); // 7
		
		return gCal.getTime();
		
	}
	
	public static String convertFromGH(Date gDate){
		if(gDate == null){
			return "";
		}
		GregorianCalendar gCal = new GregorianCalendar();
		gCal.setTime(gDate);
		Calendar uCal = new UmmalquraCalendar();
		uCal.setTime(gCal.getTime());

		uCal.get(Calendar.YEAR);         // 1433
		uCal.get(Calendar.MONTH);        // 2
		uCal.get(Calendar.DAY_OF_MONTH); // 20

		SimpleDateFormat dateFormat = new SimpleDateFormat("", Locale.ENGLISH);
		dateFormat.setCalendar(uCal);

		dateFormat.applyPattern("y/MM/dd");
		return dateFormat.format(uCal.getTime());
		
	}
	
	public static Date getFisrtOfTheMonth(String hDate){
		
		String [] dateParts = hDate.split("/");
		Calendar uCal = new UmmalquraCalendar(Integer.parseInt(dateParts[0]), Integer.parseInt(dateParts[1]) - 1 , 1);
		GregorianCalendar gCal = new GregorianCalendar();
		gCal.setTime(uCal.getTime());

		gCal.get(Calendar.YEAR);         // 2012
		gCal.get(Calendar.MONTH);        // 1
		gCal.get(Calendar.DAY_OF_MONTH); // 7
		
		return gCal.getTime();
		
	}
	
    public static Date getEndOfTheMonth(String hDate){
    	
    	String [] dateParts = hDate.split("/");
		Calendar uCal = new UmmalquraCalendar(Integer.parseInt(dateParts[0]), Integer.parseInt(dateParts[1]) - 1 , UmmalquraCalendar.lengthOfMonth(Integer.parseInt(dateParts[0]), Integer.parseInt(dateParts[1]) - 1));
		GregorianCalendar gCal = new GregorianCalendar();
		gCal.setTime(uCal.getTime());

		gCal.get(Calendar.YEAR);         // 2012
		gCal.get(Calendar.MONTH);        // 1
		gCal.get(Calendar.DAY_OF_MONTH); // 7
		
		return gCal.getTime();
		
	}
    
    public static String getMonthName(String hDate){
    	String [] dateParts = hDate.split("/");
    	Calendar uCal = new UmmalquraCalendar(Integer.parseInt(dateParts[0]), Integer.parseInt(dateParts[1]) - 1 , Integer.parseInt(dateParts[2]));
    	return uCal.getDisplayName(Calendar.MONTH, Calendar.LONG, new Locale("ar"));
    }
    
    public static long getCurrentHYear(){
    	GregorianCalendar gCal = new GregorianCalendar();
		gCal.setTime(new Date());
		Calendar uCal = new UmmalquraCalendar();
		uCal.setTime(gCal.getTime());

		return uCal.get(Calendar.YEAR);         // 1433
    }
    
    public static String convertFromGHWithTime(Date gDate){
		if(gDate == null){
			return "";
		}
		GregorianCalendar gCal = new GregorianCalendar();
		gCal.setTime(gDate);
		Calendar uCal = new UmmalquraCalendar();
		uCal.setTime(gCal.getTime());

		uCal.get(Calendar.YEAR);         // 1433
		uCal.get(Calendar.MONTH);        // 2
		uCal.get(Calendar.DAY_OF_MONTH); // 20

		SimpleDateFormat dateFormat = new SimpleDateFormat("", Locale.ENGLISH);
		dateFormat.setCalendar(uCal);

		dateFormat.applyPattern("y/MM/dd hh:mm:ss");
		return dateFormat.format(uCal.getTime());
		
	}
    
    public static String convertFromGHWithTimeFormate(Date gDate){
		if(gDate == null){
			return "";
		}
		GregorianCalendar gCal = new GregorianCalendar();
		gCal.setTime(gDate);
//		Calendar uCal = new UmmalquraCalendar();
//		uCal.setTime(gCal.getTime());

//		uCal.get(Calendar.YEAR);         // 1433
//		uCal.get(Calendar.MONTH);        // 2
//		uCal.get(Calendar.DAY_OF_MONTH); // 20

		SimpleDateFormat dateFormat = new SimpleDateFormat("", Locale.ENGLISH);
		dateFormat.setCalendar(gCal);

		dateFormat.applyPattern("yyyy_MM_dd_HH_mm_ss");
		return dateFormat.format(gCal.getTime());
		
	}
    
    public static String convertFromGHWithTime2(Date gDate){
		if(gDate == null){
			return "";
		}
		GregorianCalendar gCal = new GregorianCalendar();
		gCal.setTime(gDate);
		Calendar uCal = new UmmalquraCalendar();
		uCal.setTime(gCal.getTime());

		uCal.get(Calendar.YEAR);         // 1433
		uCal.get(Calendar.MONTH);        // 2
		uCal.get(Calendar.DAY_OF_MONTH); // 20

		SimpleDateFormat dateFormat = new SimpleDateFormat("", Locale.ENGLISH);
		dateFormat.setCalendar(uCal);

		dateFormat.applyPattern("hh:mm:ss y/MM/dd");
		return dateFormat.format(uCal.getTime());
		
	}
    
	public static String incrementBy(String hDate  , int day , int year){
		if(hDate == null || hDate.equals("")){
			return "";
		}
		String [] dateParts = hDate.split("/");
//		// System.out.println(dateParts[0] + dateParts[1] + dateParts[2]);
		Calendar uCal = new UmmalquraCalendar(Integer.parseInt(dateParts[0]), Integer.parseInt(dateParts[1]) - 1 , Integer.parseInt(dateParts[2]));
		uCal.add(Calendar.DATE, day);
		//uCal.add(Calendar.YEAR, year);
		
		
		SimpleDateFormat dateFormat = new SimpleDateFormat("", Locale.ENGLISH);
		dateFormat.setCalendar(uCal);
		dateFormat.applyPattern("y/MM/dd");
//		// System.out.println(dateFormat.format(uCal.getTime()));

		String [] newDateParts =  dateFormat.format(uCal.getTime()).split("/");
		Calendar uCalNew = new UmmalquraCalendar(Integer.parseInt(newDateParts[0]) + year, Integer.parseInt(newDateParts[1]) - 1 , Integer.parseInt(newDateParts[2]));
		SimpleDateFormat dateFormatNew = new SimpleDateFormat("", Locale.ENGLISH);
		dateFormatNew.setCalendar(uCalNew);

		dateFormatNew.applyPattern("y/MM/dd");
		return dateFormatNew.format(uCalNew.getTime());

		
	}
	
	public static String decrementBy(String hDate  , int day , int year){
		if(hDate == null || hDate.equals("")){
			return "";
		}
		String [] dateParts = hDate.split("/");
		Calendar uCal = new UmmalquraCalendar(Integer.parseInt(dateParts[0]), Integer.parseInt(dateParts[1]) - 1 , Integer.parseInt(dateParts[2]));
		uCal.add(Calendar.DATE, -day);
		//uCal.add(Calendar.YEAR, year);
		
		
		SimpleDateFormat dateFormat = new SimpleDateFormat("", Locale.ENGLISH);
		dateFormat.setCalendar(uCal);

		dateFormat.applyPattern("y/MM/dd");
		String [] newDateParts =  dateFormat.format(uCal.getTime()).split("/");
		Calendar uCalNew = new UmmalquraCalendar(Integer.parseInt(newDateParts[0]) + year, Integer.parseInt(newDateParts[1]) - 1 , Integer.parseInt(newDateParts[2]));
		SimpleDateFormat dateFormatNew = new SimpleDateFormat("", Locale.ENGLISH);
		dateFormatNew.setCalendar(uCalNew);

		dateFormatNew.applyPattern("y/MM/dd");
		return dateFormatNew.format(uCalNew.getTime());
		
	}
	
	public static Date reverseConvertFromHG(String hDate){
		if(hDate == null || hDate.equals("")){
			return null;
		}
//	    // System.out.println(hDate);
		String [] dateParts = hDate.split("-");
		Calendar uCal = new UmmalquraCalendar(Integer.parseInt(dateParts[2]), Integer.parseInt(dateParts[1]) - 1 , Integer.parseInt(dateParts[0]));
		GregorianCalendar gCal = new GregorianCalendar();
		gCal.setTime(uCal.getTime());

		gCal.get(Calendar.YEAR);         // 2012
		gCal.get(Calendar.MONTH);        // 1
		gCal.get(Calendar.DAY_OF_MONTH); // 7
		
		return gCal.getTime();
		
	}

	
	public static Date convertLastFromHG(String hDate){
		if(hDate == null || hDate.equals("")){
			return new Date();
		}
		String [] dateParts = hDate.split("/");
		Calendar uCal = new UmmalquraCalendar(Integer.parseInt(dateParts[0]), Integer.parseInt(dateParts[1]) - 1 , Integer.parseInt(dateParts[2]));
		GregorianCalendar gCal = new GregorianCalendar();
		gCal.setTime(uCal.getTime());

		gCal.get(Calendar.YEAR);         // 2012
		gCal.get(Calendar.MONTH);        // 1
		gCal.get(Calendar.DAY_OF_MONTH); // 7
		Date date = gCal.getTime();
		date.setHours(23);
		date.setMinutes(59);
		date.setSeconds(59);
		return date;
		
	}
	
	private static String refactorLandNo(String landNo){
		String parts[] = landNo.split("\\|");
        List<String> list = Arrays.asList(parts);
//        // System.out.println(list);
        Collections.reverse(list);
//        // System.out.println(list.toString().replaceAll(", ", "|"));
        return list.toString().replaceAll(", ", "|");
	}
	
	
	public static String incrementByMonth(String hDate  , int month){
		if(hDate == null || hDate.equals("")){
			return "";
		}
		String [] dateParts = hDate.split("/");
		long years = 0;
		long remainMonth = 0;
		if(month  > 11){
		  years = month / 12;
		  remainMonth = month % 12;
		}else{
			remainMonth = month;
		}
//		// System.out.println(years);
//		// System.out.println(remainMonth);
		
		long newMonth =  Long.parseLong(dateParts[1]) + remainMonth ;
		if(newMonth > 12){
			newMonth = newMonth - 12 ;
			years+=1;
		}
		
		String newDate = (Long.parseLong(dateParts[0])+years) + "/"+newMonth + "/"+dateParts[2];
		 System.out.println(newDate);

		
		return newDate;
	}
	
	
	public static String getDayInArabic(String date){
		try {
			
			Locale ar = new Locale("ar");
			String [] dateParts = date.split("/");
			Calendar cal = new UmmalquraCalendar(Integer.parseInt(dateParts[0]), Integer.parseInt(dateParts[1]) - 1 , Integer.parseInt(dateParts[2]));
			return cal.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.LONG, ar); 
		} catch (Exception e) {
			e.printStackTrace();
			return "";
		}
	} 
	
	
	private static double getTotalVacation(String start , String end , double yearVacation){
    	String [] dateParts = start.split("/");
		Calendar uCal = new UmmalquraCalendar(Integer.parseInt(dateParts[0]), Integer.parseInt(dateParts[1]) - 1 , Integer.parseInt(dateParts[2]));
		
		String [] dateParts1 = end.split("/");
		Calendar uCal1 = new UmmalquraCalendar(Integer.parseInt(dateParts1[0]), Integer.parseInt(dateParts1[1]) - 1 , Integer.parseInt(dateParts1[2]));
		
		long diff = Math.abs(uCal1.getTime().getTime() - uCal.getTime().getTime());
		long diffDays = diff / (24 * 60 * 60 * 1000);
		return diffDays * ((double)(yearVacation / 354d));
    }
    
    public static long calcTotalOldVacation(String start){
    	
    	
    	double total = 0;
    	
    	String [] startDateParts = start.split("/");
		Calendar uCal = new UmmalquraCalendar(Integer.parseInt(startDateParts[0]), Integer.parseInt(startDateParts[1]) - 1 , Integer.parseInt(startDateParts[2]));
    	if(uCal.getTime().getTime() > UmmalquraConverter.convertFromHG("1437/12/30").getTime()){
    		return 0;
    	}
		
		String [] oneDateParts = "1426/05/15".split("/");
		Calendar oneCal = new UmmalquraCalendar(Integer.parseInt(oneDateParts[0]), Integer.parseInt(oneDateParts[1]) - 1 , Integer.parseInt(oneDateParts[2]));
		
		String [] twoDateParts = "1429/03/14".split("/");
		Calendar twoCal = new UmmalquraCalendar(Integer.parseInt(twoDateParts[0]), Integer.parseInt(twoDateParts[1]) - 1 , Integer.parseInt(twoDateParts[2]));
		
		String [] threeDateParts = "1429/03/14".split("/");
		Calendar threeCal = new UmmalquraCalendar(Integer.parseInt(threeDateParts[0]), Integer.parseInt(threeDateParts[1]) - 1 , Integer.parseInt(threeDateParts[2]));
		
		
    	if(uCal.before(oneCal)){
    	    total += getTotalVacation(start, "1426/05/15", 30);
    	    total += getTotalVacation("1426/05/15", "1429/03/14", 35);
    	    total += getTotalVacation("1429/03/14", "1437/12/30", 36);
    	}
    	
    	if(uCal.after(oneCal) && uCal.before(twoCal)){
    	    total += getTotalVacation(start, "1429/03/14", 35);
    	    total += getTotalVacation("1429/03/14", "1437/12/30", 36);
    	}
    	
    	if(uCal.after(threeCal)){
    	    total += getTotalVacation(start, "1437/12/30", 36);
    	}
    	
    	
    	return (long) Math.round(total);
    }
    
    public static String getArabicMonth(String hdate){
       try {
			
			Locale ar = new Locale("ar");
			String [] dateParts = hdate.split("/");
			Calendar cal = new UmmalquraCalendar(Integer.parseInt(dateParts[0]), Integer.parseInt(dateParts[1]) - 1 , Integer.parseInt(dateParts[2]));
			return cal.getDisplayName(Calendar.MONTH, Calendar.LONG, ar); 
		} catch (Exception e) {
			e.printStackTrace();
			return "";
		}
    }
    
    public static String getArabicYear(String hdate){
        try {
 			
 			String [] dateParts = hdate.split("/");
 			return dateParts[0];
 		} catch (Exception e) {
 			e.printStackTrace();
 			return "";
 		}
     }
    
    
    public static Map<String,Integer> getArabicMonths(){
    	
    	Calendar cal = new UmmalquraCalendar();
    	Map<String,Integer> months = cal.getDisplayNames(Calendar.MONTH, Calendar.LONG, new Locale("ar"));

        List<Map.Entry<String, Integer>> list =
                new LinkedList<Map.Entry<String, Integer>>(months.entrySet());
        
        Collections.sort(list, new Comparator<Map.Entry<String, Integer>>() {
            public int compare(Map.Entry<String, Integer> o1,
                               Map.Entry<String, Integer> o2) {
                return (o1.getValue()).compareTo(o2.getValue());
            }
        });

        Map<String, Integer> sortedMap = new LinkedHashMap<String, Integer>();
        for (Map.Entry<String, Integer> entry : list) {
            sortedMap.put(entry.getKey(), entry.getValue());
        }

        return sortedMap;
    }
    
    public static Map<String,Integer> getEnglishMonths(){
    	Map<String, Integer> sortedMap = new LinkedHashMap<String, Integer>();
    	
    	sortedMap.put("ظٹظ†ط§ظٹط±", 1);
    	sortedMap.put("ظپط¨ط±ط§ظٹط±", 2);
    	sortedMap.put("ظ…ط§ط±ط³", 3);
    	sortedMap.put("ط£ط¨ط±ظٹظ„", 4);
    	sortedMap.put("ظ…ط§ظٹظˆ", 5);
    	sortedMap.put("ظٹظˆظ†ظٹط©", 6);
    	sortedMap.put("ظٹظˆظ„ظٹظˆ", 7);
    	sortedMap.put("ط£ط؛ط³ط·ط³", 8);
    	sortedMap.put("ط³ط¨طھظ…ط¨ط±", 9);
    	sortedMap.put("ط£ظƒطھظˆط¨ط±", 10);
    	sortedMap.put("ظ†ظˆظپظ…ط¨ط±", 11);
    	sortedMap.put("ط¯ظٹط³ظ…ط¨ط±", 12);
    	
    	return sortedMap;
    }

	public static String getDayOfWeek(int dayNo) {

		switch (dayNo) {
		case 1:
			return "ط§ظ„ط£ط­ط¯";
		case 2:
			return "ط§ظ„ط¥ط«ظ†ظٹظ†";
		case 31:
			return "ط§ظ„ط«ظ„ط§ط«ط§ط،";
		case 4:
			return "ط§ظ„ط£ط±ط¨ط¹ط§ط،";
		case 5:
			return "ط§ظ„ط®ظ…ظٹط³";
		case 6:
			return "ط§ظ„ط¬ظ…ط¹ط©";
		case 7:
			return "ط§ظ„ط³ط¨طھ";
		default:
			return "";
		}
	}
    
    public static String getEnglishMonthsByValue(int value){
    	
    	for (Map.Entry<String, Integer> entry : getEnglishMonths().entrySet()) {
            if(entry.getValue() == value ){
            	return entry.getKey();
            }
        }
    	
    	return "";
    }
    
    
    public static String getEndOfMonth(int year , int month){
    	int length = UmmalquraCalendar.lengthOfMonth(year, month - 1);
//    	// System.out.println(UmmalquraCalendar.lengthOfMonth(1438, UmmalquraCalendar.JUMADA_AWWAL));
    	return year+"/"+month+"/"+length;
    }
    
    
    public static Date getEndOfEnglishMonth(Date date){
    	try {

    		Calendar c = Calendar.getInstance();
    		c.setTime(date);
    		c.set(Calendar.DAY_OF_MONTH, c.getActualMaximum(Calendar.DAY_OF_MONTH));
    		return c.getTime();
    		
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
    }
    
    
    public static int getLengthMonth(Date date){
    	try {

    		Calendar c = Calendar.getInstance();
    		c.setTime(date);
    		int maxDay = c.getActualMaximum(Calendar.DAY_OF_MONTH);
    		return maxDay;
    		
		} catch (Exception e) {
			e.printStackTrace();
			return 0;
		}
    }
    
    
    public static String getEnglishMonthStringFormate(Date date){
    	try {

    		DateFormat df = new SimpleDateFormat("yyyy/MM/dd");

    		String reportDate = df.format(date);
    		return reportDate;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
    }
    
    
    public static Date getPreviousEnglishMonth(Date date){
    	try {

    		Calendar c = Calendar.getInstance();
    		c.setTime(date);
    		c.add(Calendar.MONTH, -1);
    		
    		Calendar cn = Calendar.getInstance();
    		cn.set(Calendar.DAY_OF_MONTH, 1);
    		cn.set(Calendar.MONTH, c.get(Calendar.MONTH));
    		cn.set(Calendar.YEAR, c.get(Calendar.YEAR));
    		
    		return cn.getTime();
    		
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
    }
    
    
    public static Date getEnglishDate(String date){
    	try {
			
    		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd");
    		Date convertedDate = dateFormat.parse(date);
    		Calendar c = Calendar.getInstance();
    		c.setTime(convertedDate);
    		return c.getTime();
    		
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
    }
    
    private static String currencyFormat(double amount) {
		DecimalFormat dFormat = new DecimalFormat("###.##");
		return dFormat.format(amount);
	}
    
    private  static String fromEnToArNumbers(String str, boolean isDate) {
		if(str == null || str == "null" || str.isEmpty()){
			return " ";
		}
		/*char[] arabicChars = { '٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩' };*/
		char[] arabicChars = {};
		StringBuilder builder = new StringBuilder();
		for (int i = 0; i < str.length(); i++) {
			if (Character.isDigit(str.charAt(i))) {
				builder.append(arabicChars[(int) (str.charAt(i)) - 48]);
			} else {
				builder.append(str.charAt(i));
			}
		}
		// System.out.println("Number in English : "+str);
		// System.out.println("Number In Arabic : "+builder.toString() );
		if (isDate) {
			String date[] = builder.toString().split("/");
			return date[2] + "/" + date[1] + "/" + date[0] + " ع¾ ";
		}
		return builder.toString();
	}
    
    
    public static long getArabicMonthNo(Date d){
    	try {
			
    		String aDate  = convertFromGH(d);
    		return Long.parseLong(aDate.split("/")[1]);
		} catch (Exception e) {
			e.printStackTrace();
			return 0;
		}
    }
    
    
    public static long getArabicYearNo(Date d){
    	try {
			
    		String aDate  = convertFromGH(d);
    		return Long.parseLong(aDate.split("/")[0]);
		} catch (Exception e) {
			e.printStackTrace();
			return 0;
		}
    }
    
    public static boolean newRenewDateIsValid(String newDate){
    	if(convertFromHG(incrementByMonth(convertFromGH(new Date()), 4)).getTime() < convertFromHG(newDate).getTime()){
			return true;
		}else{
			return false;
		}
    }

    
    
}
