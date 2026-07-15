package ects.cls.bo.workflow_management.v2;

public class ForwardedNode {
	private Connection connection;
	private Node source;

	public ForwardedNode(Node source, Connection connection) {
		this.source = source;
		this.connection = connection;
	}

	public Connection getConnection() {
		return connection;
	}

	public Node getSource() {
		return source;
	}
}
