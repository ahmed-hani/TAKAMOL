var branchId;
var adminType;
var employeeId;
var permissions = [];

var treeCheck2 ;
var addedNodes2 = [];
var deletedNode2 = [];
var lang;
if ($(window.parent.document).find('#UserLanguage').val().toLocaleLowerCase() === 'ar') {
	  lang = "ar";
	  languageUrl = "apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt";
}else{
	  lang = "en";
	  languageUrl = "apps/ects/scripts/plugins/dataTables/dataTablesEnglish.txt";
}

$(document).ready(function () {

	branchId = $("#branchId").val();
	adminType = $("#adminType").val();

	
	// search role select2
	$('#deptSearch_name').select2({
		theme: 'bootstrap4',
		language: 'ar',
		minimumInputLength: 1,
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
						id: result[i].id,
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

	$("#deptSearch_name").change(function(){
	    // Hide Inputs
		$("#userPerMangerTable tbody").empty();
	});

	$("#deptSearch_name_btn").click(function () {
		$("#userPerMangerTable tbody").empty();

		var roleId = $('#deptSearch_name').find(":selected").val();

		if (roleId != "") {

			
			$.ajax({
				type: 'POST',
				url: ActionsUrlHidden + "getdeptpermissionmangers&roleId="+roleId,
				dataType: 'json',
				encode: true,
				contentType: 'application/json; charset=utf-8',
				success: function (data) {
					if (data.length == 0) {

						Swal.fire({
							title: '${tr.Error}',
							text: '${tr.NoDataFound}',
							icon: 'error',
							confirmButtonText: '${tr.Resource_OK}',
							allowOutsideClick: false
						});

						

					} else {
						$("#userPerMangerTable tbody").empty();

						if (data != null && data.length > 0) {
				        	 for (i = 0; i < data.length; i++) {
				        		 			        		 
				         		var record = "<tr><td>"+data[i].name +"</td>"+
				         		"<td>"+data[i].EMAIL+"</td>" +
				         		"<td>"+data[i].MOBILE+"</td></tr>";
				         		$("#userPerMangerTable").find("tbody").append(record);
				         		
				        	 }
							} else {
								if (display == "block") {
									$("#userRolesTable tbody").append('<tr class="odd"><td valign="top"  class="dataTables_empty">' + resources_empty_table + '</td></tr>');
								} else {
									$("#userRolesTable tbody").append('<tr class="odd"><td valign="top"  class="dataTables_empty">' + resources_empty_table + '</td></tr>');
								}
							}
					}
				}
			});
		}
	});
	
	
	
	
	
	
	
	//when delete emp event button
	$('#dataTables-employees').on('click', '.delete_btn', function (e) {
		var row = table.row($(this).parents('tr'));
		var employee = row.data();

		Swal.fire({
			title: '${tr.AskForDelete} ' + employee['FIRSTNAME_AR'] + ' ' + employee['LASTNAME_AR'] + '  (' + employee['USERCODE'] + ')' + resources_questionMark,
			text: '${tr.Undone}',
			icon: 'warning',
			showCancelButton: true,
			confirmButtonColor: '#3085d6',
			cancelButtonColor: '#d33',
			confirmButtonText: '${tr.ConfirmButton}',
			cancelButtonText: '${tr.CancelButton}',
			allowOutsideClick: false
		}).then(function(result) {
			if (result.value) {

				var sel = $('#treeview_json').treeview(true).getSelected()[0];

				data = JSON.stringify({
					DKEY: employee.DKEY,
					USERDKEY: employee.USERDKEY,
					ROLE_ID: sel.id
				});

				$.ajax({
					type: 'POST',
					url: ActionsUrlHidden + "deleteroleuser",
					data: data,
					dataType: 'json',
					encode: true,
					contentType: 'application/json; charset=utf-8',
					success: function (data) {

						if (data.res == 'DONE') {

							Swal.fire({
								title: '${tr.Done}',
								text: '${tr.RemoveUserSuccess}',
								icon: 'success',
								confirmButtonText: '${tr.Resource_OK}',
								allowOutsideClick: false
							});

							totalDataTableRecords = totalDataTableRecords - 1;
							table.page.info().recordsTotal = totalDataTableRecords;

							row.remove();
							table.draw('page');

						} else if (data.res == 'PENDING') {
							Swal.fire({
								title: '${tr.UnableSaveEmployee}',
								text: '${tr.PendingCorrespondence}',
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
	});


	//show Modal for search user info
	$("#search_user_btn").click(function () {
		$("#searchUserDivId").empty();

		var name = $('#user_name').find(":selected").val();

		if (name != "") {

			var parentElement = document.getElementById("searchUserDivId");

			var data = {
				DKEY: name,
				FolderView: 'CSUSER_EDIT',
				DBName: 'dPortal',
				UseFM: 'yes',
				UseDF: 'yes'
			};

			$.ajax({
				type: "POST",
				url: 'ShowOrganization',
				data: data,
				success: function (data) {
					appendElements(data, parentElement, idNum, 3);

					// append button or elements you need
					var div = document.createElement("div");
					div.className = "form-group";

					var button = document.createElement("button");
					button.setAttribute("class", "btn btn-warning btn-lg float-right");
					button.setAttribute("type", "submit");
					// button.innerHTML = "<i class='fa fa-save'></i> " + resources_save_edit;
					button.innerHTML = "<i class='fa fa-save'></i> " + '${tr.SaveEdit}';
					div.appendChild(button);
					
//					var resetBtn = document.createElement("button");
//					resetBtn.setAttribute("class", "btn btn-info btn-lg float-right ml-2");
//					resetBtn.setAttribute("type", "button");
//					resetBtn.setAttribute("onclick", "resetPassword()");
//					resetBtn.innerHTML = "<i class='fa fa-key'></i> " + resources_reset_password;
//					div.appendChild(resetBtn);
					

					var showRolesBtn = document.createElement("button");
					showRolesBtn.setAttribute("class", "btn btn-success btn-lg float-right  ml-2");
					showRolesBtn.setAttribute("type", "button");
					showRolesBtn.setAttribute("data-toggle", "modal");
					showRolesBtn.setAttribute("data-target", "#showUserRolesModal");
					// showRolesBtn.innerHTML = "<i class='fa fa-sitemap'></i> " + resources_ShowUserRoles;
					showRolesBtn.innerHTML = "<i class='fa fa-sitemap'></i> " + '${tr.ShowUserRoles}';
					div.appendChild(showRolesBtn);

					parentElement.appendChild(div);

					$('.tab-content').addClass('sk-loading');
					setTimeout(function () {
						$('.tab-content').removeClass('sk-loading');
					}, 300);
					// Show Inputs
					$('#searchUserDivId').show('slow');
				}
			});
		}
	});
	


	
	// get users on select2
	$('#user_name').select2({
		theme: 'bootstrap4',
		language: 'ar',
		minimumInputLength: 1,
		ajax: {
			url: ActionsUrlHidden + "getusersbybranchid&adminType=" + $("#adminType").val(),
			params: {
				contentType: 'application/json; charset=utf-8'
			},
			dataType: 'json',
			type: 'POST',
			delay: 250,
			data: function (params) {
				var query = {
					search: params.term,
					page: params.page || 1
				}
				return query;
			},
			processResults: function (result) {
				users = [];
				users.push({
					id: '0',
					text: " ",
					selected: true
				});
				for (var i = 0; i < result.length; i++) {

					users.push({
						id: result[i].id,
						text: result[i].firstName + " " + result[i].lastName + '(' + result[i].userCode + ')',
						value: true
					});
				}
				return {
					results: users
				};
			}
		}
	});
	
	$("#user_name").change(function(){
        // Hide Inputs
        $('#searchUserDivId').empty();
    });

	// show user properties Model
	$('#dataTables-employees').on('click', '.roles_btn', function (e) {
		$("#userPropDivId").empty();

		var emp = table.row($(this).parents('tr')).data();

		$("#rolesModal .modal_item_name").text(emp.FIRSTNAME_AR + ' ' + emp.LASTNAME_AR + '(' + emp.USERCODE + ')');

		var isSecerty = emp.IS_SECRETARY;

		var viewName = 'CSUSERROLES';

		if (isSecerty == 'true') {
			viewName = 'CSUSERROLES_SECRETARY';
		}

		var data = {
			DKEY: emp.DKEY,
			FolderView: viewName,
			DBName: 'dPortal',
			UseFM: 'yes',
			UseDF: 'yes'
		};

		$.ajax({
			type: "POST",
			url: 'ShowOrganization',
			data: data,
			success: function (data) {
				
				var parentElement = document.getElementById("userPropDivId");
				var firstRec = [data[0], data[1], data[2]];
				var secondRec = data.splice(3, data.length-3);

				appendElements(firstRec, parentElement, idNum, 4);
				appendElements(secondRec, parentElement, idNum, 4);
				
//				$("#userPropDivId").css({"pointer-events": "none", "opacity": "0.6"});
				
//				fillPermissionNames("PERMISSION_ID", "permissionNameDiv");
//				$('#PERMISSION_ID').val(data[data.length-1].filleddata).trigger('change');
			}
		});
	});


	$("#userPropsFormId").submit(function (e) {
		debugger;
		e.preventDefault();

		if ($(this).valid()) {

			var formData = $(this);
			
			Swal.fire({
				title: '${tr.AskSaveEdit}',
				icon: 'warning',
				showCancelButton: true,
				confirmButtonColor: '#3085d6',
				cancelButtonColor: '#d33',
				confirmButtonText: '${tr.ConfirmButton}',
				cancelButtonText: '${tr.CancelButton}',
				allowOutsideClick: false
			}).then(function(result) {
				if (result.value) {
					debugger;
					var roleForm = serializeFormJSON(formData);
					var activeSelected = roleForm.ACTIVE;
					var canUpd = "true";
					if(activeSelected == true || activeSelected == "true")
					{
						canUpd = getNbActiveCtsUsers();
					}
					
					if(canUpd == "true" || canUpd == true){
						$.ajax({
							type: 'POST',
							url: ActionsUrlHidden + "savepermissions",
							data: JSON.stringify(roleForm),
							dataType: 'json',
							encode: true,
							contentType: 'application/json; charset=utf-8',
							success: function (data) {
	
								if (data == true) {
	
									Swal.fire({
										title: '${tr.Done}',
										text: '${tr.SaveSuccess}',
										icon: 'success',
										confirmButtonText: '${tr.Resource_OK}',
										allowOutsideClick: false
									});
	
									$("#rolesModal").modal('hide');
	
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
					else{
						Swal.fire({
							title: '${tr.Error}',
							text: '${tr.TotalExceeded}',
							icon: 'error',
							confirmButtonText: '${tr.Resource_OK}',
							allowOutsideClick: false
						});
					}
				}
			})
		}
	});


	// show transfer correspondences Model
	$('#dataTables-employees').on('click', '.moveTransactions_btn', function (e) {
		var emp = table.row($(this).parents('tr')).data();
		$("#selectedUserCodeId").val(emp.USERCODE);

		var sel = $('#treeview_json').treeview(true).getSelected()[0];

		$("#moveTransactionModal .modal_item_name").text(emp.FIRSTNAME_AR + ' ' + emp.LASTNAME_AR + '(' + emp.USERCODE + ')');

		var formTData = {
			NodeName: tableTransferNodeName,
			UserCode: emp.USERCODE,
			RoleName: sel.name
		};

		buildTransfersDataTableColumnsDef(formTData);

	});

	$("#check_all").on('change', function () {
		if ($(this).is(':checked')) {
			trasnferTable.rows().select();
		} else {
			trasnferTable.rows().deselect();
		}
	});

	$("#doMoveTransaction").click(function () {
		var columns = trasnferTable.rows({
			selected: true
		}).data();
		var sel = $('#treeview_json').treeview(true).getSelected()[0];
		var selectedFolderIds = [];
		var selectedEmp;

		$.each(columns, function (key, value) {
			selectedFolderIds[key] = (value['FOLDER_ID']);
		});

		if (selectedFolderIds.length <= 0) {
			swal.fire({
				icon: 'warning',
				text: '${tr.SelectOneTransferAtleast}',
				confirmButtonText: '${tr.Resource_OK}'
			});
		} else {

			var innerHtml = '<h2 class="m-b-md">' + '${tr.PleaseSelectEmployee}' + '</h2>';
			innerHtml += '<select id="emp-select2">';
			innerHtml += '<option value="0">' + '${tr.PleaseSelectEmployee}' + '</option>';

			$.ajax({
				type: 'POST',
				url: ActionsUrlHidden + "getusersbyroleid&roleId=" + sel.id,
				dataType: 'json',
				encode: true,
				contentType: 'application/json; charset=utf-8',
				success: function (data) {
					$.each(data, function (key, emp) {
						if (emp.userCode != $("#selectedUserCodeId").val())
							innerHtml += '<option value="' + emp.dkey + '-' + emp.userCode + '">' + emp.firstName + ' ' + emp.lastName + '</option>';
					});

					innerHtml += '</select>';
					innerHtml += '<p  id="warnDivId" class=" m-t-sm alert alert-danger" style = "display: none"> ' + '${tr.PleaseSelectEmployee}' + '</p>';

					$("#warnDivId").hide();

					swal.fire({
						confirmButtonText: "<i class='fa fa-send-o'></i> " + '${tr.TransferSelected}',
						cancelButtonText: '${tr.Resource_Cancel}',
						showCancelButton: true,
						confirmButtonColor: "#DD6B55",
						showLoaderOnConfirm: true,
						allowOutsideClick: false,
						html: innerHtml,
						onOpen: function() {
							$('#emp-select2').select2({
								theme: 'bootstrap4',
								language: 'ar',
								tags: true
							})
						},
						preConfirm: function() {
							
							selectedEmp = $("#emp-select2 option:selected").val();

							if (selectedEmp == "0") {
								$("#warnDivId").show();
								return false
							} else {
								$("#warnDivId").hide();
								return true;
							}

						}
					}).then(function(result) {
						if (result.value) {
							
							var selectEmpInfo = selectedEmp.split("-");

							var transferObj = {
								selectedUserCode: $("#selectedUserCodeId").val(),
								takenUserKey: selectEmpInfo[0],
								takenUserCode: selectEmpInfo[1],
								folderIds: selectedFolderIds
							};


							$.ajax({
								type: 'POST',
								url: ActionsUrlHidden + "transactionassignmentto",
								data: JSON.stringify(transferObj),
								dataType: 'json',
								encode: true,
								contentType: 'application/json; charset=utf-8',
								success: function (data) {

									if (data == true) {

										Swal.fire({
											title: '${tr.Done}',
											text: '${tr.TransferSuccess}',
											icon: 'success',
											confirmButtonText: '${tr.Resource_OK}',
											allowOutsideClick: false
										});

										$("#moveTransactionModal").modal('hide');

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
					});
				}
			});
		}
	});

	$("#assignUserToManagement").click(function () {
		var sel = $('#treeview_json').treeview(true).getSelected()[0];
		var innerHtml = '<h2 class="m-b-md">' + '${tr.PleaseSelectEmployee}' + '</h2>';
		innerHtml += '<select id="emp-select2-2">';
		innerHtml += '<option value="0">' + '${tr.PleaseSelectEmployee}' + '</option>';
		innerHtml += '</select>';
		innerHtml += '<p  id="warnDivId2" class=" m-t-sm alert alert-danger" style = "display: none"> ' + '${tr.PleaseSelectEmployee}' + '</p>';

		$("#warnDivId2").hide();

		swal.fire({
			confirmButtonText: "<i class='fa fa-plus'></i> " + '${tr.AddNewEmployee}',
			cancelButtonText: '${tr.Resource_Cancel}',
			showCancelButton: true,
			confirmButtonColor: "#DD6B55",
			showLoaderOnConfirm: true,
			allowOutsideClick: false,
			html: innerHtml,
			onOpen: function() {
				$('#emp-select2-2').select2({
					theme: 'bootstrap4',
					language: 'ar',
					minimumInputLength: 1,
					ajax: {
						url: ActionsUrlHidden + "getusersbybranchidwithoutrole&roleId=" + sel.id,
						params: {
							contentType: 'application/json; charset=utf-8'
						},
						dataType: 'json',
						type: 'POST',
						delay: 150,
						data: function (params) {
							$("#warnDivId2").hide();
							var query = {
								search: params.term,
								page: params.page || 1
							}
							return query;
						},
						processResults: function (result) {

							var emps = [];

							for (var i = 0; i < result.length; i++) {
								emps.push({
									id: result[i].id,
									text: result[i].firstName + ' ' + result[i].lastName + '(' + result[i].userCode + ')',
									value: true
								});
							}
							return {
								results: emps
							};
						}
					}
				})
			},
			preConfirm: function() {

				selectedEmp = $("#emp-select2-2 option:selected").val();

				if (selectedEmp == "0") {
					$("#warnDivId2").show();
					return false
				} else {
					$("#warnDivId2").hide();
					return true;
				}
			}
		}).then(function(result) {
			if (result.value) {
				var canAddUsr = getNbActiveCtsUsers();
				if(canAddUsr == "true" || canAddUsr == true){
					$.ajax({
						type: 'POST',
						url: ActionsUrlHidden + "addnewuseronrolebyid&roleKey=" + sel.id + '&userkey=' + selectedEmp,
						dataType: 'json',
						encode: true,
						contentType: 'application/json; charset=utf-8',
						success: function (data) {
							if (data == true) {
								Swal.fire({
									title: '${tr.Done}',
									text: '${tr.AddNewEmployeeDone}',
									icon: 'success',
									confirmButtonText: '${tr.Resource_OK}',
									allowOutsideClick: false
								});
	
								buildDataTableColumnsDef(formData)
								resultLicenseCts = "false";
	
							} else {
								resultLicenseCts = "false";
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
				else{
					Swal.fire({
						title: '${tr.Error}',
						text: '${tr.TotalExceeded}',
						icon: 'error',
						confirmButtonText: '${tr.Resource_OK}',
						allowOutsideClick: false
					});
				}
			}
		});
	});

	//show modal for sending role info

	$('#dataTables-employees').on('click', '.empStructure_btn', function (e) {
		$("#treeCheckDivId2").empty();
		$("#userCodeSearch").val('');
		$("#userKeySearch").val('');

		var emp = table.row($(this).parents('tr')).data();

		$("#userCodeSearch").val(emp.USERCODE);
		$("#userKeySearch").val(emp.USERDKEY);

		$("#empStructureModal .modal_item_name").text(emp.FIRSTNAME_AR + ' ' + emp.LASTNAME_AR + '(' + emp.USERCODE + ')');
		$('.modal-body').addClass('sk-loading');
		
		addedNodes2 = [];
		deletedNode2 = [];

		var url = ActionsUrlHidden + "getempstructureorganizationrootnode&id=" + $("#UserDefaultDepartment", window.parent.document).val() +"&userKey=" + emp.USERDKEY;
		var treeCheck2 = $('#treeCheckDivId2').treeview({
			nodeIcon: "fa fa-desktop",
			expandIcon: 'fa fa-angle-left',
			collapseIcon: 'fa fa-angle-down',
			checkedIcon: 'fa fa-check-circle',
			uncheckedIcon: 'fa fa-circle-o',
			showBorder: false,
			showCheckbox: true,
			dataUrl: {
				type: "POST",
				url: url,
				success: function (data) {
					setTimeout(function() {
						var map = new Map();
						var res = [];

						for (var i = 0; i < data.length; i++) {
							var node = data[i];

							if (node.checked == '1') {
								var state = {
									checked: true,
									disabled: false,
									expanded: false,
									selected: false
								};
								node.state = state;
							}
							
							map.set(node.id, node);
							
							//if(node.parent == "CTS_ROLE")
								res.push(map.get(node.id));
						}

						for (var x = 0; x < data.length; x++) {
							var current = data[x];
							var parentId = current.parent;
							if (parentId != null) {
								var parent = map.get(parentId);
								if (parent != null) {
									if (!parent.nodes.includes(current)) {
										parent.nodes.push(current);
									}
								}
							}
						}
						return res;
					}, 1);
				}
			},
			lazyLoad: function (node, display) {
				$.ajax({
					type: "POST",
					url: ActionsUrlHidden + "getempstructureorganizationtreenodes&id=" + node.name + "&userKey=" + emp.USERDKEY,
					success: function (data) {
						setTimeout(function() {
							var map = new Map();
							var res = [];

							for (var i = 0; i < data.length; i++) {
								var node = data[i];

								if (node.checked == '1') {
									var state = {
										checked: true,
										disabled: false,
										selected: false
									};
									node.state = state;
								}
								
								map.set(node.id, node);
								
								//if(node.parent == "CTS_ROLE")
									res.push(map.get(node.id));
							}

							for (var x = 0; x < data.length; x++) {
								var current = data[x];
								var parentId = current.parent;
								if (parentId != null) {
									var parent = map.get(parentId);
									if (parent != null) {
										if (!parent.nodes.includes(current)) {
											parent.nodes.push(current);
										}
									}
								}
							}
							display(res);
						}, 1);
					}
				});
			},
			onNodeUnchecked: function (event, node) {
				deletedNode2.push({
					dkey: node.dkey,
					name: node.name,
					type: node.type
				});
			},
			onNodeChecked: function (event, node) {
				addedNodes2.push({
					dkey: node.dkey,
					name: node.name,
					type: node.type
				});
			}		});
		$('.modal-body').removeClass('sk-loading');
	});

	// update user search role info button
	$('#saveEmpStructure').on('click', function () {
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
			if (result.value) {

				var allRoles = addedNodes2.concat(deletedNode2);

				var data = {
					userCode: $("#userCodeSearch").val(),
					userKey: $("#userKeySearch").val(),
					checkedRoles: addedNodes2,
					allRoles: allRoles
				};

				$.ajax({
					type: 'POST',
					url: ActionsUrlHidden + "saveusersearchroles",
					data: JSON.stringify(data),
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
							$("#empStructureModal").modal('hide');

						} else {
							Swal.fire({
								title: '${tr.Error}',
								text: '${tr.Repeat}',
								icon: 'error',
								confirmButtonText: '${tr.Resource_OK}',
								allowOutsideClick: false
							});
						}
						
						addedNodes2 = [];
						deletedNode2 = [];
					}
				});
			}
		})
	});

	$("#newEmpModal").on('show.bs.modal', function () {

		restAddEmpForm();

		fillBranchList();
		fillPrivacyList();

	});

	$("#addNewEmpForm").submit(function (e) {
		e.preventDefault();

		if ($(this).valid()) {

			var formData = $(this);
			
			Swal.fire({
				title: '${tr.AskAddEmployee}',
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
					var usercode=roleForm.UserCodeInput;
					var email=roleForm.EmailInput;
					var emailUser = email.split('@')[0];
					if (usercode === emailUser) {
					$.ajax({
						type: 'POST',
						url: ActionsUrlHidden + "createnewemp",
						data: JSON.stringify(roleForm),
						dataType: 'json',
						encode: true,
						contentType: 'application/json; charset=utf-8',
						success: function (data) {

							if (data.res == 'DONE') {

								Swal.fire({
									title: '${tr.Done}',
									text: '${tr.AddNewEmployeeDone}',
									icon: 'success',
									confirmButtonText: '${tr.Resource_OK}',
									allowOutsideClick: false
								});

								$("#newEmpModal").modal('hide');


							} else if (data.res == 'DUPLICATION') {

								Swal.fire({
									title: '${tr.Error}',
									text: '${tr.DuplicateAddEmployee}',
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
				} else {
					Swal.fire({
						title: '${tr.Error}',
						text: resource_usercode_validate,
						icon: 'error',
						confirmButtonText: '${tr.Resource_OK}',
						allowOutsideClick: false
					});
				}
				}
			})
		}
	});
	
	$('#dataTables-employees').on('click', '.move_user_btn', function (e) {
		var row = table.row($(this).parents('tr'));
		var employee = row.data();
		employeeId = employee.USERDKEY;
		
		$("#treeCheckDivId3").empty();
		
		var selectedDept = $('#treeview_json').treeview(true).getSelected()[0];
		
		buildMoveUserTreeView();
	});

	// save move user button
	$('#saveMoveUser').on('click', function () {
		moveUserClick();
	});
	
	// show Modal for show user roles
	$("#showUserRolesModal").on('show.bs.modal', function () {
		var name = $('#user_name').find(":selected").val(); 
		
			$.ajax({
				type: "POST",
				url: ActionsUrlHidden + "getuserroles&userDkey=" + name,
				success: function (data) {

					$("#userRolesTable tbody").empty();

					if (data != null && data.length > 0) {
			        	 for (i = 0; i < data.length; i++) {
			        		 			        		 
			         		var record = "<tr><td>"+data[i].name +"</td>"+"</tr>";
			         		$("#userRolesTable").find("tbody").append(record);
			         		
			        	 }
						} else {
							if (display == "block") {
								$("#userRolesTable tbody").append('<tr class="odd"><td valign="top"  class="dataTables_empty">' + resources_empty_table + '</td></tr>');
							} else {
								$("#userRolesTable tbody").append('<tr class="odd"><td valign="top"  class="dataTables_empty">' + resources_empty_table + '</td></tr>');
							}
						}
				}
			});
	});
});

function buildMoveUserTreeView() {
	var url = ActionsUrlHidden + "inittreenodes&adminType=" + $("#adminType").val();
	
	var moveUserTree = $('#treeCheckDivId3').treeview({
		nodeIcon: "fa fa-desktop",
		expandIcon: 'fa fa-angle-left',
		collapseIcon: 'fa fa-angle-down',
		showBorder: false,
		dataUrl: {
			type: "POST",
			url: url,
			success: function (data) {
				setTimeout(function() {
					return data;
				}, 30);
			}
		},
		lazyLoad: function (node, display) {
			$.ajax({
				type: "POST",
				url: ActionsUrlHidden + "getorgagnizationtreenodes&id=" + node.name,
				success: function (data) {
					setTimeout(function() {
						display(data);
					}, 100);
				}
			});
		},
		onNodeSelected: function (event, data) {
			selectedToDeptId = data.id;
		}
	});
}

function moveUserClick() {
	var url = ActionsUrlHidden + 'CheckUserTransfers';
	
	var data = {
		userId: employeeId
	}
	var postedData = JSON.stringify(data);
	$.ajax({
		url: url,
		type:"POST",
		data: JSON.parse(postedData),
		async: false
	}).then(function (data) {
		if (data.STATUS == 'ERROR') {
			alert(data.MESSAGE);
		} else {
			if(data.HAS_TRANSFERS == 'YES') {
				Swal.fire({
					title: '${tr.CannotMoveUser}',
					text: '${tr.OpenedTransfersExists}',
					icon: 'warning',
					confirmButtonText: '${tr.Resource_OK}',
					allowOutsideClick: false
				});
			}
			else {
				confirmMoveUser();
			}
		}
	});
}

function confirmMoveUser() {
	var fromDept = $('#treeview_json').treeview(true).getSelected()[0];
	var toDept = $('#treeCheckDivId3').treeview(true).getSelected()[0];
	if(toDept) {
		if(fromDept.id != toDept.id) {
			var url = ActionsUrlHidden + 'MoveUserToDepartment';
			
			var postedData = JSON.stringify({
				oldDepartmentId: fromDept.id,
				newDepartmentId: toDept.id,
				userId: employeeId
			});
			
			$.ajax({
				url: url,
				type:"POST",
				data: JSON.parse(postedData),
				async: false
			}).then(function (data) {
				if (data.STATUS == 'ERROR') {
					alert(data.MESSAGE);
				} else {
					$("#moveUserModal").modal('hide');
					buildDataTableColumnsDef(formData);
					Swal.fire({
						title: '${tr.UserMoved}',
						text: '${tr.UserMovedSuccessfully}',
						icon: 'success',
						confirmButtonText: '${tr.Resource_OK}',
						allowOutsideClick: false
					});
				}
			});
		}
		else {
			Swal.fire({
				title: '${tr.CorrespondenceWarning}',
				text: '${tr.ChooseDifferentDepartment}',
				icon: 'warning',
				confirmButtonText: '${tr.Resource_OK}',
				allowOutsideClick: false
			});
		}
	}
	else {
		Swal.fire({
			title: '${tr.CorrespondenceWarning}',
			text: '${tr.PleaseChooseDepartment}',
			icon: 'warning',
			confirmButtonText: '${tr.Resource_OK}',
			allowOutsideClick: false
		});
	}
}

function buildTransfersDataTableColumnsDef(formTData) {
	totalDataTableRecords2 = "";
    debugger;
	var Where = "TRANSFER_TO ='" + formTData.UserCode + "' AND TRANSFER_STATUS = 'Inbox' AND TRANSFER_TO_DEPT= '" + formTData.RoleName + "'";

	$.ajax({
		type: "POST",
		url: 'AdvancedSearchColumnsDef',
		data: {
			NodeName: formTData.NodeName,
			UserCode: formTData.UserCode
		},
		success: function (data) {

			var jsonArray = [];

			for (var y = 0; y < data.ColumnsDef.length; y++) {

				var obj = {};
				obj.data = data.ColumnsDef[y].Name;
				obj.title = data.ColumnsDef[y].Description;
				obj.width = data.ColumnsDef[y].width + 'px';
				jsonArray.push(obj);
			}

			if ($.fn.dataTable.isDataTable('#dataTables_move_transaction')) {
				$('#dataTables_move_transaction').DataTable().clear();
				$('#dataTables_move_transaction').DataTable().destroy();
			}

			trasnferTable = $('#dataTables_move_transaction').DataTable({
				ordering: false,
				scrollX: true,
				filter: false,
				language: {
					"url": languageUrl
				},
				pageLength: 10,
				responsive: true,
				dom: '<"html5buttons"B>lTfgitp',

				columns: jsonArray,
				'bJQueryUI': true,
				"processing": true,
				"serverSide": true,
				"deferRender": true,
//				"scrollX": true,
				"ajax": {
					"url": "GetCTSRecords",
					"type": "POST",
					"data": function (d) {
						return $.extend({}, d, {
							"NodeName": formTData.NodeName,
							"Count": "no",
							"JSONCTS": "true",
							"FieldList": "min",
							"totalDataTableRecords": totalDataTableRecords2,
							"LinkType": "both",
							"TableType": "Parent",
							"Where": Where
						});
					}
				},
				select: {
					style: 'multi'
				},
				"initComplete": function (settings, json) {
					totalDataTableRecords2 = json.totalDataTableRecords;
				},
				"fnDrawCallback": function (oSettings) {
					$('[data-toggle="tooltip"]').tooltip();
				},
				createdRow: function (row, data, dataIndex) {
					debugger;
					var documentType = $(row).find('td:nth-child(3)').text();
								    	var documentTypeText = '';
								    	
								    	if(lang == "ar"){
									    	switch(documentType)
									    	{
									    		case 'Incoming':
									    		{
									    			documentTypeText = '&#x0648;&#x0627;&#x0631;&#x062F; &#x062E;&#x0627;&#x0631;&#x062C;&#x064A;';
									    			break;
									    		}
									    		case 'Internal_Draft':
									    		{
									    			documentTypeText = '&#x0645;&#x0633;&#x0648;&#x062F;&#x0629; &#x062F;&#x0627;&#x062E;&#x0644;&#x064A;&#x0629;';
									    			break;
									    		}
									    		case 'Internal':
									    		{
									    			documentTypeText = '&#x0645;&#x0639;&#x0627;&#x0645;&#x0644;&#x0629; &#x062F;&#x0627;&#x062E;&#x0644;&#x064A;&#x0629;';
									    			break;
									    		}
									    		case 'Outgoing':
									    		{
									    			documentTypeText = '&#x0635;&#x0627;&#x062F;&#x0631; &#x062E;&#x0627;&#x0631;&#x062C;&#x064A;';
									    			break;
									    		}
									    		case 'Circular':
									    		{
									    			documentTypeText = '&#x062A;&#x0639;&#x0645;&#x064A;&#x0645;';
									    			break;
									    		}
									    	}
								    	}
								    	else{
								    		documentTypeText = documentType;
								    	}

								    	$(row).find('td:nth-child(3)').html(documentTypeText);
				}
			});
		}
	});
}

function fillBranchList() {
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
				$('#BranchInput').append(option);
			}else{
				if (data[i].BRANCH_ID == branchId)
					$('#BranchInput').append(option);
			}
		};
	});
}

function fillPrivacyList() {
	$.ajax({
		url: ActionsUrlHidden + 'privacylist',
		cache: false
	}).then(function (data) {
		for (var i = 0; i < data.length; i++) {
			var option = $('<option>', {
				value: data[i].Value,
				text: data[i].TextAr
			});
			$('#PrivacyLevelInput').append(option);
		};
	});
}

function fillPermissionNames(fieldId, parentId) {
	if($('#' + fieldId).length != 0)
		return;
	
	if(permissions.length == 0)
	{
		$.ajax({
			url: 'PermissionServlet?C=permissionList',
			async: false,
			success: function (result) {
				permissions[-1] = '...';
				for (var i = 0; i < result.length; i++) {
					var permission = result[i].Text;
					
					permissions[result[i].Value] = permission;
				}
			}
		});
	
	}
	var controlObj = {
		"Type": "list",
		"DBName": "dPortal",
		"TableName": "CSPERMISSIONS",
		"IdField": "DKEY",
		"TextField": "PERMISSION_NAME",
		"values": permissions
	}

	var values = controlObj.values != null ? controlObj.values : [];
	var add = new LinkControl(window,document);
	add.setCtrlType(controlObj.Type);
	add.setLinkType(controlObj.Type);
	if(values) {
		add.setValues(values);
	}
	add.setName(fieldId);
	add.setParent($("#" + parentId));
	add.setIsMand("true");
	add.setDBName(controlObj.DBName);
	add.setTableName(controlObj.TableName);
	add.setSrcFields(controlObj.IdField);
	add.setReturnField(controlObj.TextField);
	add.initiate();
	
	$('#PERMISSION_ID').on('select2:select', function (e) {
		clearPermissionSwitches();
		var selectedId = $(this).val();
		if(selectedId != -1) {
			$.ajax({
				url: 'PermissionServlet?C=getpermissionbyid&id=' + selectedId,
				async: false,
				success: function (result) {
					var permission = result.permission;
					$("#PRIVACY").val(permission.PRIVACY).trigger('change');
					$("#SECRECY").val(permission.SECRECY).trigger('change');
					if(permission.STRUC_RECEIVER == "1"){
						$("#STRUC_RECEIVER1").trigger("click")
					}
					if(permission.STRUC_SENDER == "1"){
						$("#STRUC_SENDER1").trigger("click")
					}
					if(permission.ACTIVE == "1"){
						$("#ACTIVE1").trigger("click")
					}
					if(permission.IS_MANAGER == "1"){
						$("#IS_MANAGER1").trigger("click")
					}
					if(permission.IS_PERMISSION_MANAGER == "1"){
						$("#IS_PERMISSION_MANAGER1").trigger("click")
					}
					if(permission.CREATE_OUTGOING == "1"){
						$("#CREATE_OUTGOING1").trigger("click")
					}
					if(permission.CREATE_INCOMING == "1"){
						$("#CREATE_INCOMING1").trigger("click")
					}
					if(permission.CREATE_CIRCULAR == "1"){
						$("#CREATE_CIRCULAR1").trigger("click")
					}
					if(permission.VIEW_ATTACHMENT == "1"){
						$("#VIEW_ATTACHMENT1").trigger("click")
					}
					if(permission.MANAGECORRESPONDENCE == "1"){
						$("#MANAGECORRESPONDENCE1").trigger("click")
					}
					if(permission.IS_PRINT_PERMISSION == "1"){
						$("#IS_PRINT_PERMISSION1").trigger("click")
					}
					if(permission.WITHOUT_PRINT_WATERMARK == "1"){
						$("#WITHOUT_PRINT_WATERMARK1").trigger("click")
					}
					if(permission.IS_SEND_OUTGOING == "1"){
						$("#IS_SEND_OUTGOING1").trigger("click")
					}
				}
			});
		}
	});
}

function clearPermissionSwitches() {
	$("#userPropDivId .select2_normal").val('1').trigger('change');
	$('#userPropDivId .js-switch').each(function () {
		if($(this).is(':checked')){
			$(this).trigger("click")
		}
	});
}

function restAddEmpForm() {

	document.getElementById("addNewEmpForm").reset();
	$("#BranchInput").empty();
	$("#PrivacyLevelInput").empty();
}

function serializeFormJSON(form) {
	var _serializeArray = $.fn.serializeArray;
	var results = _serializeArray.call(form);

	//Now, find all the checkboxes and append their "checked" state to the results.
	form.find('input[type=checkbox]').each(function (id, item) {
		var $item = $(item);
		var item_value = $item.is(":checked") ? 'true' : 'false';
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

function resetPassword()
{
	Swal.fire({
		title: '${tr.AskResetPassword}',
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#3085d6',
		cancelButtonColor: '#d33',
		confirmButtonText: '${tr.ConfirmButton}',
		cancelButtonText: '${tr.CancelButton}',
		allowOutsideClick: false
	}).then(function(result) {
		if (result.value) {
			
			var name = $('#user_name').find(":selected").val();
			var request = {};
			request['user'] = name;
			$.ajax({
				type: 'POST',
				url: ActionsUrlHidden + "resetpassword",
				data: JSON.stringify(request),
				dataType: 'json',
				encode: true,
				contentType: 'application/json; charset=utf-8',
				success: function (data) {
					if (data == true) {

						Swal.fire({
							title: '${tr.Done}',
							text: '${tr.SaveSuccess}',
							icon: 'success',
							confirmButtonText: '${tr.Resource_OK}',
							allowOutsideClick: false
						});

						$("#rolesModal").modal('hide');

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
	});
}

function mfetchuserDetails(){
	var usercode=$("#UserCodeInput").val();

if(usercode!=""){
	$('.modal-body').addClass('sk-loading');

	$.ajax({
		type: 'GET',
		url: "CTSC?C=getuserinfobyidldap&usercode="+usercode,
		
		dataType: 'json',
		encode: true,
		contentType: 'application/json; charset=utf-8',
		success: function (data) {
			debugger;
			$('.modal-body').removeClass('sk-loading');
			if (data.done == "true") {
            if(data.mailNickName!="")
			$("#UserCodeInput").val(data.mailNickName);
			
            $("#FirstNameEnInput").val(data.FirstNameEn);
			$("#LastNameEnInput").val(data.LastNameEn);
			$("#FirstNameArInput").val(data.FirstNameAR);
			$("#LastNameArInput").val(data.LastNameAR);
			$("#PhoneInput").val(data.mobile);
			$("#EmailInput").val(data.mail);
				

			} else {
				Swal.fire({
					title: '${tr.Error}',
					text: '${tr.NoDataFound}',
					icon: 'error',
					confirmButtonText: '${tr.Resource_OK}',
					allowOutsideClick: false
				});
			}
		},
		 error: function (jqXHR, textStatus, errorThrown) 
		 {
			 $('.modal-body').removeClass('sk-loading');
			 Swal.fire({
					title: '${tr.Error}',
					text: "Service Error",
					icon: 'error',
					confirmButtonText: '${tr.Resource_OK}',
					allowOutsideClick: false
				});
			 
		 
		 }
	});
	
	
}else{
	Swal.fire({
		title: '${tr.Error}',
		text: '${tr.PleaseSelectEmployee}',
		icon: 'error',
		confirmButtonText: '${tr.Resource_OK}',
		allowOutsideClick: false
	});
}


}


function getNbActiveCtsUsers(){
	var resultLicenseCts = "false";
	$.ajax({
		type: 'POST',
		url: ActionsUrlHidden + "getnbctsactiveusers",
		dataType: 'json',
		encode: true,
		async: false,
		contentType: 'application/json; charset=utf-8',
		success: function (data) {
			if(data.value)
				resultLicenseCts = data.value;
		}
	});
	return resultLicenseCts;
}