var mandatory = [ { control: 'FirstNameInput', type: 'input' }, { control: 'LastNameInput', type: 'input' }
                 , { control: 'LanguageInput', type: 'combo' }
                 , { control: 'PrivacyLevelInput', type: 'combo' }
                 , { control: 'LoginCodeInput', type: 'combo'}];
/*{ control: 'LoginCodeInput', type: 'input' , { control: 'EmailInput', type: 'input' } , { control: 'PositionInput', type: 'input' }}
                 ,*/

$(document).ready(function () { 
    BuildForm();
});

function BuildForm() {
    ShowMask();
    BuildTree();
    LoadForm();

    setTimeout(function () {
        resizeLeftTree();
        $("#inbox").slideDown();
    }, 800);

    HideMask();
    //$('.home_LeftPanel').resizable({
    //    handles: 'e',
    //    start: function (e, ui) {
    //        $("#InvisibleBlock").show();
    //    },
    //    stop: function (e, ui) {
    //        $("#InvisibleBlock").hide();
    //    }
    //});
    //$('.home_LeftPanel').bind('resize', function (e) {
    //    var leftPanelwidth = document.getElementById('home_LeftPanel').clientWidth + 1;
    //    $('.home_RightPanel').css('width', 'calc(100% - ' + leftPanelwidth + 'px)');
    //});
}

function BuildTree() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'getdepartmentuserstree&defaultDepartment=' + document.getElementById("StructureNameHidden").value + '&parentId=' + document.getElementById("StructureGcIdHidden").value+ '&roleId=' + document.getElementById("StructureGcIdHidden").value,
        cache: false
    }).then(function (result) {
        var arrayCollection = [];
        //bea - issue m541 >
        //var struct = { "id": document.getElementById("StructureGcIdHidden").value, "parent": "#", "text": document.getElementById("StructureNameHidden").value };
        var struct = { "id": document.getElementById("StructureGcIdHidden").value, "parent": "#", "text": resources_User };
		//bea - issue m541 <
        arrayCollection.push(struct);
        for (var i = 0; i < result.length; i++) 
        {
            var obj = { "id": result[i].id, "parent": result[i].parent, "text": result[i].text, data: result[i], "icon": "apps/ctsc/images/Resources/UserEntity.svg" };
            arrayCollection.push(obj);
        }

        $('#jstree').jstree({
            plugins:
                ["wholerow"],
            'core':
                {
                    data: eval(arrayCollection),
                    'strings': { 'Loading ...': resources_Loading }
                }
        }).bind("loaded.jstree", function (event, data) {
            $('#jstree').jstree("open_all");
        }).bind("select_node.jstree", function (event, data) {
            if (data.node.parent !== '#') {
                FillForm(data.node.data);
            }
        });

        setTimeout(function () {
            $('#jstree').jstree("open_all");
        }, 500);
    });
}

function LoadForm() {
	$('#DirectoriesTr').hide();
    $('#RetrieveButton').html(resources_Retrieve);
    FillCombos();
    $('#RetrieveButton').click(function () {
        GetUserInfo();
    });
}

