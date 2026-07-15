package ects.cls.bo.workflow_management.v3.workflow.dto;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import ects.cls.bo.workflow_management.v3.workflow.metadata.Metadata;

public class Workflow {
	private Map<Integer, Node> nodes = new HashMap<>();
	private Map<Integer, Integer> departmentToNodeMapper = new HashMap<>();
	String folderId; 
	String transferId;

	public Workflow(String id, JSONObject data, String folderId, String transferId) {
		System.out.println("workflow id: " + id);
		this.folderId = folderId;
		this.transferId = transferId;
		try {
			JSONArray nodesObjects = data.getJSONArray("nodes");
			JSONArray connectionsObjects = data.getJSONArray("connections");

			for (int i = 0; i < nodesObjects.length(); i++) {
				JSONObject nodeObject = nodesObjects.getJSONObject(i);
				int nodeId = nodeObject.getInt("id");
				nodes.put(nodeId, mapNode(nodeObject));
			}

			for (int i = 0; i < connectionsObjects.length(); i++) {
				JSONObject connectionObject = connectionsObjects.getJSONObject(i);
				mapConnection(connectionObject);
			}
		} catch (JSONException e) {
			e.printStackTrace();
		}
	}

	public Node getCurrentNode(int nodeId) {
		return nodes.get(nodeId);
	}

	public Node getNextNode(int nodeId) {
		Node currentNode = getCurrentNode(nodeId);
		if (currentNode == null) {
			return null; // Node not found
		}

		// Get the source connections of the current node
		Set<Connection> sourceConnections = currentNode.getSourceConnections();
		if (sourceConnections.isEmpty()) {
			return null; // No outgoing connections, no next node
		}

		// Get the next node from the first connection
		Connection nextConnection = sourceConnections.iterator().next();
		Node nextNode = nextConnection.getTarget();

		// Check if the next node is conditional
		if (nextNode.isConditional()) {
			// Get the source connections of the next (conditional) node
			Set<Connection> actionConnections = nextNode.getSourceConnections();
			if (actionConnections.isEmpty()) {
				return null; // No outgoing connections, no next node
			}

			// Iterate through connections to find the appropriate one
			boolean conditionResult = evaluateCondition(nextNode.getValue());
			for (Connection actionNextConnection : actionConnections) {
				if (conditionResult && "send".equalsIgnoreCase(actionNextConnection.getType())) {
					return actionNextConnection.getTarget(); // Condition is true and type is 'send'
				} else if (!conditionResult && "deny".equalsIgnoreCase(actionNextConnection.getType())) {
					return actionNextConnection.getTarget(); // Condition is false and type is 'deny'
				}
			}

			// If no 'send' or 'deny' connection matched, handle the fallback here
			return actionConnections.iterator().next().getTarget(); // Default to first connection's target
		} else {
			return nextNode; // If the next node is not conditional, return it directly
		}
	}

	public Node getPreviousNode(int nodeId) {
		Node targetNode = getCurrentNode(nodeId);
		if (targetNode == null) {
			return null; // Node not found
		}

		Node previousNode = null;

		// Loop to find the first non-conditional previous node
		while (targetNode != null) {
			previousNode = null;

			// Iterate through all nodes to find one that has the current node as a target
			for (Node node : nodes.values()) {
				for (Connection connection : node.getSourceConnections()) {
					if (connection.getTarget().equals(targetNode)) {
						previousNode = node;
						break;
					}
				}
				if (previousNode != null) {
					break;
				}
			}

			// If no previous node was found, return null
			if (previousNode == null) {
				return null; // No previous node found (might be the start node)
			}

			// If the previous node is not conditional, return it
			if (!previousNode.isConditional()) {
				return previousNode;
			}

			// If the previous node is conditional, continue searching from this node
			targetNode = previousNode;
		}

		return null; // Fallback, should never reach here
	}

	public boolean isStartNode(int nodeId) {
		Node node = getCurrentNode(nodeId);
		return node != null && node.isStartNode();
	}

