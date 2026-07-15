// var values = {'1': "وارد الحاقي", '2': "رد على وارد", '3': "صادر الحاقي", '4': "رد على صادر", '5': "ربط معاملة داخلية", '6': "ربط بتعميم", '7': "ربط بمسودة"};
var linkTypes = {'1': "\u0648\u0627\u0631\u062f\u0020\u0627\u0644\u062d\u0627\u0642\u064a", '2': "\u0631\u062f\u0020\u0639\u0644\u0649\u0020\u0648\u0627\u0631\u062f", '3': "\u0635\u0627\u062f\u0631\u0020\u0627\u0644\u062d\u0627\u0642\u064a", '4': "\u0631\u062f\u0020\u0639\u0644\u0649\u0020\u0635\u0627\u062f\u0631", '5': "\u0631\u0628\u0637\u0020\u0645\u0639\u0627\u0645\u0644\u0629\u0020\u062f\u0627\u062e\u0644\u064a\u0629", '6': "\u0631\u0628\u0637\u0020\u0628\u062a\u0639\u0645\u064a\u0645", '7': "\u0631\u0628\u0637\u0020\u0628\u0645\u0633\u0648\u062f\u0629"};
var linkTypesEn = {'1': "Incoming attachment", '2': "Reply to incoming attachment", '3': "Outgoing attachment", '4': "Reply to outgoing attachment", '5': "Link internal transaction", '6': "Link to circular", '7': "Link to draft"};
// {'1': "وارد الحاقي", '2': "رد على وارد", '3': "صادر الحاقي", '4': "رد على صادر", '5': "ربط معاملة داخلية", '6': "ربط بتعميم", '7': "ربط بمسودة"};
function loadLinkForm() {
	debugger;
	if($("#link-type").find('#LINKED_FOLDER_TYPE').length == 0)
	{
		// Link Type
		var linkType = new LinkControl(window,document);
		linkType.setCtrlType('combo');
		linkType.setLinkType('combo');
		linkType.setName('LINKED_FOLDER_TYPE');
		linkType.setParent($("#link-type"));
		
		// this needs to be loaded from database
		// linkType.setValues(values);
		var language = $(window.parent.parent.document).find('#UserLanguage').val().trim();
		if (language == 'ar' || language == 'AR') {
			linkType.setValues(linkTypes);
		} else {
			linkType.setValues(linkTypesEn);
		}
		
		linkType.initiate();
		
		// Linked Document
		var add = new LinkControl(window,document);
		add.setCtrlType('autocomplete');
		add.setLinkType('autocomplete');
		add.setName('LINKED_FOLDER_ID');
		add.setParent($("#link-document"));
		add.setDBName('CTS');
		add.setTableName('CSFOLDER');
		add.setSrcFields('REFERENCE_NUMBER');
		add.setReturnField('DKEY');
		add.setFilterQuery('Link');
		add.setMinimumInputLength(4);
			
		var filterObj = {};
		filterObj['operator'] = 'EQ';
		filterObj['mainField'] = 'LINKED_FOLDER_TYPE';
		filterObj['linkField'] = 'TYPE';
		add.setFilterOption(filterObj);
		
		add.initiate();
	}else{

		clearForm();
	}
	
	if($("#LoadLinkTableHidden").val()=="yes"){
		
	$('.transaction_data').addClass('sk-loading');
	$("#links-table").find("tbody").empty();
	var data = {'documentId':$("#DocumentIdHidden").val()};
	// get links from database
	$.ajax({
         type: "POST",
         async: false,
         data : data ,
         url: "Correspondence?C=getDocumentlinks",
         success: function(result) 
         {
			var display = "";
			if(MenuMode=="Inbox") {
				if(globalRow.ACCEPTED == "1") {
					display = "block";
				} 
				else {
					display = "none";			
				}
			} 
			else if(MenuMode=="Created") {
				display = "block";
			}
			else {
				display = "none";
			}
			
			if (result != "" && result.length > 0) {
        	 for (i = 0; i < result.length; i++) {
        		 
        		 var link = result[i];
        		 var id = 'Link' + ($("#links-table").find("tbody").find('tr').length + 1);

        		 var actionColumn ="<td style='display: " + display + ";'>"+
					"<a onclick=\"deleteLink('"+id+"')\" class='deleteBtn' data-toggle='modal'><i class='fa fa-trash-o' data-toggle='tooltip'></i></a>" +
						"<a onclick=\"viewLink('"+id+"')\"  class='viewBtn' data-toggle='modal'><i class='fa fa-eye' data-toggle='tooltip'></i></a>" +
					"</td>";
        		 var classification = resources_Linked;
        		 if('reverseLink' == link['classification']){
        			 actionColumn =	 "<td style='display: " + display + ";'>"+
						"<a onclick=\"viewLink('"+id+"')\"  class='viewBtn' data-toggle='modal'><i class='fa fa-eye' data-toggle='tooltip'></i></a>" +
					"</td>" ;
        			 classification = resources_LinkedBy;
        		 }
        		 var referenceNumber = link['referenceNumber'];
        		 var referenceNumberAr="";
        		if(referenceNumber!=undefined)
        		  referenceNumberAr = convertNumberToArabic(referenceNumber);
        		 var linkedBy = link['linkedBy'];
        		 
         		var record = "<tr id='"+id+"'>"+
         						"<td id='type' data-value='"+link['linkedFolderType']+"'>" + linkTypes[link['linkedFolderType']] + "</td>"+
         						"<td class='refNumAr' id='refNumber' data-value='"+link['id']+"'>"+referenceNumberAr +"</td>"+
         						"<td id='classification' data-value='classification'>"+classification +"</td>"+
         						"<td id='linkedBy' data-value='linkedBy'>"+linkedBy +"</td>"+
         						actionColumn +
         					"</tr>";
         		$("#links-table").find("tbody").append(record);
         		
        	 }
			} else {
				if (display == "block") {
					$("#links-table tbody").append('<tr class="odd"><td valign="top" colspan="5" class="dataTables_empty">' + resources_empty_table + '</td></tr>');
				} else {
					$("#links-table tbody").append('<tr class="odd"><td valign="top" colspan="5" class="dataTables_empty">' + resources_empty_table + '</td></tr>');
				}
			}
        	// $("#LoadLinkTableHidden").val("no");
        	 $('.transaction_data').removeClass('sk-loading');
         }, 
         error: function(fail) {
        	 $('.transaction_data').removeClass('sk-loading');
        	 Alert('fail');
        	 }
	});
	
	}
	
	
	var LINKED_FOLDER_TYPE = $("#link-type").find('#LINKED_FOLDER_TYPE');
	var LINKED_FOLDER_ID = $("#link-document").find("#LINKED_FOLDER_ID");
	LINKED_FOLDER_TYPE.on("change", function (e) { LINKED_FOLDER_ID.val('').trigger('change'); });
}

