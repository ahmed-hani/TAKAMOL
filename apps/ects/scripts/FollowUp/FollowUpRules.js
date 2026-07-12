var rulesId = "";
var rules = [];

var correspondenceType = [
	{Value: 'Internal', Text: resources_Internal},
	{Value: 'Incoming', Text: resources_Incoming},
	{Value: 'Outgoing', Text: resources_Outgoing}
	];

$(document).ready(function() {	
	if($('#transferFromDeptList').length == 0) {
		$('.ibox-content').addClass('sk-loading');
		$.when(
			getTransferFromDepartment(),
			getTransferToDepartment(),
			getDestinationDepartment(),
			getPrivacyList(),
			getPriorityList(),
			getTypeList(),
			getExternalOrg(),
			getAllRules()
		).done(function(a1, a2, a3) {	  
			$('.ibox-content').removeClass('sk-loading');
		});
	}
	
	$(document).on("click", ".editRulesBtn", function(e) {
		clearForm();
		var index = $(e.target.parentNode)[0].id.split("_")[1];
		fillForm(index);
	});
	
	$(document).on("click", ".deleteRulesBtn", function(e) {
		clearForm();
		var index = $(e.target.parentNode)[0].id.split("_")[1];
		deleteRule(index);
	});
});

function getTransferFromDepartment() {
	var controlObj = {
		"Type": "addressbook",
		"IdField": "Id",
		"TextField": "FullNameAr",
		"url": "CTSC?C=addressbookinternalstructureswithoutuser&token=" + $("#TokenHidden").val()
	}

	var add = new LinkControl(window,document);
	add.setCtrlType(controlObj.Type);
	add.setLinkType(controlObj.Type);
	add.setName("transferFromDeptList");
	add.setParent($("#transferFromDeptDiv"));
	add.setSrcFields(controlObj.IdField);
	add.setReturnField(controlObj.TextField);
	add.setUrl(controlObj.url);
	add.initiate();
	
	return;
}
function getTransferToDepartment() {
	var controlObj = {
		"Type": "addressbook",
		"IdField": "Id",
		"TextField": "FullNameAr",
		"url": "CTSC?C=addressbookinternalstructureswithoutuser&token=" + $("#TokenHidden").val()
	}

	var add = new LinkControl(window,document);
	add.setCtrlType(controlObj.Type);
	add.setLinkType(controlObj.Type);
	add.setName("transferToDeptList");
	add.setParent($("#transferToDeptDiv"));
	add.setSrcFields(controlObj.IdField);
	add.setReturnField(controlObj.TextField);
	add.setUrl(controlObj.url);
	add.initiate();
	
	return;
}
function getDestinationDepartment() {
	var controlObj = {
		"Type": "addressbook",
		"IdField": "Id",
		"TextField": "FullNameAr",
		"url": "CTSC?C=addressbookinternalstructureswithoutuser&token=" + $("#TokenHidden").val()
	}

	var add = new LinkControl(window,document);
	add.setCtrlType(controlObj.Type);
	add.setLinkType(controlObj.Type);
	add.setName("destinationDeptList");
	add.setParent($("#destinationDeptDiv"));
	add.setSrcFields(controlObj.IdField);
	add.setReturnField(controlObj.TextField);
	add.setUrl(controlObj.url);
	add.initiate();
	
	return;
}
function getExternalOrg() {
	
	var controlObj = {
		"Type": "autocomplete",
		"DBName": "CTS",
		"TableName": "CTS_EXT_ORGANIZATION",
		"IdField": "DKEY",
		"TextField": "ORG_NAME_AR",
	}

	var values = controlObj.values != null ? controlObj.values : [];
	var add = new LinkControl(window,document);
	add.setCtrlType(controlObj.Type);
	add.setLinkType(controlObj.Type);
	
	add.setName("externalOrgList");
	add.setParent($("#externalOrgDiv"));
	add.setIsMand("true");
	add.setDBName(controlObj.DBName);
	add.setTableName(controlObj.TableName);
	add.setSrcFields(controlObj.TextField);
	add.setReturnField(controlObj.IdField);
	add.initiate();
	
	return;
}
function getPrivacyList() {
	return $.ajax({
		url: 'CTSC?C=PrivacyList',
		async: false
	}).then(function (result) {
		var privacies = [];
		for (var i = 0; i < result.length; i++) {
			var privacy = result[i].TextAr;
			
			if (result[i].Value !== 29) {
				privacies.push({ id: result[i].Value, text: privacy });
			}
		}
		
		var controlObj = {
			"Type": "combo",
			"DBName": "CTS",
			"TableName": "CTS_PRIVACY",
			"IdField": "DKEY",
			"TextField": "PRIVACY_NAME_AR",
			"values": privacies
		}

		var values = controlObj.values != null ? controlObj.values : [];
		var add = new LinkControl(window,document);
		add.setCtrlType(controlObj.Type);
		add.setLinkType(controlObj.Type);
		if(values) {
			add.setValues(top.jsonArrayToHashmap(values));
		}
		add.setName("privacyList");
		add.setParent($("#privacyDiv"));
		add.setIsMand("true");
		add.setDBName(controlObj.DBName);
		add.setTableName(controlObj.TableName);
		add.setSrcFields(controlObj.IdField);
		add.setReturnField(controlObj.TextField);
		add.initiate();
	});
}
function getPriorityList() {
	return $.ajax({
		url: 'CTSC?C=GetPriorties',
		async: false
	}).then(function (result) {
		var priorities = [];
		for (var i = 0; i < result.length; i++) {
			var priority = result[i].TextAr;
			
			if (result[i].Value !== 29) {
				priorities.push({ id: result[i].Value, text: priority });
			}
		}
		
		var controlObj = {
			"Type": "list",
			"DBName": "CTS",
			"TableName": "CTS_TRANSFER_PRIORITY",
			"IdField": "DKEY",
			"TextField": "PRIORITY_NAME_AR",
			"values": priorities
		}

		var values = controlObj.values != null ? controlObj.values : [];
		var add = new LinkControl(window,document);
		add.setCtrlType(controlObj.Type);
		add.setLinkType(controlObj.Type);
		if(values) {
			add.setValues(top.jsonArrayToHashmap(values));
		}
		add.setName("priorityList");
		add.setParent($("#priorityDiv"));
		add.setIsMand("true");
		add.setDBName(controlObj.DBName);
		add.setTableName(controlObj.TableName);
		add.setSrcFields(controlObj.IdField);
		add.setReturnField(controlObj.TextField);
		add.initiate();
	});
}
function getTypeList() {
	var result = correspondenceType;
	var types = [];
	for (var i = 0; i < result.length; i++) {
		var type = result[i].Text;
		if (result[i].Value !== 29) {
			types.push({ id: result[i].Value, text: type });
		}
	}
	
	var controlObj = {
		"Type": "list",
		"DBName": "CTS",
		"TableName": "CTS_TRANSFER_PRIORITY",
		"IdField": "DKEY",
		"TextField": "PRIORITY_NAME_AR",
		"values": types
	}

	var values = controlObj.values != null ? controlObj.values : [];
	var add = new LinkControl(window,document);
	add.setCtrlType(controlObj.Type);
	add.setLinkType(controlObj.Type);
	if(values) {
		add.setValues(top.jsonArrayToHashmap(values));
	}
	add.setName("typeList");
	add.setParent($("#typeDiv"));
	add.setIsMand("true");
	add.setDBName(controlObj.DBName);
	add.setTableName(controlObj.TableName);
	add.setSrcFields(controlObj.IdField);
	add.setReturnField(controlObj.TextField);
	add.initiate();
}

