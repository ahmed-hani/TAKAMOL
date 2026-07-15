var Store = [];
var SelectedIndex;
 

$('#DocumentIdHidden').val(GetQueryString('DocumentId'))
$('#isLink').val(GetQueryString('isLink'))
$('#DocumentCatgeoryHidden').val(GetQueryString('DocumentCategoryId'))
$('#StatusIdHidden').val(GetQueryString('StatusId'))
$('#ViewModeHidden').val(GetQueryString('ViewMode'))
$("#DelegatedUserGtIdHidden").val(GetQueryString('delegationGctId'))

$(document).ready(function () {
	
	
    BuildMainMenu();
    BuildGrid();
});

function BuildMainMenu() {
    if ($("#ViewModeHidden").val() != 'True' && $("#ViewModeHidden").val() != 'true') {
        BuildMenu(document.getElementById('TokenHidden').value, 'LinkedMailList.html', document.getElementById('DocumentCatgeoryHidden').value, document.getElementById('StatusIdHidden').value, 'apps/ctsc/images/Resources/', 'tb_Actions');
    } else {
        $('#tb_Actions').hide();
    }
}

function BuildGrid() {
    var url = document.getElementById("ActionsUrlHidden").value + 'linkedmailslist';
    var data = JSON.stringify({
        token: $("#TokenHidden").val(),
        documentId: $("#DocumentIdHidden").val(),
        isLink: $("#isLink").val(),
        delegatedId: $("#DelegatedUserGtIdHidden").val()
    });
    CallWebMethod(url, data, function (data) {
        for (var i = 0; i < data.LinkedMailsListResult.length; i++) {
        	var delegateOnBehalf = "";
            var LinkedByUser = "";
        	 if (data.LinkedMailsListResult[i].DelegateFor != null && data.LinkedMailsListResult[i].DelegateFor != "") {
                 delegateOnBehalf = data.LinkedMailsListResult[i].LinkedBy + " " + resources_OnBehalfOf + " ";
                 LinkedByUser = delegateOnBehalf + data.LinkedMailsListResult[i].DelegateFor;
             }
        	 else{
        		 LinkedByUser = delegateOnBehalf + data.LinkedMailsListResult[i].LinkedBy;
        	 }
        	 
        	 var date = data.LinkedMailsListResult[i].Date;
        	 if(date !=null && date !=undefined && date!="")
             {
        		 date = new Date(date.replace(/-/g, "/"));
             }
        	 else
        	 {
        		 date = "";
        	 }
            Store.push({ 
            	DocumentId: data.LinkedMailsListResult[i].LinkedDocumentId, 
            	Id: data.LinkedMailsListResult[i].Id, 
            	ReferenceNumber: data.LinkedMailsListResult[i].ReferenceNumber, 
            	Date:date, 
            	LinkedBy: LinkedByUser, 
            	UserId: data.LinkedMailsListResult[i].UserId,
            	TransferId: data.LinkedMailsListResult[i].TransferId,
            	DocId: data.LinkedMailsListResult[i].DocId,
            	Direct: data.LinkedMailsListResult[i].Direct,
            	ViewName: ("CSFOLDER"+"_"+data.LinkedMailsListResult[i].Type+"_"+$("#languageHidden").val()).toUpperCase(),
            	Subject:data.LinkedMailsListResult[i].Subject,
            	Type:data.LinkedMailsListResult[i].Type,
            	relation:data.LinkedMailsListResult[i].Relation
            	});

            var tr = document.createElement("tr");
            tr.id = 'trbody_' + i;
            tr.className = "body";

            ///append check box to table
            var checkBoxTd = document.createElement("td");
            var checkBox = document.createElement("input");
            checkBox.type = 'checkbox';
            checkBox.id = "cho_" + i;
            checkBoxTd.appendChild(checkBox);
            tr.appendChild(checkBoxTd);

            CreateHiddenTd(tr, data.LinkedMailsListResult[i].Id);
            CreateTd(tr, data.LinkedMailsListResult[i].ReferenceNumber);
            if($('#isLink').val() == '1')
        	{
            	var type = "";
            	if(data.LinkedMailsListResult[i].Type == 'Incoming')
            	{
            		type = resources_Incoming;
            	}
            	else
            	{
            		if(data.LinkedMailsListResult[i].Type == 'Internal')
                	{
                		type = resources_Internal;
                	}
            		else
            		{
            			type = resources_Outgoing;
            		}
            	}
            	
            	if(data.LinkedMailsListResult[i].relation == 'parent')
            	{
        			var relation = "<img id='actionsToggleIcon' src='apps/ctsc/images/Resources/up.png'>";
                } else {
        			var relation = "<img id='actionsToggleIcon' src='apps/ctsc/images/Resources/down.png'>";
                }
            	CreateTd(tr, type);
            	CreateTd(tr, data.LinkedMailsListResult[i].Subject);
        	}
           // var linkDate = new Date(data.LinkedMailsListResult[i].Date.replace(/-/g, "/"));
            var linkDate = data.LinkedMailsListResult[i].Date;
            if(linkDate !=null && linkDate !=undefined && linkDate!="")
            {
            	linkDate = new Date(linkDate.replace(/-/g, "/"));
            	CreateTd(tr, convertDates('gregorian', calendarType, linkDate.getFullYear(), linkDate.getMonth() + 1, linkDate.getDate()));//new Date(data[i].Date.match(/\d+/)[0] * 1).toString("dd-MM-yyyy"));
            }
            else
            {
            	linkDate = "";
//            	CreateTd(tr, "");//new Date(data[i].Date.match(/\d+/)[0] * 1).toString("dd-MM-yyyy"));
            }
//            CreateTd(tr, convertDates('gregorian', calendarType, linkDate.getFullYear(), linkDate.getMonth() + 1, linkDate.getDate()));//new Date(data[i].Date.match(/\d+/)[0] * 1).toString("dd-MM-yyyy"));
            CreateTd(tr, LinkedByUser);
            CreateTd(tr, relation);
            $("#table tbody").append(tr);
            
            /*$(tr).click(function () {
            	var idsss = tr.id;
            	if($('#table tbody tr').attr("class").includes("active"))
            	{
            		  $('#table tbody tr').removeClass("active");
            		  SelectedIndex = this.id.split('_')[1];
                      $('#table tbody tr td input[type="checkbox"]').each(function () {
                          if (this.id == 'cho_' + SelectedIndex) {
                              $(this).prop('checked', false);
                          }
//                          else {
//                              $(this).prop('checked', true);
//                          }
                      });
            		  
            	}
            	else
            	{
		                $('#table tbody tr').removeClass("active");
		                $(this).addClass("active");
		                SelectedIndex = this.id.split('_')[1];
		                $('#table tbody tr td input[type="checkbox"]').each(function () {
		                    if (this.id == 'cho_' + SelectedIndex) {
		                        $(this).prop('checked', true);
		                    }
		//                    else {
		//                        $(this).prop('checked', true);
		//                    }
		                });
            	    }
            });*/
        
        }
        
       
     /*   $('#table').find('th').click(function () {
        	var rowId = this.id;
        	if(rowId == "selectAllCheckBox")
        	{
        		if($("#"+rowId+"").attr("class").includes("active1"))
            	{
        			$("#"+rowId+"").removeClass("active1");
        			
        			$('#table tbody tr').each(function () {
        				 $(this).removeClass("active");
        			});
        			
        			 $('#table tbody tr td input[type="checkbox"]').each(function () {
                             $(this).prop('checked', false);
                     });
            	}
        		else
        		{
        			$("#"+rowId+"").removeClass("active1");
        			$("#"+rowId+"").addClass("active1");
        				
        			$('#table tbody tr').each(function () {
       				 $(this).addClass("active");
        			});
       			
        			
        			$('#table tbody tr td input[type="checkbox"]').each(function () {
                            $(this).prop('checked', true);
                    });
        			
        		}
        		
        		
        		
        		
        	}
        }
        );*/
 
        
        $('#table').find('tr').click(function () {
        	var rowId = this.id;
        		if($("#"+rowId+"").hasClass("active"))
            	{
            			$("#"+rowId+"").removeClass("active");
            		  SelectedIndex = this.id.split('_')[1];
                      $('#table tbody tr td input[type="checkbox"]').each(function () {
                          if (this.id == 'cho_' + SelectedIndex) {
                              $(this).prop('checked', false);
                          }
                      });
            	}
            	else
            	{
            			$("#"+rowId+"").removeClass("active");
            			$("#"+rowId+"").addClass("active");
    	                SelectedIndex = this.id.split('_')[1];
    	                $('#table tbody tr td input[type="checkbox"]').each(function () {
    	                    if (this.id == 'cho_' + SelectedIndex) {
    	                        $(this).prop('checked', true);
    	                    }
    	                });
            	 }
           
        	
        });
        
        
        $('#table').find('tr').dblclick(function () {
            if (this.className != 'Header' && this.className != 'footer') {
                var id = this.id.split('_')[1];
                console.log(Store[id]);
                var documentId = Store[id].DocumentId;
                var transferId = Store[id].TransferId;
                var FolderView = Store[id].ViewName;
                //$.ajax({
                //    url: document.getElementById("ActionsUrlHidden").value + 'CheckDocumentUserPermission?token=' + document.getElementById("TokenHidden").value + '&documentId=' + documentId
                //}).then(function (result) {
                //    if (result == true) {
                
                //JMS QA_Bug -
                var url = "ShowPage?Template=apps/ctsc/templates/Templates/DocumentMainPage.html&CSRFId=${se.CSRFId}&UseFM=yes&DocumentId=" + documentId + "&ViewMode=true&TransferId="+transferId+ "&FolderView="+ FolderView ;
                url += "&NodeId="+GetQueryString("NodeId");
                url += "&NodeName="+GetQueryString("NodeName");
                
                window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_LinkedMail, false, false);
                //    } else {
                //        Alert("You don't have the rights to view this document");
                //    }
                //}).fail(function (error) {
                //    Alert('Call Failed');
                //});
            }
        });

        // mfd - issue m373 ->
        var tapped=false;
        var tappedId = "";
        $("#table").on("touchend","tr",function(e){
            var rowId = this.id;
            if($("#"+rowId+"").hasClass("active")){
                $("#"+rowId+"").removeClass("active");
                SelectedIndex = this.id.split('_')[1];
                $('#table tbody tr td input[type="checkbox"]').each(function () {
                    if (this.id == 'cho_' + SelectedIndex) {
                        $(this).prop('checked', false);
                    }
                });
            }else{
                $("#"+rowId+"").removeClass("active");
                $("#"+rowId+"").addClass("active");
                SelectedIndex = this.id.split('_')[1];
                $('#table tbody tr td input[type="checkbox"]').each(function () {
                    if (this.id == 'cho_' + SelectedIndex) {
                        $(this).prop('checked', true);
                    }
                });
            }
            if(!tapped){
                tappedId = rowId;
                tapped=setTimeout(function(){
                     tapped=null
                },500);
            }else{
                var id = this.id.split('_')[1];
                if(id==tappedId.replace("trbody_","")){
                    clearTimeout(tapped);
                    tapped=null;
                    if (this.className != 'Header' && this.className != 'footer') {
                        var id = this.id.split('_')[1];
                        console.log(Store[id]);
                        var documentId = Store[id].DocumentId;
                        var transferId = Store[id].TransferId;
                        var FolderView = Store[id].ViewName;
                        var url = "ShowPage?Template=apps/ctsc/templates/Templates/DocumentMainPage.html&CSRFId=${se.CSRFId}&UseFM=yes&DocumentId=" + documentId + "&ViewMode=true&TransferId="+transferId+ "&FolderView="+ FolderView ;
                        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_LinkedMail, false, false);
                    }
                }else{
                    tappedId = "trbody_"+id;
                }
            }
            e.preventDefault()
        });
        // mfd - issue m373 <-
    }, function (error) { });

}

