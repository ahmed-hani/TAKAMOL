var instance
var _addEndpoints
var currentElementId = null
var flowchartId = 0

jsPlumb.ready(function() {

	instance = instance = jsPlumb.newInstance({
		// default drag options
		dragOptions: { cursor: "pointer", zIndex: 2000, grid: [20, 20], containment: true  },
		// the overlays to decorate each connection with.  note that the label overlay uses a function to generate the label text; in this
		// case it returns the "labelText" member that we set on each connection in the "init" method below.
		connectionOverlays: [
			{
				type: "Arrow",
				options: {
					location: 1,
					visible: true,
					width: 11,
					length: 11,
					id: "ARROW",

				}
			},
			{
				type: "Label",
				options: {
					location: 0.1,
					id: "label",
					cssClass: "aLabel",

				}
			}
		],
		container: canvas
	});

	// this is the paint style for the connecting lines..
	var connectorPaintStyle = {
		strokeWidth: 2,
		stroke: "#61B7CF",
		joinstyle: "round",
		outlineStroke: "white",
		outlineWidth: 2
	},
		// .. and this is the hover style.
		connectorHoverStyle = {
			strokeWidth: 3,
			stroke: "#216477",
			outlineWidth: 5,
			outlineStroke: "white"
		},
		endpointHoverStyle = {
			fill: "#216477",
			stroke: "#216477"
		},
		// the definition of source endpoints (the hollow ones)
		sourceEndpoint = {
			endpoint: "Dot",
			paintStyle: {
				stroke: "#7AB02C",
				fill: "transparent",
				radius: 7,
				strokeWidth: 1
			},
			source: true,
			connector: { type: "Flowchart", options: { stub: [40, 60], gap: 10, cornerRadius: 5, alwaysRespectStubs: true } },
			connectorStyle: connectorPaintStyle,
			hoverPaintStyle: endpointHoverStyle,
			connectorHoverStyle: connectorHoverStyle,
			anchor: "Continuous",
			parameters: {
				type: "send"
			},
			overlays: [
				{
					type: "Label",
					options: {
						location: [0.5, 1.5],
						cssClass: "endpointSourceLabel",
						visible: true
					}
				}
			]
		},
		falseSourceEndpoint = {
			endpoint: "Dot",
			paintStyle: {
				stroke: "#F00",
				fill: "transparent",
				radius: 7,
				strokeWidth: 1
			},
			source: true,
			connector: { type: "Flowchart", options: { stub: [40, 60], gap: 10, cornerRadius: 5, alwaysRespectStubs: true } },
			connectorStyle: connectorPaintStyle,
			hoverPaintStyle: endpointHoverStyle,
			connectorHoverStyle: connectorHoverStyle,
			anchor: "Continuous",
			parameters: {
				type: "deny"
			},
			overlays: [
				{
					type: "Label",
					options: {
						location: [0.5, 1.5],
						cssClass: "endpointSourceLabel",
						visible: true
					}
				}
			]
		},

		// the definition of target endpoints (will appear when the user drags a connection)
		targetEndpoint = {
			endpoint: "Dot",
			paintStyle: { fill: "#7AB02C", radius: 7 },
			hoverPaintStyle: endpointHoverStyle,
			maxConnections: -1,
			dropOptions: { hoverClass: "hover", activeClass: "active" },
			target: true,
			anchor: "Continuous",
			parameters: {
				type: "accept"
			},
			overlays: [
				{ type: "Label", options: { location: [0.5, -0.5], cssClass: "endpointTargetLabel", visible: true } }
			]
		},
		init = function(connection) {
			connection.getOverlay("label").setLabel(connection.source.id.substring(15) + "-" + connection.target.id.substring(15));
		};

	_addEndpoints = function(toId, data) {
		var el = $("#" + toId).get(0)
		if (!data.endNode) {
			var sourceUUID = toId + "-send";
			instance.addEndpoint(el, sourceEndpoint, {
				anchor: "Right", uuid: sourceUUID
			});
		}
		if (!data.startNode) {
			var targetUUID = toId + "-accept";
			instance.addEndpoint(el, targetEndpoint, { anchor: "Left", uuid: targetUUID });
		}
		// adds deny - reject endpoint
		if (data.isConditional) {
			var denyUUID = toId + "-deny";
			instance.addEndpoint(el, falseSourceEndpoint, {
				anchor: "Top", uuid: denyUUID
			});
		}
	};

	// suspend drawing and initialise.
	instance.batch(function() {

		// listen for new connections; initialise them the same way we initialise the connections at startup.
		instance.bind("connection", function(connInfo, originalEvent) {
			init(connInfo.connection);
		});


		//

		//
		// listen for clicks on connections, and offer to delete connections on click.
		//
		instance.bind("click", function(conn, originalEvent) {
			if (confirm("Delete connection from " + conn.source.id + " to " + conn.target.id + "?")) {
				instance.deleteConnection(conn);
			}
		});

		instance.bind("connection:dblclick", function(connection) {
			currentElementId = connection
			$("#connection_cc_setting").prop("checked", connection.parameters.isCC === true)
			// `$("#connection-modal").modal()
		});

		instance.bind("connection:drag", function(connection) {
			console.log("connection " + connection.id + " is being dragged. suspendedElement is ", connection.suspendedElement, " of type ", connection.suspendedElementType);
		});

		instance.bind("connection:move", function(params) {
			console.log("connection " + params.connection.id + " was moved");
		});

		instance.bind("connection:abort", function(connection) {
			console.log("connection aborted " + connection);
		});
		instance.bind("element:click", function(element) {
			currentElementId = element.id
		})
		instance.bind("element:dblclick", function(element) {
			currentElementId = element.id
			var data = $(element).data()
			if (data.startNode || data.endNode) return;
			if (data.isConditional) {
				var value = $("#" + currentElementId).data("value")
				$("#operator-condition").val(value)
				$("#expression-modal").modal("show")
			} else {
				var value = $("#" + currentElementId).data("value")
				$("#department-modal").modal("show")
				$("#operator_department").val(value).change()

			}
		})
	});

	$("#operator_department").select2()
});
function updateLabel(elementId, value) {
	$("#" + elementId + "-text").text(value)
	$("#" + elementId).data("label", value)
}
function updateConditional() {
	var element = $("#" + currentElementId)
	var value = $("#operator-condition").val()
	$("#expression-modal").modal("hide")
	element.data("value", value);
}
function updateDepartment() {
	var element = $("#" + currentElementId)
	var select = $("#operator_department")
	var data = select.select2("data")
	var value = data[0].id
	var text = data[0].text
	$("#department-modal").modal("hide")
	element.data("value", value);
	updateLabel(currentElementId, text)
}
function updateConnectionSettings() {
	var element = currentElementId
	var value = $("#connection_cc_setting").prop("checked")
	element.parameters.isCC = value

	$("#connection-modal").modal("hide")
}

