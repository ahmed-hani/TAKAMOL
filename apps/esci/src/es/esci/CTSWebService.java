package es.esci;

import java.sql.ResultSet;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

import org.apache.commons.lang.StringUtils;

import es.cls.core.db.DBUtil;

@Path("/CTSWebService")
public class CTSWebService
{
	/**
	 * This method returns the status of a particular incoming document, it also checks if the incoming document has been exported. If that's the case then it returns 
	 * the linked outgoing reference number, otherwise it returns the incoming reference number.
	 * @param referenceNumber
	 * @param registrationDateHijri
	 * @return
	 * @throws Exception
	 */
	@GET
    @Path("/GetStatus")
	@Produces(MediaType.APPLICATION_XML)
    public Object getDocumentStatus(@QueryParam("ReferenceNumber") String referenceNumber, @QueryParam("RegistrationDateHijri") String registrationDateHijri) throws Exception
    {
        DBUtil dbUtil = null;
        ResultSet rs = null;
        DocumentStatusResponse response = new DocumentStatusResponse();
        String resultedRefNo = referenceNumber;
        try
        {
        	if(StringUtils.isEmpty(referenceNumber) || StringUtils.isEmpty(registrationDateHijri))
        	{
        		response.setResponseCode("Failure");
        		response.setResponseMsg("Some of the mandatory parameters are missing !!");
        	}
        	else
        	{
        		String formattedDate = registrationDateHijri;
        		// Date input like '05/02/1438'
        		if (registrationDateHijri.charAt(0) == '0' && registrationDateHijri.charAt(3) == '0')
        		{
        			// this should makes it as '5/2/1438'
        			formattedDate = formattedDate.substring(1,3) + formattedDate.substring(4);
        		}
        		else
        		{
        			// Date input like '05/11/1438'
        			if (registrationDateHijri.charAt(0) == '0')
            		{
            			// this should makes it as '5/11/1438'
            			formattedDate = formattedDate.substring(1);
            		}
        			else
        			{
        				// Date input like '12/05/1438'
            			if (registrationDateHijri.charAt(3) == '0')
                		{
                			// this should makes it as '12/5/1438'
                			formattedDate = formattedDate.substring(0,3) + formattedDate.substring(4);
                		}
        			}
        		}
        		dbUtil = new DBUtil("CTS");
            	String sql = "select * from csfolder where reference_number = '" + referenceNumber + "' and creation_date_hijri in ('" + registrationDateHijri + "','" + formattedDate + "')";
            	rs= dbUtil.execQuery(sql);
            	if(rs.next())
            	{
            		String status = rs.getString("status");
            		
            		if(status.equalsIgnoreCase("Created"))
            		{
            			status = "In Progress";
            		}
            		else
            		{
            			String type = rs.getString("type");
            			if(type.equalsIgnoreCase("Incoming"))
            			{
            				// Check if there's a linked outgoing correspondence and return its reference number.
            				DBUtil dbUtil2 = null;
            				ResultSet res = null;
            				try
            				{
            					dbUtil2 = new DBUtil("CTS");
                				sql = "select incoming_outgoing_number from cts_folder_transfer where reference_number = '" + referenceNumber + "' and incoming_outgoing_number is not null";
                				res = dbUtil2.execQuery(sql);
                				if(res.next())
                				{
                					resultedRefNo = res.getString("incoming_outgoing_number");
                				}
            				}
            				finally
            				{
            					DBUtil.closeRS(res);
            					DBUtil.close(dbUtil2);
            				}
            				
            				
            			}
            		}
            		
            		response.setStatus(status);
            		response.setReferenceNumber(resultedRefNo);
            		response.setResponseCode("Success");
            	}
            	else
            	{
            		response.setResponseCode("Failure");
            		response.setResponseMsg("No correspondence is found with reference number: " + referenceNumber + " and registration date: " + registrationDateHijri);
            	}
        	}
        }
        catch(Exception ex)
        {
        	response.setResponseCode("Failure");
        	response.setResponseMsg("A server error has been occurred, please try again later !!");
    		ex.printStackTrace();
        }
        finally
        {
        	DBUtil.closeRS(rs);
        	DBUtil.close(dbUtil);
        }
        
        return response;
    }
}