function Add() {
    // mfd - issue m203 ->
	//window.parent.OpenWindow('DialogIframe', 'DialogDiv', showPage + 'Templates/SearchLinkedMail.html&UseFM=yes&DocumentId=' + $('#DocumentIdHidden').val()+'&delegateId='+$("#DelegatedUserGtIdHidden").val() , 1000, 450, resources_LinkedMails, false, false);
	var titleLink = '';
	if($('#isLink').val() == '1') { titleLink = resources_LinkedMails; }
	else { titleLink = resources_IcharaIla; }

	window.parent.OpenWindow('DialogIframe', 'DialogDiv', showPage + 'Templates/SearchLinkedMail.html&UseFM=yes&DocumentId=' + $('#DocumentIdHidden').val()+'&delegateId='+$("#DelegatedUserGtIdHidden").val()+'&isLink='+$('#isLink').val() , $(window.parent).width(), $(window.parent).height(), titleLink, false, false);
	// mfd - issue m203 <-
}

function selectAllOnchange(id)
{
	    	  
	       		if($("#"+id+"").attr("class").includes("active1"))
	           	{
	       			$("#"+id+"").removeClass("active1");
	       			
	       			$('#table tbody tr').each(function () {
	       				 $(this).removeClass("active");
	       			});
	       			
	       			 $('#table tbody tr td input[type="checkbox"]').each(function () {
	                            $(this).prop('checked', false);
	                    });
	           	}
	       		else
	       		{
	       			$("#"+id+"").removeClass("active1");
	       			$("#"+id+"").addClass("active1");
	       				
	       			$('#table tbody tr').each(function () {
	      				 $(this).addClass("active");
	       			});
	      			
	       			
	       			$('#table tbody tr td input[type="checkbox"]').each(function () {
	                           $(this).prop('checked', true);
	                   });
	       			
	       		}
	  
}

