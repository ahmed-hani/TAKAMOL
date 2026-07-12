package ects.cls.bo.workflow_management.v2;

public class Connection {
	private Node source;
	private Node target;
	private ConnectionType connectionType;
	private boolean isCC;

	public Connection(Node source, Node target, ConnectionType type, boolean isCC) {
		this.source = source;
		this.target = target;
		this.connectionType = type;
		this.isCC = isCC;

	}
	
	public Connection(Node source, Node target, String type, boolean isCC) {
		this(source, target, ConnectionType.valueOf(type.toUpperCase()), isCC);
	}

	public Node getSource() {
		return source;
	}

	public void setSource(Node source) {
		this.source = source;
	}

	public Node getTarget() {
		return target;
	}

	public void setTarget(Node target) {
		this.target = target;
	}

	public ConnectionType getConnectionType() {
		return connectionType;
	}

	public void setConnectionType(ConnectionType connectionType) {
		this.connectionType = connectionType;
	}

	public boolean isCC() {
		return isCC;
	}
}