var sendingRulesSearch = "";
var receivingRulesSearch = "";
var receivingRulesEnabled = false;
$(document).ready(function () {

	// search role select2
	$('#management_name').select2({
		theme: 'bootstrap4',
		language: 'ar',
		minimumInputLength: 0,
		ajax: {
			url: ActionsUrlHidden + "getdeptsbybranchandsubbranchid&adminType=" + $("#adminType").val(),
			params: {
				contentType: 'application/json; charset=utf-8'
			},
			dataType: 'json',
			type: 'POST',
			delay: 150,
			data: function (params) {
				var query = {
					search: params.term,
					page: params.page || 1
				}
				return query;
			},
			processResults: function (result) {

				deptartments = [];
				deptartments.push({
					id: '0',
					text: " ",
					selected: true
				});
				for (var i = 0; i < result.length; i++) {
					deptartments.push({
						id: result[i].name,
						text: result[i].description + "-" + result[i].code,
						value: true
					});
				}
				return {
					results: deptartments
				};
			}
		}
	});

	$("#management_name").change(function(){
	    // Hide Inputs
	    $('#search_management_div').empty();
	});

	// serach role event button
	$("#search_management_btn").click(function () {

		$("#search_management_div").empty();

		var name = $('#management_name').find(":selected").val();

		if (name != "") {

			var parentElement = document.getElementById("search_management_div");

			var data = {
				NAME: name,
				FolderView: 'CSROLE_ORG_EDIT',
				DBName: 'dPortal',
				UseFM: 'yes',
				UseDF: 'yes'
			};

			$.ajax({
				type: "POST",
				url: 'ShowOrganization',
				data: data,
				success: function (data) {

					var firstElem = [data[0]];
					var secondElem = [data[1],data[2]];
					var thirdElem = [data[3],data[4], data[5], data[6]];

					appendElements(firstElem, parentElement, idNum);
					appendElements(secondElem, parentElement, idNum);
					appendElements(thirdElem, parentElement, idNum);
					
					const input = document.querySelector('div.col-lg-6.form-group #CODE1');
					if (input) {
						input.disabled = true;
					}
					// append button or elements you need
					var div = document.createElement("div");
					div.className = "form-group";

					var button = document.createElement("button");
					button.setAttribute("class", "btn btn-warning btn-lg float-right");
					button.setAttribute("type", "submit");
					// button.innerHTML = "<i class='fa fa-save'></i> " + resources_save_edit;
					button.innerHTML = "<i class='fa fa-save'></i> " + '${tr.SaveEdit}';

					div.appendChild(button);
					parentElement.appendChild(div);

					
					$('.tab-content').addClass('sk-loading');
					setTimeout(function () {
						$('.tab-content').removeClass('sk-loading');
					}, 300);
					// Show Inputs
					$('#search_management_div').show('slow');
				}
			});
		}
		
	});


	// show Modal for edit role info
	$("#editManagementModal").on('show.bs.modal', function () {

		$("#editManagementDivId").empty();

		var sel = $('#treeview_json').treeview(true).getSelected()[0];
		var dkey = sel.dkey

		$("#editManagementModal .modal_item_name").text(sel.text);
		document.getElementById("hiddenRoleDkey").value = sel.id;
		document.getElementById("hiddenRoleOrgDkey").value = sel.dkey;

		if (dkey != "") {

			var parentElement = document.getElementById("editManagementDivId");

			var data = {
				DKEY: dkey,
				FolderView: 'CTS_ROLE_EDIT',
				DBName: 'CTS',
				UseFM: 'yes',
				UseDF: 'yes'
			};

			$.ajax({
				type: "POST",
				url: 'ShowOrganization',
				data: data,
				success: function (data) {

					var firstElem = [data[0]];
					var secondElem = [data[1], data[2]];
					var thirdElem = [data[3], data[4]];

					appendElements(firstElem, parentElement, idNum);
					appendElements(secondElem, parentElement, idNum);
					appendElements(thirdElem, parentElement, idNum);

				}
			});
		}
	});

	// show Model for new Role info
	$("#newManagementModal").on('show.bs.modal', function () {

		$("#newManagementDivId").empty();

		var sel = $('#treeview_json').treeview(true).getSelected()[0];

		var selectedParent = {
			KEY: sel.name,
			VALUE: sel.text.split("-")[0]
		};

		var parentElement = document.getElementById("newManagementDivId");

		var data = {
			FolderView: 'CTS_ROLE_NEW',
			DKEY: '0',
			DBName: 'CTS',
			UseFM: 'yes',
			UseDF: 'yes'
		};

		$.ajax({
			type: "POST",
			url: 'ShowOrganization',
			data: data,
			success: function (data) {

				var arr1 = [data[0], data[1]];
				arr1[0].filleddata = [selectedParent];
				var arr2 = [data[2], data[3]];
				var arr3 = [data[4], data[5], data[6]];

				appendElements(arr1, parentElement, idNum);
				appendElements(arr2, parentElement, idNum);
				appendElements(arr3, parentElement, idNum);
				
				var branchDiv = $('<div class="row">' +
								 '<div class="col-lg-6 form-group">' +
                                  '<label class="required_mark">' + '${tr.BranchName}' + '</label>' +
                                  '<select class="select2_normal form-control" name="RoleBranchInput" id="RoleBranchInput" required>' +
                                  '</select>' +
								 '</div>' +
								'</div>');
				
				$(parentElement).append(branchDiv);
				fillRolesBranchList();
			}
		});
	});

	$("#newManagementFormId").submit(function (e) {

		e.preventDefault();

		if ($(this).valid()) {

			var formData = $(this);
			
			Swal.fire({
				title: '${tr.AddNewRole}',
				text: '${tr.UnderRole}' + '(' + $(this).find("#PARENT_ROLE1 option:selected").text() + ')',
				icon: 'warning',
				showCancelButton: true,
				confirmButtonColor: '#3085d6',
				cancelButtonColor: '#d33',
				confirmButtonText: '${tr.ConfirmButton}',
				cancelButtonText: '${tr.CancelButton}',
				allowOutsideClick: false
			}).then(function(result) {
				if (result.value) {
					
					var roleForm = serializeFormJSON(formData);
					roleForm['ROLE_NAME'] = '';

					$.ajax({
						type: 'POST',
						url: ActionsUrlHidden + "addnewrole",
						data: JSON.stringify(roleForm),
						dataType: 'json',
						encode: true,
						contentType: 'application/json; charset=utf-8',
						success: function (data) {

							if (data.res == 'DONE') {

								Swal.fire({
									title: '${tr.Done}',
									text: '${tr.SuccessAddRole}',
									icon: 'success',
									confirmButtonText: '${tr.Resource_OK}',
									allowOutsideClick: false
								});

								$("#newManagementModal").modal('hide');

								$('.transaction_data').addClass('no_transaction');
								buildTreeView();


							} else if (data.res == 'DUPLICATED') {

								Swal.fire({
									title: '${tr.Error}',
									text: '${tr.DuplicatedRole}',
									icon: 'error',
									confirmButtonText: '${tr.Resource_OK}',
									allowOutsideClick: false
								});

							} else {
								Swal.fire({
									title: '${tr.Error}',
									text: '${tr.Repeat}',
									icon: 'error',
									confirmButtonText: '${tr.Resource_OK}',
									allowOutsideClick: false
								});
							}
						}
					});
				}
			})
		}
	});


	//show modal for sending role info
	$("#structureModal").on('show.bs.modal', function () {
		sendingRulesSearch = "";
		receivingRulesSearch = "";
		$("#treeCheckDivId").empty();
//		$("#treeReceiveCheckDivId").empty();

		var sel = $('#treeview_json').treeview(true).getSelected()[0];
		$("#structureModal .modal_item_name").text(sel.text);
		$("#structureModal .tab-content .tab-pane").removeClass("active");
		$("#structureModal .nav-tabs .nav-link").removeClass("active");
		$("#structureModal .tab-content #sendingRules").addClass("active");
		$("#structureModal .nav-tabs [href='#sendingRules']").addClass("active");
		$('.modal-body').addClass('sk-loading');
		$.ajax({
			type: "POST",
			url: ActionsUrlHidden + "getsendingroles&deptId=" + sel.id,

			success: function (data) {

				var map = new Map();
				for (var i = 0; i < data.length; i++) {
					var node = data[i];

					if (node.checked == '1') {
						var state = {
							checked: true,
							disabled: false,
							expanded: true,
							selected: false
						};
						node.state = state;
					}
					map.set(node.id, node);
				}

				for (var x = 0; x < data.length; x++) {
					var current = data[x];
					var parentId = current.parent;
					if (parentId != null) {
						var parent = map.get(parentId);
						if (parent != null) {
//							if (!parent.nodes.includes(current)) {
//								parent.nodes.push(current);
//							}
							
								if (!parent.nodes.includes(current)) {
									parent.nodes.push(current);
								}
							
						}
					}
				}

				var res = [];
				res.push(map.get('1308'));
				var nodeClicked = 0;
				if (res.length > 0) {
					var treeCheck = $('.treeCheck').treeview({
						data: res,
						nodeIcon: "fa fa-desktop",
						expandIcon: 'fa fa-angle-left',
						collapseIcon: 'fa fa-angle-down',
						checkedIcon: 'fa fa-check-circle',
						uncheckedIcon: 'fa fa-circle-o',
						showBorder: false,
						showCheckbox: true,
						
					}).on('nodeChecked', function (event, node){
						if($("#checkSubStructure").prop("checked")){
							if(nodeClicked == 0){
								nodeClicked = 1;
								var childrenNodes = _getChildren(node);
								for (i = 0; i < childrenNodes.length; i++) {
									$('#treeCheckDivId').find("#"+childrenNodes[i].id).find(".check-icon.fa-circle-o").click();
		  							$('#treeCheckDivId').treeview('checkNode', [ childrenNodes[i], { silent: false } ]);
								}
								nodeClicked = 0;
							}
						}
					}).on('nodeUnchecked', function (event, node){
						if($("#checkSubStructure").prop("checked")){
							if(nodeClicked == 0){
								nodeClicked = 1;
								var childrenNodes = _getChildren(node);
								for (i = 0; i < childrenNodes.length; i++) {
									$('#treeCheckDivId').find("#"+childrenNodes[i].id).find(".check-icon.fa-check-circle").click();
		  							$('#treeCheckDivId').treeview('uncheckNode', [ childrenNodes[i], { silent: false } ]);
								}
								nodeClicked = 0;
							}
						}
					});
				}
				$('.modal-body').removeClass('sk-loading');
			}
		});		
		
//		$.ajax({
//			type: "POST",
//			url: ActionsUrlHidden + "getreceivingroles&deptId=" + sel.id,
//			success: function (data) {
//				var map = new Map();
//				for (var i = 0; i < data.length; i++) {
//					var node = data[i];
//					if (node.checked == '1') {
//						var state = {
//							checked: true,
//							disabled: false,
//							expanded: true,
//							selected: false
//						};
//						node.state = state;
//					}
//					map.set(node.id, node);
//				}
//				for (var x = 0; x < data.length; x++) {
//					var current = data[x];
//					var parentId = current.parent;
//					if (parentId != null) {
//						var parent = map.get(parentId);
//						if (parent != null) {
//						
//								if (!parent.nodes.includes(current)) {
//									parent.nodes.push(current);
//								}
//							
//						}
//					}
//				}
//				debugger;
//				var res = [];
//				res.push(map.get('1308'));
//				var nodeClicked = 0;
//				if (res.length > 0) {
//					debugger;
//					var treeCheck = $('.treeReceiveCheck').treeview({
//						data: res,
//						nodeIcon: "fa fa-desktop",
//						expandIcon: 'fa fa-angle-left',
//						collapseIcon: 'fa fa-angle-down',
//						checkedIcon: 'fa fa-check-circle',
//						uncheckedIcon: 'fa fa-circle-o',
//						showBorder: false,
//						showCheckbox: true,
//					}).on('nodeChecked', function (event, node){
//						if($("#checkSubStructure").prop("checked")){
//							if(nodeClicked == 0){
//								nodeClicked = 1;
//								var childrenNodes = _getChildren(node);
//								for (i = 0; i < childrenNodes.length; i++) {
//									$('#treeReceiveCheckDivId').find("#"+childrenNodes[i].id).find(".check-icon.fa-circle-o").click();
//		  							$('#treeReceiveCheckDivId').treeview('checkNode', [ childrenNodes[i], { silent: false } ]);
//								}
//								nodeClicked = 0;
//							}
//						}
//					}).on('nodeUnchecked', function (event, node){
//						if($("#checkSubStructure").prop("checked")){
//							if(nodeClicked == 0){
//								nodeClicked = 1;
//								var childrenNodes = _getChildren(node);
//								for (i = 0; i < childrenNodes.length; i++) {
//									$('#treeReceiveCheckDivId').find("#"+childrenNodes[i].id).find(".check-icon.fa-check-circle").click();
//		  							$('#treeReceiveCheckDivId').treeview('uncheckNode', [ childrenNodes[i], { silent: false } ]);
//								}
//								nodeClicked = 0;
//							}
//						}
//					});
//				}
//				$('.modal-body').removeClass('sk-loading');
//			}
//		});		
	});

	// update sending role info button
	$('#saveStructure').on('click', function () {

		Swal.fire({
			title: '${tr.SendingRules}',
			icon: 'warning',
			showCancelButton: true,
			confirmButtonColor: '#3085d6',
			cancelButtonColor: '#d33',
			confirmButtonText: '${tr.ConfirmButton}',
			cancelButtonText: '${tr.CancelButton}',
			allowOutsideClick: false
		}).then(function(result) {
			debugger
			if (result.value) {

				var checked = $('#treeCheckDivId').treeview('getChecked');
				var receiveChecked = [];
				if(receivingRulesEnabled){
					receiveChecked = $('#treeReceiveCheckDivId').treeview('getChecked');
				}

				var recRole = [];
				for (var i = 0; i < checked.length; i++) {
					var node = checked[i];
					recRole.push({
						dkey: node.dkey,
						name: node.name,
						type: node.type
					});
				}
				
				var recRole2 = [];
				for (var i = 0; i < receiveChecked.length; i++) {
					var node = receiveChecked[i];
					recRole2.push({
						dkey: node.dkey,
						name: node.name,
						type: node.type
					});
				}
				
				var sel = $('#treeview_json').treeview(true).getSelected()[0];
				var sendRole = {
					dkey: sel.id,
					name: sel.name
				};

				var data = JSON.stringify({
					sendRole: sendRole,
					recRoles: recRole,
					recRoles2: receivingRulesEnabled ? recRole2 : null
				});

				$.ajax({
					type: 'POST',
					url: ActionsUrlHidden + "savesendingroles",
					data: data,
					dataType: 'json',
					encode: true,
					contentType: 'application/json; charset=utf-8',
					success: function (data) {

						if (data == true) {

							Swal.fire({
								title: '${tr.Done}',
									text: '${tr.SendingRolesEditDone}',
									icon: 'success',
									confirmButtonText: '${tr.Resource_OK}',
								allowOutsideClick: false
							});
							$("#structureModal").modal('hide');

						} else {
							Swal.fire({
								title: '${tr.Error}',
									text: '${tr.Repeat}',
								icon: 'error',
								confirmButtonText: '${tr.Resource_OK}',
								allowOutsideClick: false
							});
						}
					}
				});
			}
		})
	});
	//edit role 
	$("#editRoleFormId").submit(function (e) {

		e.preventDefault();

		if ($(this).valid()) {

			var formData = $(this);
			
			Swal.fire({
				title: '${tr.EditRole}',
				text: '${tr.UnderRole}' +  '(' + $(this).find("#PARENT_ROLE1 option:selected").text() + ')',
				icon: 'warning',
				showCancelButton: true,
				confirmButtonColor: '#3085d6',
				cancelButtonColor: '#d33',
				confirmButtonText: '${tr.ConfirmButton}',
				cancelButtonText: '${tr.CancelButton}',
				allowOutsideClick: false
			}).then(function(result) {
				if (result.value) {

					var roleForm = serializeFormJSON(formData);

					$.ajax({
						type: 'POST',
						url: ActionsUrlHidden + "editrole",
						data: JSON.stringify(roleForm),
						dataType: 'json',
						encode: true,
						contentType: 'application/json; charset=utf-8',
						success: function (data) {

							if (data == true) {

								Swal.fire({
									title: '${tr.Done}',
									text: '${tr.SuccessEditRole}',
									icon: 'success',
									confirmButtonText: '${tr.ConfirmButton}',
									allowOutsideClick: false
								});

								$("#search_management_div").empty();

							} else {

								Swal.fire({
									title: '${tr.Error}',
									text: '${tr.Repeat}',
									icon: 'error',
									confirmButtonText: '${tr.ConfirmButton}',
									allowOutsideClick: false
								});
							}
						}
					});
				}
			})
		}
	});


	$("#editRoleFormId2").submit(function (e) {

		e.preventDefault();

		if ($(this).valid()) {

			var formData = $(this);

			Swal.fire({
				title: '${tr.EditRole}',
				text: '${tr.UnderRole}' + '(' + $(this).find("#PARENT_ROLE1 option:selected").text() + ')',
				icon: 'warning',
				showCancelButton: true,
				confirmButtonColor: '#3085d6',
				cancelButtonColor: '#d33',
				confirmButtonText: '${tr.ConfirmButton}',
				cancelButtonText: '${tr.CancelButton}',
				allowOutsideClick: false
			}).then(function(result) {
				if (result.value) {

					var roleForm = serializeFormJSON(formData);

					$.ajax({
						type: 'POST',
						url: ActionsUrlHidden + "editrole",
						data: JSON.stringify(roleForm),
						dataType: 'json',
						encode: true,
						contentType: 'application/json; charset=utf-8',
						success: function (data) {

							if (data == true) {

								var sel = $('#treeview_json').treeview(true).getSelected()[0];

								var newNode = sel;
								newNode.text = roleForm.ROLENAME_AR + '-' + sel.id;
								newNode.parent = roleForm.PARENT_ROLE_ID;

								$(".transaction_data #managementMainName").text(roleForm.ROLENAME_AR + '-' + sel.name);
								$("#editManagementModal .modal_item_name").text(roleForm.ROLENAME_AR + '-' + sel.name);

								Swal.fire({
									title: '${tr.Done}',
									text: '${tr.SuccessEditRole}',
									icon: 'success',
									confirmButtonText: '${tr.Resource_OK}',
									allowOutsideClick: false
								});

								$("#editManagementModal").modal('hide');
								$('.transaction_data').addClass('no_transaction');

								buildTreeView();

							} else {

								Swal.fire({
									title: '${tr.Error}',
									text: '${tr.Repeat}',
									icon: 'error',
									confirmButtonText: '${tr.Resource_OK}',
									allowOutsideClick: false
								});
							}
						}
					});
				}
			})
		}
	});

	$("#editEmpFormId").submit(function (e) {

		e.preventDefault();
	debugger;
		if ($(this).valid()) {

			var formData = $(this);
			
			Swal.fire({
				title: '${tr.EditEmployee}',
				text: '(' + $(this).find("#user_name option:selected").text() + ')',
				icon: 'warning',
				showCancelButton: true,
				confirmButtonColor: '#3085d6',
				cancelButtonColor: '#d33',
				confirmButtonText: '${tr.ConfirmButton}',
				cancelButtonText: '${tr.CancelButton}',
				allowOutsideClick: false
			}).then(function(result) {
				if (result.value) {
					
					var roleForm = serializeFormJSON(formData);
					delete roleForm.PERM_DKEY;

					$.ajax({
						type: 'POST',
						url: ActionsUrlHidden + "updateempinfo",
						data: JSON.stringify(roleForm),
						dataType: 'json',
						encode: true,
						contentType: 'application/json; charset=utf-8',
						success: function (data) {

							if (data == true) {

								Swal.fire({
									title: '${tr.Done}',
									text: '${tr.SuccessEditEmployee}',
									icon: 'success',
									confirmButtonText: '${tr.Resource_OK}',
									allowOutsideClick: false
								});

								$("#searchUserDivId").empty();

							} else {
								Swal.fire({
									title: '${tr.Error}',
									text: '${tr.Repeat}',
									icon: 'error',
									confirmButtonText: '${tr.Resource_OK}',
									allowOutsideClick: false
								});
							}
						}
					});
				}
			})
		}
	});

	$(".deleteManagment").click(function () {
		debugger;
		var sel = $('#treeview_json').treeview(true).getSelected()[0];

		if (sel.lazyLoad == true) {
			Swal.fire({
				title: '${tr.Error}',
				text: '${tr.EditChildRoles}',
				icon: 'error',
				confirmButtonText: '${tr.Resource_OK}',
				allowOutsideClick: false
			});
		} else {

			Swal.fire({
				title: '${tr.AskRemoveRole}',
				text: sel.text,
				icon: 'warning',
				showCancelButton: true,
				confirmButtonColor: '#3085d6',
				cancelButtonColor: '#d33',
				confirmButtonText: '${tr.ConfirmButton}',
				cancelButtonText: '${tr.CancelButton}',
				allowOutsideClick: false
			}).then(function(result) {
				if (result.value) {


					$.ajax({
						type: 'POST',
						url: ActionsUrlHidden + "deleterole&roleId=" + sel.id,
						dataType: 'json',
						encode: true,
						contentType: 'application/json; charset=utf-8',
						success: function (data) {

							if (data.res == 'DONE') {

								Swal.fire({
									title: '${tr.Done}',
									text: '${tr.RemoveSuccessRole}',
									icon: 'success',
									confirmButtonText: '${tr.ConfirmButton}',
									allowOutsideClick: false
								});

								$("#editManagementModal").modal('hide');
								$('.transaction_data').addClass('no_transaction');

								buildTreeView();

							} else if (data.res == 'PEDNING') {

								Swal.fire({
									title: '${tr.Error}',
									text: '${tr.CompleteCorrepondences}',
									icon: 'error',
									confirmButtonText: '${tr.Resource_OK}',
									allowOutsideClick: false
								});

							} else if (data.res == 'ACTIVE_EMPS') {

								Swal.fire({
									title: '${tr.Error}',
									text: '${tr.RemoveAllActive}',
									icon: 'error',
									confirmButtonText: '${tr.Resource_OK}',
									allowOutsideClick: false
								});

							}else if (data.res == 'HAVE_CHILDS') {

								Swal.fire({
									title: '${tr.Error}',
									text: '${tr.HaveChildDepts}',
									icon: 'error',
									confirmButtonText: '${tr.Resource_OK}',
									allowOutsideClick: false
								});

							} else {
								Swal.fire({
									title: '${tr.Error}',
									text: '${tr.Repeat}',
									icon: 'error',
									confirmButtonText: '${tr.Resource_OK}',
									allowOutsideClick: false
								});
							}
						}
					});
				}
			})
		}
	});
	
	var searchDone = 0;
    $("#rulesTree-search").on('keyup', function(){
    	var timer = 0;
		searchDone = 0;
		clearTimeout(timer);
		timer = setTimeout(function () {
			if(searchDone == 0){
				debugger;
				searchDone = 1;
				if($("#sendingRules").hasClass("active")){
					if($("#rulesTree-search").val() == ""){
						$("#treeCheckDivId .tree-node-hidden").removeClass("tree-node-hidden");
					}else{
						$('#treeCheckDivId').treeview('search', [$("#rulesTree-search").val(), {
						    ignoreCase: true,
						    exactMatch: false,
						    revealResults: true,
						  }]);
						$("#treeCheckDivId .node-treeCheckDivId").addClass("tree-node-hidden");
						$("#treeCheckDivId .node-result").removeClass("tree-node-hidden");
					}
				}else{
					if($("#rulesTree-search").val() == ""){
						$("#treeReceiveCheckDivId .tree-node-hidden").removeClass("tree-node-hidden");
					}else{
						$('#treeReceiveCheckDivId').treeview('search', [$("#rulesTree-search").val(), {
						    ignoreCase: true,
						    exactMatch: false,
						    revealResults: true,
						  }]);
						$("#treeReceiveCheckDivId .node-treeReceiveCheckDivId").addClass("tree-node-hidden");
						$("#treeReceiveCheckDivId .node-result").removeClass("tree-node-hidden");
					}
				}
			}
	    }, 300 || 0);
    });
	$("#structureModal .nav-tabs .nav-link").click(function(){
		if($(this).attr("href") == "#sendingRules"){
			if($(this).hasClass("active")){
				sendingRulesSearch = $("#rulesTree-search").val();
			}else{
				receivingRulesSearch = $("#rulesTree-search").val();
				$("#rulesTree-search").val(sendingRulesSearch);
			}
		}else{
			if($(this).hasClass("active")){
				receivingRulesSearch = $("#rulesTree-search").val();
			}else{
				sendingRulesSearch = $("#rulesTree-search").val();
				$("#rulesTree-search").val(receivingRulesSearch);
			}
		}
	});
});

