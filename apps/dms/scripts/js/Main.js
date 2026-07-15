var resources_Done = "";
var treeFrameSize = "";
var resources_Ok = "${tr.OK}";
var resources_Close = "${tr.Close}";
var usedLang = ""
var currentLanguage = "${se.language1}";
var currentUser = ""
var depart = ""
var languages = ""
var hasUniquePermission = ""
$(document).ready(function ()
{
	$.ajax(
	{
		type: "POST",
		url: j2eServerConnector,
		data:
		{
			"s_cmd": "getLanguage"
		},
		dataType: "json",
		success: function (retVal)
		{
			usedLang = retVal.d.lang.toString().toLowerCase();
			currentLanguage = usedLang;
			currentUser = retVal.d.user.toString();
			depart = retVal.d.depart.toString();
			languages = retVal.d.languages.toString();
			hasUniquePermission = retVal.d.hasUniquePermission;
			var data = {};
			CallWebMethodSync("DMSC?s_cmd=getpin", data, function (retVal)
			{
				treeFrameSize = retVal.pin;
			});
			$.getScript("ShowPage?Template=apps/dms/scripts/js/Common/main.js&CSRFId=${CSRFId}&UseFM=yes", function ()
			{
				$("#langdrop").attr("onmouseover", "LoadMenuLanguages();");
				if ("${se.language1}" == "AR")
				{
					$('link[id="SweetAlertStyleSheet"]').attr('href', 'apps/dms/scripts/css/SweetAlert.ar-SA.css');
					if (treeFrameSize == "")
					{
						$(".left-panel").resizable(
						{
							handles: 'w',
							start: function (e, ui)
							{
								$("#InvisibleBlock").show();
							},
							stop: function (e, ui)
							{
								$("#InvisibleBlock").hide();
							}
						});
						$(".PinDiv").children().css("transform", "rotate(90deg)");
						$(".PinDiv").children().css("-webkit-transform", "rotate(90deg)");
						$(".PinDiv").children().css("-moz-transform", "rotate(90deg)");
						$(".PinDiv").children().css("-o-transform", "rotate(90deg)");
						$(".PinDiv").children().css("-ms-transform", "rotate(90deg)");
					}
					else
					{
						$(".PinDiv").children().css("transform", "");
						$(".PinDiv").children().css("-webkit-transform", "");
						$(".PinDiv").children().css("-moz-transform", "");
						$(".PinDiv").children().css("-o-transform", "");
						$(".PinDiv").children().css("-ms-transform", "");
						$(".left-panel").attr("locked", "1");
						$(".left-panel").width(Number(treeFrameSize));
					}
				}
				else
				{
					if (treeFrameSize == "")
					{
						$(".left-panel").resizable(
						{
							handles: 'e',
							start: function (e, ui)
							{
								$("#InvisibleBlock").show();
							},
							stop: function (e, ui)
							{
								$("#InvisibleBlock").hide();
							}
						});
						$(".PinDiv").children().css("transform", "rotate(90deg)");
						$(".PinDiv").children().css("-webkit-transform", "rotate(90deg)");
						$(".PinDiv").children().css("-moz-transform", "rotate(90deg)");
						$(".PinDiv").children().css("-o-transform", "rotate(90deg)");
						$(".PinDiv").children().css("-ms-transform", "rotate(90deg)");
					}
					else
					{
						$(".PinDiv").children().css("transform", "");
						$(".PinDiv").children().css("-webkit-transform", "");
						$(".PinDiv").children().css("-moz-transform", "");
						$(".PinDiv").children().css("-o-transform", "");
						$(".PinDiv").children().css("-ms-transform", "");
						$(".left-panel").attr("locked", "1");
						$(".left-panel").width(Number(treeFrameSize));
					}
				}
			}).fail(function (jqxhr, settings, exception)
			{
				//console.log(jqxhr);
				//console.log(settings);
				//console.log(exception);
			});
		}
	});

	$.ajax({
	    url: 'DMSC?s_cmd=getdmsdepartments',
	    cache: false,
	    success: function(data) {
	    	if(data.userDepartment.length > 0)
	    	{
	    		console.log (data.userDepartment);
	            for(var i = 0; i < data.userDepartment.length; i++) {
	                $('#DepartmentInput').append("<option value='"+data.userDepartment[i].RoleKey+"'>"+data.userDepartment[i].RoleName${se.language}+"</option>");
	            }
//				$('#DepartmentInput').val(result.UserInfo);		        		
	    	}
	    }
    });
	
	// mfd - 16-05-2018
	$.ajax({
        url: 'DMSC?s_cmd=fillDefaultDepartmentSession',
        cache: false,
        success: function(result) {
        	console.log(result);
        	if(result.userDepartment.length > 0)
        		$('#DepartmentInput').val(result.userDepartment[0].RoleKey);
    	}
    });
	
    $('#DepartmentInput').change(function(){
    	var data =  {
			token: currentUser,
			'defaultDepartment' : $('#DepartmentInput').val()
		}
		var deptchoosen=$('#DepartmentInput').val();
    	var postedData = JSON.stringify(data);
    	$.ajax({
			url: 'DMSC?s_cmd=SaveUserDepartment',
			cache: false,
			async: false,
			data:{"data" :postedData},
			success: function(data) {
			//	$('#jstree').jstree("refresh");
				$("#topTabs > li").each(function( index ) {
					var id = $(this).attr("id").replace("li_","");
					$("#div_TabsIframes iframe#ifr_"+id).remove();
					$(this).remove();
				});
			    // osaid
				$.ajax({
			        url: 'DMSC?s_cmd=fillDefaultDepartmentSession',
			        cache: false,
			        success: function(result) {
			        	console.log(result);
			        	if(result.userDepartment.length > 0)
			        		$('#DepartmentInput').val(result.userDepartment[0].RoleKey);
			    	}
			    });
				location.reload();
			$('#DepartmentInput').val(deptchoosen);
			//	dashboard();
				
			}
		});
    });
    // mfd - 16-05-2018
	dashboard();
});

function clearSearchField()
{
	$('#txtSearch').val('');
}

function dashboard(){ 
	CreateTab("<span style='font-weight: bolder;'>"+"${tr.Dashboard}"+"</span> ", "dashboard", "apps/dms/templates/Dashboard/dashboard.html&issearch=true&param2=CSDOCS&issearch=true&UseFM=yes", true, undefined,null,true,false,false);
}