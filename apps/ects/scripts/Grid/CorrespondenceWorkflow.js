var ActionsUrlHidden = 'WorkflowManagementServlet?C=';
var visualTrackList = [];
var quickTrackList = [];
var visualTrackTable;
var quickTrackingTable;
var selectedId = 0;
var operatorI = 0;
var $flowchart = $('#Correspondenceflowchartworkspace');
var currentOperators = [];

function Text2Flow(data) {
	buildFlowChartFromJson(data)

}

function viewCorrespondenceWorkflow() {
	operatorI = 0;

	var folderId = globalRow.FOLDER_ID;
	var transferId = globalRow.TRANSFER_ID;
	$.ajax({
		type: "POST",
		url: ActionsUrlHidden + "getCorrespondenceWorkflowById&folderId=" + folderId + "&transferId=" + transferId
	}).then(function(result) {
		var workflow = result.workflow;
		var currentOperator = result.currentOperators;
		currentOperators = currentOperator;

		
		Text2Flow(workflow);
//		var operators = workflowData.operators;
//		var oparatorName = "";
//		for (var key in operators) {
//			if (operators.hasOwnProperty(key)) {
//				var strs = key.split("_");
//				if (strs.length == 3) {
//					var count = strs[2];
//					if (count >= operatorI) {
//						operatorI = +count + 1;
//					}
//				}
//			}
//			//			for(var i=0 ; i<currentOperator.length ; i++){
//			//				if (currentOperator[i] === key) {
//			//					oparatorName = operators[key].properties.title;
//			//					oparatorStyle = operators[key].left;
//			//					if ($(".flowchart-operator-title:contains('"  + oparatorName + "')").length) {
//			//						$(".flowchart-operator-title:contains('" + oparatorName + "')").addClass("oparatorActive");
//			//					}
//			//				}		
//			//			}
//		}

	}).fail(function(xhr) {
		alert(xhr);
	});
}