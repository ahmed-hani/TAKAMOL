var calendarType = 'gregorian';
dmsAuditConfig = '{"ItemName":"test","AuditMaskType":"None","IsView":false,"IsSecurityChanges":false,"IsDelete":false,"IsUnDelete":false,"IsCheckIn":false,"IsCheckOut":false,"IsUpdate":false,"IsAuditMaskChange":false,"IsProfileChange":false,"IsSchemaChange":false}';
var MSOWebPartPageFormName = 'ctl00';
var itemType;
var JSONConfig = [];
$(document).ready(function ()
{
	//alert(getQuerystring("OBJID",""));
	$("#BAMConfigIframe").hide();
	var dmsAuditConfigObj = JSON.parse(dmsAuditConfig);
	if (dmsAuditConfigObj.AuditMaskType == "All")
	{
		$("#turnOnFull").prop("checked", true);
	}
	else if (dmsAuditConfigObj.AuditMaskType == "None")
	{
		$("#turnOff").prop("checked", true);
	}
	itemType = getQuerystring("itemType", "");
	switch (itemType.toString())
	{
	case "1":
		$("#Events").show();
		$("#SaveButtonSpanOrder").hide();
		$("#ConfigSelection").hide();
		$("#BAMConfigIframe").show();
		$("#BAMConfigIframe").attr("src", "BAMUtilities?BAMService=BamCfg&Command=getLogAction&Template=apps/dms/templates/records/bamcfg.htm&CSRFId=");
		break;
	case "2":
		$.ajax(
		{
			type: "POST",
			url: j2eServerConnector,
			data:
			{
				"s_cmd": "OBJConfig",
				"OBJID": getQuerystring("itemId", ""),
				"tblName": getQuerystring("tblName", "")
			},
			dataType: "json",
			success: function (res)
			{
				if (res.d == "SELECTIVE")
				{
					$("#turnOnSelective").prop("checked", true);
					$("#Events").show();
				}
				else if (res.d == "ALLON")
				{
					$("#turnOnFull").prop("checked", true);
				}
			},
			error: function (response) {
				 alertMessage(resources_Warning, response.responseText, resources_Ok);
					
			}
		});
		break;
	default:
		break;
	}
});

function ShowHideEvents(obj)
{
	if ($(obj).is(":checked"))
	{
		$("#Events").show();
		//$("#BAMConfigIframe").show();
		//$("#BAMConfigIframe").attr("src","GetRecords?Template=apps/dms/files/AuditTrail/test.htm&UseFM=yes&OBJID="+getQuerystring("OBJID", ""));
	}
	else
	{
		$("#Events").hide();
	}
}

function HideEvents()
{
	$("#Events").hide();
}

function SaveAuditConfig()
{
	if (itemType == "2")
	{
		var SaveType;
		if ($("#turnOnFull").is(":checked"))
		{
			SaveType = "FullON";
		}
		else if ($("#turnOff").is(":checked"))
		{
			SaveType = "FullOFF";
		}
		else
		{
			SaveType = "Selective";
			JSONConfig = [];
			$('#EventsConfig > tbody > tr').each(function (i)
			{
				$p = $(this).find('p[id*="p"]');
				$checkbox = $(this).find('input[id*="cb"]');
				JSONConfig[i] = {
					"action": $p.text(),
					"status": $checkbox.is(":checked")
				};
			});
		}
		
		$.ajax(
		{
			type: "POST",
			url: j2eServerConnector,
			data:
			{
				"s_cmd": "SaveATConfig",
				"SaveType": SaveType,
				"OBJID": getQuerystring("itemId", ""),
				"tblName": getQuerystring("tblName", ""),
				"data": JSON.stringify(JSONConfig)
			},
			dataType: "json",
			success: function (res)
			{
				GetMainParentWindow(window).alertMessage(resources_Finish, resources_OperationSucceeded, resources_Ok);
				window.location.href = window.location.href;
			},
			error: function (response)
			{
//				GetMainParentWindow(window).alertMessage(resources_Warning, res.d.replace("</noeventselected>", resources_SelectAtLeastOneEvent), resources_Ok);
				GetMainParentWindow(window).alertMessage(resources_Warning, response.responseText, resources_Ok);
			
			}
		});
	}
}
