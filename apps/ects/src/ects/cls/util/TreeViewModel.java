package ects.cls.util;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class TreeViewModel implements Serializable {

	private String id;
	private String parent;
	private String text;
	private String dkey;
	private String icon;
	private String name;
	private String type;
	private String checked;
	//======================
	private boolean disabled;
	private boolean disabledCheck;
	private String isContact;
	private String forGrouping;
	private String structureReceiver;
	private String structureSender;

	//======================
	private boolean lazyLoad;
	private boolean selectable;
	private List<TreeViewModel> nodes;

	public TreeViewModel() {
		this.nodes = new ArrayList<TreeViewModel>();
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getParent() {
		return parent;
	}

	public void setParent(String parent) {
		this.parent = parent;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	public String getDkey() {
		return dkey;
	}

	public void setDkey(String dkey) {
		this.dkey = dkey;
	}

	public String getIcon() {
		return icon;
	}

	public void setIcon(String icon) {
		this.icon = icon;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getChecked() {
		return checked;
	}

	public void setChecked(String checked) {
		this.checked = checked;
	}

	public boolean isLazyLoad() {
		return lazyLoad;
	}

	public void setLazyLoad(boolean lazyLoad) {
		this.lazyLoad = lazyLoad;
	}

	public boolean isSelectable() {
		return selectable;
	}

	public void setSelectable(boolean selectable) {
		this.selectable = selectable;
	}

	public List<TreeViewModel> getNodes() {
		return nodes;
	}

	public void setNodes(List<TreeViewModel> nodes) {
		this.nodes = nodes;
	}

	public boolean isDisabled() {
		return disabled;
	}

	public void setDisabled(boolean disabled) {
		this.disabled = disabled;
	}
	
	public boolean isDisabledCheck() {
		return disabledCheck;
	}
	
	public void setDisabledCheck(boolean disabledCheck) {
		this.disabledCheck = disabledCheck;
	}

	public String getStructureReceiver() {
		return structureReceiver;
	}

	public void setStructureReceiver(String structureReceiver) {
		this.structureReceiver = structureReceiver;
	}

	public String getStructureSender() {
		return structureSender;
	}

	public void setStructureSender(String structureSender) {
		this.structureSender = structureSender;
	}

	public String getIsContact() {
		return isContact;
	}

	public void setIsContact(String isContact) {
		this.isContact = isContact;
	}

	public String getForGrouping() {
		return forGrouping;
	}

	public void setForGrouping(String forGrouping) {
		this.forGrouping = forGrouping;
	}



}