function addLinkButton(){

	var referenceNumber = $("#link-document").find("#LINKED_FOLDER_ID").val();
	var referenceNumberTxt = $("#link-document").find("#LINKED_FOLDER_ID :selected").text();
	var linkTypeElement = $("#link-type").find("#LINKED_FOLDER_TYPE").val();
	var linkType = $("#link-type").find("#LINKED_FOLDER_TYPE :selected").text();
	var linkClassification = resources_Linked;
	
	var isLinked = $("#islinked").is(":checked");
	
	if(linkTypeElement[0] && referenceNumber)
	{
		var data = {
			documentId : $("#DocumentIdHidden").val(),
			linkId : referenceNumber,
			linkedFolderType: linkTypeElement,
			isLinked : isLinked
		};
			
		$('.transaction_data').addClass('sk-loading');
		 $.ajax({
	         type: "POST",
	         async: false,
	         data : data ,
	         url: "Correspondence?C=savelink",
	         success: function(retVal) 
	         {
				if(retVal == "true") {
					var id = 'Link' + ($("#links-table").find("tbody").find('tr').length + 1);
					var referenceNumber = referenceNumberTxt;
	        		var referenceNumberAr = convertNumberToArabic(referenceNumber);
					
					var record = "<tr id='"+id+"'>"+
									"<td id='type' data-value='"+linkTypeElement+"'>" + linkType + "</td>"+
									"<td class='refNumAr' id='refNumber' data-value='"+referenceNumber+"'>"+referenceNumberAr +"</td>"+
										"<td id='linkClassification' data-value='"+linkClassification+"'>" + linkClassification + "</td>"+
										"<td id='linkedBy' data-value='" + $("#username").val() +"'>" + $("#username").val() + "</td>"+
										"<td>"+
										"<a onclick=\"deleteLink('"+id+"')\" class='deleteBtn' data-toggle='modal'><i class='fa fa-trash-o' data-toggle='tooltip' title='حذف'></i></a>" +
										"<a onclick=\"viewLink('"+id+"')\"  class='viewBtn' data-toggle='modal'><i class='fa fa-eye' data-toggle='tooltip' title='رأي'></i></a>" +
										"</td>"+
								"</tr>";
					
					 $('#links-table .dataTables_empty').remove();
					 
					$("#links-table").find("tbody").append(record);
					$('.transaction_data').removeClass('sk-loading');
					Swal.fire({
						title: new_corr_scss_title,
						text: new_corr_scss_desc,
						showCloseButton: true,
						confirmButtonText: new_corr_ok,
						icon: 'success'
					});
					clearForm();
					createDataTable();
					loadLinkForm();
				}
				else {
					$('.transaction_data').removeClass('sk-loading');
					Swal.fire({
						title: new_corr_warning,
						text: resources_CorrespondenceAlreadyLinked,
						showCloseButton: true,
						confirmButtonText: new_corr_ok,
						icon: 'warning'
					});
				}
	         }, 
	         error: function(fail) {Alert('fail');}
	     });
	}
	else
	{
		Swal.fire({
			title: new_corr_warning,
			text: new_corr_pls_fill,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'warning'
		});
	}
}

