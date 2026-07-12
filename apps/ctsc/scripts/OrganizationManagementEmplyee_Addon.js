var obj     = parent.itemObj;
if(obj == null)
{
	var toolbar = parent.window.document.getElementById("FileIdHidden").value;
}
else
{
	var toolbar = obj.toolbar;
}

var data = [];
if(toolbar.indexOf("A") >=0 )
{
	data.push({"Function":"AddStructure()","Image":"AddStructure.svg","FunctionType":"Javascript","Name":"AddStructure","Parameters":" ","ParentId":" ","Text":"Add Structure"});
	data.push({"Function":"AddUsers()","Image":"AddOwner.svg","FunctionType":"Javascript","Name":"AddUser","Parameters":" ","ParentId":" ","Text":"Add User"});
	data.push({"Function":"UserProperties()","Image":"Draft.svg","FunctionType":"Javascript","Name":"UserProperties","Parameters":" ","ParentId":" ","Text":"User Properties"});
}
if(toolbar.indexOf("M") >=0 )
{
	data.push({"Function":"EditGroup()","Image":"Edit.svg","FunctionType":"Javascript","Name":"Edit","Parameters":" ","ParentId":" ","Text":"Edit"});
}
if(toolbar.indexOf("S") >=0 )
{
	data.push({"Function":"save()","Image":"save.svg","FunctionType":"Javascript","Name":"Save","Parameters":" ","ParentId":" ","Text":"Save"});
};

if(toolbar.indexOf("U") >=0 )
{
	data.push({"Function":"saveUser()","Image":"save.svg","FunctionType":"Javascript","Name":"Save","Parameters":" ","ParentId":" ","Text":"Save"});
};
if(toolbar.indexOf("D") >=0 )
{
	data.push({"Function":"Delete()","Image":"Delete.svg","FunctionType":"Javascript","Delete":"Save","Parameters":" ","ParentId":" ","Text":"Delete"});
};

			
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
    

    /*mab*/	
    function Delete() 
    {   	
        var selectedRow = table.rows('.selected').data();
        if (selectedRow.length > 0) {
            var Ids = [];
            for (var i = 0; i < selectedRow.length; i++)
            {
            	Ids.push(selectedRow[i].DKEY);
            }
            window.parent.parent.ShowConfirmation(resources_Delete, resources_DeleteConfirmation, function ()
    		{
    		window.parent.parent.ShowMask();
            	    var data = JSON.stringify({
            	        token: $("#TokenHidden").val(),
            	        Ids: Ids,
            	        dbName:"DPORTAL",
            	        tableName:"CSUSERROLEVIEW"
            	    });
            	    var url = document.getElementById("ActionsUrlHidden").value + 'admindeleterecord';
            	    CallWebMethod(url, data, function (data) {
            	    	window.parent.parent.HideMask();
            	        RefreshGroup();
            	        //window.frames[window.name].RemoveSelectedRow();
            	    }, function (error) {
            	    	
            	    	window.parent.parent.HideMask();
            	    },false);
            	
                RefreshGroup();
                //table.rows('.selected').remove();
           });
        } 
        else 
        {
            window.parent.ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
        }
    }
    function UserProperties()
    {
    	var selectedRow = table.rows('.selected').data();
    	var data = selectedRow[0];
    	if(data==undefined)
    		Alert(resources_SelectOneRow);
    	else
    	window.top.OpenWindow("DialogIframe", "DialogDiv",
    			"ShowPage?UseFM=yes&Template=Records/frmUpdate.htm&DBName=dPortal&TableName=CSUSERROLES&Where=USERKEY="+data['DKEY'] + "&parentFrame=" + window.name, $(window.parent)
    					.width(), $(window.parent).height(), "${tr.Add}",
    			false, false, RefreshGroup, window.name);
    }
    function AddStructure()
    {
    	var id = parent.window.document.getElementById("structureIdHidden").value;
    	id=GetQueryString("Where","").split("=")[1];
    	
    	var itemObjJson = {};
    	itemObjJson.id          = id;
    	itemObjJson.toolbar = "U";
    	
    	var win = window.top;
    	win.itemObj = itemObjJson; 
    	
    	
    	var insertWindow = 	window.top.OpenWindow("DialogIframe", "DialogDiv","GetRecords?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&DBName=dPortal&TableName=CSROLE&iconsToDisplay=1&UseFM=yes&hideToolbar=true&JSADDON=apps/ctsc/scripts/OrganizationManagement_Addon.js&Where=DKEY NOT IN (SELECT ENTITY_ID FROM PSD_CTS.CTS_GROUP_DETAILS WHERE GROUP_ID = "+id+" AND ENTITY_TYPE=1)", 
    			$(window.parent).width()-350, $(window.parent).height()-70, "${tr.Add}",false, false,RefreshGrid, window.name);
    	
    	win.closeWindow = function()
    	{
    		win.CloseDialog();
    	};
     	/*
    	var itemId=GetQueryString("Where","").split("=")[1];
    	var itemObjJson = {};
    	itemObjJson.id = itemId;
    	itemObjJson.entityType = 1; 
    	itemObjJson.toolbar = "S";
    	
    	var win = window.top;
    	win.itemObj = itemObjJson; 
    	
    	var insertWindow = 	window.top.OpenWindow("DialogIframe", "DialogDiv","GetRecords?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&DBName=dPortal&TableName=CSROLE&iconsToDisplay=1&UseFM=yes&Where=DKEY NOT IN (SELECT ENTITY_ID FROM PSD_CTS.CTS_GROUP_DETAILS WHERE GROUP_ID = "+itemId+" AND ENTITY_TYPE=1)&hideToolbar=true&JSADDON=apps/ctsc/scripts/GroupManagement_Addon.js", 
    			$(window.parent.parent).width()-500, $(window.parent.parent).height()-100, "${tr.Add}",false, false,window.parent.$('#jstree').jstree(true).refresh(), window.name);
    	win.closeWindow = function()
    	{
    		win.CloseDialog();
    		window.parent.document.getElementById("frmGrid").src = "GetRecords?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&DBName=CTS&TableName=CTS_GROUP_DETAILS_V&iconsToDisplay=1&UseFM=yes&hideToolbar=true&JSADDON=apps/ctsc/scripts/GroupManagement_Addon.js&Where=GROUP_ID="+itemId+""
    	};*/
    }

    /*mab*/	
    function UserProperties()
    {
    	var selectedRow = table.rows('.selected').data();
    	var data = selectedRow[0];
    	if(data==undefined)
    		Alert(resources_SelectOneRow);
    	else
    	window.top.OpenWindow("DialogIframe", "DialogDiv",
    			"ShowPage?UseFM=yes&Template=Records/frmUpdate.htm&DBName=dPortal&TableName=CSUSERROLEVIEW&Code="+data['DKEY'] + "&parentFrame=" + window.name, $(window.parent)
    					.width(), $(window.parent).height(), "${tr.Add}",
    			false, false, RefreshGrid, window.name);
    }