function createFlowChartNode(options) {
	if (options.id) {
		flowchartId = options.id
	} else {
		flowchartId++
	}
	var cs = "window jtk-node new-node-placement"
	if (options.isConditional) {
		cs += " flowchart-conditional";
	}
	var nodeId = `flowchart-node-${flowchartId}`
	var html = `
    <strong id=${nodeId + "-text"}>${options.label}</strong>
    <br/>
    <br/>
    `
	var div = $("<div></div>"); // Create a new div element using jQuery
	div.attr("id", nodeId); // Set the id attribute
	div.addClass(cs); // Add the class attribute
	div.html(html); // Set the HTML content
	div.data("id", flowchartId)
	div.data("value", options.value)
	div.data("label", options.label)
	div.data("isConditional", options.isConditional)
	div.data("startNode", options.startNode == true)
	div.data("endNode", options.endNode == true)
	if (options.x && options.y) {
//		div.css("left", options.x)
//		div.css("top", options.y)
const canvasWidth = $(canvas).width();
const canvasHeight = $(canvas).height();

const safeX = Math.max(0, Math.min(options.x, canvasWidth - 150)); // 150 = تقريبًا عرض العنصر
const safeY = Math.max(0, Math.min(options.y, canvasHeight - 100)); // 100 = تقريبًا ارتفاع العنصر

div.css("left", safeX);
div.css("top", safeY);
	}
	// Append the created div to the canvas using jQuery
	$(canvas).append(div);
	if (options.isConditional) {
		updateLabel(nodeId, "Action " + flowchartId)
	} else {
		updateLabel(nodeId, options.label || options.value || "Blank")
	}

	instance.batch(function() {
		_addEndpoints(nodeId, options)
	})

}
function createNewNode(isConditional) {
	var data = {
		isConditional: isConditional,
	}
	createFlowChartNode(data)
}
function deleteSelectedNode() {
	var selector = "#" + currentElementId
	var el = $(selector)
	data = el.data()
	if (data.startNode || data.endNode) return;
	instance.deleteConnectionsForElement(el.get(0))
	el.remove()
	console.log("Removed: " + selector)
}
function getFlowChartJson() {
	var nodes = [];
	var connections = [];

	// Iterate through endpoints to collect nodes and connections
	$("#canvas > .window").each(function() {
		var element = $(this)
		var data = element.data()
		var offset = element.offset()
		var node = {
			...data,
			x: offset.left,
			y: offset.top
		}
		nodes.push(node);

	});

	var nodeConnections = instance.getConnections();
	nodeConnections.forEach(function(connection) {
		var source = connection.source
		var target = connection.target
		var sourceData = $(source).data()
		var targetData = $(target).data()
		const endpoints = connection.endpoints;
		var connectionInfo = {
			source: sourceData.id,
			target: targetData.id,
			sourceType: endpoints[0].parameters.type,
			targetType: endpoints[1].parameters.type,
			isCC: connection.parameters.isCC === true
		};
		connections.push(connectionInfo);
	});


	// Combine nodes and connections into a single object
	var flowchartData = {
		nodes: nodes,
		connections: connections
	};

	return flowchartData;
}

function buildFlowChartFromJson(data) {
	flowchartId = 0
	instance.batch(function() {
		instance.reset()
		data.nodes.forEach(function(node) {
			createFlowChartNode(node);
		});
		data.connections.forEach(function(connection) {
			var sourceNodeId = `flowchart-node-${connection.source}-${connection.sourceType}`
			var targetNodeId = `flowchart-node-${connection.target}-${connection.targetType}`
			var establishedConnection = instance.connect({ uuids: [sourceNodeId, targetNodeId] });
			establishedConnection.parameters.isCC = connection.isCC === true
		})
		instance.repaintEverything();

	})

}

