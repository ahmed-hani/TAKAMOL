package ects.cls.bo.workflow_management.v2;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Node {
	private int id;
	private boolean isConditional;
	private boolean startNode;
	private boolean endNode;
	private String label;
	private String value;
	private int x;
	private int y;
	private HashSet<Connection> sourceConnections;
	private HashSet<Connection> targetConnections;
	
	public Node(String value) {
		this.value = value;
	}
	
	public Node(int id, String label, String value, int x, int y, boolean isConditional, boolean startNode, boolean endNode) {
		this.id = id;
		this.isConditional = isConditional;
		this.startNode = startNode;
		this.endNode = endNode;
		this.label = label;
		this.value = value;
		this.x = x;
		this.y = y;
		this.sourceConnections = new HashSet<Connection>();
		this.targetConnections = new HashSet<Connection>();

	}
	

	public Node(int id, String label, String value, int x, int y, boolean isConditional, boolean startNode) {
		this(id, label, value, x, y, isConditional, startNode, false);
	}
	public Node(int id, String label, String value, int x, int y, boolean isConditional) {
		this(id, label, value, x, y, isConditional, false, false);
	}
	public Node(int id, String label, String value, int x, int y) {
		this(id, label, value, x, y, false, false, false);
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public boolean isConditional() {
		return isConditional;
	}

	public void setConditional(boolean isConditional) {
		this.isConditional = isConditional;
	}

	public boolean isStartNode() {
		return startNode;
	}

	public void setStartNode(boolean startNode) {
		this.startNode = startNode;
	}

	public boolean isEndNode() {
		return endNode;
	}

	public void setEndNode(boolean endNode) {
		this.endNode = endNode;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	public int getX() {
		return x;
	}

	public void setX(int x) {
		this.x = x;
	}

	public int getY() {
		return y;
	}

	public void setY(int y) {
		this.y = y;
	}

	
	public void addTargetConnection(Connection connection) {
		this.targetConnections.add(connection);	
	}
	
	public void addSourceConnection(Connection connection) {
		this.sourceConnections.add(connection);
	}
	
	public HashSet<Connection> getSourceConnections() {
		return sourceConnections;
	}

	public HashSet<Connection> getTargetConnections() {
		return targetConnections;
	}
	public boolean equals(Object obj) {
	    if (this == obj) {
	        return true;
	    }
	    if (obj == null || getClass() != obj.getClass()) {
	        return false;
	    }
	    Node other = (Node) obj;
	    return value == other.value;
	}
	@Override
	public int hashCode() {
		// TODO Auto-generated method stub
		return Objects.hash(id);
	}
}