function deleteLink(id)
{
	Swal.fire({
		title: new_corr_fire_title,
		text: new_corr_fire_desc,
		icon: 'warning',
		showCancelButton: true,
		confirmButtonColor: '#DD6B55',
		confirmButtonText: del_yes_delete,
		cancelButtonText: new_corr_cncl,
		closeOnConfirm: true,
		closeOnCancel: true
	}).then(function(result) {
		if (result.value) {
			if($("#links-table").find("#" + id))
			{
				var data = { documentId : $("#DocumentIdHidden").val(), linkDocumentId: $("#" + id).find("#refNumber").data('value')};
				$('.transaction_data').addClass('sk-loading');
				 $.ajax({
			         type: "POST",
			         async: false,
			         data : data ,
			         url: "Correspondence?C=deletelink",
			         success: function(retVal) 
			         {
			          $("#links-table").find("#" + id).remove();
			          
			          var rowCount = $('#links-table tr').length;
			        
			          if(rowCount == 2){
			        	  $("#links-table tbody").append('<tr class="odd"><td valign="top" colspan="5" class="dataTables_empty">' + resources_empty_table + '</td></tr>');
			          }
			          
			          $('.transaction_data').removeClass('sk-loading');
			         },error: function(fail) {Alert('fail');}
			     });
			}
		}
	});
}


function viewLink(id)
{
	var documentId=$("#" + id).find("#refNumber").data('value');
	var transferId="";
	var documentCategory="";
	
	$('#LinkModal').modal();
		
		
	$('#iframe_container_inside_link').attr('src', "WorkspaceServlet?Template=apps/ects/templates/Workspace/Workspace.html&UseFM=yes&transferId="+transferId+"&documentId="+documentId+"&documentCatgeory="+documentCategory+"&nodeId=30210");

		$('#iframe_container_inside_link').on('load', function() {
	          $(this).contents().find(".page-heading").hide();
	      });
	
	
}

function clearForm() {
	$("#LINKED_FOLDER_ID").val('').trigger('change');
	$("#LINKED_FOLDER_TYPE").val('1').trigger('change');
	$('#islinked').prop('checked', false);
}
