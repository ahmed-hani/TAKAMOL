package ects.cls.bo.workflow_management.v3.workflow.dto;

import java.util.HashSet;
import java.util.Set;

public class Node {
	private int id;
	private String label;
	private String value;
	private int x;
	private int y;
	private boolean isConditional;
	private boolean startNode;
	private boolean endNode;

	private Set<Connection> sourceConnections = new HashSet<>();
	private Set<Connection> targetConnections = new HashSet<>();

	public Node(int id, String label, String value, int x, int y, boolean isConditional, boolean startNode,
			boolean endNode) {
		this.id = id;
		this.label = label;
		this.value = value;
		this.x = x;
		this.y = y;
		this.isConditional = isConditional;
		this.startNode = startNode;
		this.endNode = endNode;
	}

	public int getId() {
		return id;
	}

	public String getLabel() {
		return label;
	}

	public String getValue() {
		return value;
	}

	public boolean isConditional() {
		return isConditional;
	}

	public boolean isStartNode() {
		return startNode;
	}

	public boolean isEndNode() {
		return endNode;
	}

	public Set<Connection> getSourceConnections() {
		return sourceConnections;
	}

	public Set<Connection> getTargetConnections() {
		return targetConnections;
	}

	public void addSourceConnection(Connection connection) {
		sourceConnections.add(connection);
	}

	public void addTargetConnection(Connection connection) {
		targetConnections.add(connection);
	}

	@Override
	public String toString() {
		return "Node [id=" + id + ", label=" + label + ", value=" + value + ", x=" + x + ", y=" + y + ", isConditional="
				+ isConditional + ", startNode=" + startNode + ", endNode=" + endNode + ", sourceConnections="
				+ sourceConnections + ", targetConnections=" + targetConnections + "]";
	}

}
