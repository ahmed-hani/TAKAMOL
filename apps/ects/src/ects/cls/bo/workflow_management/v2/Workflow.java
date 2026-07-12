package ects.cls.bo.workflow_management.v2;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

//import org.apache.catalina.tribes.util.Arrays;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
/**
 * {
  "nodes": [
    {
      "id": 7,
      "label": "Start",
      "startNode": true,
      "endNode": false,
      "jtkManaged": "flowchart-node-7",
      "x": 120.19999694824219,
      "y": 159.25
    },
    {
      "id": 8,
      "label": "End",
      "startNode": false,
      "endNode": true,
      "jtkManaged": "flowchart-node-8",
      "x": 1152.699951171875,
      "y": 420.75
    },
    {
      "id": 9,
      "isConditional": false,
      "startNode": false,
      "endNode": false,
      "label": "AL",
      "jtkManaged": "flowchart-node-9",
      "value": "AL",
      "x": 648.7000122070312,
      "y": 126.75
    },
    {
      "id": 10,
      "isConditional": false,
      "startNode": false,
      "endNode": false,
      "label": "WY",
      "jtkManaged": "flowchart-node-10",
      "value": "WY",
      "x": 172.6999969482422,
      "y": 392.75
    },
    {
      "id": 11,
      "isConditional": true,
      "startNode": false,
      "endNode": false,
      "label": "Action 11",
      "jtkManaged": "flowchart-node-11",
      "value": "eqeq",
      "x": 525.7000122070312,
      "y": 392.75
    }
  ],
  "connections": [
    {
      "source": 7,
      "target": 10,
      "sourceType": "send",
      "targetType": "accept"
    },
    {
      "source": 10,
      "target": 11,
      "sourceType": "send",
      "targetType": "accept"
    },
    {
      "source": 11,
      "target": 8,
      "sourceType": "deny",
      "targetType": "accept"
    },
    {
      "source": 11,
      "target": 9,
      "sourceType": "send",
      "targetType": "accept"
    },
    {
      "source": 9,
      "target": 8,
      "sourceType": "send",
      "targetType": "accept"
    }
  ]
}
 */
public class Workflow {
	private Map<Integer, Node> nodes = new HashMap<>();
	private Map<Integer, Integer> departmentToNodeMapper = new HashMap<>();
	private String id;
	public Workflow(String id, JSONObject data) {
		this.id = id;
		try {
			JSONArray nodesObjects = data.getJSONArray("nodes");
			JSONArray connectionsObjects = data.getJSONArray("connections");
			for(int i = 0; i < nodesObjects.length(); i++) {
				JSONObject nodeObject = nodesObjects.getJSONObject(i);
				int nodeId = nodeObject.getInt("id");
				mapNode(nodeObject);
				nodes.put(nodeId, mapNode(nodeObject));

			}
			
			for(int i = 0; i < connectionsObjects.length(); i++) {
				JSONObject connectionObject = connectionsObjects.getJSONObject(i);
				mapConnection(connectionObject);
			}
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	}
	public String getId() {
		return id;
	}
	public Node getNode(int id) {
		return nodes.get(id);
	}
	public Map<Integer, Node> getNodes(int[] ids) {
		Map<Integer, Node> selected = new HashMap<Integer, Node>();
		for(int i = 0; i < ids.length; i++) {
			int id = ids[i];
			Node value = nodes.get(id);
			if(value == null) continue;
			selected.put(id, value);
		}
		return selected;
	} 
	public Node getNodeByValue(String value) {
		int iValue = Integer.parseInt(value);
		return nodes.get(departmentToNodeMapper.get(iValue));
	}
	private Connection mapConnection(JSONObject connectionObject) throws JSONException {
		int sourceId = connectionObject.getInt("source");
		int targetId = connectionObject.getInt("target");
		boolean isCC = connectionObject.getBoolean("isCC");
		String connectionType = connectionObject.getString("sourceType");
		Node sourceNode = nodes.get(sourceId);
		Node targetNode = nodes.get(targetId);
		String type = connectionType;
		Connection connection = new Connection(sourceNode, targetNode, type, isCC);
		sourceNode.addSourceConnection(connection);
		targetNode.addTargetConnection(connection);
		return connection;
	}
	private Node mapNode(JSONObject nodeObject) throws JSONException {
		int id = nodeObject.getInt("id");
		String label = nodeObject.getString("label");
		String value = null;
		if(nodeObject.has("value")) { 
			value = nodeObject.getString("value");
		}
		int x = nodeObject.getInt("x");
		int y = nodeObject.getInt("y");
		boolean isConditional = false;
		if(nodeObject.has("value")) { 
			isConditional = nodeObject.getBoolean("isConditional");

		}
		boolean startNode = nodeObject.getBoolean("startNode");
		boolean endNode = nodeObject.getBoolean("endNode");
		if(!isConditional && value != null) {
			departmentToNodeMapper.put(Integer.parseInt(value), id);
		}
		if(startNode) {
			value = "start";
		}
		return new Node(id, label, value, x, y, isConditional, startNode, endNode);
		
	}
}