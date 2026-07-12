
var data = [];
	data.push({"Function":"LockUnlock()","Image":"LockUnlock.svg","FunctionType":"Javascript","Name":"LockUnlock","Parameters":" ","ParentId":" ","Text":"Lock/Unlock"});

			
var rootUl = document.createElement("ul");
    rootUl.id = "site-toolbarId";
    rootUl.setAttribute("class", "site-toolbar");
    $("#tb_Actions").prepend($(rootUl));
    CreateMenu(data, 'apps/ctsc/images/Resources/', $(rootUl), 'tb_Actions');

    var menus = [];

    for (var i = 0; i < data.length; i++) 
    {
            var image = data[i].Image;
            var newContextMenu = { title: "<a href='#'> <img class='icon' src='apps/ctsc/css/Resources/Images/" + image + "'/> " + data[i].Text + "</a>", cmd: data[i].Function };
            menus.push(newContextMenu);
    }
    
    function LockUnlock() 
    {
        var selectedRow = table.rows('.selected').data();
        if (selectedRow.length == 1) 
        {
          var data = selectedRow[0];
          var transferredToContact = data.TRANSFER_TO == ""?"false":"true" ;
          var locked               = data.LOCKEDBY    == ""?"false":"true" ;
          //debugger;
          if (data.TRANSFER_PURPOSE != 29 && data.TRANSFER_TYPE != 'CC') 
          {
            if (transferredToContact == "false") 
            {
                if (locked == 'true') 
                {
                    var gctId = '';
                    var receiverName = '';
                    if (data.TransferReceivedByUser != null) 
                    {
                        gctId = data.TransferReceivedByUser.GctId;
                        if ($('#LanguageHidden').val().toLowerCase() == 'ar') 
                        {
                            receiverName = data.TransferReceivedByUser.FullNameAr;
                        }
                        else 
                        {
                            receiverName = data.TransferReceivedByUser.FullName;
                        }
                    }
                    if (gctId == $('#ContactGcIdHidden').val() || gctId == $('#DelegatedUserGtIdHidden').val()) 
                    {
                              window.parent.ShowConfirmation(resources_Unlock, resources_UnlockTransferConfirmation, function () { window.parent.Lock(data.TRANSFER_ID, false, window.name, $('#DelegatedUserGtIdHidden').val()); RefreshGroup();}, null);
           		    }
                    else 
                    {
                        Alert(resources_LockedBy + receiverName);
                    }
                }
                else 
                {
                        window.parent.ShowConfirmation(resources_Lock, resources_LockTransferConfirmation, function () {
                            window.parent.Lock(data.TRANSFER_ID, true, window.name, $('#DelegatedUserGtIdHidden').val());
                            RefreshGroup();
                        }, null);
                }
             }
             else
             {
                 Alert(resources_TransferSentDirectly);
             }
            }
           else 
           {
              Alert(resources_CantLockCCedTransfer);
           }
        }
        else 
        {
            window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
        }
    }
function AddTemplate()
{
	
	window.top.OpenWindow("DialogIframe", "DialogDiv",
			"ShowPage?UseFM=yes&Template=Records/frmOneRecord.htm&DBName="
					+ "${DBName}" + "&TableName=" + "${TableName}"+ "&parentFrame=" + window.name, $(window.parent)
					.width(), $(window.parent).height(), "${tr.Add}",
			false, false, RefreshGroup, window.name);
}

	

function EditTempalte()
{
	var selectedRow = table.rows('.selected').data();
	
	if(selectedRow.length > 1)
	{
		window.top.Alert("${tr.SelectOnly1Record}")
	}
	else
	{
		for (var i = 0; i < selectedRow.length; i++)
	    {
			window.top.OpenWindow("DialogIframe", "DialogDiv",
					"ShowPage?UseFM=yes&Template=Records/frmOneRecord.htm&DBName="
							+ "${DBName}" + "&TableName=" + "${TableName}"+"&parentFrame=" + window.name+"&Code="+selectedRow[0].DKEY, $(window.parent)
							.width(), $(window.parent).height(), "${tr.Modify}",
					false, false, RefreshGroup, window.name);
	    }
    }
		
}


function closeWindow()
{
	parent.closeWindow();
}

function RefreshGroup()
{
    totalDataTableRecords = "";
    var table = $('#MailDataTable').DataTable();
    table.destroy();
  	BuildDataTable();
}

