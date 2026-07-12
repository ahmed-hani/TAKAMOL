package ects.cls.bo.workflow_management.v3.workflow.dto;

public class Connection {
	private Node source;
	private Node target;
	private String type;
	private boolean isCC;

	public Connection(Node source, Node target, String type, boolean isCC) {
		this.source = source;
		this.target = target;
		this.type = type;
		this.isCC = isCC;
	}

	public Node getSource() {
		return source;
	}

	public Node getTarget() {
		return target;
	}

	public String getType() {
		return type;
	}

	public boolean isCC() {
		return isCC;
	}

	@Override
	public String toString() {
		return "Connection [source=" + source + ", target=" + target + ", type=" + type + ", isCC=" + isCC + "]";
	}

}
