package es.cls.daemintegration.manager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.apache.axis.client.Call;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.CreateIncidentManagementCTSRequest;
import es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.CreateIncidentManagementCTSResponse;
import es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTSInstanceType;
import es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTSInstanceTypeDescription;
import es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTSKeysType;
import es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTSModelType;
import es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTS_BindingStub;
import es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTS_ServiceLocator;
import es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSListRequest;
import es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSListResponse;
import es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType;

public class DaemManager {

	private static final String USER_NAME = "integrationCTS";
	private static final String PASSWORD = "ItSm@%$#@!Passw0rd";

	public DaemManager() {

	}

	public JSONObject createIncident(String incidentDescription, String branchName, String requesterName,
			String mobileNo, String filePath, String urgencyReq, String categoryReq) {
		JSONObject jsonObject = new JSONObject();
		try {
			IncidentManagementCTS_ServiceLocator locator = new IncidentManagementCTS_ServiceLocator();
			IncidentManagementCTS_BindingStub stub = (IncidentManagementCTS_BindingStub) locator
					.getIncidentManagementCTS();
			stub._setProperty(Call.USERNAME_PROPERTY, USER_NAME);
			stub._setProperty(Call.PASSWORD_PROPERTY, PASSWORD);

			CreateIncidentManagementCTSRequest request = new CreateIncidentManagementCTSRequest();
			IncidentManagementCTSModelType model = new IncidentManagementCTSModelType();
			IncidentManagementCTSInstanceType instance = new IncidentManagementCTSInstanceType();
			IncidentManagementCTSKeysType keys = new IncidentManagementCTSKeysType();

			model.setKeys(keys);

			IncidentManagementCTSInstanceTypeDescription description = new IncidentManagementCTSInstanceTypeDescription();

			StringType[] descStrType = new StringType[1];
			for (int i = 0; i < descStrType.length; i++) {
				descStrType[i] = new StringType();
				descStrType[i].set_value(incidentDescription);
			}
			description.setDescription(descStrType);
			instance.setDescription(description);

			StringType assignmentGroup = new StringType();
			assignmentGroup.set_value("CTS");
			instance.setAssignmentGroup(assignmentGroup);

			StringType category = new StringType();
			category.set_value("incident");
			instance.setCategory(category);

			StringType endUserLocation = new StringType();
			endUserLocation.set_value("".equalsIgnoreCase(branchName) ? "Balady Portal" : branchName);
			instance.setEndUserLocation(endUserLocation);

			StringType impact = new StringType();
			impact.set_value("4");
			instance.setImpact(impact);

			// TODO changed (urgencyReq)
			StringType urgency = new StringType();
			urgency.set_value(urgencyReq.trim());
			instance.setUrgency(urgency);

			// TODO not changed always integrationCTS user
			StringType openedBy = new StringType();
			// openedBy.set_value("integrationCTS");
			openedBy.set_value("integrationCTS");//
			instance.setOpenedBy(openedBy);

			StringType phase = new StringType();
			phase.set_value("Logging");
			instance.setPhase(phase);
			//
			StringType status = new StringType();
			status.set_value("Open");
			instance.setStatus(status);

			StringType statusOpen = new StringType();
			statusOpen.set_value("Open");
			instance.setStatusOpen(statusOpen);
			//
			StringType source = new StringType();
			source.set_value("1");
			instance.setSource(source);

			StringType service = new StringType();
			service.set_value("CI1001147");
			instance.setService(service);

			// TODO adding user Id
			StringType contact = new StringType();
			// contact.set_value("integrationCTS");// requesterName
			contact.set_value(requesterName.trim());//
			instance.setContact(contact);

			// AttachmentType[] allAtt = new AttachmentType[1];
			// for (int i = 0 ; i < allAtt.length ; i++) {
			// allAtt[i] = new AttachmentType();
			//
			// allAtt[i].setHref("UmVzdWx0U2V0IHJvdyBjb3VudDo4LCBmaWVsZCBjb3VudDoxNg
			// oJWzhdIGZpZWxkTmFtZToxMTksIGRlZmluZTogWyB0eXBlOnN0
			// cmluZywgc2l6ZTotMSBdCglbMF0gZmllbGROYW1lOjEyMCwgZG VmaW5lOiBb");
			// allAtt[i].setContentId("UmVzdWx0U2V0IHJvdyBjb3VudDo4LCBmaWVsZCBjb3VudDoxNg
			// oJWzhdIGZpZWxkTmFtZToxMTksIGRlZmluZTogWyB0eXBlOnN0
			// cmluZywgc2l6ZTotMSBdCglbMF0gZmllbGROYW1lOjEyMCwgZG VmaW5lOiBb");
			// allAtt[i].setAction("add"); // add, remove, get, update
			// allAtt[i].setName("soapui.log");
			// allAtt[i].setType("text/plain");
			// allAtt[i].setLen(new Integer(5120));
			// allAtt[i].setCharset("");
			// }
			// instance.setAttachments(allAtt);

			StringType title = new StringType();
			title.set_value("CTS Issues");
			instance.setTitle(title);

			// TODO not changed always CTS Issues
			StringType area = new StringType();
			area.set_value("CTS Issues");
			instance.setArea(area);

			// TODO passed from user categoryReq
			StringType subArea = new StringType();
			subArea.set_value(categoryReq.trim());
			instance.setSubarea(subArea);

			StringType contactServiceRecepient = new StringType();
			contactServiceRecepient.set_value("integrationCTS");
			instance.setContactServiceRecepient(contactServiceRecepient);

			// TODO passed from user
			StringType phone = new StringType();
			phone.set_value(mobileNo);// mobileNo
			instance.setPhone(phone);

			StringType company = new StringType();
			company.set_value("MOMRA");
			instance.setCompany(company);

			model.setInstance(instance);
			request.setModel(model);
			request.setAttachmentData(new Boolean(true));
			request.setAttachmentInfo(new Boolean(true));

			CreateIncidentManagementCTSResponse response = stub.createIncidentManagementCTS(request);

			jsonObject.put("STATUS", response.getStatus()); // FAILURE or
															// SUCCESS

		} catch (Exception ex) {
			ex.getMessage();
			ex.printStackTrace();
			try {
				jsonObject.put("STATUS", "FAILURE");
			} catch (JSONException e) {
				e.printStackTrace();
			}
		}

		return jsonObject;
	}