function AddUsers()
{
	
	
	var id = parent.window.document.getElementById("structureIdHidden").value;
	/*mab*/
	id=GetQueryString("Where","").split("=")[1];
	/*mab*/
	
	var itemObjJson = {};
	itemObjJson.id          = id;
	itemObjJson.toolbar = "U";
	
	var win = window.top;
	win.itemObj = itemObjJson; 
	
	
	var insertWindow = 	window.top.OpenWindow("DialogIframe", "DialogDiv","GetRecords?Template=apps/ctsc/templates/genericDataTable.html&CSRFId=${se.CSRFId}&DBName=dPortal&TableName=CSUSER&iconsToDisplay=1&UseFM=yes&hideToolbar=true&JSADDON=apps/ctsc/scripts/OrganizationManagement_Addon.js&Where=dkey not in (select userkey  from csuserroles where rolekey  = "+id+")", 
			$(window.parent).width()-350, $(window.parent).height()-70, "${tr.Add}",false, false,RefreshGrid, window.name);
	
	win.closeWindow = function()
	{
		win.CloseDialog();
	};
}

	

function EditGroup()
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
					"ShowPage?UseFM=yes&Template=Records/ctsc/frmOneRecord.htm&DBName="
							+ "${DBName}" + "&TableName=" + "${TableName}"+"&parentFrame=" + window.name+"&Code="+selectedRow[0].DKEY, $(window.parent)
							.width(), $(window.parent).height(), "${tr.Modify}",
					false, false, RefreshGroup, window.name);
	    }
    }
		
}

function save()
{
	var obj = parent.itemObj;
	var roleId = [];
	var selectedRow = table.rows('.selected').data();
	for (var i = 0; i < selectedRow.length; i++)
    {
		roleId.push(selectedRow[i].NAME)
    }
	
//	  ShowMask();
      var data = JSON.stringify({
          token: $("#TokenHidden").val(),
          parentRole: obj.id,
          selectedstructure:roleId.join(",")
      });
      var url = "CTSC?C=savetreestructure";
      CallWebMethod(url, data,closeWindow ,function (data) {
//          HideMask();
//          refreshGroupTree();
//           window.frames[frameName].RemoveSelectedRow();
      }, function (error) {
//          HideMask();
      },false);
      
//      window.close;
		

}

function saveUser()
{
	var obj = parent.itemObj;
	var userId = [];
	var selectedRow = table.rows('.selected').data();
	for (var i = 0; i < selectedRow.length; i++)
    {
		userId.push(selectedRow[i].DKEY)
    }
//	  ShowMask();
      var data = JSON.stringify({
          token: $("#TokenHidden").val(),
          roleId: obj.id,
          selectedUsers:userId.join(",")
      });
      var url = "CTSC?C=saveusertorolebysendingroleid";
      CallWebMethod(url, data,closeWindow ,function (data) {
      }, function (error) {
      },false);
      
	
}

function deleteUser()
{
	var role = parent.window.document.getElementById("structureIdHidden").value;
	var userId = [];
	var selectedRow = table.rows('.selected').data();
	
	for (var i = 0; i < selectedRow.length; i++)
    {
		userId.push(selectedRow[i].USERDKEY)
    }
//	  ShowMask();
      var data = JSON.stringify({
          token: $("#TokenHidden").val(),
          roleId: role,
          selectedUsers:userId.join(",")
      });
      var url = "CTSC?C=deleteroleuser";
      CallWebMethod(url, data,RefreshGrid ,function (data) {
      }, function (error) {
      },false);
	
}



function closeWindow()
{
	parent.closeWindow();
}

function RefreshGrid()
{
    totalDataTableRecords = "";
    var table = $('#MailDataTable').DataTable();
    table.destroy();
  	BuildDataTable();
}