	public boolean isEndNode(int nodeId) {
		Node node = getCurrentNode(nodeId);
		return node != null && node.isEndNode();
	}

	private boolean evaluateCondition(String condition) {
		Metadata md = new Metadata();
		return md.handleCondition(condition, this.folderId, this.transferId);
	}

	private Connection mapConnection(JSONObject connectionObject) throws JSONException {
		int sourceId = connectionObject.getInt("source");
		int targetId = connectionObject.getInt("target");
		boolean isCC = connectionObject.getBoolean("isCC");
		String connectionType = connectionObject.getString("sourceType");
		Node sourceNode = nodes.get(sourceId);
		Node targetNode = nodes.get(targetId);
		Connection connection = new Connection(sourceNode, targetNode, connectionType, isCC);
		sourceNode.addSourceConnection(connection);
		targetNode.addTargetConnection(connection);
		return connection;
	}

	private Node mapNode(JSONObject nodeObject) throws JSONException {
		int id = nodeObject.getInt("id");
		String label = nodeObject.getString("label");
		String value = nodeObject.has("value") ? nodeObject.getString("value") : null;

		int x = nodeObject.getInt("x");
		int y = nodeObject.getInt("y");
		boolean isConditional = nodeObject.has("isConditional") && nodeObject.getBoolean("isConditional");

		boolean startNode = nodeObject.getBoolean("startNode");
		boolean endNode = nodeObject.getBoolean("endNode");

		if (!isConditional && value != null) {
			departmentToNodeMapper.put(Integer.parseInt(value), id);
		}
		if (startNode) {
			value = "start";
		}
		return new Node(id, label, value, x, y, isConditional, startNode, endNode);
	}
}

//	public static void main(String[] args) throws JSONException {
//		String jsonData = "{...}"; // JSON data here
//		JSONObject jsonObject = new JSONObject(jsonData);
//
//		Workflow workflow = new Workflow("workflow1", jsonObject);
//
//		// Example usage
//		int currentNodeId = 3;
//
//		Node currentNode = workflow.getCurrentNode(currentNodeId);
//		Node nextNode = workflow.getNextNode(currentNodeId);
//		Node previousNode = workflow.getPreviousNode(currentNodeId);
//
//		boolean isStart = workflow.isStartNode(currentNodeId);
//		boolean isEnd = workflow.isEndNode(currentNodeId);
//
//		System.out.println("Current Node: " + currentNode.getLabel());
//		System.out.println("Next Node: " + (nextNode != null ? nextNode.getLabel() : "None"));
//		System.out.println("Previous Node: " + (previousNode != null ? previousNode.getLabel() : "None"));
//		System.out.println("Is Start Node: " + isStart);
//		System.out.println("Is End Node: " + isEnd);
//	}

//public Node getNextNode(int nodeId) {
//Node currentNode = getCurrentNode(nodeId);
//if (currentNode == null) {
//	return null;
//}
//
//// Get the source connections of the current node
//Set<Connection> sourceConnections = currentNode.getSourceConnections();
//if (sourceConnections.isEmpty()) {
//	return null;
//}
//
//// Handle conditional nodes
//for (Connection connection : sourceConnections) {
//	if (connection.getSource().isConditional()) {
//		// Implement your condition check logic here
//		if (evaluateCondition(connection.getSource().getValue())) {
//			return connection.getTarget();
//		} else {
//			return connection.getSource();
//		}
//	} else {
//		return connection.getTarget();
//	}
//}
//return null;
//}

//public Node getPreviousNode(int nodeId) {
//Node targetNode = getCurrentNode(nodeId);
//if (targetNode == null) {
//	return null;
//}
//
//for (Node node : nodes.values()) {
//	for (Connection connection : node.getSourceConnections()) {
//		if (connection.getTarget().equals(targetNode)) {
//			return node;
//		}
//	}
//}
//
//return null;
//}