	public JSONArray getIncidents(String userId, String selectedValue) {
		JSONArray jsonArray = new JSONArray();
		JSONArray sortedJsonArray = new JSONArray();
		try {

			IncidentManagementCTS_ServiceLocator locator = new IncidentManagementCTS_ServiceLocator();
			IncidentManagementCTS_BindingStub stub = (IncidentManagementCTS_BindingStub) locator
					.getIncidentManagementCTS();
			stub._setProperty(Call.USERNAME_PROPERTY, USER_NAME);
			stub._setProperty(Call.PASSWORD_PROPERTY, PASSWORD);

			RetrieveIncidentManagementCTSListRequest request = new RetrieveIncidentManagementCTSListRequest();

			IncidentManagementCTSKeysType keys = new IncidentManagementCTSKeysType();
			StringType contact = new StringType();
			contact.set_value(userId.trim());
			// contact.set_value("integrationCTS".trim());
			keys.setContact(contact);

			request.setKeys(keys);

			switch (selectedValue.trim()) {

			}
			// Calendar startShift = Calendar.getInstance();
			// Calendar endShift = Calendar.getInstance();
			// switch (selectedValue.trim()) {
			// case ("1"):
			// startShift.add(Calendar.DAY_OF_MONTH, 0);
			// endShift.add(Calendar.DAY_OF_MONTH, -5);
			// break;
			// case ("2"):
			// startShift.add(Calendar.DAY_OF_MONTH, -5);
			// endShift.add(Calendar.DAY_OF_MONTH, -10);
			// break;
			// case ("3"):
			// startShift.add(Calendar.DAY_OF_MONTH, -10);
			// endShift.add(Calendar.DAY_OF_MONTH, -15);
			// break;
			// case ("4"):
			// startShift.add(Calendar.DAY_OF_MONTH, -15);
			// endShift.add(Calendar.DAY_OF_MONTH, -20);
			// break;
			// case ("5"):
			// startShift.add(Calendar.DAY_OF_MONTH, -20);
			// endShift.add(Calendar.DAY_OF_MONTH, -25);
			// break;
			// case ("6"):
			// startShift.add(Calendar.DAY_OF_MONTH, -25);
			// endShift.add(Calendar.DAY_OF_MONTH, -30);
			// break;
			// case ("7"):
			// startShift.add(Calendar.DAY_OF_MONTH, -30);
			// endShift.add(Calendar.DAY_OF_MONTH, -35);
			// break;
			// case ("8"):
			// startShift.add(Calendar.DAY_OF_MONTH, -35);
			// endShift.add(Calendar.DAY_OF_MONTH, -40);
			// break;
			// case ("9"):
			// startShift.add(Calendar.DAY_OF_MONTH, -40);
			// endShift.add(Calendar.DAY_OF_MONTH, -45);
			// break;
			// case ("10"):
			// startShift.add(Calendar.DAY_OF_MONTH, -45);
			// endShift.add(Calendar.DAY_OF_MONTH, -50);
			// break;
			// }

			SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
			String incidentDate = "";

			RetrieveIncidentManagementCTSListResponse response = stub.retrieveIncidentManagementCTSList(request);
			IncidentManagementCTSInstanceType[] incidents = response.getInstance();
			// incidents.length
			if (incidents != null) {
				for (IncidentManagementCTSInstanceType incident : incidents) {
					if (incident.getAssignmentGroup() != null && incident.getOpenedBy() != null) {
						if ("CTS".equalsIgnoreCase(incident.getAssignmentGroup().get_value())
								&& "integrationCTS".equalsIgnoreCase(incident.getOpenedBy().get_value())) {
							Calendar tecketCal = incident.getOpenTime().get_value();
							incidentDate = sdf.format(tecketCal.getTime());
							if (selectedValue.trim().equals("Open")
									&& "Open".equalsIgnoreCase(incident.getStatusOpen().get_value())) {
								JSONObject obj = new JSONObject();
								// obj.put("rowNo",++i);
								obj.put("IncidentID", incident.getIncidentID().get_value());
								String descriptionVal = "";
								for (int i = 0; i < incident.getDescription().getDescription().length; i++) {
									descriptionVal += incident.getDescription().getDescription()[i].get_value()
											+ "<br>";
								}
								obj.put("Description", descriptionVal);
								if ("Open".equalsIgnoreCase(incident.getStatusOpen().get_value())) {
									obj.put("StatusOpen", "مفتوح");
								} else if ("Closed".equalsIgnoreCase(incident.getStatusOpen().get_value())) {
									obj.put("StatusOpen", "مغلق");
								}

								switch (incident.getStatus().get_value()) {
								case ("Categorize"):
									obj.put("Status", "في مرحلة التصنيف");
									break;
								case ("Work In Progress"):
									obj.put("Status", "جاري العمل");
									break;
								case ("Pending Customer"):
									obj.put("Status", "في الإنتظار");
									break;
								case ("Pending Evidence"):
									obj.put("Status", "في الإنتظار");
									break;
								case ("Pending Vendor"):
									obj.put("Status", "في الإنتظار");
									break;
								case ("Pending Other"):
									obj.put("Status", "في الإنتظار");
									break;
								case ("Resolved"):
									obj.put("Status", "تم الحل");
									break;
								}

								String solutionVal = "";
								if (incident.getSolution() != null) {
									for (int i = 0; i < incident.getSolution().getSolution().length; i++) {
										solutionVal += incident.getSolution().getSolution()[i].get_value() + "<br>";
									}
								}
								obj.put("Solution", incident.getSolution() == null ? "" : solutionVal);
								// obj.put("Solution", incident.getSolution() ==
								// null ? ""
								// :
								// incident.getSolution().getSolution()[0].get_value());
								obj.put("IncidentDate", incidentDate);
								jsonArray.put(obj);
							} else if (selectedValue.trim().equals("Closed")
									&& "Closed".equalsIgnoreCase(incident.getStatusOpen().get_value())) {

								// if (!tecketCal.after(startShift) &&
								// tecketCal.after(endShift)) {
								JSONObject obj = new JSONObject();
								// obj.put("rowNo",++i);
								obj.put("IncidentID", incident.getIncidentID().get_value());
								String descriptionVal = "";
								for (int i = 0; i < incident.getDescription().getDescription().length; i++) {
									descriptionVal += incident.getDescription().getDescription()[i].get_value()
											+ "<br>";
								}
								obj.put("Description", descriptionVal);
								if ("Open".equalsIgnoreCase(incident.getStatusOpen().get_value())) {
									obj.put("StatusOpen", "مفتوح");
								} else if ("Closed".equalsIgnoreCase(incident.getStatusOpen().get_value())) {
									obj.put("StatusOpen", "مغلق");
								}

								switch (incident.getStatus().get_value()) {
								case ("Categorize"):
									obj.put("Status", "في مرحلة التصنيف");
									break;
								case ("Work In Progress"):
									obj.put("Status", "جاري العمل");
									break;
								case ("Pending Customer"):
									obj.put("Status", "في الإنتظار");
									break;
								case ("Pending Evidence"):
									obj.put("Status", "في الإنتظار");
									break;
								case ("Pending Vendor"):
									obj.put("Status", "في الإنتظار");
									break;
								case ("Pending Other"):
									obj.put("Status", "في الإنتظار");
									break;
								case ("Resolved"):
									obj.put("Status", "تم الحل");
									break;
								}

								String solutionVal = "";
								if (incident.getSolution() != null) {
									for (int i = 0; i < incident.getSolution().getSolution().length; i++) {
										solutionVal += incident.getSolution().getSolution()[i].get_value() + "<br>";
									}
								}
								obj.put("Solution", incident.getSolution() == null ? "" : solutionVal);
								// obj.put("Solution", incident.getSolution() ==
								// null ? ""
								// :
								// incident.getSolution().getSolution()[0].get_value());
								obj.put("IncidentDate", incidentDate);
								jsonArray.put(obj);
							}

						}
					}
				}
			}
			sortedJsonArray = this.sortJArray(jsonArray);

		} catch (

		Exception ex) {
			ex.getMessage();
			ex.printStackTrace();
		}
		return sortedJsonArray;
	}

	private JSONArray sortJArray(JSONArray jsonArray) {
		List<JSONObject> jsonValues = new ArrayList<JSONObject>();
		JSONArray sortedJsonArray = new JSONArray();
		try {
			for (int j = 0; j < jsonArray.length(); j++) {

				jsonValues.add(jsonArray.getJSONObject(j));

			}
			Collections.sort(jsonValues, new Comparator<JSONObject>() {
				// You can change "Name" with "ID" if you want to sort by ID
				private static final String KEY_NAME = "IncidentID";

				@Override
				public int compare(JSONObject a, JSONObject b) {
					String valA = new String();
					String valB = new String();

					try {
						valA = (String) a.get(KEY_NAME);
						valB = (String) b.get(KEY_NAME);
					} catch (JSONException e) {
						// do something
					}

					// return valA.compareTo(valB);
					// if you want to change the sort order, simply use the
					// following:
					return -valA.compareTo(valB);
				}
			});

			for (int k = 0; k < jsonArray.length(); k++) {
				sortedJsonArray.put(jsonValues.get(k));
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return sortedJsonArray;
	}

	// public static void main(String[] args) {
	//
	// getIncidents();
	// }

}