/**
 * @author: JMS
 * Delete Linked Correspondence
 */
function Delete() {
	var selectedRows = $(".active");
	var tasded_all = $("#tasded_all").val();
//	alert(tasded_all);
	if(selectedRows.length >0)
	{
		//check first if the user has the right to delete the linked correspondence
		var rowId = null;
		for(var i=0;i<selectedRows.length;i++)
		{
			rowId = (selectedRows[i].id).split('_')[1];
			debugger;
		    if (rowId != null && rowId != 'undefined' && rowId != "") {
		    	if(Store[rowId].Direct=='true'||tasded_all=='1')
		    	{
		    		if ($('#ContactUserIdHidden').val() != Store[rowId].UserId && tasded_all!='1') 
		    		{
		    				//Bug - 84 - change the message  NoPermissionToDeleteNote --[JMS] 
		    			 	window.parent.ShowAlert('error', resources_Error, resources_NoPermissionToDeleteNote);
		    			 	//Bug - 84
		    			 	return;
		    		} 
		    	}
		    	else
		    	{
		    		Alert(resources_YouCantDeleteThisLinkedMail);
		    		return;
		    		
		    	}
		    } 
		}	
		//check first if the user has the right to delete the linked correspondence
		
		var listFolderIds = "";
	    var listLinkedFolderIds = "";
	    
		
		//fill the slected rows
		for(var i=0;i<selectedRows.length;i++)
		{
			rowId = (selectedRows[i].id).split('_')[1];;
			
		    if (rowId != null && rowId != 'undefined' && rowId != "") 
		    {
		    	
		    	if(Store[rowId].DocumentId !=null && Store[rowId].DocumentId !=undefined && Store[rowId].DocumentId!="")
		    	{
		    		listFolderIds+=	Store[rowId].DocumentId;
		    		listFolderIds +=",";
		    		
		    	}	
		    	
		    	if(Store[rowId].DocId !=null && Store[rowId].DocId !=undefined && Store[rowId].DocId!="")
		    	{
		    		listLinkedFolderIds+=Store[rowId].DocId;
		    		listLinkedFolderIds +=",";
		    		
		    	}	
		    	
		    }
		    
		}
		//remove last comma in the list of linkedFolderIds and listLinkedFolderIds
    	if(listFolderIds.lastIndexOf(",")!=-1)
    	{
    		listFolderIds = listFolderIds.replace(/,\s*$/,"");
    	}
    	
    	if(listLinkedFolderIds.lastIndexOf(",")!=-1)
    	{
    		listLinkedFolderIds = listLinkedFolderIds.replace(/,\s*$/,"");
    	}
    	//remove last comma in the list of linkedFolderIds and listLinkedFolderIds
    	
		//confirmation for deletion
		window.parent.ShowConfirmation(resources_DeleteLinkedMail, resources_DeleteLinkedMailConfirmation, function () { window.parent.ConfirmDeleteLink(listFolderIds,listLinkedFolderIds,$("#isLink").val()); }, null, true);
	}
	else
	{
		Alert(resources_NoRowsSelected);
	}
	

	

}

