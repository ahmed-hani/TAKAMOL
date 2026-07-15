package es.cls.dms.dbo.mappings;

import java.util.List;

public class AlertMe {

	public class AlertOn {
		public static final String All = "-1";
		public static final String Add = "1";
		public static final String Modify = "2";
		public static final String Delete = "3";

	}

	public class Frequency {
		public static final String Daily = "1";
		public static final String Immediate = "0";
		public static final String Weekly = "2";

	}

	public class AlertWhen {
		public static final String Folder = "-2";
		public static final String AnyThing = "-1";
		public static final String SomeOneElse = "1";
		public static final String SomeOneElseOnCreated = "2";
		public static final String SomeOneElseOnModified = "3";

	}

	private String uniqueKey;
	private String nodeId;

	public String getDayOfWeek() {
		return dayOfWeek;
	}

	public void setDayOfWeek(String dayOfWeek) {
		this.dayOfWeek = dayOfWeek;
	}

	public String getHourOfDay() {
		return hourOfDay;
	}

	public void setHourOfDay(String hourOfDay) {
		this.hourOfDay = hourOfDay;
	}

	private String frequency;
	private String alertOn;
	private String name;
	private String alertWhen;
	private String createdOn;
	private String userCode;
	private String dayOfWeek;
	private String hourOfDay;

	public String getUniqueKey() {
		return uniqueKey;
	}

	public void setUniqueKey(String uniqueKey) {
		this.uniqueKey = uniqueKey;
	}

	public String getNodeId() {
		return nodeId;
	}

	public void setNodeId(String nodeId) {
		this.nodeId = nodeId;
	}

	public String getFrequency() {
		return frequency;
	}

	public void setFrequency(String frequency) {
		this.frequency = frequency;
	}

	public String getAlertOn() {
		return alertOn;
	}

	public void setAlertOn(String alertOn) {
		this.alertOn = alertOn;
	}

	public String getAlertWhen() {
		return alertWhen;
	}

	public void setAlertWhen(String alertWhen) {
		this.alertWhen = alertWhen;
	}

	public String getCreatedOn() {
		return createdOn;
	}

	public void setCreatedOn(String createdOn) {
		this.createdOn = createdOn;
	}

	public String getUserCode() {
		return userCode;
	}

	public void setUserCode(String userCode) {
		this.userCode = userCode;
	}