function saveRules() {
	if ($("#transferFromDeptList").val() != '' && $("#transferFromDeptList").val() != null 
		&& $("#transferToDeptList").val() != '' && $("#transferToDeptList").val() != null 
		&& $("#destinationDeptList").val() != '' && $("#destinationDeptList").val() != null 
		&& $("#priorityList").val() != '' && $("#priorityList").val() != null 
		&& $("#privacyList").val() != '' && $("#privacyList").val() != null 
		&& $("#typeList").val() != '' && $("#typeList").val() != null ) {
		$('.ibox-content').addClass('sk-loading');
		var transferFromDept = $("#transferFromDeptList").val();
		var transferToDept = $("#transferToDeptList").val();
		var destinationDept = $("#destinationDeptList").val();
		var priority = $("#priorityList").val();
		var privacy = $("#privacyList").val();
		var type = $("#typeList").val();
		var externalOrg = $("#externalOrgList").val();
		
		var postedData;
		var data = {};
		data.token = $("#TokenHidden").val();
		data.rulesId = rulesId;
		data.transferFromDept = transferFromDept;
		data.transferToDept = transferToDept;
		data.destinationDept = destinationDept;
		data.priority = priority;
		data.privacy = privacy;
		data.type = type;
		data.externalOrg = externalOrg;
		
		postedData = JSON.stringify(data);
		
		$.ajax({
			url: "HomePageServlet?C=SaveFollowUpRules",
			type: 'POST',
			data: JSON.parse(postedData),
			dataType: "json"
		}).then(function (result) {
			refreshTable();
			$('.ibox-content').removeClass('sk-loading');
		}).fail(function (xhr) {
			$('.ibox-content').removeClass('sk-loading');
			alert(xhr);
		});
    } else {
        Swal.fire({
			title: new_corr_warning,
			text: del_all_required,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'warning'
		});
    }
}