function GetUserInfo() { 
    if ($('#UserInput').val() !== '') {
        window.parent.ShowMask();
        $.ajax({
        	url: document.getElementById("ActionsUrlHidden").value + 'getuserinfobyidldap&userCode=' + $('#LoginCodeInput').val() + '&deptId=' + $('#StructureGcIdHidden').val(),
            cache: false
        }).then(function (data) {
        	if(data[0].error=="error") {
        	    Alert(resources_WrongUser);
        	    window.parent.HideMask();
        	    return;
        	    
        	}
        	if (Object.keys(data).length > 0 )
        	{
        	
        		$('#FirstNameInput').val(data[0].description.replace("description: ",""));
//              $('#LastNameInput').val(data[0].LastName);
//              $('#FirstNameArInput').val(data[0].FirstNameAr);
//              $('#LastNameArInput').val(data[0].LastNameAr);
//              $('#EmailInput').val(data[0].mail.replace("mail: ",""));
              $('#PhoneInput').val(data[0].mobile.replace("mobile: ","").replace(/^.{3}/g, '0'));
              $('#FaxInput').val(data[0].Fax);
              $('#IdHidden').val(data[0].CntId);
              $("#PositionInput").val(data[0].ProfessionId);
            if (data[0].ContactPrivacyLevel != null) {
                //bea - issue m402 ->
                //$("#PrivacyLevelInput").select2().val(data[0].ContactPrivacyLevel).trigger("change");
            	$("#PrivacyLevelInput").val(data[0].ContactPrivacyLevel).trigger("change");
                //bea - issue m402 <-
            }
            if (data[0].GroupId != null) {
                $("#GroupInput").select2().val(data[0].GroupId).trigger("change");
            }
            //bea - issue m402 ->
            //$("#LanguageInput").select2().val(data[0].Language).trigger("change");
            $("#LanguageInput").val(data[0].Language).trigger("change");
            //bea - issue m402 <-

              $("#OtherStructureSearchInput").prop('checked', data[0].OtherStructureSearch);
              $("#HijriInput").prop('checked', data[0].ShowHijriCalendar);
              $("#GregorianInput").prop('checked', data[0].ShowGregorianCalendar);
              $("#FaxReceiverInput").prop('checked', data[0].FaxReceiver);
              $("#StructureReceiverInput").prop('checked', data[0].StructureReceiver);
              $("#StructureSenderInput").prop('checked', data[0].StructureSender);
              $("#DesignatedPersonInput").prop('checked', data[0].DesignatedPerson);
        	}
        	else
        	{
        	  window.parent.Alert("User does not exist");
        	}
            
            window.parent.HideMask();
        }).fail(function (xhr) {
            window.parent.HideMask();
        });
    } else {
    	 window.parent.Alert(resource_insertUser);//skl-issue m614
    }
}

function resizeLeftTree() {
    var leftPanelHeight = document.getElementById("home_LeftPanel").clientHeight;
    var calculatedHeight = 0;
    $('.home_LeftPanel .li_accordion .a_accordion').each(function (i, items_list) {
        calculatedHeight += items_list.clientHeight;
    });
    $(".home_LeftPanel .li_accordion .accordion").css("height", "calc(" + leftPanelHeight + "px - (" + calculatedHeight + "px))");
}

function RefreshTree() {
    $.ajax({
    	url: document.getElementById("ActionsUrlHidden").value + 'getdepartmentuserstree&defaultDepartment=' + document.getElementById("StructureNameHidden").value + '&parentId=' + document.getElementById("StructureGcIdHidden").value,
        cache: false
    }).then(function (result) {
        var arrayCollection = [];
        var struct = { "id": document.getElementById("StructureGcIdHidden").value, "parent": "#", "text": document.getElementById("StructureNameHidden").value };
        arrayCollection.push(struct);
        for (var i = 0; i < result.length; i++) 
        {

        	var obj = { "id": result[i].id, "parent": result[i].parent, "text": result[i].text, data: result[i], "icon": "apps/ctsc/images/Resources/UserEntity.svg" };
            arrayCollection.push(obj);
        }
        $('#jstree').jstree(true).settings.core.data = arrayCollection;
        $('#jstree').jstree("deselect_all");
        $('#jstree').jstree("refresh");
        Reset();
    });
}

