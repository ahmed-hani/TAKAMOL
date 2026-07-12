var allRules = [];
var allFields;
var isListShown = false;
var folderPathControl;
var objectPathControl;
reloadFields();
function reloadFields() {
	var cttSelect = document.getElementById("contentTypes");
	var contentType = cttSelect.options[cttSelect.selectedIndex].value;

	var data = {
		contentTypeId : cttSelect.options[cttSelect.selectedIndex].getAttribute("cid"),
		s_cmd : 'contenttypemetafields'
	}
	CallWebMethod(
			"DMSC",
			data,
			function(retVal) {
				

				var rulesSelect = document.getElementById("rules");
				rulesSelect.innerHTML = "<option value='new' id='new'>${tr.NewRule}</option>";
				if (retVal.Rules[contentType]) {
					for (var i = 0; i < retVal.Rules[contentType].length; i++) {

						var opt = document.createElement('option');
						opt.value = retVal.Rules[contentType][i].HRO_NAMECode;
						opt.id = retVal.Rules[contentType][i].RULE_DKEY;
						opt.innerHTML = retVal.Rules[contentType][i].HRO_NAME
						rulesSelect.appendChild(opt);
						allRules[retVal.Rules[contentType][i].RULE_DKEY] = retVal.Rules[contentType][i]

					}
				}
				allFields = retVal.fields;

				$('#folderPath').selectize()[0].selectize.destroy();
				$('#objectPath').selectize()[0].selectize.destroy();
				folderPathControl = $('#folderPath').selectize({
					plugins : [ 'drag_drop', 'remove_button' ],
					persist : false,
					create : true,
					valueField : 'id',
					labelField : 'title',
					searchField : 'title',
					options : retVal.fields,
					render : {
						item : function(data, escape) {
							return '<div>' + escape(data.title) + '</div>';
						}
					}
				});
				objectPathControl = $('#objectPath').selectize({
					plugins : [ 'drag_drop', 'remove_button' ],
					persist : false,
					create : true,
					valueField : 'id',
					labelField : 'title',
					searchField : 'title',
					options : retVal.fields,
					render : {
						item : function(data, escape) {
							return '<div>' + escape(data.title) + '</div>';
						}
					}
				});

				LoadTree();
				if(rulesSelect.options[rulesSelect.selectedIndex].id != "new")
					ruleChange();
			}, function(fail) {
			});
}

function ruleChange() {
	folderPathControl[0].selectize.clear();
	objectPathControl[0].selectize.clear();
	var rulesSelect = document.getElementById("rules");
	var ruleCode = rulesSelect.options[rulesSelect.selectedIndex].id;
	if(ruleCode == "new")
	{
		$('#isRelative').prop('checked', false);
		$("#ruleName").val("");
		checkChange();
		return;
	}
	$("#destNode").attr("nodeId", allRules[ruleCode].HRO_NODEDEST);
	$("#destNode").text(allRules[ruleCode].NODEDESTPATH);
	
	if(allRules[ruleCode].HRO_NODENAME.InterpreterM == 'hdsext.Interpreter.InterpreterDMS' || allRules[ruleCode].HRO_NODENAME.InterpreterM == 'hdsext.Interpreter.InterpreterRecordDMS')
	{
		$('#isRelative').prop('checked', true);;
		checkChange();
	}

	$("#ruleName").val(allRules[ruleCode].HRO_NAME);
	$("#sqlRuleFiling").val(allRules[ruleCode].HRO_SQLRULE);
	var SplitedFolderPath = allRules[ruleCode].HRO_NODENAME.NodeName
			.split(allRules[ruleCode].HRO_SEPPATH);
	var FolderPathString = ""

	for (var k = 0; k < SplitedFolderPath.length; k++) {
		if (SplitedFolderPath[k] == "")
			continue;
		if (SplitedFolderPath[k].startsWith("node:"))
			continue;
		folderPathControl[0].selectize.addOption({
			id : SplitedFolderPath[k],
			title : SplitedFolderPath[k]
		});
		folderPathControl[0].selectize.addItem(SplitedFolderPath[k]);

	}

	objectPathControl[0].selectize.addOption({
		id : allRules[ruleCode].HRO_PATH.EltName,
		title : allRules[ruleCode].HRO_PATH.EltName
	});
	objectPathControl[0].selectize.addItem(allRules[ruleCode].HRO_PATH.EltName);

}

