var ActionsUrlHidden = 'WorkflowManagementServlet?C=';
var languageUrl = "apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt";
var tableNodeName = 'CTS_WORKFLOW';
var table;
var totalDataTableRecords = "";
var searchFields = "";
var formData = {};
var selectedId = 0;
var linkType = {};
var linkColor = {};
linkColor['TO'] = "#1AB394";
linkColor['CC'] = "#F5BB00";
var linkCount = {};
var langaugeHidden = $("#langaugeHidden").val();
var divDirection = "ltr";
if(langaugeHidden == 'EN')
	divDirection = "rtl";
$(window).resize(function() {
	jsPlumb.repaintEverything();
});

$(document).ready(function () {

    $('#chart_container').css('direction', divDirection);

    // ---------------------------------------------------------------------
    // UPDATED: Load department data ONLY on search (Select2 AJAX Search)
    // ---------------------------------------------------------------------
    $('#operator_department').select2({
        theme: 'bootstrap4',
        language: 'ar',
        minimumInputLength: 1,
        placeholder: resources_Search ,
        ajax: {
            url: "OrganizationServlet?C=getdeptsbybranchandsubbranchid&adminType=" + $("#adminType").val(),
            type: "POST",
            dataType: "json",
            delay: 300,
            data: function (params) {
                return {
                    search: params.term || ""
                };
            },
            processResults: function (result) {
                let departments = [];
                for (let i = 0; i < result.length; i++) {
                    departments.push({
                        id: result[i].id,
                        text: result[i].description + " - " + result[i].name
                    });
                }
                return { results: departments };
            }
        }
    });
    // ---------------------------------------------------------------------

	$("#searchfield").val("");
	searchFields = "";
	formData.NodeName = tableNodeName;
	buildDataTableColumnsDef(formData);

	$("#searchfield").keypress(function(event) {
		if (event.keyCode === 10 || event.keyCode === 13) {
			event.preventDefault();
			SearchFields();
		}
	});

	// Change Size
	$("#increase").click(function() {
		$('.table-responsive').css({ 'font-weight': "bold", "font-size": "14px" });
		$('.sub_tbl').css({ 'font-weight': "bold", "font-size": "14px" });
		return false;
	});

	$("#decrease").click(function() {
		$('.table-responsive').css({ 'font-weight': "normal", "font-size": "13px" });
		$('.sub_tbl').css({ 'font-weight': "normal", "font-size": "12px" });
		return false;
	});

	$("#addNewWorkflow").on("click", function() {
		selectedId = 0;
		operatorI = 0;
		$("#workflowName").val("");
		$("#workflowNameAR").val("");
		$(".create_operator").show()
		$("#saveBtn").show()
		$(".delete_selected_button").show()
		$("#workflowName").prop('disabled', false);
	});

	$("#addWorkflowModal").on('shown.bs.modal', function() {
		instance.reset()
		createFlowChartNode({ startNode: true, label: "\u0627\u0644\u0628\u062f\u0627\u064a\u0629", id: 1 })
		createFlowChartNode({ endNode: true, label: "\u0627\u0644\u0646\u0647\u0627\u064a\u0629", id: 2 })

	});

	//-----------------------------------------
	//--- operator and link properties
	//--- start
	var $operatorProperties = $('#operator_properties');
	$operatorProperties.hide();
	var $linkProperties = $('#link_properties');
	$linkProperties.hide();
	var $operatorTitle = $('#operator_title');
	/*var $linkColor = $('#link_color');*/
	var $isCC = $('#isCC_Id');
	$isCC.prop('checked', false);

	$operatorTitle.keyup(function() {
		var selectedOperatorId = $flowchart.flowchart('getSelectedOperatorId');
		if (selectedOperatorId != null) {
			$flowchart.flowchart('setOperatorTitle', selectedOperatorId, $operatorTitle.val());
		}
	});

	//--- delete operator / link button
	$("#chart_actions").on('click', '.delete_selected_button', function() {
		$flowchart.flowchart('deleteSelected');
	});

	//--- create operator button
	var operatorI = 0;

	//--- draggable operators
	//var operatorId = 0;
	var $draggableOperators = $('.draggable_operator');
	$draggableOperators.draggable({
		cursor: "move",
		opacity: 0.7,
		// helper: 'clone',
		appendTo: 'body',
		zIndex: 1000,
		helper: function(e) {
			var $this = $(this);
			var data = getOperatorData($this);
			return $flowchart.flowchart('getOperatorElement', data);
		},
		stop: function(e, ui) {
			var $this = $(this);
			var elOffset = ui.offset;
			var containerOffset = $container.offset();
			if (elOffset.left > containerOffset.left &&
				elOffset.top > containerOffset.top &&
				elOffset.left < containerOffset.left + $container.width() &&
				elOffset.top < containerOffset.top + $container.height()) {

				var flowchartOffset = $flowchart.offset();
				var relativeLeft = elOffset.left - flowchartOffset.left;
				var relativeTop = elOffset.top - flowchartOffset.top;
				var positionRatio = $flowchart.flowchart('getPositionRatio');
				relativeLeft /= positionRatio;
				relativeTop /= positionRatio;

				var data = getOperatorData($this);
				data.left = relativeLeft;
				data.top = relativeTop;
				$flowchart.flowchart('addOperator', data);
			}
		}
	});

	$("#dataTables-cts").on("change", '.wf-enable', function(e) {
		var row = table.row($(this).parents('tr'));
		selectedId = row.data().CSUKFIELD;
		toggleWorkflow(selectedId)
	});
	$('#dataTables-cts').on('click', '.edit_btn', function(e) {
		operatorI = 0;

		var row = table.row($(this).parents('tr'));
		selectedId = row.data().CSUKFIELD;

		$.ajax({
			type: "POST",
			url: ActionsUrlHidden + "getworkflowbyid&id=" + selectedId
		}).then(function(result) {
			$(".create_operator").show()
			$("#saveBtn").show()
			$(".delete_selected_button").show()
			$("#workflowName").prop('disabled', false);
			var workflow = result.workflow;

			$("#addWorkflowModal").modal('show');
			$("#workflowName").val(workflow.NAME);
			$("#workflowNameAR").val(workflow.NAME_AR);

			var workflowData = JSON.parse(workflow.DATA);
			Text2Flow(workflowData);
			var operators = workflowData.operators;
			for (var key in operators) {
				if (operators.hasOwnProperty(key)) {
					var strs = key.split("_");
					if (strs.length == 3) {
						var count = strs[2];
						if (count >= operatorI) {
							operatorI = +count + 1;
						}
					}
				}
			}

		}).fail(function(xhr) {
			alert(xhr);
		});
	});


	$('#dataTables-cts').on('click', '.view_btn', function(e) {
		operatorI = 0;

		var row = table.row($(this).parents('tr'));
		selectedId = row.data().CSUKFIELD;
		$(".create_operator").hide()
		$(".delete_selected_button").hide()
		$("#workflowName").prop('disabled', true);
		$.ajax({
			type: "POST",
			url: ActionsUrlHidden + "getworkflowbyid&id=" + selectedId
		}).then(function(result) {
			$(".create_operator").hide()
			$("#saveBtn").hide()
			$(".delete_selected_button").hide()
			var workflow = result.workflow;

			$("#addWorkflowModal").modal('show');

			$("#workflowName").val(workflow.NAME);
			$("#workflowNameAR").val(workflow.NAME_AR);

			var workflowData = JSON.parse(workflow.DATA);
			Text2Flow(workflowData);
			var operators = workflowData.operators;
			for (var key in operators) {
				if (operators.hasOwnProperty(key)) {
					var strs = key.split("_");
					if (strs.length == 3) {
						var count = strs[2];
						if (count >= operatorI) {
							operatorI = +count + 1;
						}
					}
				}
			}
		}).fail(function(xhr) {
			alert(xhr);
		});
	});

	$('#dataTables-cts').on('click', '.delete_btn', function(e) {
		var row = table.row($(this).parents('tr'));
		var workflow = row.data();

		Swal.fire({
			title: resources_ConfirmDeleteWorkflow,
			text: resources_Undone,
			icon: 'warning',
			showCancelButton: true,
			confirmButtonColor: '#3085d6',
			cancelButtonColor: '#d33',
			confirmButtonText: resources_yes,
			cancelButtonText: resources_no,
			allowOutsideClick: false
		}).then(function(result) {
			if (result.value) {

				$.ajax({
					type: "POST",
					url: ActionsUrlHidden + "deleteworkflow&id=" + workflow.CSUKFIELD
				}).then(function(result) {
					if (result == "true") {
						Swal.fire({
							title: resources_Workflow_Deleted,
							text: resources_Workflow_Deleted_Successfully,
							showCloseButton: true,
							confirmButtonText: new_corr_ok,
							icon: 'success'
						});

						$('#dataTables-cts').DataTable().clear();
						$('#dataTables-cts').DataTable().destroy();
						buildDataTableColumnsDef(formData);
					} else {
						Swal.fire({
							title: resources_error,
							text: resources_repeat,
							icon: 'error',
							confirmButtonText: resources_ok,
							allowOutsideClick: false
						});
					}
				}).fail(function(xhr) {
					alert(xhr);
				});
			}
		})
	});

	function toggleWorkflow(workflowId) {
		var method = "toggleworkflow&workflowId=" + workflowId
		$.ajax({
			type: "POST",
			async: false,
			url: ActionsUrlHidden + method
		});
	}

	function Flow2Text() {
		if ($("#workflowName").val() != "") {
			var data = {
				"name": $("#workflowName").val(),
				"name_ar": $("#workflowNameAR").val(),
				"data": JSON.stringify(getFlowChartJson()),
				"workflowId": selectedId
			};
			if (selectedId == 0) {
				method = "addWorkflow";
			}
			else {
				method = "editWorkflow";
			}
			$.ajax({
				type: "POST",
				async: false,
				data: data,
				url: ActionsUrlHidden + method,
				success: function(result) {
					if (result == "true") {
						$("#addWorkflowModal").modal("hide");
						Swal.fire({
							title: resources_SuccessfullySaved,
							text: resources_SuccessfullySaved,
							showCloseButton: true,
							confirmButtonText: new_corr_ok,
							icon: 'success'
						});
						buildDataTableColumnsDef(formData);
					}
					else {
						Swal.fire({
							title: resources_failed,
							text: resources_Save_Failed,
							showCloseButton: true,
							confirmButtonText: new_corr_ok,
							icon: 'warning'
						});
					}
				},
				error: function(fail) {
					Alert('fail');
				}
			});
		}
		else {
			Swal.fire({
				title: resources_Alert,
				text: resources_Please_Fill_Name,
				showCloseButton: true,
				confirmButtonText: new_corr_ok,
				icon: 'warning'
			});
		}
	}

	$('#get_data').click(Flow2Text);

	function Text2Flow(data) {
		buildFlowChartFromJson(data)
	}

	function initializeWorkflowsList() {

		$('#workflow-list').select2({
			theme: 'bootstrap4',
			language: 'ar',
			minimumInputLength: 0,
			ajax: {
				url: "WorkflowManagementServlet?C=getworkflowsbyuser",
				params: {
					contentType: 'application/json; charset=utf-8'
				},
				dataType: 'json',
				type: 'POST',
				delay: 150,
				data: function(params) {
					var query = {
						search: params.term,
						page: params.page || 1
					}
					return query;
				},
				processResults: function(result) {

					workflows = [];
					workflows.push({
						id: '0',
						text: "",
						selected: true
					});
					for (var i = 0; i < result.length; i++) {
						console.log(result[i])
						workflows.push({
							id: result[i].DKEY,
							text: result[i].NAME,
							value: true
						});
					}
					return {
						results: workflows
					};
				}
			}
		})
			.on("select2:select", function(e) {
				var data = e.params.data;
				var workflowId = data.id;
			});
	}

	/*global localStorage*/
	/*function SaveToLocalStorage() {
		if (typeof localStorage !== 'object') {
			alert('local storage not available');
			return;
		}
		Flow2Text();
		localStorage.setItem("stgLocalFlowChart", $('#flowchart_data').val());
	}
	$('#save_local').click(SaveToLocalStorage);
	
	function LoadFromLocalStorage() {
		if (typeof localStorage !== 'object') {
			alert('local storage not available');
			return;
		}
		var s = localStorage.getItem("stgLocalFlowChart");
		if (s != null) {
			$('#flowchart_data').val(s);
			Text2Flow();
		}
		else {
			alert('local storage empty');
		}
	}
	$('#load_local').click(LoadFromLocalStorage);*/

	function buildDataTableColumnsDef(formData) {
		totalDataTableRecords = ""
		$.ajax({
			type: "POST",
			url: 'AdvancedSearchColumnsDef',
			data: formData,
			success: function(data) {
				var jsonArray = [];
				console.log(data);

				for (var y = 0; y < data.ColumnsDef.length; y++) {
					var obj = {};
					obj.data = data.ColumnsDef[y].Name;
					obj.title = data.ColumnsDef[y].Description;
					obj.width = data.ColumnsDef[y].width;
					if (obj.data === "ENABLED") continue;
					jsonArray.push(obj);
				}

				var lastObject = {
					className: "text-center actions",
					orderable: false,
					data: null,
					width: "10px",
					title: resources_procedures,
					render: function(data, type, row) {
						let checked = ''
						if (data.ENABLED == "1") {
							checked = "checked"
						}
						var buttons = "";
						var dkey = data.DKEY
						var id = "wf-enabled-" + dkey
						buttons += '<button type="button" class="btn btn-success btn-circle dtooltip edit_btn" data-original-title="' + resources_edit + '"><i class="fa fa-pencil"></i></button>' +
							'<button type="button" class="btn btn-primary btn-circle dtooltip view_btn" data-original-title="' + resources_ViewMode + '"><i class="fa fa-eye"></i></button>'
							+ '<button type="button" class="btn btn-danger btn-circle dtooltip delete_btn" data-original-title="' + resources_Delete + '"><i class="fa fa-trash"></i></button>'
							+ `<input class="js-switch form-control wf-enable m-3" id="${id}" type="checkbox" ${checked}>`;
						return buttons;
					}
				};
				jsonArray.push(lastObject);

				if ($.fn.dataTable.isDataTable('#dataTables-cts')) {
					$('#dataTables-cts').DataTable().clear();
					$('#dataTables-cts').DataTable().destroy();
				}

				table = $('#dataTables-cts').DataTable({
					ordering: false,
					filter: false,
					language: {
						"url": languageUrl
					},
					pageLength: 10,
					responsive: true,
					dom: '<"html5buttons"B>lTfgitp',
					buttons: [],
					"scrollX": true,
					columns: jsonArray,
					'bJQueryUI': true,
					"processing": true,
					"serverSide": true,
					"deferRender": true,

					"ajax": {
						"url": "GetCTSRecords",
						"type": "POST",
						"data": function(d) {
							return $.extend({}, d, {
								"NodeName": formData.NodeName,
								"Count": "no",
								"JSONCTS": "true",
								"FieldList": "min",
								"DocCount": "${DocCount}",
								"totalDataTableRecords": totalDataTableRecords,
								"additionalFilter": searchFields,
								"LinkType": "both",
								"TableType": "Parent",
								"Where": "CREATED_BY = '" + $("#UserCode").val() + "'",
								"OrderBy": "DKEY DESC"
							});
						}
					},
					"initComplete": function(settings, json) {
						totalDataTableRecords = json.totalDataTableRecords;

					},
					"fnDrawCallback": function(oSettings) {
						$('.dtooltip').tooltip({ placement: 'right' });
						var elems = Array.prototype.slice.call(document.querySelectorAll('.js-switch'));
						elems.forEach(function(elem) {
							var switchery = new Switchery(elem, { color: '#1c84c6', size: 'small' });
						});
					},
					createdRow: function(row, data, index) {

					},
					/*autoWidth: false,
					fixedColumns: true,*/
					columnDefs: [{ "width": "30px", "targets": 0 }]
				});
			}
		});
	}

	function SearchFields() {
		searchFields = document.getElementById("searchfield").value;
		buildDataTableColumnsDef(formData);
	}
	// 	$('#addWorkflowModal').on('shown.bs.modal', function() {
	//        $(document).off('focusin.modal');
	//    });
});