function FillCombos() {
    var isArabic = $('#LanguageHidden').val() == 'AR';
    //bea - issue m402 ->
    $('#LanguageInput').append("<option value='EN' selected='" + !isArabic + "'>" + resources_English + "</option>");
    $('#LanguageInput').append("<option value='AR' selected='" + isArabic + "'>" + resources_Arabic + "</option>");
    /*
    $('#LanguageInput').select2({
        data: [{
            id: 'EN', text: resources_English, selected: !isArabic
        }, {
            id: 'AR', text: resources_Arabic, selected: isArabic
        }]
    });
    */
	//bea - issue m402 <-
 /*   $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'ProfessionsList',
        cache: false
    }).then(function (data) {
        var positions = [];
        positions.push({ id: '0', text: " ", selected: true });
        for (var i = 0; i < data.length ; i++) {
            var text = data[i].Text;
            if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                text = data[i].TextAr;
            }
            positions.push({ id: data[i].Value, text: text });
        };
        $('#PositionInput').select2({
            data: positions
        });
    });*/
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'PrivacyList',
        cache: false
    }).then(function (data) {
        var privacies = [];
        privacies.push({ id: '0', text: " ", selected: true });
        for (var iPrivacy = 0; iPrivacy < data.length; iPrivacy++) {
            var privacy = data[iPrivacy].Text;
            if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                privacy = data[iPrivacy].TextAr;
            }
            privacies.push({ id: data[iPrivacy].Value, text: privacy });
            
            //bea - issue m402 ->
			$('#PrivacyLevelInput').append($('<option>', {
				value: data[iPrivacy].Value,
				text: privacy
			}))
			//bea - issue m402 <-
        };
        //bea - issue m402 ->
		/*
        $('#PrivacyLevelInput').select2({
            data: privacies
        });
        */
		//bea - issue m402 <-
    });
    fillBranchList();
   /* $.ajax({
        url: document.getElementById("EversuiteUrlHidden").value + 'ListOfGroups?token=' + $('#TokenHidden').val() + '&role=134',
        cache: false
    }).then(function (data) {
        var groups = [];
        groups.push({ id: '0', text: " ", selected: true });
        for (var i = 0; i < data.length; i++) {
            groups.push({ id: data[i].Key, text: data[i].Value });
        };
        $('#GroupInput').select2({
            data: groups
        });
    });*/

    /*$.ajax({
        url: document.getElementById("EversuiteUrlHidden").value + 'ListOfDirectories?token=' + $('#TokenHidden').val(),
        cache: false
    }).then(function (data) {
        var directories = [];
        for (var i = 0; i < data.length; i++) {
            directories.push({ id: data[i].Key, text: data[i].Value });
        };
        $('#DirectoriesInput').select2({
            data: directories
        });
        $('#DirectoriesInput').change(function () {
            ShowHideControls(this.value);
        }).trigger('change');
    });*/
}

function FillForm(data) {
    $('#LoginCodeInput').attr('readonly', true);
    $('#DirectoriesTr').hide();
    $('#DomainTr').hide();
    $('#NameTr').hide();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'getuserinfobyid&userId=' + data.id + '&deptId=' + data.parent,
        cache: false
    }).then(function (data) {
       // $("#DirectoriesInput").select2().val(data.Token.Directory);
       // if (data.Token.Directory !== 2) {
            $('#PasswordTr').hide();
       // } else {
       //     $('#PasswordTr').show();
       // }
        $('#LoginCodeInput').val(data[0].UserCode);


        $('#FirstNameInput').val(data[0].FirstName);
        $('#LastNameInput').val(data[0].LastName);  
        $('#EmailInput').val(data[0].Email);
        $('#PhoneInput').val(data[0].Phone);
        $('#FaxInput').val(data[0].Fax);
        $('#IdHidden').val(data[0].CntId);
        $("#PositionInput").val(data[0].ProfessionId);
        //bea - issue m402 ->
        /*
        if (data[0].ContactPrivacyLevel != null) {
            $("#PrivacyLevelInput").select2().val(data[0].ContactPrivacyLevel).trigger("change");
        }
        if (data[0].GroupId != null) {
            $("#GroupInput").select2().val(data[0].GroupId).trigger("change");
        }
        $("#LanguageInput").select2().val(data[0].Language).trigger("change");
        */
        if (data[0].ContactPrivacyLevel != null) {
            $("#PrivacyLevelInput").val(data[0].ContactPrivacyLevel).trigger("change");
        }
        if (data[0].GroupId != null) {
            $("#GroupInput").val(data[0].GroupId).trigger("change");
        }
        $("#LanguageInput").val(data[0].Language).trigger("change");
        //bea - issue m402 <-
        // mfd - issue m642 
        $("#InboxInput").val(data[0].InboxType).trigger("change");
        $("#OtherStructureSearchInput").prop('checked', data[0].OtherStructureSearch);
        $("#HijriInput").prop('checked', data[0].ShowHijriCalendar);
        $("#GregorianInput").prop('checked', data[0].ShowGregorianCalendar);
        $("#FaxReceiverInput").prop('checked', data[0].FaxReceiver);
        $("#StructureReceiverInput").prop('checked', data[0].StructureReceiver);
        $("#StructureSenderInput").prop('checked', data[0].StructureSender);
        $("#DesignatedPersonInput").prop('checked', data[0].DesignatedPerson);
    });
}

