package es.cls.core.control.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Map;

import org.apache.commons.lang.text.StrSubstitutor;

import com.github.msarhan.ummalqura.calendar.UmmalquraCalendar;

import es.cls.control.ControlGeneric;
import es.cls.core.HashtableParams;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.session.CurrentESSession;
import es.cls.core.template.Template;

public class ControlID extends ControlGeneric {

    public static final String NAME = "reference";

    private TableDesc          tdesc;

    public ControlID(String params) {
        super(NAME, params);
    }

    public TableDesc getTdesc() {
        return tdesc;
    }

    public void setTdesc(TableDesc tdesc) {
        this.tdesc = tdesc;
    }

    /**
     * replaces all ES and ${ctr.xxx} variables with static data
     * @param strParams
     * @return string
     * @throws Exception
     */
    public String fillControlIdVariables(String strParams, Hashtable<String, Object> htModified) throws Exception {
        DBUtil dbSys = null;
        String ret = null;
        try {
            dbSys = new DBUtil();
            dbSys.setAutoCommit(false);
            ret = fillControlIdVariables(strParams, dbSys, htModified);
            dbSys.commit();
        }
        catch (Exception e) {
            if (dbSys != null) {
                dbSys.rollback();
            }
            throw e;
        }
        finally {
            DBUtil.close(dbSys);
        }
        return ret;
    }
    
    
    public String fillControlIdReference(String counterFormat, String refNumberFormat, Hashtable<String, Object> htModified)
    	    throws Exception
    	  {
    	    DBUtil dbSys = null;
    	    String ret = null;
    	    try
    	    {
    	      dbSys = new DBUtil();
    	      dbSys.setAutoCommit(false);
    	      ret = fillControlIdVariablesReference(counterFormat, refNumberFormat, dbSys, htModified);
    	      dbSys.commit();
    	    }
    	    catch (Exception e)
    	    {
    	      if (dbSys != null) {
    	        dbSys.rollback();
    	      }
    	      throw e;
    	    }
    	    finally
    	    {
    	    	dbSys.commit();
    	    	dbSys.setAutoCommit(true);
    	      DBUtil.close(dbSys);
    	    }
    	    return ret;
    	  }

    /**
     * replaces all ES and ${ctr.xxx} variables with static data
     * @param strParams
     * @param dbSys
     * @return string
     * @throws Exception
     */
    public String fillControlIdVariables(String strParams, DBUtil dbSys, Hashtable<String, Object> htModified) throws Exception {
        HashtableParams htparams = new HashtableParams(htModified);
        Template tmpl = new Template(htparams);
     

        // Replace ${ctr.xxx} variables with static data
        boolean found = true;
        int intStart = 0;
        
     
		while (found) {
			int p1 = strParams.indexOf("${dt.", intStart);
			int p2 = strParams.indexOf("}", p1);
			if ((p1 > -1) && (p2 > p1)) {
				String strArg = strParams.substring(p1 + 5, p2);
				String strValue = ESATools.todayDate(strArg);
				if (!strValue.equals("")) {
					strParams = strParams.substring(0, p1) + strValue
							+ strParams.substring(p2 + 1);
				}
				intStart = p1 + 2;
			} else {
				found = false;
			}
		}
		   strParams = tmpl.fillESVariables(strParams);
		found = true;
		intStart = 0;

		while (found) {
			int p1 = strParams.indexOf("${ctr.", intStart);
			int p2 = strParams.indexOf("}", p1);
			if ((p1 > -1) && (p2 > p1)) {
				String strArg = strParams.substring(p1 + 6, p2);

				String strValue = getCtrElement(strArg, dbSys);
				if (!strValue.equals("")) {
					strParams = strParams.substring(0, p1) + strValue
							+ strParams.substring(p2 + 1);
				}
				intStart = p1 + 2;
			} else {
				found = false;
			}
		}
		return strParams;
    }
    
    
    public String fillControlIdVariablesReference(String counterFormat, String refNumberFormat, DBUtil dbSys, Hashtable<String, Object> htModified)
    	    throws Exception
    	  {
    	    HashtableParams htparams = new HashtableParams(htModified);
    	    Template tmpl = new Template(htparams);
	    	 String branchId= CurrentESSession.getAttributeString("branch_id", "");
	    	 String ctsDepartmentNumber= CurrentESSession.getAttributeString("ctsDepartmentNumber", "");
    	    String[] keyArgs = counterFormat.split("/");
    	    StringBuilder counterKey = new StringBuilder();
	        UmmalquraCalendar cal = new UmmalquraCalendar();
    	    for (int i = 0; i < keyArgs.length; i++)
    	    {
    	      if (counterKey.length() > 0) {
    	        counterKey.append("/");
    	      }
    	      if (keyArgs[i].contains("$"))
    	      {
    	        String keyArg = keyArgs[i].substring(2, keyArgs[i].length() - 1);
    	        if (keyArg.equalsIgnoreCase("date"))
    	        {
    	          String gregDate = ESATools.todayDate("yyyy");
    	          
    	          counterKey.append(gregDate);
    	        }
    	        else if (keyArg.equalsIgnoreCase("dateH"))
    	        {
    	          counterKey.append(Integer.valueOf(cal.get(1)));
    	        }
    	        else if (keyArg.equalsIgnoreCase("dateHijri"))
    	        {
    	          counterKey.append(Integer.valueOf(cal.get(1)).toString().substring(2));
    	        }
    	        else if (keyArg.equalsIgnoreCase("branchid"))
   	           {
    	        counterKey.append(branchId);
    	        }
    	        else
   	           {
    	          counterKey.append(htModified.get(keyArg.toUpperCase()));
    	        }
    	      }
    	      else
    	      {
    	        counterKey.append(keyArgs[i]);
    	      }
    	    }
    	    String counter = getCtrElement(counterKey.toString(), dbSys,true);
    	    
    	    Map<String, Object> refNumberPlaceHolders = new HashMap();
    	    refNumberPlaceHolders.put("ctr", counter);
	    	//refNumberPlaceHolders.put("ctr", String.format("%08d", Integer.parseInt(counter)));

    	    String[] refNumberArgs = refNumberFormat.split("/");
    	    for (int i = 0; i < refNumberArgs.length - 1; i++) {
    	      if (refNumberArgs[i].contains("$"))
    	      {
    	        String keyArg = refNumberArgs[i].substring(2, refNumberArgs[i].length() - 1);
    	        if (keyArg.equalsIgnoreCase("date"))
    	        {
    	          String gregDate = ESATools.todayDate("yyyy");
    	          refNumberPlaceHolders.put(keyArg, gregDate);
    	        }
    	        else if (keyArg.equalsIgnoreCase("dateH"))
    	        {
    	          refNumberPlaceHolders.put(keyArg, Integer.valueOf(cal.get(1)));

    	        }
    	        else if (keyArg.equalsIgnoreCase("dateHijri"))
    	        {
    	          refNumberPlaceHolders.put(keyArg, Integer.valueOf(cal.get(1)).toString().substring(2));

    	        }
    	        else if (keyArg.equalsIgnoreCase("DeptCode"))
    	        {
    	          refNumberPlaceHolders.put(keyArg, ctsDepartmentNumber);

    	        }
//    	        else if (keyArg.equalsIgnoreCase("branchid"))
//    	        {
//    	    	     refNumberPlaceHolders.put(keyArg,branchId);
//    	        }
    	        else
    	        {
    	          refNumberPlaceHolders.put(keyArg, htModified.get(keyArg.toUpperCase()));
    	        }
    	      }
    	    }
	        refNumberPlaceHolders.put("dateHijri", Integer.valueOf(cal.get(1)).toString().substring(2));
    	    return StrSubstitutor.replace(refNumberFormat, refNumberPlaceHolders);
    	  }
    
    
    
    
    