function serializeFormJSON(form) {

	var _serializeArray = $.fn.serializeArray;
	var results = _serializeArray.call(form);

	//Now, find all the checkboxes and append their "checked" state to the results.
	form.find('input[type=checkbox]').each(function (id, item) {
		var $item = $(item);
		var item_value = $item.is(":checked") ? 1 : 0;
		var item_name = $item.attr('name');
		var result_index = null;
		$.each(results, function (index, value) {
			if (value.name == item_name) {
				result_index = index;
			}
		});

		if (result_index != null) {
			// FOUND replace previous value
			results[result_index].value = item_value;
		} else {
			// NO value has been found add new one
			results.push({
				name: item_name,
				value: item_value
			});
		}
	});

	var object = {};
	$.each(results, function (index, item) {
		object[item.name] = item.value;
	});

	return object;

}

function fillRolesBranchList() {
	$.ajax({
		url: ActionsUrlHidden + 'getbrancheslist',
		cache: false
	}).then(function (data) {
		for (var i = 0; i < data.length; i++) {
			var option = $('<option>', {
				value: data[i].BRANCH_ID,
				text: data[i].BRANCH_NAME
			});
			if (data[i].BRANCH_ID == branchId) {
				option.attr("selected", "");
			}
			if(adminType == 'SUPER_ADMIN'){
				$('#RoleBranchInput').append(option);
			}else{
				if (data[i].BRANCH_ID == branchId)
					$('#RoleBranchInput').append(option);
			}
		};
		
		$("#RoleBranchInput").select2({
			theme: 'bootstrap4',
			language: 'ar'
		}).on('change', function () {
			$(this).valid();
		});
	});
}


function _getChildren(node) {
    if (node.nodes === undefined) return [];
    var childrenNodes = node.nodes;
    node.nodes.forEach(function(n) {
        childrenNodes = childrenNodes.concat(_getChildren(n));
    });
    return childrenNodes;
}