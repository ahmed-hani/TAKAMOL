package ects.cls.bo.template_management;

import java.io.Serializable;

public class TemplateRights implements Serializable {

	public final static String TABLE_NAME = "CTS_TEMPLATE_RIGHTS";

	private Long dkey;
	private Long roleId;
	private Long templateId;
	private String create;
	private String reply;

	public TemplateRights() {
	}

	public TemplateRights(Long roleId, Long templateId, String create, String reply) {
		super();
		this.roleId = roleId;
		this.templateId = templateId;
		this.create = create;
		this.reply = reply;
	}

	public Long getDkey() {
		return dkey;
	}

	public void setDkey(Long dkey) {
		this.dkey = dkey;
	}

	public Long getRoleId() {
		return roleId;
	}

	public void setRoleId(Long roleId) {
		this.roleId = roleId;
	}

	public Long getTemplateId() {
		return templateId;
	}

	public void setTemplateId(Long templateId) {
		this.templateId = templateId;
	}

	public String getCreate() {
		return create;
	}

	public void setCreate(String create) {
		this.create = create;
	}

	public String getReply() {
		return reply;
	}

	public void setReply(String reply) {
		this.reply = reply;
	}

}