    public String getCtrElement(String strArg , DBUtil dbSys,boolean seq)
    {
    	strArg = strArg.replaceAll("/", "");
    		String sql = null;
    		if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
    			sql = "SELECT NEXT VALUE FOR C" + strArg + " CNT";    			
    		}
    		else {
    			sql = "SELECT C"+strArg+".NEXTVAL CNT FROM DUAL";    			
    		}
    		long count =1;
    		ResultSet  res  = null;
    		ResultSet res2  = null;
    		try
    		{
    			res = dbSys.execQuery(sql);
    			if(res.next())
    			{
    				count = count = res.getLong("CNT");
    			}
    		}
    		catch(SQLException e)
    		{
    			if(e.getErrorCode() == 2289 || e.getErrorCode() == 208)
    			{
    				try {
    					if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
    						sql = "CREATE SEQUENCE C"+strArg+" MINVALUE 1 MAXVALUE 999999999999999 INCREMENT BY 1 START WITH 1 NO CACHE NO CYCLE ";    						
    					}
    					else {
    						sql = "CREATE SEQUENCE C"+strArg+" MINVALUE 1 MAXVALUE 999999999999999 INCREMENT BY 1 START WITH 1 NOCACHE NOORDER  NOCYCLE ";
    					}
						res = dbSys.execQuery(sql);
						res2 = dbSys.execQuery(sql);
						if(res2.next())
						{
							count = res.getLong("CNT");
						}
						
					} catch (Exception e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
    			}
    		}
    		catch(Exception e)
    		{
    			e.printStackTrace();
    		}
    		finally
    		{
    			DBUtil.closeRS(res);
    			DBUtil.closeRS(res2);
    		}
    	
    	return String.valueOf(count);
    }

    /**
     * get the counter from cscount where counter name xxx from ${ctr.xxx}
     * @param strArg
     * @param dbSys
     * @return string counter value
     * @throws Exception
     */
    public String getCtrElement( String strArg, DBUtil dbSys ) throws Exception {
        long count = 1;

        ResultSet rs = null;

        String strSql;
        try {

            strSql = "select MAXKEY from CSCOUNT";

            if (dbSys.getJDBCDriverInfo().isSqlServer()) {
                strSql += " with (UPDLOCK)";
            }

            strSql += " where DBNAME='" + tdesc.getDBName() + "' " + "and TABLENAME='" + tdesc.getTableName() + "' and COUNTERNAME='" + strArg + "'";

            if (!dbSys.getJDBCDriverInfo().isHSQLDB() && !dbSys.getJDBCDriverInfo().isSqlServer()) {
                // HSQLDB does not support "for update"
                // SQLServer support for update with : with (UPDLOCK)
                strSql += " for update";
            }

            rs = dbSys.execQuery(strSql);

            if (!rs.next()) {

                strSql = "insert into CSCOUNT (DBNAME, TABLENAME, COUNTERNAME, MAXKEY) values ('" + tdesc.getDBName() + "', '" + tdesc.getTableName() + "', '" + strArg + "', " + count + ")";
                dbSys.executeUpdate(strSql);
                DBUtil.closeRS(rs);
            }
            else {
                count = rs.getLong("MAXKEY") + 1;
                dbSys.executeUpdate("update CSCOUNT set MAXKEY=" + count + " where DBNAME='" + tdesc.getDBName() + "' " + "and TABLENAME='" + tdesc.getTableName() + "' and COUNTERNAME='" + strArg + "'");
            }
        }
        finally {
            DBUtil.closeRS(rs);
        }
        return String.valueOf(count);
    }
}
