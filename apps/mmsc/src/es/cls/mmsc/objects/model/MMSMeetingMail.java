package es.cls.mmsc.objects.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.core.sysobjects.UserAPI;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.data.core.CoreDao;
import es.cls.fld.Folder;

public class MMSMeetingMail {
	private String from;
	private String to;
	private String subject;
	private String body;
	private String startTime;
	private String endTime;
	private String startDate;
	private String endDate;
	public MMSMeetingMail(String from, String to, String subject, String body,
			String startTime, String endTime, String startDate, String endDate) {
		super();
		this.from = from;
		this.to = to;
		this.subject = subject;
		this.body = body;
		this.startTime = startTime;
		this.endTime = endTime;
		this.startDate = startDate;
		this.endDate = endDate;
	}
	public MMSMeetingMail() {
		super();
		// TODO Auto-generated constructor stub
	}

	public String getFrom() {
		return from;
	}
	public void setFrom(String from) {
		this.from = from;
	}
	public String getTo() {
		return to;
	}
	public void setTo(String to) {
		this.to = to;
	}
	public String getSubject() {
		return subject;
	}
	public void setSubject(String subject) {
		this.subject = subject;
	}
	public String getBody() {
		return body;
	}
	public void setBody(String body) {
		this.body = body;
	}
	public String getStartTime() {
		return startTime;
	}
	public void setStartTime(String startTime) {
		this.startTime = startTime;
	}
	public String getEndTime() {
		return endTime;
	}
	public void setEndTime(String endTime) {
		this.endTime = endTime;
	}
	public String getStartDate() {
		return startDate;
	}
	public void setStartDate(String startDate) {
		this.startDate = startDate;
	}
	public String getEndDate() {
		return endDate;
	}
	public void setEndDate(String endDate) {
		this.endDate = endDate;
	}
	public JSONObject getMeetingMail(String documentId) {
		JSONObject mail = new JSONObject();
		String subject = "";
		String description = "";
		String summary = "";
		String location = "";
		String meetingDate = "";
		String startDate = "";
		String endDate = "";
		String from = "";
		JSONArray to = new JSONArray();
		Folder folder = new Folder(documentId);
		try {
			subject = folder.getStringAttribute("LABEL");
			description = folder.getStringAttribute("NOTE");
			summary = subject;
			location = folder.getStringAttribute("PLACE");
			meetingDate = folder.getStringAttribute("RECEIVE_DATE");
			startDate = folder.getStringAttribute("BEGIN_TIME");
			endDate = folder.getStringAttribute("END_TIME");
			from = folder.getStringAttribute("CREATED_BY");
			startDate = convertDateTimeToMeetingDate(meetingDate, startDate);
			endDate = convertDateTimeToMeetingDate(meetingDate, endDate);
			UserAPI u = new UserAPI(from);
			from = u.getUser().getUserEMail();
			List<Attendance> attendanceList = new ArrayList<Attendance>();
			attendanceList = new Attendance().getAllAttendanceByDocumentId(Integer.parseInt(documentId));
			Boolean meetingCreatorInAttendance = false;
			for(int i=0;i<attendanceList.size();i++){
				int userId = attendanceList.get(i).getUserId();
				if(String.valueOf(userId).equals(CurrentCTSPreferences.getCtsUserId())){
					meetingCreatorInAttendance = true;
				}
				u = new UserAPI(userId);
				to.put(u.getUser().getUserEMail());
			}
			if(!meetingCreatorInAttendance) {
				to.put(from);
			}
			mail.put("subject", subject);
			mail.put("description", description);
			mail.put("summary", summary);
			mail.put("location", location);
			mail.put("startDate", startDate);
			mail.put("endDate", endDate);
			mail.put("from", from);
			mail.put("to", to);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return mail;
	}
	
	public String convertDateTimeToMeetingDate(String date, String time) {
		String meetingDate = "";
		String meetingTime = "";
		List<String> list = Arrays.asList(date.split("/"));
		meetingDate = list.get(2)+list.get(1)+list.get(0);
		
		list = Arrays.asList(time.split(":"));
		String AMPM = time.substring(time.length() - 2);
		if(AMPM.equalsIgnoreCase("pm") && !list.get(0).equals("12")) {
			list.set(0, String.valueOf(Integer.parseInt(list.get(0)) + 12));
		}
		list.set(0, String.valueOf(Integer.parseInt(list.get(0)) - 3));
		meetingTime = list.get(0)+list.get(1)+"00";
		meetingTime = meetingTime.replace(AMPM, "");
		if(Integer.parseInt(list.get(0)) < 10) {
			meetingTime = "0"+meetingTime;
		}
		return meetingDate+"T"+meetingTime+"Z";
	}
}