function saveRule() {
	var cttSelect = document.getElementById("contentTypes");
	var contentType = cttSelect.options[cttSelect.selectedIndex].getAttribute("cid");

	var rulesSelect = document.getElementById("rules");
	var ruleKey = rulesSelect.options[rulesSelect.selectedIndex].id;

	var modeSelect = document.getElementById("modeFiling");
	var mode = modeSelect.options[modeSelect.selectedIndex].value;
	
	if(folderPathControl[0].selectize.getValue() !="")
	{
		var data = {
			contentTypeId : contentType,
			ruleKey : ruleKey,
			mode : mode,
			dest : $("#destNode").attr("nodeId"),
			isRelative : $("#isRelative").is(':checked'),
			folderPath : folderPathControl[0].selectize.getValue(),
			objectPath : objectPathControl[0].selectize.getValue(),
			ruleName : $("#ruleName").val(),
			sqlRule : $("#sqlRuleFiling").val(),
			s_cmd : 'savemodifyrule'
		}
	
		CallWebMethod("DMSC", data, function(retVal) {
			alertMessage(resources_Finish, resources_OperationSucceeded,resources_Ok);
		}, function(response) {
			
			alertMessage(resources_Warning, response.responseText, resources_Ok);
		});
	}
	else
	{
		alertMessage(resources_Warning, "${tr.FolderNameMustNotBeEmpty}", resources_Ok);
	}
}

function deleteRule() {
	var rulesSelect = document.getElementById("rules");

	var ruleKey = rulesSelect.options[rulesSelect.selectedIndex].id;

	var data = {
		ruleKey : ruleKey,
		s_cmd : 'deleterule'
	}

	CallWebMethod("DMSC", data, function(retVal) {
		alertMessage(resources_Finish, resources_OperationSucceeded,resources_Ok);
		reloadFields();
	}, function(response) {
		
		alertMessage(resources_Warning, response.responseText, resources_Ok);
	});
}


function openTreeSlide() {
	if (!isListShown) {
		$("#jsChooseContainer").slideDown("medium");

		isListShown = true;
	} else {
		$("#jsChooseContainer").slideUp("medium");

		isListShown = false;
	}
}

function LoadTree() {
	$('#jstreeChoose').jstree(
			{

				'core' : {
					'data' : {
						"url" : function(node) {
							var url = "DMSC";
							return url;
						},
						"type" : "POST",
						"dataType" : "JSON",
						// "contentType" : "application/json; charset=utf-8",
						"data" : function(node) {
							return {
								"s_cmd" : "treemanager",
								"nodeId" : node.id,
								"nodeType" : 1,
								CSRFId : '${CSRFId}'
							};
						},
						"success" : function(new_data) {

							return new_data;
						},
						"error" : function(response) {

							alertMessage(resources_Warning,
									response.responseText, resources_Ok);
						}

					}
				},

				plugins : [ "wholerow" ]

			}).on('select_node.jstree', function(e, data) {
		if (data.node.parent != "#") {
			$("#destNode").attr("nodeId", data.node.id);
			$("#destNode").text(data.node.text);

			if (isListShown) {
				$("#jsChooseContainer").slideUp("medium");

				isListShown = false;
			}
		}
	}).on('loaded.jstree', function(node) {

	});
}

function checkChange() {
	if (!$("#isRelative").prop('checked')) {
		$("#desttree").show();
		$("#destNode").show();
		$("#desticon").show();

	} else {
		$("#desttree").hide();
		$("#destNode").hide();
		$("#desticon").hide();
	}

}

function CancelDialog() {
	window.parent.CloseDialog(0);
}

