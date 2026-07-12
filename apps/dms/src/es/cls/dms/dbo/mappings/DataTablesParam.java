package es.cls.dms.dbo.mappings;

import java.text.MessageFormat;

import es.cls.core.clsParams;

public class DataTablesParam
{
     
     public class DATATABLE_REQUEST_NAMES
     {
          
          public final static String COLUMNS              = "columns[{0}]{1}";
          
          public final static String COLUMNS_DATA         = "[data]";
          public final static String COLUMNS_NAME         = "[name]";
          public final static String COLUMNS_SEARCHABLE   = "[searchable]";
          public final static String COLUMNS_ORDERABLE    = "[orderable]";
          public final static String COLUMNS_SEARCH_REGEX = "[search][regex]";
          public final static String COLUMNS_SEARCH_VALUE = "[search][value]";
          
          public final static String ORDER                = "order[{0}]{1}";
          public final static String ORDER_COLUMN         = "[column]";
          public final static String ORDER_DIR            = "[dir]";
          
          public final static String SEARCH_VALUE         = "search[value]";
          public final static String SEARCH_REGEX         = "search[regex]";
          
          public final static String START                = "start";
          public final static String LENGTH               = "length";
          
          public final static String DRAW                 = "draw";
          
     }
     
     public class SERVER_RESOPNSE_PARAMS
     {
          
          public final static String TOTAL_RECORDS         = "iTotalRecords";
          
          public final static String TOTAL_DISPLAY_RECORDS = "iTotalDisplayRecords";
          
          public final static String ECHO                  = "sEcho";
          
          public final static String DATA                  = "aaData";
          
     }
     
     public class DATATABLE_CONSTANTS
     {
          
          public final static String EMPTY = "EMPTY_FIELD";
     }
     
     public DataTablesParam()
     {
     }
     
     public static String getColumn(clsParams param, int number, String request)
     {
          return param.getParam(MessageFormat.format(DATATABLE_REQUEST_NAMES.COLUMNS , number , request));
          
     }
     
     public static String getOrderColumnData(clsParams param, int number) throws Exception
     {
          String index = param.getParam(MessageFormat.format(DATATABLE_REQUEST_NAMES.ORDER , number , DATATABLE_REQUEST_NAMES.ORDER_COLUMN));
          return getColumn(param , tryParseInt(index) , DATATABLE_REQUEST_NAMES.COLUMNS_DATA);
     }
     
     public static String getOrderColumn(clsParams param, int number)
     {
          return param.getParam(MessageFormat.format(DATATABLE_REQUEST_NAMES.ORDER , number , DATATABLE_REQUEST_NAMES.ORDER_COLUMN));
          
     }
     
     public static String getOrderDir(clsParams param, int number)
     {
          return param.getParam(MessageFormat.format(DATATABLE_REQUEST_NAMES.ORDER , number , DATATABLE_REQUEST_NAMES.ORDER_DIR));
          
     }
     
     public static String getSearchRegex(clsParams param)
     {
          return param.getParam(DATATABLE_REQUEST_NAMES.SEARCH_REGEX);
          
     }
     
     public static String getSearchValue(clsParams param)
     {
          return param.getParam(DATATABLE_REQUEST_NAMES.SEARCH_VALUE);
          
     }
     
     public static String getStart(clsParams param)
     {
          return param.getParam(DATATABLE_REQUEST_NAMES.START);
          
     }
     
     public static String getLength(clsParams param)
     {
          return param.getParam(DATATABLE_REQUEST_NAMES.LENGTH);
          
     }
     
     public static String getDraw(clsParams param)
     {
          return param.getParam(DATATABLE_REQUEST_NAMES.DRAW);
          
     }
     
     public static int tryParseInt(String value)
     {
          try
          {
               
               return Integer.valueOf(value);
          }
          catch (Exception e)
          {
               return 0;
          }
          
     }
}