	public static String getMailBody(AlertMe userAlert, List<FolderModifications> modifications) {
		StringBuffer emailBody = new StringBuffer();
		String summaryFrequency = userAlert.getFrequency().equals(AlertMe.Frequency.Daily) ? "Daily" : "Weekly";
		emailBody.append(
				"<html dir='ltr'><head><meta http-equiv='Content-Type' content='text/html; charset=utf-8'> <style> .headertop1 { width: 100%; } .headercontent { color: #000000; font-family: verdana; font-size: 16pt; } .headercontent em { font-weight:bold; } .breadcrumb td { padding-left: 2px; padding-right: 2px; } .breadcrumb a{ font-family: tahoma; font-size: 8pt; } .content { margin-top:6px; width: 100%; border-bottom:solid 1px #9ca3ad; } .toolbar { border: 1px solid #e8eaec; background-color: #f8f8f9; padding-top:3px; padding-bottom:6px; padding-right:3px; padding-left:3px; } .toolbarbutton a, .toolbarsep { font-family: verdana; font-size: .68em; padding-left: 3px; padding-right: 3px; } .toolbarbutton a{ text-decoration: none; } .toolbarsep { color:#c7cbd1; } .spacer { height: 10px; font-size: 1px; line-height: 1px; } .formline, .noheight { height: 1px; font-size: 1px; line-height: 1px; } .formlabel, .formbody, .digestlabel, .altdigestlabel, .deletedlabel, .altdeletedlabel { font-family: tahoma; font-size:8pt; padding: 0px 7px 0px 7px; vertical-align: top; } .formlabel, .digestlabel, .altdigestlabel, .deletedlabel, .altdeletedlabel { color: #616a76; font-weight: bold; } .rulerow { border-bottom:solid 1px #9ca3ad; height:0px; font-size:1px; line-height:0px; } .digestlabel a, .altdigestlabel a { } .digestlabel a:hover, .altdigestlabel a:hover { } .formbody { color: #000000; } .edited{ text-decoration:line-through; color:#9ca3ad; } .descriptiontext { color: #9ca3ad; font-family: tahoma; font-size: 8pt; padding-top:5px; padding-bottom:7px; } .formline { border-bottom: 1px solid #D7DEAC; } .editedicon, .newicon, .deletedicon { color:#000000; font-family: Small Fonts, Tahoma, Verdana, Sans Serif; font-size: 7pt; padding-top:0px; padding-right:3px; padding-bottom:1px; padding-leftt:2px; position: relative; top:2px; margin-right:8px; margin-left:8px; font-weight:normal; } .editedicon { background-color:#ffffcc; } .newicon { background-color:#b1faa2; } .deletedIcon { background-color:#ffcccc; } .messagespace { color: #5D6437; font-family: tahoma; font-size: 8pt; padding-top:5px; padding-bottom:7px; } .editedexample { background: #FFFFBF; padding:1px; } .vh, .vb, .altvb, .deleted, .altdeleted{ font-weight: normal; text-align: left; text-decoration: none; vertical-align: top; font-size: 8pt; font-family: tahoma, sans-serif; padding-left: 5px; padding-right: 8px; } .vb, .altvb, .deleted, .altdeleted, .digestlabel, .altdigestlabel, .formlabel, .formbody { border-bottom:solid 1px #e8eaec; padding-top:2px; padding-bottom:5px; } .vb div.nobr, .altvb div.nobr { white-space:nowrap; } .vh { color:#76808e; font-weight:bold; padding-top:7px; padding-bottom:6px; white-space:nowrap; } .vb, .altvb { color:#616a76; } .altvb, .altdigestlabel, .altdeleted, .altdeletedlabel, .formlabel, .formbody { background: #f8f8f9; } .digesttext { color: #000000; } .deleted, .deletedlabel, .altdeleted, .altdeletedlabel { text-decoration: line-through; color:#9ca3ad; } .deleted a, .altdeleted a { color:#9ca3ad; text-decoration:line-through; } </style> </head> <body> <table class='headertop1' cellspacing='0' cellpadding='0'> <tr><td class='headercontent'>");

		emailBody
				.append("</style> </head> <body> <table class='headertop1' cellspacing='0' cellpadding='0'> <tr><td class='headercontent'> Documents - "
						+ summaryFrequency
						+ " Summary </td></tr> </table> <table class='content' cellspacing='0' cellpadding='0'> <tr> <td class='vh' colspan='2'>Document</td> <td class='vh'>Folder</td> <td class='vh'>Action</td> <td class='vh'>Table(Content-Type)</td> <td class='vh'>Modified By</td> </tr> <tr> <td colspan='5' class='rulerow'>&nbsp;</td> </tr> ");
		for (FolderModifications fModif : modifications) {
			emailBody.append("<tr><td class='altvb' colspan='2'>" + fModif.getDocumentId() + "</td>");
			emailBody.append("<td class='altvb'>" + fModif.getNodeId() + "</td>");
			emailBody.append("<td class='altvb'>" + fModif.getAction() + "</td>");
			emailBody.append("<td class='altvb'>" + fModif.getDocumentTable() + "</td>");
			emailBody.append("<td class='altvb'>" + fModif.getUserCode() + "</td></tr>");
		}
		emailBody.append("</table> </body> </html>");
		return emailBody.toString();
	}

	public static String getMailBodyOld(AlertMe userAlert, List<FolderModifications> modifications) {
		StringBuffer emailBody = new StringBuffer();
		emailBody.append("<html><body><h1>Dear " + userAlert.getUserCode()
				+ ", <br> The Following are the Updates According to the" + userAlert.getName() + "</h1>"
				+ "<table style='border:2px solid black'>");

		emailBody.append("<th>");
		emailBody.append("<td>Document</td>");
		emailBody.append("<td>Folder</td>");
		emailBody.append("<td>Action</td>");
		emailBody.append("<td>Table(ContentType)</td>");
		emailBody.append("</th>");
		for (FolderModifications fModif : modifications) {
			emailBody.append("<tr>");
			emailBody.append("<td>");
			emailBody.append(fModif.getDocumentId());
			emailBody.append("</td>");
			emailBody.append("<td>");
			emailBody.append(fModif.getNodeId());
			emailBody.append("</td>");
			emailBody.append("<td>");
			emailBody.append(fModif.getAction());
			emailBody.append("</td>");
			emailBody.append("<td>");
			emailBody.append(fModif.getDocumentTable());
			emailBody.append("</td>");
			emailBody.append("</tr>");
		}
		emailBody.append("</table></body></html>");
		return emailBody.toString();
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public static String getMailSubject(AlertMe userAlert) {
		// TODO
		return null;
	}

}