function ValidForm() {
    for (var i = 0; i < mandatory.length; i++) {
        //if ((mandatory[i].type === 'combo' && $('#' + mandatory[i].control).find(":selected").val() === '') || (mandatory[i].type !== 'combo' && $('#' + mandatory[i].control).val() === '')) {
        //    GetHomeParentWindow(window).Alert(resources_FillMandatoryFields);
        //    return false;
        //}
    	//bea - issue m402 
        //if ((mandatory[i].type === 'combo' && $('#' + mandatory[i].control).select2().val() == '0') || (mandatory[i].type !== 'combo' && $('#' + mandatory[i].control).val() === '')) {
    	if ((mandatory[i].type === 'combo' && $('#' + mandatory[i].control).val() == '0') || (mandatory[i].type !== 'combo' && $('#' + mandatory[i].control).val() === '')) {
            window.parent.Alert(resources_FillMandatoryFields);
            return false;
        }
    }
    return true;
}

function ValidCloseWindow() {
	for (var i = 0; i < mandatory.length; i++) {
		if (mandatory[i].control != 'LanguageInput' && mandatory[i].control != 'PrivacyLevelInput') {
	    	if ($('#' + mandatory[i].control).val() != '') {
	            return true;
	        }
		}
    }
    return false;
}

function ShowHideControls(value) {
    if (value === '2') {
        $('#DomainTr').hide();
        $('#PasswordTr').show();
    } else {
        $('#DomainTr').show();
        $('#PasswordTr').hide();
    }
}

function Add() {
    Reset();
    var browserInfo = getBrowserInfo();
    //if (browserInfo.indexOf('IE') > -1) {
    //$(".StructureUsersForm #div_Form table tr td .scombobox").css('width', 'calc(100% - 15px)');
    //}
}

function Reset() {
    $('#form1')[0].reset();
  //$('#DirectoriesTr').show();
    $('#NameTr').show();
    //hereee
    //$("#DirectoriesInput").select2().val('2');
    $('#IdHidden').val('');
    $('#LoginCodeInput').attr('readonly', false);
    $('#DomainTr').show();
    $('#PasswordTr').show();
}

function CloseWindow() {
	if (ValidCloseWindow()) {
		window.parent.ShowConfirmation( 	'',"${tr.SureToCloseWindow}", 
				function () {
					 window.top.CloseDialog();
					 parent.$(".ui-state-default").css('visibility','visible');
				},
				function () {
					return false;
				}
	        );
	} else {
		window.top.CloseDialog();
		parent.$(".ui-state-default").css('visibility','visible');
	}
}


