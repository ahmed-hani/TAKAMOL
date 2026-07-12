$(document)
		.ready(
				function() {
					$("#MainDiv").show();
					var folderId = getQuerystring('folderId');
					$("#txtName").focus();
					// window.parent.hideLoading();
					$("#DialogDiv", parent.document).parent().css("display",
							"block");
					window.parent.hideLoading();

					// Load Result inside the iframe
					$("#ResultNamingConvention")
							.attr(
									"src",
									"GetDMSRecords?Template=apps/dms/templates/records/baseGrid.htm&DBName=dPortal&TableName=HDSNODE_NAMING_CONVENTION&UseFM=yes&Where=NODEID=${folderId}");
					$("#MainDiv").hide();
					// Radio button handeling
					$('input[type=radio][name=NamingConventionType]').click(
							function() {
								if (this.value == '0') {
									$("#ChooseFieldTable").find("tr:gt(0)")
											.remove();
									$("#buildnaming").attr('disabled',
											'disabled');
								} else {
									$("#buildnaming").removeAttr('disabled');
								}
								// else if (this.value == '1') {
								// $(".BuildNamingConventionFieldSet").show();
								// }
							});
					// handle image Add click event
					$(".addImgField")
							.click(
									function() {
										var selectCTValue = $(
												"#selectCT option:selected")
												.val();
										var namingConventionType = $(
												"input[name=NamingConventionType]:checked")
												.val();
										if (selectCTValue != -1
												&& namingConventionType == "1") {
											var $newRow = $(
													'#ChooseFieldTable tr:eq(0)')
													.clone();
											$($newRow).find("a").removeClass(
													"addImgField").addClass(
													"minusImgField");
											var operatorChosen = $(
													'#ChooseFieldTable tr:eq(0)')
													.find(
															"#operatorSelect option:selected")
													.val();
											var valueChosen = $(
													'#ChooseFieldTable tr:eq(0)')
													.find(
															"#selectField option:selected")
													.val();
											$($newRow).find("#selectField")
													.val(valueChosen);
											$($newRow).find(".operatorTd")
													.text(operatorChosen);
											$($newRow).find("#operatorSelect")
													.remove();
											$("#ChooseFieldTable").append(
													$newRow);
										}
									});
					//
					// handle image Remove click event
					$(document).on('click', ".minusImgField", function() {
						$(this).closest("tr").remove();
					});
					//
					// handle Select Operator
					$("#operatorSelect")
							.change(
									function() {
										var operatorValue = $(
												"#operatorSelect option:selected")
												.val();
										$("#ChooseFieldTable")
												.find("tr:gt(0)")
												.each(
														function() {
															$(this)
																	.find(
																			".operatorTd")
																	.empty();
															$(this)
																	.find(
																			".operatorTd")
																	.text(
																			operatorValue);
														})
									});
					//
					// handle save naming convention
					$("#btnSave").click(function() {
						SaveNamingConventionForNode();
					});
				});

function getResult() {
	var retVal = "";
	$("#ChooseFieldTable tr").each(
			function(index) {
				var currentRowField = $(this).find(
						"#selectField option:selected").val();
				var currentRowOperator = "";
				if (index == 0) {
					currentRowOperator = $(this).find(
							"#operatorSelect option:selected").val();
				} else {
					currentRowOperator = $(this).find(".operatorTd").text();
				}
				retVal += currentRowField + currentRowOperator;
			});
	return retVal;
}

function ctChange() {
	var selectCTValue = $("#selectCT option:selected").val();
	var selectCTtableName = $("#selectCT option:selected").attr("tableName");
	// Empty the select for the fields
	$("#selectField").empty();
	$("#ChooseFieldTable").find("tr:gt(0)").remove();
	// ~
	if (selectCTValue != -1) {
		// show the add button
		$("#ChooseFieldTable img").removeClass("hideNCImg").addClass(
				"showNCImg");
		var data = {
			"DBName" : "dPortal",
			"TableName" : selectCTtableName,
			"MaxRows" : 1
		};

		CallWebMethod(url, data, function(retVal) {
			$("#selectField").append(
					"<option value= 'DATE' >${tr.date}</option>");
			$("#selectField").append(
					"<option value= 'FILENAME' >${tr.filename}</option>");
			$("#selectField").append(
					"<option value= 'VERSION' >${tr.version}</option>");
			$(retVal.getElementsByTagName("record")).find("FieldList").each(
					function() {
						var fieldLabel = $(this).attr("plain_label");
						$("#selectField").append(
								"<option value='" + fieldLabel + "'> "
										+ fieldLabel + "</option> ");
					});
		}, function(fail) {
			alert("fail");
		});

	} else {
		$("#ChooseFieldTable img").removeClass("showNCImg").addClass(
				"hideNCImg");
		$("#ChooseFieldTable").find("tr:gt(0)").remove();
	}
}

function SaveNamingConventionForNode() {
	var resultNamingConvention = getResult();
	var operatorChosen = $('#ChooseFieldTable tr:eq(0)').find(
			"#operatorSelect option:selected").val();
	var url = j2eServerConnector;
	var namingConventionType = $("input[name=NamingConventionType]:checked")
			.val();
	var contentTypeTable = $("#selectCT option:selected").attr("tableName");
	if (contentTypeTable == undefined) {
		alertMessage(resources_Finish, "${tr.AtLeastChooseOneContentType}",
				resources_Ok);
		return false;
	}
	var data = {
		"nodeId" : "${folderId}",
		"resultNamingConvention" : resultNamingConvention,
		"operatorChosen" : operatorChosen,
		"s_cmd" : "saveOrUpdateNamingConventionForNode",
		"namingConventionType" : namingConventionType,
		"contentTypeTable" : contentTypeTable
	};
	CallWebMethod(url, data, function(retVal) {
		if (retVal.d != "1") {
			alertMessage(resources_Warning, retVal.d, resources_Ok);
		} else {
			alertMessage(resources_Finish, resources_OperationSucceeded,
					resources_Ok);
			window.parent.$('#jstree').jstree("refresh");
			$("#ResultNamingConvention").attr("src",
					$("#ResultNamingConvention").attr("src"));
		}
	}, function(response) {
		alertMessage(resources_Warning, response.responseText, resources_Ok);

	});
}

function CancelDialog() {
	window.parent.CloseDialog(0);
}
