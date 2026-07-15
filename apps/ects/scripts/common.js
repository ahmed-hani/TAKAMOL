var transfersCount = 0;
var transferArray = [];
var Store;
var IsDuplicated = false;
var nbOfTo =0;
var correspPrivacyLevel;
var isRetransfer  = 0;
var transferPurposes = [];
var transferPriorities = [];
var recipientEntitiesCount=0;
var language = "ar";
if($("#language"))
{
	language = $("#language").val();
}

$(document).ready(function () {
	$(".modal").on('shown.bs.modal', function(){
		$(document).off('focusin.modal');
	});
	
	$(document).on("click", "#addTransfer", function () {
		addTransfer();
	});
	
	$(document).on("click", "#saveEditedDataBtn", function () {
		editTransfer();
	});
	
	$(document).on("click", ".editTransferBtn", function(e) {
		$('.ibox-content').addClass('sk-loading');
		$.when(
			fillPurposes("edit_purposeList", "edit_purposeDiv"), 
			fillPriorities("edit_priorityList", "edit_priorityDiv"), 
			fillContactsCombo("edit_transferToList", "edit_transferToDiv")
		).done(function(a1, a2, a3) {
			selectedId = $(e.target.parentNode)[0].id.split("_")[1];
			
			var transferToId = transferArray[selectedId-1].transferToId;
			var transferTo = transferArray[selectedId-1].transferTo;
			var purposeId = transferArray[selectedId-1].purposeId
			var priorityId = transferArray[selectedId-1].priorityId
			var dueDate = transferArray[selectedId-1].dueDate
			var notes = transferArray[selectedId-1].notes
			var cced = transferArray[selectedId-1].ccedValue;
			var isContact = transferArray[selectedId-1].isContact;
			var forGrouping = transferArray[selectedId-1].forGrouping;
			
			$('#edit_purposeList').val(purposeId);
			$('#edit_purposeList').trigger('change');
			$('#edit_priorityList').val(priorityId);
			$('#edit_priorityList').trigger('change');
			
			$("#edit_transferToList").append("<option selected value='" + transferToId + "'>" + transferTo + "</option>");
			$("#edit_transferToList").select2("data")[0].isContact = isContact;
			$("#edit_transferToList").select2("data")[0].forGrouping = forGrouping;
			$("#edit_transferToList").trigger('change.select2');
			
			$("#edit_u_notes").val(notes);
			$("#edit_dueDateCalendar").val(dueDate.replace(/\//g, "-"));
			
			if(cced) {
				$('#edit_ccedTransfer').prop('checked', true);
			}
			else {
				$('#edit_ccedTransfer').prop('checked', false);
			}
			$('.ibox-content').removeClass('sk-loading');
		});
	});
	
//	$(document).on("click", '.deleteTransferBtn', function () {
//		var id = $(this)[0].id.split("_")[1];
//		
//		Swal.fire({
//			title: 'هل تريد الحذف؟',
//			text: "لا يمكن التراجع عن ذلك!",
//			icon: 'warning',
//			showCancelButton: true,
//			confirmButtonColor: '#DD6B55',
//			confirmButtonText: "نعم، احذف!",
//			cancelButtonText: "لا، شكرا!"
//		}).then(function(result) {
//			if (result.value) {
//				$("#tr_" + id).remove();
//				transferArray[id-1].isDeleted = "1";
////				console.log(transferArray);
//			}
//		})
//	});
	

    
    if($('#isRetransfer').val()== 1) isRetransfer =1;
		
    // ==================================================
    
	$('#nodeActionsBtn').click(function(){
		$("#nodeActions").slideToggle('fast');
	});
	
	$('#deleteNode_btn').click(function(){
		let node = $('.tree').treeview(true).getSelected()[0];
		if(node) {
			Swal.fire({
				title: del_wanna_delete,
				text: resources_SubBranchesWillBeDeleted,
				icon: 'error',
				showCancelButton: true,
				confirmButtonColor: '#3085d6',
				cancelButtonColor: '#d33',
				confirmButtonText: del_yes_delete,
				cancelButtonText: resources_DontDelete,
				showLoaderOnConfirm: true,
				preConfirm: function() {
					return new Promise(function(resolve, reject) {
						DeleteNode(node.id);
						resolve();
					});
				},
				allowOutsideClick: function() { !Swal.isLoading() }
			}).then(function(result) {
				if (result.value) {
					//Node and its childes should be deleted in DB first by node['id'] then update the tree.
					$('.tree').treeview(true).removeNode(node);
					
					$("#editNode_input").val('');
					$("#addNode_input").val('');

					Swal.fire({
						title: del_deleted,
						text: false,
						icon: 'success',
						confirmButtonText: new_corr_ok,
					})
				}
			});
		}
		else{
			Swal.fire({
				title: resources_ChooseNode,
				text: false,
				icon: 'warning',
				confirmButtonText: new_corr_ok,
			})
		}
	});
	
	$('#addNode_btn').click(function(){
		let node = $('.tree').treeview(true).getSelected()[0];
		if(node) {
			if(node.level <= 4) {
				var result = AddNode($("#addNode_input").val(), node.id, node.level, node.level);
				
				//Node should be added in DB first with parent node['id'] and return [id, text] then update the tree.
				var icon;
				if(node.level == 2)
					icon = 'fa fa-columns';
				else if(node.level == 3)
					icon = 'fa fa-archive';
				else if(node.level == 4)
					icon = 'fa fa-file';
				
				$('.tree').treeview(true).addNode({ id: result, text: $("#addNode_input").val(), icon: icon}, node);
				$('.tree').treeview(true).removeNode([]);
				$("#editNode_input").val(node['text']);
				$("#addNode_input").val('');
			}
			else {
				Swal.fire({
					title: resources_CantAddMoreLevels,
					text: false,
					icon: 'warning',
					confirmButtonText: new_corr_ok,
				})
			}
		}
		else {
			Swal.fire({
				title: resources_ChooseNode,
				text: false,
				icon: 'warning',
				confirmButtonText: new_corr_ok,
			})
		}	
	});

	$('#editNode_btn').click(function(){
		let node = $('.tree').treeview(true).getSelected()[0];
		if(node) {
			node['text']= $("#editNode_input").val();
			//Node should be updated in DataBase first, then update the tree.
			$('.tree').treeview(true).removeNode([]);
			$("input.filing-plan").val(node['text']);
			$("#editNode_input").val(node['text']);
			EditNode(node.id, node.text);
		}
		else{
			Swal.fire({
				title: resources_ChooseNode,
				text: false,
				icon: 'warning',
				confirmButtonText: new_corr_ok,
			})
		}
	});
	
	$("#saveFilingPlan_btn").click(function() {
		let node = $('.tree').treeview(true).getSelected()[0];
		if($("input.filing-plan").val() == "" || !node) {
			Swal.fire({
				title: resources_ChooseFileNode,
				text: false,
				icon: 'warning',
				confirmButtonText: new_corr_ok,
			})
		}
		else {
			$('#filing_planModal').modal('hide');
		}
	});
});

function populateSection(parentElement, sectionMetadata, showInModal , colNum)
{
	if(!colNum) colNum = 6;
	for(var i in sectionMetadata)
	{
		var metadata = sectionMetadata[i];
		if(metadata != null)
		{
			var code = metadata.code;
			if(showInModal)
			{
				code = "Modal_" + code;
			}
			var description = metadata.description;
			var isMandatory = metadata.isMandatory;
			var fieldType = metadata.fieldType;
			var controlObj = metadata.controlObj;
			var values = metadata.values;
			var maxLength = metadata.maxLength;
			var onchangeFunction = metadata.onchange;
			
			if(code != 'RECIPIENT_ENTITIES')
			{
				if(fieldType != 'ES_Hidden')
				{
					var field = document.createElement("div");
					if(code == 'MULTIPLE_LETTER')
					{
						field.className = ('col-lg-12 form-group');
					}else{
						field.className = ('col-lg-'+colNum+' form-group');
					}
				
					
					if(fieldType != 'ES_CheckBox')
					{
						var label = document.createElement("label");
						if(isMandatory == "true")
						{
							label.className = ('required_mark');
						}
						label.innerHTML =description;
						$(field).append(label);
					}
					
					$(parentElement).append(field);
					
					switch(fieldType)
					{
						case "ES_TextBox":
						{
							var textbox = document.createElement("input");
							textbox.setAttribute("id", code);
							textbox.setAttribute("name", code);
							textbox.setAttribute("type", "text");
							textbox.className = ('form-control');
							if(isMandatory == "true")
							{
								textbox.setAttribute("required", true);
								textbox.setAttribute("aria-required", "true");
							}
							if(code=="CREATED_BY_DEPT_TEXT"){
								textbox.setAttribute("disabled", "disabled");
							
							textbox.value = $("#ctsDepartment_ar").val();
							}
							
							if(metadata.readonly)
							{
								textbox.setAttribute("disabled", "disabled");
							}
							
							if(values)
							{
								textbox.value = values.value;
							}
							
							if(maxLength) {
								textbox.setAttribute("maxlength", maxLength);
							}
							
							$(field).append(textbox);
							break;
						}
						case "ES_Combo":
						{
							
			 				var add = new LinkControl(window,document);
			 				add.setCtrlType(controlObj.Type);
			 				add.setLinkType(controlObj.Type);
			 				
			 				if(controlObj.extraAttributes)
			 				{
			 					add.setExtraParams(JSON.parse(controlObj.extraAttributes));
			 				}
			 				
			 				if(controlObj.values)
							{
							//	add.setValues(JSON.parse(controlObj.values));

							let parsedValues = JSON.parse(controlObj.values);
			 					if(code=="PRIVACY"){
			 						debugger;
			 						var privcay = $('#PrivacyLevel').val();
			 					let filteredValues = Object.fromEntries(
			 					  Object.entries(parsedValues).filter(([key, value]) => Number(key) <= privcay)
			 					);
			 					add.setValues(filteredValues);
			 					}else{
			 						add.setValues(JSON.parse(controlObj.values));
			 					}
							}
							
							
			 				
							if(values)
							{
								// Set the edit mode value
								var linkValues = [];
								
								if(Array.isArray(values))
								{
									for(var i in values)
									{
										var linkValue = {};
										var valueObj = values[i];
										
										var id = valueObj['value'];
										var text = valueObj['text'];
										
										linkValue[id] = text;
										linkValues.push(linkValue);
									}
								}
								else
								{
									var id = Object.keys(values)[0];
									var text = values[id];
									
									var linkValue = {};
									linkValue[id] = text;
									linkValues.push(linkValue);
								}
								
								add.setSelectedValues(linkValues);
							}
							
							if(controlObj.defaultValue)
			 				{
								// set the default value
			 					add.setDefault(controlObj.defaultValue);
			 				}
			 				
			 				add.setName(code);
			 				add.setParent(field);
			 				add.setIsMand(isMandatory);
			 				add.setDBName(controlObj.DBName);
			 				add.setTableName(controlObj.TableName);
			 				add.setparam1(controlObj.param1);
			 				add.setparam2(controlObj.param2);
			 				add.setSrcFields(controlObj.TextField);
			 				add.setReturnField(controlObj.IdField);
			 				add.setMultiple(controlObj.multiple);
			 				if("DRAFT_APPROVE_DEPT" == code)
		 					{
			 					add.setMinimumInputLength(3);
		 					}
			 				if(controlObj.SendingRules!=undefined){
			 					add.setSendingRules(controlObj.SendingRules);
			 				}
			 				if(controlObj.filter)
							{
			 					var filterObj = JSON.parse(controlObj.filter);
								add.setFilterOption(filterObj);
							}
							
							if(controlObj.filterQuery)
							{
								add.setFilterQuery(controlObj.filterQuery);
							}
			 				
							add.initiate();
							
							break;
						}
						case "ES_CheckBox":
						{
							var div = document.createElement("div");
							div.classList.add("form-check");
							div.classList.add("abc-checkbox");
							div.classList.add("abc-checkbox-info");
							
							var checkbox = document.createElement("input");
							checkbox.setAttribute("id", code);
							checkbox.setAttribute("name", code);
							checkbox.setAttribute("type", "checkbox");
							checkbox.className = ('form-check-input');
							if(isMandatory == "true")
							{
								checkbox.setAttribute("required", true);
								checkbox.setAttribute("aria-required", "true");
							}
							
							if(values)
							{
								var checked = values.value == 'true' || values.value == 1;
								if(checked)
								{
									checkbox.setAttribute("checked", "checked");
								}
							}
							
							var label = document.createElement("label");
							label.setAttribute("for", code);
							label.className = ('form-check-label');
							if(isMandatory == "true")
							{
								label.classList.add("required_mark");
							}
							label.innerHTML= description;
							
							$(div).append(checkbox);
							$(div).append(label);
							
							$(field).append(div);
							break;
						}
						case "ES_TextArea":
						{
		                    var input = document.createElement("textarea");
							input.setAttribute("id", code);
							input.setAttribute("name", code);
							input.setAttribute("rows", "5");
							input.classList.add("form-control");
							if(isMandatory == "true")
							{
								input.setAttribute("required", true);
								input.setAttribute("aria-required", "true");
							}
							
							if(values)
							{
								input.value = values.value;
							}
							
							if(maxLength) {
								input.setAttribute("maxlength", maxLength);
							}
							
							$(field).append(input);
							break;
						}
						case "ES_Date":
						{
							var div = document.createElement("div");
							div.classList.add("input-group");
							
							var controlValues = controlObj.values!=null?JSON.parse(controlObj.values):"";
							var isGregorian = controlValues["IsGregorian"];
							
							var input = document.createElement("input");
							input.setAttribute("id", code);
							input.setAttribute("name", code);
							input.setAttribute("type", "text");
							input.classList.add("form-control");
							
							if(isGregorian == 'true')
							{
								input.classList.add("gregorian-date");
							}
							else
							{
								input.classList.add("hijri-date");
							}
							
							if(isMandatory == "true")
							{
								input.setAttribute("required", true);
								input.setAttribute("aria-required", "true");
							}
							
							if(values)
							{
								input.value = values.value;
							}
							
							var span = document.createElement("span");
							span.classList.add("input-group-addon");
							
							var icon = document.createElement("i");
							icon.classList.add("fa");
							icon.classList.add("fa-calendar");
							
							$(span).append(icon);
							
							$(div).append(input);
							$(div).append(span);
							$(field).append(div);
							
							if(controlObj && code != 'FROMDATE' && code != 'TODATE' && code != 'CASE_DATE')
							{
								var control = controlObj.values;
								var controlJson = JSON.parse(control);
								var relatedField = controlJson.RelatedField;
								
								$(input).attr('data-relatedfield',controlJson.RelatedField);
								$(input).attr('data-ishijri',controlJson.IsHijri);
								
								if(relatedField)
								{
									$(input).on('dp.change', function (arg) {
										
										var relatedField = $(this).attr('data-relatedfield');
										var isHijri = $(this).attr('data-ishijri');
										
										var date = arg.date;
										if(isHijri == "true")
										{
											date = date.format("D-M-YYYY");
										}
										else
										{
											date = date.format("iD-iM-iYYYY");
										}
										
										$("#" + relatedField).val(date);
									});
								}
							}
							break;
						}
						case "ES_HTMLEditor":
						{
							var div1 = document.createElement("div");
							div1.id = "summernote_main_" + code;
							div1.className = "summernote_main";
							
							var div2 = document.createElement("div");
							div2.id = "summernote_" + code;
							
							$(field).append(div1);
							$(field).append(div2);
						
							var summernote = document.createElement("input");
							summernote.setAttribute("id", code);
							summernote.setAttribute("name", code);
							summernote.setAttribute("type","textarea");
							summernote.classList.add("summernote");
							summernote.classList.add("form-control");
							$(summernote).hide();
							
							if(isMandatory == "true") {
								summernote.setAttribute("required", true);
								summernote.setAttribute("aria-required", "true");
							}
							
							$(field).append(summernote);
													
							$('#summernote_' + code).froalaEditor({
								toolbarButtons: 
									['bold', 'italic', 'underline','color', 
									'strikeThrough',
									'insertTable',
									'|','outdent', 'indent','formatOL', 'formatUL','align', /*'fontFamily',*/ 'fontSize','lineHeight','insertLink','specialCharacters','codeView'
									],
									heightMax: 450,   		
									direction: lang == 'ar' ? 'rtl' : 'ltr',
									language: lang == 'ar' ? "ar" : "en",
									lineHeights: {
									      Default: '',
									      Single: '1',
									      '1.15': '1.15',
									      '1.5': '1.5',
									      Double: '2'
									}
									// MK
//									heightMin: 200,
//						            wordPasteModal: false,
//						            wordPasteKeepFormatting: false,
//						            quickInsertTags: null,
//						            attribution: false
							});
							if(controlObj)
							{
								if(controlObj.values)
								{
									var controlValues = JSON.parse(controlObj.values)
									
									if(controlValues['LINK_TABLE'])
									{
										var linkTable = controlValues['LINK_TABLE'];
										var dbName = controlValues['DBNAME'];
										var linkValue = controlValues['VALUE'];
										var linkKey = controlValues['KEY'];
										
										summernote.setAttribute("data-linktable", linkTable);
										summernote.setAttribute("data-dbname", dbName);
										summernote.setAttribute("data-value", linkValue);
										summernote.setAttribute("data-key", linkKey);
									}
								}
							}
						
							if(values) {
								$('#' + code).val(values.value);
								$('#summernote_' + code).froalaEditor('html.set', values.value);
							}
							
							// Make htmleditor takes full page width
							$(summernote).parent('.col-lg-4, .col-lg-6').addClass('col-lg-12');
							$(summernote).parent('.col-lg-4, .col-lg-6').removeClass('col-lg-4 col-lg-6');
							$('#summernote_' + code + " .fr-element").css("height", "160px");
							
							break;
						}
						case "ES_Filingplan":
						{
							var filingPlanInputId = code;
							var div = document.createElement("div");
							div.className = ('input-group');
							
			                var textbox = document.createElement("input");
							textbox.setAttribute("id", filingPlanInputId);
							textbox.setAttribute("name", filingPlanInputId);
							textbox.setAttribute("type", "text");
							textbox.className = ('form-control filing-plan');
							
							$(div).append(textbox);
							
						    var treeBtn = document.createElement("button");
						    treeBtn.setAttribute("type", "button");
						    treeBtn.setAttribute("data-toggle", "modal");
						    treeBtn.setAttribute("data-target", "#filing_planModal");
						    treeBtn.className = ('btn btn-secondary');
						    treeBtn.innerHTML = "<i class='fa fa-folder-open'/> " + resources_FilingPlan;
						 
						    $(div).append(treeBtn);
						    $(field).append(div);
						    
						    var selectedFilingPlan = '';
						    if(values)
							{
						    	selectedFilingPlan = values.value;
							}
		                	
							var tree = $('.tree').treeview({
						        data: populateFilingPlanTree(selectedFilingPlan, filingPlanInputId),
						        nodeIcon: "fa fa-desktop",
						        expandIcon: 'fa fa-angle-left',
						        collapseIcon: 'fa fa-angle-down',
						        showBorder:false,
						        onNodeSelected: function(event, data) {
		    							let node = $('.tree').treeview(true).getSelected()[0];
		    							if(node.level == 5) {
		    								$("#" + filingPlanInputId).val(data['text']);
		    								$("#" + filingPlanInputId).data('value', data['id']);
		    							}
		    							else {
		    								$("#" + filingPlanInputId).val('');
		    								$("#" + filingPlanInputId).data('value', '');
		    							}
		    							$("#editNode_input").val(data['text']);
		    							$("#nodeActionsBtn").html('<i class="fa fa-cogs"></i> ' + 'إجراءات' + ' <b class="caret"></b>');
		    							$("#nodeActionsBtn").show();
						        }
						    });
							
							break;
						}
						default: break;
					}
				}
				else
				{
					var hiddenInput = document.createElement("input");
					hiddenInput.setAttribute("id", code);
					hiddenInput.setAttribute("name", code);
					hiddenInput.setAttribute("type", "hidden");
					hiddenInput.className = ('form-control');
					
					if(values.value)
					{
						hiddenInput.value = values.value;
					}
					
					$(parentElement).append(hiddenInput);
				}
			}
			else
			{
				recipientEntitiesCount=0;
				var existingRows = [];
				if(values) {
					var table = $(values.value);
					$(table).find("tr").each(function() {
						var row = {};
						var i=0;
						$(this).find("td").each(function() {
							var value = $(this).html();
							row[i++] = value;
						});
						if(row[0])
						{
							existingRows.push(row);
						}
					});
				}
				
				var element = "<div class='col-12' id='RECIPIENT_ENTITIES' class='table-editable'>"+
					  "<label class='text-right "+(isMandatory == "true" ? 'required_mark' : '')+"'>"+description+"</label>" +
					/*  "<span id='addRecipientBtn' class='table-add float-right mb-1 mr-2'>"+"<a href='#!' class='text-success'>"+"<i class='fa fa-plus fa-2x' aria-hidden='true' onclick='addRecipient()'>"+"</i>"+"</a>"+"</span>"+*/
					  "<table class='table table-bordered table-responsive-md text-center'>"+
						"<thead>"+
						  "<tr>"+
							"<th style='width: 60%' class='text-center'>${tr.EntityName}</th>"+
							"<th style='width: 20%' class='text-center'>${tr.EndEntityName}</th>"+
							"<th style='width: 20%' class='text-center'></th>"+
						  "</tr>"+
						"</thead>";
				
				element += "<tbody>";
				if(existingRows.length > 0)
				{
					for(var i in existingRows)
					{
						var row = existingRows[i];
						element += "<tr>"+
										"<td class='editableTableTD recipientName"+recipientEntitiesCount+"' contenteditable='true' id='recipientName'>"+ row[0] +"</td>"+
										"<td class='editableTableTD recipientEnding"+recipientEntitiesCount+"' contenteditable='true' id='recipientEnding'>"+ row[1] +"</td>"+
										"<td id='recipientAction"+recipientEntitiesCount+"' >";
									if(i==0)	
										element += "<span class='table-remove'>"+"<button type='button'class='btn btn-danger btn-rounded btn-sm my-0' onclick='removeFirstRecipient(this)'>${tr.Delete}</button></span>";
									else
										element += "<span class='table-remove'>"+"<button type='button'class='btn btn-danger btn-rounded btn-sm my-0' onclick='removeRecipient(this,"+recipientEntitiesCount+")'>${tr.Delete}</button></span>";
											
									element +="</td>"+
								   "</tr>";
						recipientEntitiesCount++;
					}
				}
				else
				{
					element += "<tr>"+
									"<td class='editableTableTD recipientName"+recipientEntitiesCount+"' contenteditable='true' id='recipientName'>"+"</td>"+
									"<td class='editableTableTD recipientEnding"+recipientEntitiesCount+"' contenteditable='true' id='recipientEnding'>"+"</td>"+
									"<td id='recipientAction"+recipientEntitiesCount+"'>"+
										"<span class='table-remove'>"+"<button type='button'class='btn btn-danger btn-rounded btn-sm my-0' onclick='removeFirstRecipient(this)'>${tr.Delete}</button></span>"+
									"</td>"+
							   "</tr>";
					recipientEntitiesCount++;
				}
				
				element += "</tbody></table></div>";
				$(parentElement).append(element);
			for(var r=0;r<recipientEntitiesCount;r++){
				document.querySelector('.recipientName'+r).addEventListener('paste', function (event) {
					  event.preventDefault();
					  document.execCommand('inserttext', false, event.clipboardData.getData('text/plain'));
					});
				document.querySelector('.recipientEnding'+r).addEventListener('paste', function (event) {
					  event.preventDefault();
					  document.execCommand('inserttext', false, event.clipboardData.getData('text/plain'));
					});
			}
			var actionnId=recipientEntitiesCount-1;
			var plusButton="<span style='margin-top: 7px;margin-right:-5px' id='addRecipientBtn' class='table-add float-right mb-1'>"+"<a href='#!' class='text-success'>"+"<i class='fa fa-plus' aria-hidden='true' onclick='addRecipient()'>"+"</i>"+"</a>"+"</span>";
			$("#recipientAction"+actionnId).append(plusButton);
			}
			
			if(onchangeFunction)
			{
				$(field).data('onChangeFunction',onchangeFunction);
				$(field).change(onchangeFunction, function(event) {
					var func = new Function($(this).data('onChangeFunction'));
					func.call();
				});
			}
		}
	}
}

function changeDocumentType(){
	
	if($("#SERVICE_TYPE").val() == 13)
	{
		// Put the code of ma3rood shakhsi here..
	}
}

function addTransfer()
{
	var transferToId = $("#transferToList").val();
	var purposeId = $("#purposeList").val();
	var priorityId = $("#priorityList").val();
    var dueDate = $("#dueDateCalendar").val().replace(/-/g, "/");
    var isContact = $("#transferToList").select2("data")[0].isContact;
	var forGrouping = $("#transferToList").select2("data")[0].forGrouping;
	
	if(!transferToId || !purposeId || !priorityId || !dueDate) {
		Swal.fire({
			title: "تحذير",
			text: "الرجاء تعبئة الحقول الالزامية (إلى, التوجيه, درجة الأسبقية, تاريخ الاستحقاق)",
			showCloseButton: true,
			confirmButtonText: 'حسنا',
			icon: 'warning'
		});
		return false;
	}
	
	if(dueDate.length != 10) {
		Swal.fire({
			title: "تحذير",
			text: "شكل التّاريخ غير صالح",
			showCloseButton: true,
			confirmButtonText: 'حسنا',
			icon: 'warning'
		});
		return false;
	}
	
	if (CheckIfContactExist(transferToId, -1)) {
		Swal.fire({
			title: "تحذير",
			text: "لا يمكنك ارسال المعاملة إلى نفس الشخص/الادارة أكثر من مرة",
			showCloseButton: true,
			confirmButtonText: 'حسنا',
			icon: 'warning'
		});
		return false;
	}
	
	var ccedValue = $('#ccedTransfer').is(":checked");
	
	if (!ccedValue && checkIfMultipleToTransfers(-1)) {
		Swal.fire({
			title: "تحذير",
			text: "لا يمكنك ارسال الاصل لاكثر من جهة",
			showCloseButton: true,
			confirmButtonText: 'حسنا',
			icon: 'warning'
		});
		return false;
	}
	
	if (!ccedValue  && forGrouping) {
		Swal.fire({
			title: "تحذير",
			text: "لا يمكنك ارسال الاصل إلى مجموعة",
			showCloseButton: true,
			confirmButtonText: 'حسنا',
			icon: 'warning'
		});
		return false;
	}
	
	var transferTo = $("#transferToList").select2('data')[0].text;
	var purpose = $("#purposeList").select2('data')[0].text;
	var priority = $("#priorityList").select2('data')[0].text;
	var notes = $("#u_notes").val();
	var ccedText = "";
	if (ccedValue) {
		ccedText = "نعم";
	}
	else {
		ccedText = "لا";
	}
	
	
	transfersCount++;
    
	$("#transfersTable tbody").append('<tr id="tr_' + transfersCount + '"><td id="transferTo_' + transfersCount + '">' + transferTo + '</td><td id="purpose_' + transfersCount + '">' + purpose + '</td><td id="dueDate_' + transfersCount + '">' + dueDate + '</td><td id="notes_' + transfersCount + '">' + notes + '</td><td id="priority_' + transfersCount + '">' + priority + '</td><td id="cced_' + transfersCount + '">' + ccedText + '</td><td><a href="#editTransferModal" class="editTransferBtn editBtn" id="editTransferButton_' + transfersCount + '" data-toggle="modal"><i class="fa fa-pencil" data-toggle="tooltip" title="تعديل"></i></a><a href="javascript:void(0)" class="deleteTransferBtn deleteBtn" id="deleteTransferButton_' + transfersCount + '" data-toggle="modal"><i class="fa fa-trash-o" data-toggle="tooltip" title="حذف"></i></a></td></tr>');
	
	var modaltype=$("#modaltypeHidden").val();
	if(modaltype=="sendTransfer")
	$(".editBtn").hide();
	
	$('#transferToList').val('').trigger('change');
	$('#purposeList').val(1).trigger('change');
	$('#priorityList').val(1).trigger('change');
	//$("#dueDateCalendar").val('');
  setDefaultDueDate();
	$("#u_notes").val('');
	var mode = $('#Mode').val();
	if(mode!='Sent')
	$('#ccedTransfer').prop('checked', false);
	
	transferArray.push({
		"transferToId" : transferToId,
		"transferTo" : transferTo,
		"purposeId": purposeId,
		"purpose": purpose,
		"priorityId": priorityId,
		"priority": priority,
		"dueDate": dueDate,
		"notes": notes,
		"ccedValue": ccedValue,
		"ccedText": ccedText,
		"isDeleted": false,
		"isContact": isContact,
		"forGrouping": forGrouping
	});
}


function fillPurposes(fieldId, parentId) {
	if($('#' + fieldId).length != 0)
		return;
	
	if(transferPurposes.length == 0){
		var result = JSON.parse($("#Purposes").val());	
		for (var i = 0; i < result.length; i++) {
		
			var puporse = result[i].Text;						
			if (result[i].Value !== 29) {			
				transferPurposes.push({ id: result[i].Value, text: puporse });				
			}			
		}
	}
	
	var controlObj = {
		"Type": "list",
		"DBName": "CTS",
		"TableName": "CTS_TRANSFER_PURPOSE",
		"IdField": "DKEY",
		"TextField": "PURPOSE_NAME_"+"${se.ctsUserLanguage}",
		"values": transferPurposes
	}

	var values = controlObj.values != null ? controlObj.values : [];
	var add = new LinkControl(window,document);
	add.setCtrlType(controlObj.Type);
	add.setLinkType(controlObj.Type);
	if(values) {
		add.setValues(jsonArrayToHashmap(values));
	}
	add.setName(fieldId);
	add.setParent($("#" + parentId));
	add.setIsMand("true");
	add.setDBName(controlObj.DBName);
	add.setTableName(controlObj.TableName);
	add.setSrcFields(controlObj.IdField);
	add.setReturnField(controlObj.TextField);
	add.initiate();
}

function fillPriorities(fieldId, parentId) {
	if($('#' + fieldId).length != 0) 
		return;
	
	if(transferPriorities.length == 0){				
		var result = JSON.parse($("#Priorties").val());		
		for (var i = 0; i < result.length; i++) {		
			var priority = result[i].Text;							
			if (result[i].Value !== 29) {			
				transferPriorities.push({ id: result[i].Value, text: priority });				
			}			
		}
	}
	
	var controlObj = {
		"Type": "list",
		"DBName": "CTS",
		"TableName": "CTS_TRANSFER_PRIORITY",
		"IdField": "DKEY",
		"TextField": "PRIORITY_NAME_"+"${se.ctsUserLanguage}",
		"values": transferPriorities
	}

	var values = controlObj.values != null ? controlObj.values : [];
	var add = new LinkControl(window,document);
	add.setCtrlType(controlObj.Type);
	add.setLinkType(controlObj.Type);
	if(values) {
		add.setValues(jsonArrayToHashmap(values));
	}
	add.setName(fieldId);
	add.setParent($("#" + parentId));
	add.setIsMand("true");
	add.setDBName(controlObj.DBName);
	add.setTableName(controlObj.TableName);
	add.setSrcFields(controlObj.IdField);
	add.setReturnField(controlObj.TextField);
	add.initiate();
}

function fillContactsCombo(fieldId, parentId) {
	//alert('apps-ects-scripts-common.js - fillContactsCombo'); 
	if($('#' + fieldId).length != 0)
		return;
	var isExternal = false
	if($('#ExternalOrganizationChk').length != 0)
	{
		if(document.getElementById("ExternalOrganizationChk").checked != false)
		{
			isExternal=true;
		}
	}
	
	var url = "CTSC?C=AddressBookAllInternalStructuresAndContacts";
	var documentType = $("#category").val();
	//var creatorDepartmenttType = $("#creatorDeptType").val();
	//alert('creatorDeptType 1 : ' + creatorDepartmenttType);	
	// For general department, show the children departments as sending rules.
	if(documentType && documentType == 'Internal_Draft' && $("#deptType").val() == '5')
	{
//		url = "Correspondence?C=getdraftsendingrules";
		
		var extraParams = {
			"creatorDeptType": 	$("#creatorDeptType").val(),
			"isDraft": 'true'
		};
	}	
	
	var controlObj = {
		"Type": "addressbook",
		"IdField": "GctId-Id",
		"TextField": "FullNameAr-roleNumber",
		"creatorDeptType":$("#creatorDeptType").val(),
		"isDraft": documentType && documentType == 'Internal_Draft',
		"url": url
	}
	if(isExternal == true)
	{
		controlObj.url = "CTSC?C=comboexternalorganizations";
		controlObj.IdField = "id";
	}

	var add = new LinkControl(window,document);
	add.setCtrlType(controlObj.Type);
	add.setLinkType(controlObj.Type);
	add.setName(fieldId);
	add.setParent($("#" + parentId));
	add.setIsMand("true");
	add.setSrcFields(controlObj.IdField);
	add.setReturnField(controlObj.TextField);
	add.setUrl(controlObj.url);
	add.setExtraParams(extraParams);
	add.initiate();
}

function fillInternalDeptCombo(fieldId, parentId) {
	if($('#' + fieldId).length != 0)
		return;
	var isExternal = false

	var url = "CTSC?C=AddressBookAllInternalStructuresOnly";
	
	var extraParams = {
			"url": 	url
			
		};
	
	var controlObj = {
		"Type": "addressbook",
		"IdField": "GctId-Id",
		"TextField": "FullNameAr-roleNumber",
		"creatorDeptType":$("#creatorDeptType").val(),
		"isDraft": "false",
		"url": url
	}
	
	var add = new LinkControl(window,document);
	add.setCtrlType(controlObj.Type);
	add.setLinkType(controlObj.Type);
	add.setName(fieldId);
	add.setParent($("#" + parentId));
	add.setIsMand("true");
	add.setSrcFields(controlObj.IdField);
	add.setReturnField(controlObj.TextField);
	add.setUrl(controlObj.url);
	add.setExtraParams(extraParams);
	add.initiate();
}

function jsonArrayToHashmap(json) {
	var hash = new Object();
	hash[0] = "...";
	json.forEach(function(element) {
		var key = element.id;
		var value = element.text;
		
		hash[key] = value;
	});
	return hash;
}

function editTransfer()
{
//	alert('apps-ects-scripts-common.js - editTransfer()');
	var transferToId = $("#edit_transferToList").val();
	var transferTo = $("#edit_transferToList").select2('data')[0].text;
	var purposeId = $("#edit_purposeList").val();
	var purpose = $("#edit_purposeList").select2('data')[0].text;
	var priorityId = $("#edit_priorityList").val();
	var priority = $("#edit_priorityList").select2('data')[0].text;
	var dueDate = $("#edit_dueDateCalendar").val();
	var notes = $("#edit_u_notes").val();
	var ccedValue = $('#edit_ccedTransfer').is(":checked");
	var ccedText = "";
	if (ccedValue) {
		ccedText = "نعم";
	}
	else {
		ccedText = "لا";
	}
	var isContact = $("#edit_transferToList").select2("data")[0].isContact;
	var forGrouping = $("#edit_transferToList").select2("data")[0].forGrouping;
	
	if(!transferTo || !purpose || !priority || !dueDate) {
		Swal.fire({
			title: "تحذير",
			text: "الرجاء تعبئة الحقول الالزامية (إلى, التوجيه, درجة الأسبقية, تاريخ الاستحقاق)",
			showCloseButton: true,
			confirmButtonText: 'حسنا',
			icon: 'warning'
		});
		$('#editTransferModal').modal('hide');
		return false;
	}
	
	if (CheckIfContactExist(transferToId, selectedId - 1)) {
		Swal.fire({
			title: "تحذير",
			text: "لا يمكنك ارسال المعاملة إلى نفس الشخص/الادارة أكثر من مرة",
			showCloseButton: true,
			confirmButtonText: 'حسنا',
			icon: 'warning'
		});
		$('#editTransferModal').modal('hide');
		return false;
	}
	
	if (!ccedValue && checkIfMultipleToTransfers(selectedId - 1)) {
		Swal.fire({
			title: "تحذير",
			text: "لا يمكنك ارسال الاصل لاكثر من جهة",
			showCloseButton: true,
			confirmButtonText: 'حسنا',
			icon: 'warning'
		});
		$('#editTransferModal').modal('hide');
		return false;
	}
	
	$("#transferTo_" + selectedId).html(transferTo);
	$("#purpose_" + selectedId).html(purpose);
	$("#priority_" + selectedId).html(priority);
	$("#dueDate_" + selectedId).html(dueDate.replace(/-/g, "/"));
	$("#notes_" + selectedId).html(notes);
	$("#cced_" + selectedId).html(ccedText);
	
	transferArray[selectedId-1].transferToId = transferToId;
	transferArray[selectedId-1].transferTo = transferTo;
	transferArray[selectedId-1].purposeId = purposeId;
	transferArray[selectedId-1].purpose = purpose;
	transferArray[selectedId-1].priorityId = priorityId;
	transferArray[selectedId-1].priority = priority;
	transferArray[selectedId-1].dueDate = dueDate.replace(/-/g, "/");
	transferArray[selectedId-1].notes = notes;
	transferArray[selectedId-1].ccedValue = ccedValue;
	transferArray[selectedId-1].ccedText = ccedText;
	transferArray[selectedId-1].isContact = isContact;
	transferArray[selectedId-1].forGrouping = forGrouping;
	
	$('#editTransferModal').modal('hide');
	
	/*Swal.fire({
		title: "تم التعديل",
		text: "تم التعديل بنجاح.",
		showCloseButton: true,
		confirmButtonText: 'حسنا',
		icon: 'success'
	});*/
}

function SendTransfers_OLD() {
	$('.ibox-content').addClass('sk-loading');
	setTimeout(function() {
		if (HasRows() === false) {
			Swal.fire({
				title: "تحذير",
				text: "يجب إضافة إحالة واحدة على الأقل",
				showCloseButton: true,
				confirmButtonText: 'حسنا',
				icon: 'warning'
			});
			
			$('.ibox-content').removeClass('sk-loading');
		}
		else if (ValidForm() === false) {
	//        Alert("يرجى ملء الحقول الإلزامية");
		} else {
			var mode = $('#Mode').val();//'Inbox';
			if(mode=='')
			mode='Inbox';
			var commendStg  = 'multitransferswithstringdocumentids';
			if(mode == 'Sent') {
				commendStg = 'multitransferswithstringdocumentids';//'multitransferswithstringdocsent';
			} 
			
			var cced = true;
			var transfers = [];
			var receipientGctIds = [];
			for (var i = 0; i < Store.length; i++) {
				var hijriDate = Store[i].DueDate;
				var day = parseInt(hijriDate.split("/")[2]);
				var month = parseInt(hijriDate.split("/")[1]);
				var year = parseInt(hijriDate.split("/")[0]);
				var gregorianDate = hijriGregorianConvertt(day, month, year);
				
				var dueDate = gregorianDate.day + "/" + gregorianDate.month + "/" + gregorianDate.year;
				
				receipientGctIds.push(Store[i].ToGctId);
				
				var priority = 1;
				if(Store[i].PriorityId != null)
				{
					priority = Store[i].PriorityId;
				}
				
				var MSJOSNDueDate = "";
				if(correspPrivacyLevel == null) 
					correspPrivacyLevel = 1;
				if(Store[i].isExternal == 1)//isExternal 
				{
					transfers.push({
						CCed: Store[i].CCed,
						PublicComment:'',
						Comments: Store[i].Instruction,
						TransferDueDate: dueDate,
						Purpose: Store[i].PurposeId,
						Priority: priority,
						RecipientGctId: Store[i].ToGctId,
						genericId: Store[i].ToGctId,
						RecipientIsContact: Store[i].IsContact,
						RecipientIsGroup : Store[i].ForGrouping,
						GroupName: Store[i].GroupName,
						FollowUpText: Store[i].FollowUpText,
						FolowUpCheck: Store[i].FolowUpCheck,
						isExternal :"true",
						correspPrivacyLevel: correspPrivacyLevel,
						isFollowUp: Store[i].isFollowUp,
						followUpDays: Store[i].followUpDays
					});
				}else {
					
					transfers.push({
						CCed: Store[i].CCed,
						PublicComment: '',
						Comments: Store[i].Instruction,
						TransferDueDate: dueDate,
						Purpose: Store[i].PurposeId,
						Priority: priority,
						RecipientGctId: Store[i].ToGctId,
						genericId: Store[i].ToGctId,
						RecipientIsContact: Store[i].IsContact,
						RecipientIsGroup : Store[i].ForGrouping,
						GroupName: Store[i].GroupName,
						FollowUpText: Store[i].FollowUpText,
						FolowUpCheck: Store[i].FolowUpCheck,
						correspPrivacyLevel: correspPrivacyLevel,
						isFollowUp: Store[i].isFollowUp,
						followUpDays: Store[i].followUpDays
					});
				}
				if (Store[i].CCed !== true && Store[i].PurposeId !== 29) {
					cced = false;
				}
			}

				var delegateUser = "";
				var delegateStructure = "";
				var data = {};
			 
				var postedData;
				var transferIds = $("#transferId").val();
				var documentIds = $("#documentId").val();
				data.token = $("#Token").val();
				data.document = documentIds;
				data.parentTransfer = transferIds;
				data.transfers = transfers;
				data.delegateUserGctId = delegateUser;
				data.delegateStructureGctId = delegateStructure;
				if(mode == 'Sent' && isRetransfer == 1)
				{
					data.isRetransfer = 1;
				}
				else
				{
					data.isRetransfer = 0;
				}
				data.CConly='false';
				if(mode == 'Sent'){
					
					data.CConly='true';
				}
				//SAUUPDATE29032018
				data.type = $("#category").val();
				data.toType = $("#category").val();
				
				postedData = JSON.stringify(data);
				if (cced && !(mode == 'Sent' && isRetransfer == 0)) {
					Swal.fire({
						title: "تحذير",
						text: "يجب إضافة إحالة واحدة على الأقل",
						showCloseButton: true,
						confirmButtonText: 'حسنا',
						icon: 'warning'
					});
					return false;
				} else {
					var requestUrl2 = 'Correspondence?C=' + commendStg;
					$.ajax({
						type: "POST",
						url: requestUrl2,
						async: false,
						data: {"data" : postedData },
						processData: true,
						success: function(retVal) {
							$('.ibox-content').removeClass('sk-loading');
							if(retVal.MultiTransfersWithStringDocumentIdsResult != "")
							{
								Swal.fire({
									title: "تحذير",
									text: "${tr.AnErrorHasOccured}",
									showCloseButton: true,
									confirmButtonText: 'حسنا',
									icon: 'warning'
								});
							}
							else
							{
								var commingFrom=$("#commingFrom").val();
								if(commingFrom=='grid'){									
									window.parent.closeTransferModal();
								} else if(commingFrom =='search'){
									window.parent.closeTransferModal();
									return ;
								}else{
									LoadWorkspace($("#transferId").val(),$("#documentId").val());
								}
							}
							
								clearTable();
							
						},
							error: function(fail) {
							//alert(fail);
							$('.ibox-content').removeClass('sk-loading');
						}
					});
				}

			return false;
		}
	}, 1);
}

function HasRows() {
	if (transferArray.length > 0) {
		for (var i = 0; i < transferArray.length; i++) {
			if (transferArray[i].isDeleted === false) {
				return true;
			}
		}
	}
	return false;
}

function ValidForm() {
	Store = [];
	var index = 0;
	IsDuplicated = false;
	DuplicatedNames = [];
	var i;
	if (transferArray.length > 0) {
		for (i = 0; i < transferArray.length; i++) {
			if (transferArray[i].isDeleted === false) {
				Store.push({ 
					ToGctId: transferArray[i].transferToId, 
					isFollowUp: false, 
					FollowUpText: "1", 
					FolowUpCheck: null, 
					followUpDays: "", 
					DueDate: transferArray[i].dueDate, 
					PurposeId: transferArray[i].purposeId, 
					Instruction: transferArray[i].notes, 
					PublicInstruction: null, 
					CCed: transferArray[i].ccedValue, 
					IsContact:transferArray[i].isContact,
					isExternal:null, 
					ForGrouping : transferArray[i].forGrouping, 
					PriorityId: transferArray[i].priorityId, 
					GroupName: null, 
					ParentId: null 
				});
			}
		}
	}
	return true;
}

function directTransfer(){
	var form = $("#form_steps");
	var isValid = form.valid();
	
	var target = $('#TARGET').val();
	
	if(isValid) {
		if(target) {
			saveDocument(true);
		} else {
			Swal.fire({
				title: "تحذير",
				text: "الرجاء إدخال الجهة المرسل اليها",
				showCloseButton: true,
				confirmButtonText: 'حسنا',
				icon: 'warning'
			});
			return false;
		
		}
	}
	else {
		Swal.fire({
			title: "تحذير",
			text: "الرجاء تعبئة الحقول الالزامية",
			showCloseButton: true,
			confirmButtonText: 'حسنا',
			icon: 'warning'
		});
		return false;
	}
	
	var data = {
		token: $("#Token").val(),
		documentId: $("#documentId").val(),
		transferId: $("#transferId").val()
	};
	$.ajax({
		url: "Correspondence?C=sendtoreceivingentities",
		data: data,
		type: "POST",
	}).then(function (result) {
		if(result == 'true')
		{
			Swal.fire({
				title: "تم بنجاح!",
				text: "تم ارسال المعاملة بنجاح",
				showCloseButton: true,
				confirmButtonText: 'حسنا',
				icon: 'success'
			});
			LoadWorkspace($("#transferId").val(),$("#documentId").val());
		}
	});
	
}
function directTransfer(circularTo){
	$('.ibox > .ibox-content').addClass('sk-loading');
	var data = {
			token: $("#Token").val(),
			documentId: $("#documentId").val(),
			transferId: $("#transferId").val(),
			circularTo: circularTo
	};
	$.ajax({
		url: "Correspondence?C=sendtoreceivingentities",
		data: data,
		type: "POST",
	}).then(function (result) {
		if(result == 'true')
		{
			Swal.fire({
				title: new_corr_scss_title,
				text: new_corr_done,
				showCloseButton: true,
				confirmButtonText: new_corr_ok,
				icon: 'success'
			});
			//LoadWorkspace($("#transferId").val(),$("#documentId").val());
			var documentId = $("#documentId").val();
			var transferId = $("#transferId").val();
			var category = 'Circular';
			
			if($(window.parent.document).find("#iframe_container")[0])
			{
				$(window.parent.document).find("#iframe_container")[0].src = "WorkspaceServlet?Template=apps/ects/templates/Workspace/Workspace.html&UseFM=yes&transferId="+transferId+"&documentId="+documentId+"&documentCatgeory="+category+"&nodeId=30210";
			}
			else
			{
				$(window.parent.parent.document).find("#iframe_container")[0].src = "WorkspaceServlet?Template=apps/ects/templates/Workspace/Workspace.html&UseFM=yes&transferId="+transferId+"&documentId="+documentId+"&documentCatgeory="+category+"&nodeId=30210";
			}
		}
		$('.ibox > .ibox-content').removeClass('sk-loading');
	});
	
}

function directTransferAll(cat){
//	$('.ibox > .ibox-content').addClass('sk-loading');
	var data = {
			token: $("#Token").val(),
			documentId: $("#documentId").val(),
			transferId: $("#transferId").val()
	};
	$.ajax({
		url: "Correspondence?C=sendcircularall",
		data: data,
		type: "POST",
	}).then(function (result) {
		if(result == 'true')
		{
//			Swal.fire({
//				title: new_corr_scss_title,
//				text: new_corr_done,
//				showCloseButton: true,
//				confirmButtonText: new_corr_ok,
//				icon: 'success'
//			});
			//LoadWorkspace($("#transferId").val(),$("#documentId").val());
			var documentId = $("#documentId").val();
			var transferId = $("#transferId").val();
			var category = 'Circular';
			if (cat==2){
				
				category = 'Decision';
			}
			
			
			if($(window.parent.document).find("#iframe_container")[0])
			{
				$(window.parent.document).find("#iframe_container")[0].src = "WorkspaceServlet?Template=apps/ects/templates/Workspace/Workspace.html&UseFM=yes&transferId="+transferId+"&documentId="+documentId+"&documentCatgeory="+category+"&nodeId=30210";
			}
			else
			{
				$(window.parent.parent.document).find("#iframe_container")[0].src = "WorkspaceServlet?Template=apps/ects/templates/Workspace/Workspace.html&UseFM=yes&transferId="+transferId+"&documentId="+documentId+"&documentCatgeory="+category+"&nodeId=30210";
			}
		}
		$('.ibox > .ibox-content').removeClass('sk-loading');
	});
}

function setDefaultDueDate() {
	var currentDate = new Date();
	currentDate.setDate(currentDate.getDate() + 1);	
	// var res = gregorianHijriConvertt(currentDate.getDate(),currentDate.getMonth()+1,currentDate.getFullYear());
	var monthStr = (currentDate.getMonth()+1);
	if((monthStr+"").length == 1)
		monthStr = "0"+monthStr;
	var dayStr = currentDate.getDate();
	if((dayStr+"").length == 1)
		dayStr = "0"+dayStr;
	var res = dayStr + "-" + monthStr + "-" + currentDate.getFullYear();
	// $("#dueDateCalendar_0").val(res.year + "-" + res.month + "-" + res.day);
	var count = 0;
	var duedate = "#dueDateCalendar_";
	while(true){
	    var val = $(duedate + count).val();
	    if(val != undefined){
	        $(duedate + count).val(res);
//	        console.log(">>>>>>>>>>>>>>>> " + $(duedate + count).val());
	        count++;
	    }else{
	        break;
	    }
	}	$("#dueDateCalendar_0").val(res);
}

function gregorianHijriConvert(day, month, year) {
	var d = parseInt(day);
	var m = parseInt(month);
	var y = parseInt(year);
	var delta = 0;

	var JD = $.calendars.instance("gregorian").newDate(parseInt(year), parseInt(month), parseInt(day)).toJD();
	var convertedDate = $.calendars.instance("ummalqura").fromJD(JD);

	var result = {};
	result.month = pad(convertedDate.month());
	result.day = pad(convertedDate.day());
	result.year = convertedDate.formatYear();
	
	return result;
}

function hijriGregorianConvert(day, month, year) {
	var d = parseInt(day);
	var m = parseInt(month);
	var y = parseInt(year);

	var JD = $.calendars.instance("ummalqura").newDate(parseInt(year), parseInt(month), parseInt(day)).toJD();
	var convertedDate = $.calendars.instance("gregorian").fromJD(JD);
	
	var result = {};
	result.month = pad(convertedDate.month());
	result.day = pad(convertedDate.day());
	result.year = convertedDate.formatYear();
	
	return result;
}

function pad(n) {
    return (n < 10) ? ("0" + n) : n;
}

function populateFilingPlanTree(selectedId, filingPlanElementId) {
	var nodes = [];
	$.ajax({
		url: "Correspondence?C=filingplanlist",
		type: "POST",
		async: false,
	    dataType: 'json',
	    success: function (result) {
	    	var nodesMap = {};
			for(var i in result)
			{
				var item = result[i];
				var itemId = item.Id;
				var itemText = item.Name;
				var parentItemId = item.ParentId;
				
				var node = {};
				node.id = itemId;
				node.text = itemText;
				node.level = item.Type;
				node.parent = parentItemId;
				
				nodesMap[itemId] = node;
				
				if(parentItemId)
				{
					var parentNode = nodesMap[parentItemId];
					if(parentNode)
					{
						var childrenNodes = parentNode.nodes ? parentNode.nodes : [];
						childrenNodes.push(node);
						
						parentNode.nodes = childrenNodes;
					}
				}
			}
			
			for(var key in nodesMap)
			{
				var nodeObj = nodesMap[key];
				
				if(nodeObj.id == selectedId)
				{
					nodeObj['state'] = {
		                checked: true,
		                disabled: false,
		                expanded: true,
		                selected: true
		            };
					$("#" + filingPlanElementId).val(nodeObj.text);
					$("#" + filingPlanElementId).data('value', nodeObj.id);
				}
				else
				{
					nodeObj['state'] = {
		                checked: true,
		                disabled: false,
		                expanded: true,
		                selected: false
		            };
				}
				
				if(nodeObj.level == 2)
					nodeObj['icon'] = "fa fa-columns";
				else if(nodeObj.level == 3)
					nodeObj['icon'] = "fa fa-archive";
				else if(nodeObj.level == 4)
					nodeObj['icon'] = "fa fa-file";
				
				if(!nodeObj.parent)
					nodes.push(nodeObj);
			}
	    }
	});
	
	 var data = [
         {
             id:0,
             text:"خطة التخزبن",
             state: {
                 checked: false,
                 disabled: true,
                 expanded: true,
                 selected: false
             },
             nodes:nodes
         }
	 ];
	 
    return data;
}


function getMetadataofSections(sectionsJson){
	var metadata = {};
	for(var i in sectionsJson)
	{
		var sectionId = i;
		var sectionDiv = $("div").find("#" + sectionId);
		
		if(sectionId != 'links-section' && sectionId != 'physAttachments-section')
		{
			var sectionElements = [];
			for(var j in sectionsJson[i])
			{
				var elementMetadata = sectionsJson[i][j];
				
				if(elementMetadata != null)
				{
					var elementCode = elementMetadata.code;
					var element = $(sectionDiv).find("#" + elementCode);
					
					if(elementCode != 'RECIPIENT_ENTITIES')
					{
						var elementValue = element.val();
						if(Array.isArray(elementValue))
						{
							var commaSepString = '';
							for(var index in elementValue)
							{
								if(commaSepString.length > 0)
								{
									commaSepString += ',';
								}
								
								commaSepString += elementValue[index];
							}
							
							elementValue = commaSepString;
						}
						
						if($(element).is(':checkbox'))
						{
							elementValue = $(element).prop("checked") == true ? 1: 0;
						}
					
						if($(element).hasClass("summernote"))
						{
							elementValue = $("#summernote_" + elementCode).froalaEditor('html.get');
						}
						
						if($(element).hasClass("filing-plan"))
						{
							elementValue = $(element).data('value') != undefined ? $(element).data('value') : "";
						}
						
						var sectionElement = {};
						sectionElement["id"] = elementCode;
						sectionElement["value"] = elementValue;
						
						if($(element).data('linktable'))
						{
							var linkTable = $(element).data('linktable');
							var dbname = $(element).data('dbname');
							var linkkey = $(element).data('key');
							var linkvalue = $(element).data('value');
							
							var linkTableObj = {};
							linkTableObj["linkTable"] = linkTable;
							linkTableObj["dbName"] = dbname;
							linkTableObj["linkKey"] = linkkey;
							linkTableObj["linkValue"] = linkvalue;
							
							sectionElement["LINK_TABLE"] = linkTableObj;
						}
						
						sectionElements.push(sectionElement);
					}
					else
					{
						var elementValue = "<table style=\"width: 100%;\"><tbody>";
						$(element).find('.table tbody tr').each(function(){
						    
							var record = "<tr>";
							var recipientName = $(this).find('#recipientName').html();
							var recipientEnding = $(this).find('#recipientEnding').html();
							
							if(language == "AR" || language == "ar"){
								record += "<td style=\"width: 75%; \">" + recipientName + "</td>";//padding-right: 70px
								record += "<td style=\"width: 25%; text-align: left\">" + recipientEnding + "</td>";
							}else{
								record += "<td style=\"width: 75%;\">" + recipientName + "</td>";
								record += "<td style=\"width: 25%;\">" + recipientEnding + "</td>";
							}
							record += "</tr>";
							
							elementValue += record;
						});
						elementValue += "</tbody></table>";
						
						var sectionElement = {};
						sectionElement["id"] = elementCode;
						sectionElement["value"] = elementValue;
						
						sectionElements.push(sectionElement);
					}
				}
			}
			
			var existingElements = metadata[sectionId];
			if(existingElements)
			{
				metadata[sectionId] = existingElements.concat(sectionElements);
			}
			else
			{
				metadata[sectionId] = sectionElements;
			}
		}
		else
		{
			var links = [];
			if($(sectionDiv).attr('id') == 'links-section')
			{
				var linkedElements = $("#links-table");
				$(linkedElements).find('tbody > tr').each(function(index, tr) { 
				   var linkedDocumentId = $(tr).find("#refNumber").data('value');
				   var linkedReferenceNumber = $(tr).find("#refNumber").html();
				   
				   var type = $(tr).find("#type").data('value');
				   var islinked = $(tr).data('islinked');
				   
				   var link = {};
				   link["LINKED_FOLDER_ID"] = linkedDocumentId;
				   link["LINKEDED_FOLDER_TYPE"] = type;
				   link["ISLINKED"] = islinked;
				   
				   links.push(link);
				});
				
				metadata[sectionId] = links;
			}
			else
			{
				var attachments = [];
				if($(sectionDiv).attr('id') == 'physAttachments-section')
				{
					var attachmentsElements = $("#attachments-table");
					$(attachmentsElements).find('tbody > tr').each(function(index, tr) { 
						
						var type = $(tr).find("#type").data('value');
						var quantity = $(tr).find("#quantity").html();
						var description = $(tr).find("#description").html();
					   
					   var attachment = {};
					   attachment["ATT_TYPE"] = type;
					   attachment["ATT_DESCRIPTION"] = description;
					   attachment["ATT_QUANTITY"] = quantity;
					   
					   attachments.push(attachment);
					});
					
					metadata[sectionId] = attachments;
				}
			}
		}
	}
	var sectionElement = {};
	var sectionElements = [];
	var peopleArray = [];
	$("#persons-table").find('tbody tr').each(function (i, el) {
		var citizenId = $(this).attr("citizen-id");
        // var $tds = $(this).find('td');
        // var nationalId = $tds.eq(0).text();
        // var name = $tds.eq(1).text();
        // var mobile = $tds.eq(2).text();
        // var nationality = $tds.eq(3).text();
		// peopleArray.push({"name": name, "nationalId": nationalId, "mobile": mobile, "nationality": nationality});
		peopleArray.push({"citizenId": citizenId});
    });
	sectionElement["id"] = "PERSONS";
	sectionElement["value"] = "PERSONS";
	sectionElement["PERSONS"] = peopleArray;
	sectionElements.push(sectionElement);
	
	var caseSectionElement = {};
	var casesArray = [];
	$("#cases-table").find('tbody tr').each(function (i, el) {
        var $tds = $(this).find('td');
        var caseNumber = $tds.eq(0).text();
        var caseDate = $tds.eq(1).text();
        var caseSubject = $tds.eq(2).text();
		casesArray.push({"caseNumber": caseNumber, "caseDate": caseDate, "caseSubject": caseSubject});
    });
	caseSectionElement["id"] = "CASES";
	caseSectionElement["value"] = "CASES";
	caseSectionElement["CASES"] = casesArray;
	sectionElements.push(caseSectionElement);
	
	metadata["extra-section"] = sectionElements;
	peopleArray = [];
	casesArray = [];
	
	return metadata;
}

function AddNode(nodeText, parentId, level, type) {
	var nodeId = "";
	$.ajax({
		url: "Correspondence?C=addfilingplan",
		type: "POST",
		async: false,
	    dataType: 'json',
		data: {
			"nodeText": nodeText,
			"parentId": parentId,
			"nodeLevel": level,
			"nodeType": type
		},
	    success: function (result) {
	    	nodeId = result;
	    }
	});
	return nodeId;
}

function EditNode(nodeId, nodeText) {
	$.ajax({
		url: "Correspondence?C=editfilingplan",
		type: "POST",
		async: false,
	    dataType: 'json',
		data: {
			"nodeId": nodeId,
			"nodeText": nodeText
		},
	    success: function (result) {
	    	
	    }
	});
}

function DeleteNode(nodeId) {
	return $.ajax({
		url: "Correspondence?C=deletefilingplan",
		type: "POST",
		async: false,
	    dataType: 'json',
		data: {
			"nodeId": nodeId
		},
	    success: function (result) {
	    	
	    }
	});
}


function getToday() {
	var today = new Date();
	var dd = String(today.getDate()).padStart(2, '0');
	var mm = String(today.getMonth() + 1).padStart(2, '0'); //January is 0!
	var yyyy = today.getFullYear();
	
	today = mm + '/' + dd + '/' + yyyy;
	return today;
}

function GetQueryString(key, default_, url) {
    if (default_ == null) default_ = "";
    key = key.replace(/[\[]/, "\\\[").replace(/[\]]/, "\\\]");
    var regex = new RegExp("[\\?&]" + key + "=([^&#]*)");
    if (url == null || url == undefined)
    {
    	url = window.location.href;
    }
    var qs = regex.exec(url);
    if (qs == null)
        return default_;
    else
        return qs[1];
}

function convertNumberToArabicOld(number)
{
	var numMap = {};
	numMap[0] = '&#x0660;';
	numMap[1] = '&#x0661;';
	numMap[2] = '&#x0662;';
	numMap[3] = '&#x0663;';
	numMap[4] = '&#x0664;';
	numMap[5] = '&#x0665;';
	numMap[6] = '&#x0666;';
	numMap[7] = '&#x0667;';
	numMap[8] = '&#x0668;';
	numMap[9] = '&#x0669;';
	
	var newValue = '';
	var numParts = number.split('/');
	if(!(number.indexOf("/")>0) && (number.indexOf("-")>0)){
		numParts = number.split('-');
	}
	
	for(var index=0; index<numParts.length; index++){

		for(var i=0; i<numParts[index].length; i++)
		{
			var digit = parseInt(numParts[index].charAt(i));
			newValue += numMap[digit];
		}

		if(index < (numParts.length-1)){
			if(!(number.indexOf("/")>0) && (number.indexOf("-")>0)){
				newValue += '-';
			}
			else{
				newValue += '/';
			}
		}
	}
		
    return newValue;
}
//With Slash and dashes both
function convertNumberToArabic(number)
{
	var numMap = {};
	numMap[0] = '&#x0660;';
	numMap[1] = '&#x0661;';
	numMap[2] = '&#x0662;';
	numMap[3] = '&#x0663;';
	numMap[4] = '&#x0664;';
	numMap[5] = '&#x0665;';
	numMap[6] = '&#x0666;';
	numMap[7] = '&#x0667;';
	numMap[8] = '&#x0668;';
	numMap[9] = '&#x0669;';
	
	var newValue = '';
	var newValueD = '';
	var numParts = number.split('/');
	
	
	for(var index=0; index<numParts.length; index++){

		for(var i=0; i<numParts[index].length; i++)
		{
			
			if(numParts[index].includes("-")){
			
				
				var numPartsD = numParts[index].split('-');	
				for(var indexD=0; indexD<numPartsD.length; indexD++){
					for(var iD=0; iD<numPartsD[indexD].length; iD++)
					{
						var digitD = parseInt(numPartsD[indexD].charAt(iD));
						newValueD += numMap[digitD];
						
					}
					
					if(indexD < (numPartsD.length-1)){
						
							newValueD += '-';
						
					}
					
				}
				break;
			}else{
			var digit = parseInt(numParts[index].charAt(i));
			newValue += numMap[digit];
			}
		}

		if(index < (numParts.length-1)){
			
				newValue += '/';
			
		}
	}
		
    return newValue+newValueD;
}

function appendPrivateCharArToRefNum(referenceNumber)
{
	return referenceNumber ;//+ '/' + '&#x0633;';
}

function getActualRefNum(exactRefNum , year){
	
	var actualRefNum = "";
	var year = year.substring(2, 4);

	var refNumLen = exactRefNum.length;

	if ((!exactRefNum.includes("/") && exactRefNum.length >= 10)
			|| (exactRefNum.includes("/") && exactRefNum.indexOf("/") >= 10)) {
	
		actualRefNum = exactRefNum;
	
	} else {

		if (exactRefNum.includes("/")) {
			refNumLen = exactRefNum.indexOf("/");
		}
		
		actualRefNum = year + "00000000".substring(0, 8 - refNumLen) + exactRefNum;		
	}
	
	return actualRefNum;
}

function saveRecieptReportCounter(transferIds,reportName,paramNames,paramValues){
	$.ajax({
		type: 'POST',
		url: "WorkspaceServlet?C=saveRecieptReportCounter&transferIds=" + JSON.stringify(transferIds) + "&reportName=" + reportName,
		dataType: 'json',
		encode: true,
		contentType: 'application/json; charset=utf-8',
		success:function(data) {
			if(data.REPORT_COUNT!=0){
				paramNames=paramNames+",ReportCount";
				paramValues=paramValues+"~~"+data.REPORT_COUNT;
				var url = "CTSC?C=showreport&UseFM=yes&output=PDF"
					+ "&SignatureInfo=false&UserInfo=false&ImagePath=false&code="+reportName+"&paramNames="
					+ paramNames + "&paramValues="
					+ paramValues;
				window.open(url);
				}else{
					
					Swal.fire({
						title: resources_failed,
						text: "Error in Printing Report",
						icon: 'warning',
						confirmButtonText: new_corr_ok,
					})
				}
			
		}
	}).fail(function (xhr) {
		Swal.fire({
			title: resources_failed,
			text: "Error in Printing Report",
			icon: 'warning',
			confirmButtonText: new_corr_ok,
		})
	});
}

function addRecipient()
{
	 const newTr = 
		"<tr>"+
		  "<td class='editableTableTD recipientName"+recipientEntitiesCount+"' contenteditable='true' id='recipientName'></td>"+
		  "<td class='editableTableTD recipientEnding"+recipientEntitiesCount+"' contenteditable='true' id='recipientEnding'></td>"+
		  "<td id='recipientAction"+recipientEntitiesCount+"'>"+
		    "<span class='table-remove'>"+"<button type='button' class='btn btn-danger btn-rounded btn-sm my-0 waves-effect waves-light' onclick='removeRecipient(this,"+recipientEntitiesCount+")'>${tr.Delete}</button>"+"</span>"+
		  "</td>"+
		"</tr>";
	 $('#RECIPIENT_ENTITIES tbody').append(newTr);
	 document.querySelector('.recipientName'+recipientEntitiesCount).addEventListener('paste', function (event) {
		  event.preventDefault();
		  document.execCommand('inserttext', false, event.clipboardData.getData('text/plain'));
		});
	document.querySelector('.recipientEnding'+recipientEntitiesCount).addEventListener('paste', function (event) {
		  event.preventDefault();
		  document.execCommand('inserttext', false, event.clipboardData.getData('text/plain'));
		});
	$("#addRecipientBtn").remove();
	var plusButton="<span style='margin-top: 7px;margin-right:-5px' id='addRecipientBtn' class='table-add float-right mb-1'>"+"<a href='#!' class='text-success'>"+"<i class='fa fa-plus' aria-hidden='true' onclick='addRecipient()'>"+"</i>"+"</a>"+"</span>";
	$("#recipientAction"+recipientEntitiesCount).append(plusButton);
	 recipientEntitiesCount++;
}

function removeRecipient(rec,actionId)
{
	 var addbuttonn = false;
	    if ( $("#recipientAction"+actionId).has('#addRecipientBtn').length) {
	    	addbuttonn = true;
	    }
	    var lastrowId=$("#RECIPIENT_ENTITIES table tr:nth-last-child(2) td:last-child").attr('id');
	   
	    $(rec).parents('tr').detach();
	   if(addbuttonn){
	    var plusButton="<span style='margin-top: 7px;margin-right:-5px' id='addRecipientBtn' class='table-add float-right mb-1'>"+"<a href='#!' class='text-success'>"+"<i class='fa fa-plus' aria-hidden='true' onclick='addRecipient()'>"+"</i>"+"</a>"+"</span>";
	    $("#"+lastrowId).append(plusButton);
	   }
}

function removeFirstRecipient(rec)
{
	 $(rec).parents('tr').find('#recipientName').empty();
	 $(rec).parents('tr').find('#recipientEnding').empty();
}

function sendWorkflow(){
	var form = $("#form_steps");
	var isValid = form.valid();
	
	if(allAttachments.length == 0 && $("#PRIVACY").val() != 4) {
		Swal.fire({
            title: resources_Alert,
            text: resource_NoAttachments,
            icon: 'warning',
            confirmButtonText: new_corr_ok,
        })
		return false;
	}
	else if(!isValid) {
		Swal.fire({
			title: "تحذير",
			text: "الرجاء تعبئة الحقول الالزامية",
			showCloseButton: true,
			confirmButtonText: 'حسنا',
			icon: 'warning'
		});
		return false;
	}
	else {
		saveDocument(true);
	}
	
	var data = {
		token: $("#Token").val(),
		documentId: $("#documentId").val(),
		transferId: $("#transferId").val(),
		workflowId: $("#workflow-list").val()
	};
	$.ajax({
		url: "WorkflowManagementServlet?C=sendworkflow",
		data: data,
		type: "POST",
	}).then(function (result) {
		if(result == 'true') {
			Swal.fire({
				title: new_corr_scss_title,
				text: new_corr_done,
				showCloseButton: true,
				confirmButtonText: new_corr_ok,
				icon: 'success'
			});
			LoadWorkspace($("#transferId").val(),$("#documentId").val());
		}
	});
	
}