function Save() {
    if (ValidForm()) {
       /* if ($('#DirectoriesInput').select2().val() === '2' && ($('#PasswordInput').val() === '' || $('#ConfirmPasswordInput').val() === '') && $('#IdHidden').val() === '') {
            GetHomeParentWindow(window).Alert(resources_FillMandatoryFields);
        } else if ($('#DirectoriesInput').select2().val() === '2' && $('#PasswordInput').val() !== '' && $('#ConfirmPasswordInput').val() !== '' && $('#PasswordInput').val() !== $('#ConfirmPasswordInput').val()) {
            GetHomeParentWindow(window).Alert(resources_ValidatePassword);
        }
        else {*/
            var url = document.getElementById("ActionsUrlHidden").value + 'createorupdateuser';
            var userInfo = {};
            userInfo.FirstName = $('#FirstNameInput').val();
            userInfo.LastName = $('#LastNameInput').val();
            userInfo.FirstNameAr = $('#FirstNameInput').val();
            userInfo.LastNameAr = $('#LastNameInput').val();

          
            //token.StructureSTCId = $('#StructureStcIdHidden').val();
            //token.Directory = $('#DirectoriesInput').select2().val();
            userInfo.UserCode = $('#LoginCodeInput').val();
            //token.ProjectId = CTSProject;
            //token.Role = ContributorRole;
            userInfo.Email = $('#LoginCodeInput').val()+'@momra.gov.sa';//$('#EmailInput').val();
            //bea - issue m427: removing the if statement
            //if ($('#PhoneInput').val() !== '') {
            	userInfo.Phone = $('#PhoneInput').val();
            //}
            //bea - issue m427: removing the if statement
            //if ($('#FaxInput').val() !== '') {
            	userInfo.Fax = $('#FaxInput').val();
            //}

            userInfo.ProfessionId = $('#PositionInput').val();
            //bea - issue m402 ->
            /*
            userInfo.ContactPrivacyLevel = $('#PrivacyLevelInput').select2().val();
           	//token.GroupId = $('#GroupInput').select2().val();
            userInfo.Language = $('#LanguageInput').select2().val();
			*/
            userInfo.ContactPrivacyLevel = $('#PrivacyLevelInput').val();
            userInfo.Language = $('#LanguageInput').val();
            //bea - issue m402 <-
            // mfd - issue m642 
            userInfo.InboxType = $('#InboxInput').val();
            userInfo.OtherStructureSearch = $("#OtherStructureSearchInput").is(':checked');
            userInfo.ShowHijriCalendar = $("#HijriInput").is(':checked');
            userInfo.ShowGregorianCalendar = $("#GregorianInput").is(':checked');
           //token.FaxReceiver = $("#FaxReceiverInput").is(':checked');
            userInfo.StructureReceiver = $("#StructureReceiverInput").is(':checked');
            userInfo.StructureSender = $("#StructureSenderInput").is(':checked');
            userInfo.DesignatedPerson = $("#DesignatedPersonInput").is(':checked');
            userInfo.Password = $('#PasswordInput').val();
            userInfo.CntId = $('#IdHidden').val();
            // mfd - issue m636 >
            //userInfo.deptId = $('#StructureGcIdHidden').val();
            var roleId = GetQueryString("RoleId"); 
            if(roleId=="" || roleId==undefined){
                userInfo.deptId = $('#StructureGcIdHidden').val();
            }else{
                userInfo.deptId = roleId;
            }
            // mfd - issue m636 <

            userInfo.branchId = $('#BranchInput').val();
            
            var postedData = JSON.stringify({
            	user:'{"user":['+JSON.stringify(userInfo)+']}'
            });
            CallWebMethod(url, postedData, function (result) {
                RefreshTree();
                window.parent.Alert(resources_SuccessfullySaved);
            }, function (x) {
                window.parent.Alert(resources_AnErrorOccured);
            });
        }
    }


function DeleteUser() {
    var selectedId = $("#jstree").jstree("get_selected");
    if (selectedId.length > 0) {
        var selectedNode = $('#jstree').jstree(true).get_node(selectedId[0]);
        if (selectedNode.parent != "#") {
            window.parent.ShowConfirmation(resources_Delete, resources_DeleteConfirmation + selectedNode.text + '" ', function () {
                $.ajax({
                    url: document.getElementById("ActionsUrlHidden").value + 'deleteuser&userId=' + selectedId[0] + '&deptId=' + $('#StructureGcIdHidden').val(),
                    error: function (fail) {
                        window.parent.Alert(resources_FailToDeleteUser);
                    }
                }).then(function () {
                    RefreshTree();
                    window.parent.Alert(resources_SuccessfullyDeleted);
                });
            });
        }
    }
}

function fillBranchList(){
	$.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'getBranchesList',
        cache: false
    }).then(function (data) {
        for (var i = 0; i < data.length; i++) {
        	var option = $('<option>', {
				value: data[i].BRANCH_ID,
				text: data[i].BRANCH_NAME
			});
        	if(data[i].BRANCH_ID=="${se.branch_id}"){
        		option.attr("selected","");
        	}
			$('#BranchInput').append(option);
        };
    });
}