/*package es.cls.mmsc.meetingservice;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpSession;
import javax.websocket.EndpointConfig;
import javax.websocket.OnClose;
import javax.websocket.OnMessage;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;

import org.json.JSONArray;
import org.json.JSONObject;

import com.google.gson.Gson;

import es.cls.core.session.CurrentESSession;
import es.cls.core.session.ESSession;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.notificationservice.GetHttpSessionConfigurator;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.data.core.CoreDao;
import es.cls.data.core.CsUserObject;
import es.cls.fld.Folder;
import es.cls.mmsc.objects.model.Agenda;
import es.cls.mmsc.objects.model.Attendance;
import es.cls.mmsc.objects.model.MMSFolder;
import es.cls.mmsc.objects.model.MMSVoteOptions;
import es.cls.mmsc.objects.model.MeetingAgendaVote;

@ServerEndpoint(value="/meetingStream/{documentId}", configurator=GetHttpSessionConfigurator.class)
public class MMSMeetingService {
	private static Set<Session> allSessions;
	static Map<String, String> activeUserIds = new HashMap<>();
	static Map<String, String> userIds = new HashMap<>();
	static Map<String, String> userSessionIds = new HashMap<>();
	static Map<String, String> userDocumentIds = new HashMap<>();
	String documentId = "0";
	String recipient = "";
	String loggedUser = "";

	@OnOpen
	public void onOpen(@PathParam("documentId") String docId,Session session, EndpointConfig config){
		try {
			documentId = docId;
			HttpSession httpSessionLogin = (HttpSession)config.getUserProperties().get(HttpSession.class.getName());
			CsUserObject cUser = null;
			if(!userIds.containsKey(httpSessionLogin.getId())){
				String userId = "";
				Enumeration<String> names = httpSessionLogin.getAttributeNames();
				while (names.hasMoreElements()){
					String param = (String)names.nextElement();
					if ("ctsUserId".equalsIgnoreCase(param)){
						userId = (String)httpSessionLogin.getAttribute(param);
					}
				}
				cUser = new CoreDao().getUserByDkey(Long.parseLong(userId));
				userSessionIds.put(userId,httpSessionLogin.getId());
				userIds.put(httpSessionLogin.getId(),userId);
				activeUserIds.put(session.getId(),httpSessionLogin.getId());
				userDocumentIds.put(httpSessionLogin.getId(),docId);
				loggedUser = httpSessionLogin.getId();
			}
            ESSession ess = CurrentESSession.createAndLoadUser(ESSession.RUNAS_BATCH, ESSession.RUNMODE_BACKGROUND, null, cUser.getUsercode());
            CurrentESSession.set(ess);
            
			recipient = new Folder(documentId).getStringAttribute("TARGET");
			JSONObject jsonRet = new JSONObject();
			jsonRet.put("method", "meeting open");
			List<Agenda> agendaArray = new ArrayList<Agenda>();
			agendaArray = new Agenda().getAllAgendaByDocumentId(Integer.parseInt(documentId));
			jsonRet.put("meetingAgenda", new Gson().toJson(agendaArray));
			jsonRet.put("agendaVoteOption", new MMSVoteOptions().getVoteOptionList(documentId));
			List<MeetingAgendaVote> meetingAgendaVoteList = new MeetingAgendaVote().getAgendaVoteListByUserId(String.valueOf(documentId), CurrentCTSPreferences.getCtsUserId());
			jsonRet.put("meetingAgendaVoteList", new Gson().toJson(meetingAgendaVoteList));
			JSONObject folder = new MMSFolder().getFolderById(Integer.parseInt(documentId));
			String usercode = CoreDao.getUserByDkey(Long.parseLong(userIds.get(httpSessionLogin.getId()))).getUsercode();
			if(folder.getString("created_by").equalsIgnoreCase(usercode)){
				jsonRet.put("meetingOwner", true);
			}else{
				jsonRet.put("meetingOwner", false);
			}
			if(new MMSFolder().checkMeetingStartedById(Integer.parseInt(documentId))){
				jsonRet.put("meetingStarted", true);
			}else{
				jsonRet.put("meetingStarted", false);
			}
			if(folder.has("for_approval")){
				jsonRet.put("meetingForApproval", folder.getString("for_approval"));
			}else{
				jsonRet.put("meetingForApproval", "0");
			}
			session.getBasicRemote().sendText(jsonRet.toString());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@OnClose
	public void onClose(Session session){
		HttpSession httpSessionLogout = (HttpSession)session.getUserProperties().get(HttpSession.class.getName());
		String userCode = userIds.get(httpSessionLogout.getId());
		userSessionIds.remove(userCode);
		userIds.remove(httpSessionLogout.getId());
		activeUserIds.remove(session.getId());
	}
	
	@OnError
	public void onError(Throwable e){
		e.printStackTrace();
	}
	@OnMessage
	public void onMessage(String message,Session session) throws Exception{
		allSessions = session.getOpenSessions();
		JSONObject jsonObj = new JSONObject(message);
		String methodName = jsonObj.getString("method");
		JSONObject jsonRet = new JSONObject();
		jsonRet.put("method", methodName);
		String agendaId = "";
		String selectedVote = "";
		String userId = "";
		String itemId = "";
		DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
		Date date = new Date();
		String dateNow = dateFormat.format(date);
		switch(methodName){
			case "start meeting":
				agendaId = jsonObj.getString("agendaId");
				Attendance attendance = new Attendance();
				List<Agenda> agendaList = new Agenda().getAllAgendaByDocumentId(Integer.parseInt(documentId));
				try {
//					if(attendance.checkAllConfirmedByDocumentId(Integer.parseInt(documentId)) && agendaList.size()>0){
					if(attendance.checkMeetingConfirmedByDocumentId(Integer.parseInt(documentId)) && agendaList.size()>0){
						SqlTool.execute("CTS", "update csfolder set STARTED = '1' where DKEY = '"+documentId+"'");
						SqlTool.execute("CTS", "update MEETING_AGENDA set PAUSED_TIME=null, START_DATE = '"+dateNow+"' where DOCUMENT_ID = '"+documentId+"' and DKEY = '"+agendaId+"'");
						sendMessage(session,jsonRet.toString());
					}
				}catch(Exception e){
					e.printStackTrace();
				}
				break;
			case "pause meeting":
				agendaId = jsonObj.getString("agendaId");
				SqlTool.execute("CTS", "update MEETING_AGENDA set IS_PAUSED = '1', PAUSE_DATE = '" + dateNow + "' where DOCUMENT_ID = '"+documentId+"' and DKEY = '"+agendaId+"'");
				sendMessage(session,jsonRet.toString());
				break;
			case "resume meeting":
				agendaId  = jsonObj.getString("agendaId");
				Agenda agenda = new Agenda().getAgendaById(Integer.parseInt(documentId), Integer.parseInt(agendaId));
				String agendaPauseDate = agenda.getPauseDate();
				Date pauseDate = dateFormat.parse(agendaPauseDate);
				int pausedTime = Integer.parseInt(String.valueOf(Math.abs(date.getTime() - pauseDate.getTime())));
				if(agenda.getPausedTime() != null && !agenda.getPausedTime().isEmpty()){
					pausedTime += Integer.parseInt(agenda.getPausedTime());
				}
				SqlTool.execute("CTS", "update MEETING_AGENDA set IS_PAUSED = '0', PAUSE_DATE = null, PAUSED_TIME = '"+pausedTime+"'  where DOCUMENT_ID = '"+documentId+"' and DKEY = '"+agendaId+"'");
				sendMessage(session,jsonRet.toString());
				break;
			case "skip task":
				agendaId  = jsonObj.getString("agendaId");
				SqlTool.execute("CTS", "update MEETING_AGENDA set END_DATE = '"+dateNow+"' where DOCUMENT_ID = '"+documentId+"' and DKEY = '"+agendaId+"'");
				sendMessage(session,jsonRet.toString());
				break;
			case "start next task":
				agendaId  = jsonObj.getString("agendaId");
				SqlTool.execute("CTS", "update MEETING_AGENDA set START_DATE = '"+dateNow+"' where DOCUMENT_ID = '"+documentId+"' and DKEY = '"+agendaId+"'");
				//sendMessage(session,jsonRet.toString());
				break;
			case "stop meeting":
				SqlTool.execute("CTS", "update MEETING_AGENDA set START_DATE = '"+dateNow+"' where DOCUMENT_ID = '"+documentId+"' AND START_DATE IS NULL ");
				SqlTool.execute("CTS", "update MEETING_AGENDA set END_DATE = '"+dateNow+"' where DOCUMENT_ID = '"+documentId+"' AND END_DATE IS NULL ");
				sendMessage(session,jsonRet.toString());
				break;
			case "generate report":
				sendMessage(session,jsonRet.toString());
				break;
			case "generate final meeting report":
				sendMessage(session,jsonRet.toString());
				break;
			case "vote":
				agendaId  = jsonObj.getString("agendaId"); 
				selectedVote  = jsonObj.getString("vote"); 
				userId = userIds.get(loggedUser);
				try {
					agenda = new Agenda();
//					if(agenda.canVote(agendaId, documentId)){
						new MeetingAgendaVote().vote(agendaId, userId, documentId, selectedVote);
//					}
//					agenda = new Agenda().getAgendaById(Integer.parseInt(documentId), Integer.parseInt(agendaId));
					MeetingAgendaVote agendaVote = new MeetingAgendaVote();
					JSONObject voteObj = new JSONObject();
					voteObj = agendaVote.getAgendaVote(agendaId, String.valueOf(documentId));
					jsonRet.put("data", voteObj);
				}catch(Exception e){
					e.printStackTrace();
				}
				sendMessage(session,jsonRet.toString());
				break;
			case "send message":
				jsonRet.put("message", jsonObj.getString("message"));
				JSONArray users = new JSONArray();
				users = jsonObj.getJSONArray("users");
				List<String> listUsers = new ArrayList<String>();
				for(int i = 0; i < users.length(); i++){
					listUsers.add(users.getString(i));
				}
				String senderFirstName = CoreDao.getUserByDkey(Long.parseLong(userIds.get(loggedUser))).getFirstnameAr();
				String senderLastName = CoreDao.getUserByDkey(Long.parseLong(userIds.get(loggedUser))).getLastnameAr();
				jsonRet.put("sender", senderFirstName+" "+senderLastName);
				jsonRet.put("senderId", userIds.get(loggedUser));
				jsonRet.put("listUsers", listUsers);
				sendPrivateMessage(session,jsonRet.toString(),listUsers);
				break;
			case "open attachment by id all":
				itemId = SqlTool.selectOneString("dPortal", "SELECT DKEY FROM CSDOCS "
						+ " WHERE TABLENAME='MEETING_AGENDA' AND RECORDKEY = '"+jsonObj.getString("agendaId")+"' "
						+ " AND CURRENT_VERSION = 'true'");
				jsonRet.put("itemId", itemId);
				jsonRet.put("attachId",  jsonObj.getString("agendaId"));
				sendMessage(session,jsonRet.toString());
				break;
		}
	}
	public void sendMessage(Session session,String message){
		List<String> target = Arrays.asList(recipient.split(","));
		for (Session sess: allSessions){
			String id = activeUserIds.get(sess.getId());
			String userId = userIds.get(id);
			if(id!=null){
				if(userDocumentIds.get(id).equals(documentId)){
					if(target.contains(userId) || userSessionIds.get(userId).equals(loggedUser)){
						try{   
							sess.getBasicRemote().sendText(message);
						} catch (IOException ioe) {        
							System.out.println(ioe.getMessage());         
						}  
					}
				}
				
			}
	    }
	}
	public void sendPrivateMessage(Session session,String message,List<String> users){
		List<String> target = Arrays.asList(recipient.split(","));
		for (Session sess: allSessions){
			String id = activeUserIds.get(sess.getId());
			String userId = userIds.get(id);
			if(id!=null){
				if(userDocumentIds.get(id).equals(documentId)){
					if((target.contains(userId) && users.contains(userId)) || userSessionIds.get(userId).equals(loggedUser)){
						try{   
							sess.getBasicRemote().sendText(message);
						} catch (IOException ioe) {        
							System.out.println(ioe.getMessage());         
						}  
					}
				}
				
			}
	    }
	}
}
*/