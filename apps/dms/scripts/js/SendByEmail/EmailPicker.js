//$(document).ready(function () {
function afterLoad()
{
	$(".userField").each(function ()
	{
		initializePeoplePicker($(this).attr("id"));
	});
	//$(".userField input").focus();
	//});
}

function initializePeoplePicker(peoplePickerElementId)
{
	var schema = {};
	schema['PrincipalAccountType'] = 'User,DL,SecGroup,SPGroup';
	schema['SearchPrincipalSource'] = 15;
	schema['ResolvePrincipalSource'] = 15;
	schema['AllowMultipleValues'] = true;
	schema['MaximumEntitySuggestions'] = 50;
	schema['Width'] = '100%';
	// Render and initialize the picker. 
	// Pass the ID of the DOM element that contains the picker, an array of initial
	// PickerEntity objects to set the picker value, and a schema that defines
	// picker properties.
	this.SPClientPeoplePicker_InitStandaloneControlWrapper(peoplePickerElementId, null, schema);
}

function getUserId(loginName)
{
	var context = new SP.ClientContext.get_current();
	this.user = context.get_web().ensureUser(loginName);
	context.load(this.user);
	context.executeQueryAsync(Function.createDelegate(null, ensureUserSuccess), Function.createDelegate(null, onFail));
}

function getUserInfo(id)
{
	var peoplePicker = this.SPClientPeoplePicker.SPClientPeoplePickerDict[id + '_TopSpan'];
	//return peoplePicker.GetAllUserKeys(); //usersDisplayText;
	if (peoplePicker.TotalUserCount == 0)
	{
		return "";
	}
	return peoplePicker.GetAllUserInfo()[0].DisplayText;
}

function getusersInfoLoginName(id)
{
	var peoplePicker = this.SPClientPeoplePicker.SPClientPeoplePickerDict[id + '_TopSpan'];
	//return peoplePicker.GetAllUserKeys(); //usersDisplayText;
	if (peoplePicker.TotalUserCount == 0)
	{
		return "";
	}
	return peoplePicker.GetAllUserInfo(); //[0].Key;
}

function UserSelect()
{
	$(".userField").each(function ()
	{
		var id = $(this).attr("id");
		var users = getusersInfoLoginName(id);
		var strUsers = "";
		$.each(users, function (index, value)
		{
			if (value.AutoFillTitleText.split("\n")[0] != "")
			{
				strUsers += value.AutoFillTitleText.split("\n")[0] + ";";
			}
			else
			{
				strUsers += value.Key + ";";
			}
		});
		window.parent.fillSelectedUsers(strUsers, getQuerystring("type", ""));
		window.parent.CloseDialog(0);
	});
}

function Cancel()
{
	window.parent.CloseDialog(0);
}
