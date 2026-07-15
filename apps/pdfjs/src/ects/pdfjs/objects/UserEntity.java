package ects.pdfjs.objects;

import java.sql.ResultSet;
import java.sql.SQLException;

public class UserEntity {
	private String Code;
	private String ForGrouping;
	private String FullName;
	private String FullNameAr;
	private String GctId;
	private String Id;
	private String IsContact;
	private String IsCustomStructure;
	private String IsDefaultSender;
	private String ParentId;
	private String PrivacyLevel;
	private String StructureReceiver;
	private String StructureSender;
	private String Type;
	private String Disabled;
	private String roleNumber;
	
	public String getCode() {
		return this.Code;
	}

	public void setCode(String code) {
		this.Code = code;
	}

	public String getForGrouping() {
		return this.ForGrouping;
	}

	public void setForGrouping(String forGrouping) {
		this.ForGrouping = forGrouping;
	}

	public String getFullName() {
		return this.FullName;
	}

	public void setFullName(String fullName) {
		this.FullName = fullName;
	}

	public String getFullNameAr() {
		return this.FullNameAr;
	}

	public void setFullNameAr(String fullNameAr) {
		this.FullNameAr = fullNameAr;
	}

	public String getGctId() {
		return this.GctId;
	}

	public void setGctId(String gctId) {
		this.GctId = gctId;
	}

	public String getId() {
		return this.Id;
	}

	public void setId(String id) {
		this.Id = id;
	}

	public String getIsContact() {
		return this.IsContact;
	}

	public void setIsContact(String isContact) {
		this.IsContact = isContact;
	}

	public String getIsCustomStructure() {
		return this.IsCustomStructure;
	}

	public void setIsCustomStructure(String isCustomStructure) {
		this.IsCustomStructure = isCustomStructure;
	}

	public String getIsDefaultSender() {
		return this.IsDefaultSender;
	}

	public void setIsDefaultSender(String isDefaultSender) {
		this.IsDefaultSender = isDefaultSender;
	}

	public String getParentId() {
		return this.ParentId;
	}

	public void setParentId(String parentId) {
		this.ParentId = parentId;
	}

	public String getPrivacyLevel() {
		return this.PrivacyLevel;
	}

	public void setPrivacyLevel(String privacyLevel) {
		this.PrivacyLevel = privacyLevel;
	}

	public String getStructureReceiver() {
		return this.StructureReceiver;
	}

	public void setStructureReceiver(String structureReceiver) {
		this.StructureReceiver = structureReceiver;
	}

	public String getStructureSender() {
		return this.StructureSender;
	}

	public void setStructureSender(String structureSender) {
		this.StructureSender = structureSender;
	}

	public String getType() {
		return this.Type;
	}

	public void setType(String type) {
		this.Type = type;
	}

	public UserEntity() {
	}

	
public UserEntity(ResultSet rs, String forUsersOnly) throws SQLException {
		
		String parentId = "";//rs.getString("ROLEKEY");
		String id = rs.getString("USERKEY");
		if (!parentId.isEmpty()) {
			id = parentId + "_" + id;
		}
		this.Code = rs.getString("USERCODE");
		this.ForGrouping = "false";
		this.FullName = rs.getString("FULL_NAME_EN");
		this.FullNameAr = rs.getString("FULL_NAME_AR");
//		this.GctId = rs.getString("USERROLESKEY");
		this.GctId = rs.getString("USERKEY");
		this.Id = id;
		this.IsContact = "true";
		this.IsCustomStructure = "false";
		this.IsDefaultSender = null;
		this.ParentId = parentId;
		//this.PrivacyLevel = rs.getString("PRIVACY");
	//	this.StructureReceiver = rs.getString("STRUC_RECEIVER");
	//	this.StructureSender = rs.getString("STRUC_SENDER");
		this.Type = "User";
	//	this.roleNumber = rs.getString("ROLE_DESCRIPTION");
	}
	
	
	
}
