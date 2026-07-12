package es.cls.ctsc.objects;

import java.text.SimpleDateFormat;

import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.objects.model.CTSUtilities;

public class CTSTransferFollowup
  extends ACTSDBObject
{
  public CTSTransferFollowup()
    throws Exception
  {
    super("CTS_TRANSFER");
  }
  
  public CTSTransferFollowup(String id)
    throws Exception
  {
    super("CTS_TRANSFER", id);
  }
  
  public boolean setfollowupEdit(String transferId, String dueDate, String gregorianDate ,String txtDescription) throws Exception
  {
	  boolean result = true;
	  CTSTransferFollowup transferFollowup = null;
	  try
	  {
		  transferFollowup = new CTSTransferFollowup(transferId);

		  
		  transferFollowup.setAttribute(CTSTransferFollowup.Table.FOLLOWUP_END_DATE, gregorianDate);
		  transferFollowup.setAttribute(CTSTransferFollowup.Table.FOLLOWUP_END_DATE_HIJRI, dueDate);
		  transferFollowup.setAttribute(CTSTransferFollowup.Table.FOLLOWUP_CLOSE_COMMENT, txtDescription);
		  transferFollowup.save();
	  }
	  catch(Exception ex)
	  {
		  result = false;
		  ex.printStackTrace();
	  }
	  return result;
  }
  
  public boolean setDueDateForFollowup(String transferId, String dueDate, String gregorianDate) throws Exception
  {
	  boolean result = true;
	  CTSTransferFollowup transferFollowup = null;
	  try
	  {
		  transferFollowup = new CTSTransferFollowup(transferId);

		  /*String hijriDate = CTSUtilities.convertDateToHijri(dueDate);
		  SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");*/
		  transferFollowup.setAttribute(CTSTransferFollowup.Table.FOLLOWUP_END_DATE, gregorianDate);
		  transferFollowup.setAttribute(CTSTransferFollowup.Table.FOLLOWUP_END_DATE_HIJRI, dueDate);
		  transferFollowup.save();
	  }
	  catch(Exception ex)
	  {
		  result = false;
		  ex.printStackTrace();
	  }
	  return result;
  }
  public boolean setFinalDateForFollowup(String transferId, String dueDate, String gregorianDate) throws Exception
  {
	  boolean result = true;
	  CTSTransferFollowup transferFollowup = null;
	  try
	  {
		  transferFollowup = new CTSTransferFollowup(transferId);

		  /*String hijriDate = CTSUtilities.convertDateToHijri(dueDate);
		  SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");*/
		  transferFollowup.setAttribute(CTSTransferFollowup.Table.FOLLOWUP_FINAL_DATE, gregorianDate);
		  transferFollowup.setAttribute(CTSTransferFollowup.Table.FOLLOWUP_FINAL_DATE_HIJRI, dueDate);
		  transferFollowup.save();
	  }
	  catch(Exception ex)
	  {
		  result = false;
		  ex.printStackTrace();
	  }
	  return result;
  }
  
  public boolean completeFollowup(String transferId, String comment) throws Exception
  {
	  boolean result = true;
	  CTSTransferFollowup transferFollowup = null;
	  try
	  {
		  transferFollowup = new CTSTransferFollowup(transferId);
		  
		  transferFollowup.setAttribute(CTSTransferFollowup.Table.IS_FOLLOWUP_CLOSED, "1");
		  transferFollowup.setAttribute(CTSTransferFollowup.Table.FOLLOWUP_CLOSE_COMMENT, comment);
		  transferFollowup.save();
	  }
	  catch(Exception ex)
	  {
		  result = false;
		  ex.printStackTrace();
	  }
	  return result;
  }
  public boolean reopenFollowup(String transferId, String comment) throws Exception
  {
	  boolean result = true;
	  CTSTransferFollowup transferFollowup = null;
	  try
	  {
		  transferFollowup = new CTSTransferFollowup(transferId);
		  
		  transferFollowup.setAttribute(CTSTransferFollowup.Table.IS_FOLLOWUP_CLOSED, "0");
		  transferFollowup.setAttribute(CTSTransferFollowup.Table.FOLLOWUP_CLOSE_COMMENT, comment);
		  transferFollowup.save();
	  }
	  catch(Exception ex)
	  {
		  result = false;
		  ex.printStackTrace();
	  }
	  return result;
  }
  
  public static final class Table
  {
    public static final String TableName = "CTS_TRANSFER";
    public static final String DKEY = "DKEY";
    public static final String FOLLOWUP_END_DATE = "FOLLOWUP_END_DATE";
    public static final String FOLLOWUP_END_DATE_HIJRI = "FOLLOWUP_END_DATE_HIJRI";
    public static final String FOLLOWUP_FINAL_DATE = "FOLLOWUP_FINAL_DATE";
    public static final String FOLLOWUP_FINAL_DATE_HIJRI = "FOLLOWUP_FINAL_DATE_HIJRI";
    public static final String TRANSFER_FOLLOWUP = "TRANSFER_FOLLOWUP";
    public static final String IS_FOLLOWUP_CLOSED = "IS_FOLLOWUP_CLOSED";
    public static final String FOLLOWUP_CLOSE_COMMENT = "FOLLOWUP_CLOSE_COMMENT";
  }
}