function getAllRules() {
	var Store = [];
    return $.ajax({
        url: 'HomePageServlet?C=getFollowUpRules&token=' + $("#TokenHidden").val(),
        cache: false
    }).then(function (data) {
		rules = [];
        if (data.length > 0) {
			var typeArray = correspondenceType;
            for (var i = 0; i < data.length; i++) {
				rules.push(data[i]);
				var externalOrganizationName = "";
				var typeText = "";
				if(data[i].ExternalOrganizationName != undefined){
					externalOrganizationName = data[i].ExternalOrganizationName;
				}
				for(var j=0; j < typeArray.length; j++){
					if(typeArray[j].Value == data[i].Type){
						typeText = typeArray[j].Text;
					}
				}
				var row = '<tr>' + 
							'<td>' + data[i].TransferFromDepartmentDescription + '</td>' + 
							'<td>' + data[i].TransferToDepartmentDescription + '</td>' + 
							'<td>' + data[i].DestinationDepartmentDescription + '</td>' + 
							'<td>' + data[i].PrivacyName + '</td>' + 
							'<td>' + data[i].PriorityName + '</td>' + 
							'<td>' + typeText + '</td>' + 
							'<td>' + externalOrganizationName + '</td>' + 
							'<td><a class="editRulesBtn" id="editRulesButton_' + i + '" data-toggle="modal"><i class="fa fa-pencil" data-toggle="tooltip" title="تعديل"></i></a><a href="javascript:void(0)" class="deleteRulesBtn" id="deleteRulesButton_' + i + '" data-toggle="modal"><i class="fa fa-trash-o" data-toggle="tooltip" title="حذف"></i></a></td>' +
						  '</tr>';
						  
				$("#rulesTable tbody").append($(row));
			}
        }
    }).fail(function (xhr) {
        alert(xhr);
    });
}
function clearForm() {
	$("#transferFromDeptList").val('').trigger('change');
	$("#transferToDeptList").val('').trigger('change');
	$("#destinationDeptList").val('').trigger('change');
	$("#externalOrgList").val('').trigger('change');
	$("#privacyList").val('').trigger('change');
	$("#priorityList").val('').trigger('change');
	$("#typeList").val('').trigger('change');
}
function fillForm(index) {
	var rule = rules[index];
	rulesId = rule.Id;
	
	$("#transferFromDeptList").append("<option selected value='" + rule.TransferFromDepartmentName + "'>" + rule.TransferFromDepartmentDescription + "</option>");
	$("#transferFromDeptList").trigger('change.select2');
	$("#transferToDeptList").append("<option selected value='" + rule.TransferToDepartmentName + "'>" + rule.TransferToDepartmentDescription + "</option>");
	$("#transferToDeptList").trigger('change.select2');
	$("#destinationDeptList").append("<option selected value='" + rule.DestinationDepartmentName + "'>" + rule.DestinationDepartmentDescription + "</option>");
	$("#destinationDeptList").trigger('change.select2');
	if(rule.ExternalOrganizationId != undefined){
		$("#externalOrgList").append("<option selected value='" + rule.ExternalOrganizationId + "'>" + rule.ExternalOrganizationName + "</option>");
		$("#externalOrgList").trigger('change.select2');
	}
	$("#privacyList").val(rule.Privacy).trigger('change.select2');
	$("#priorityList").val(rule.Priority).trigger('change.select2');
	$("#typeList").val(rule.Type).trigger('change.select2');
}

function refreshTable() {
	rulesId = "";
	rules = [];
	clearForm();
	$("#rulesTable tbody").empty();
	getAllRules();
}

function deleteRule(index) {
	Swal.fire({
		title: del_wanna_delete,
		text: new_corr_fire_desc,
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#DD6B55',
		confirmButtonText: del_yes_delete,
		cancelButtonText: new_corr_cncl,
		closeOnConfirm: false,
		closeOnCancel: false
	}).then(function(result) {
		if (result.value) {
			$('.ibox-content').addClass('sk-loading');
			rulesId = rules[index].Id;
			$.ajax({
				url: 'HomePageServlet?C=DeleteFollowUpRules&token=' + $("TokenHidden").val() + '&rulesId=' + rulesId 
			}).then(function (data) {
				refreshTable();
				$('.ibox-content').removeClass('sk-loading');
				Swal.fire({
					title: del_deleted,
					text: del_deleted_success,
					showCloseButton: true,
					confirmButtonText: new_corr_ok,
					icon: 'success'
				});
			});
		}
	})
}