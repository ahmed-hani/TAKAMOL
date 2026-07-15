    var original_editionHeight = $('.section-edition').height();
    $('#datetimepicker_mask').datetimepicker({
        defaultHours: 14,
        defaultMinutes: 00,
        mask:'39/19/9999 29:59'
    });
    var logic = function( currentDateTime ){
        if( currentDateTime.getDay()==6 ){
            this.setOptions({
                minTime:'11:00'
            });
        }else
            this.setOptions({
            minTime:'8:00'
            });
    };
    var dateToDisable = new Date();
    	dateToDisable.setDate(dateToDisable.getDate() + 2);
    jQuery('#datetimepicker_mask').datetimepicker({
        defaultHours: 14,
        defaultMinutes: 00,
        format:'d/m/Y H:i',
        <assign userlang = "${se.language}">
        lang:'${userlang?lower_case}'
    });

    $.ajax( {
        type : 'POST',
        url : "CoreMng?Category=Role&Action=GetUsers&RoleName=${sd.MOBILE_STANDARDROLE}&Template=apps/mobile/templates/inc_useronerole.html&FieldsName=lastname,firstname",
        success : function(result){
        	$("#userlist").html(result);
        },
        dataType : "html"
    });
    function getCreateOrganList(gCompany, right) {
        var gURL = "IBUtilities?action=getcompanyorgans&companyId="+gCompany+"&Template=apps/mobile/templates/inc_organ.html&right=" + right;
        $.ajax( {
            type : 'POST',
            url : gURL,
            success : function(result) {
                $("#organId").html(result);
                var optionSize = $('#organId option').size();
                if(optionSize == 2){
                    $("#organId").val($("#organId option:last").val());
                }
                $("#organId").show();
                var organId = $("#organId").val();
                if(organId != null && organId != ""){
                    getOrganUsers(organId);
                }else{
                    selectAllUser();
                }
            },
            dataType : "html"
        });
    }
    function getOrganUsers(organId){
        if(organId != ""){
            $.ajax( {
                type : 'POST',
                url : "IBUtilities?action=getorganusers&Template=apps/mobile/templates/inc_organusers.html&organId="+organId,
                success : function(result) {
                	selectAllUser();
                    $("#result").html(result);
                    $('div.organRoleContainer').each(function () {
                        var user_affected = $(this).attr('id');
                        $('#userlist').find('input[type=checkbox]').each(function () {
                            var user_existing = $(this).attr('csuserid');
                            if(user_affected == user_existing){
                                $(this).prop('checked',true);
                            }
                        });
                    });
                },
                dataType : "html"
            });
        }else{
            selectAllUser();
        }
    }
    function getModifOrganList(gCompany, right){
        var gURL = "IBUtilities?action=getcompanyorgans&companyId="+gCompany+"&Template=apps/mobile/templates/inc_organ.html&right=" + right;
        $.ajax( {
            type : 'POST',
            url : gURL,
            success : function(result) {
                $("#modifSeance_organ").html(result);
                var organOptionSize = $('#modifSeance_organ option').size();
                $("#modifSeance_organ").show();
                if(organOptionSize == 2){
                    $("#modifSeance_organ").val($("#modifSeance_organ option:last").val());
                    getModifSeanceList($("#modifSeance_organ").val());
                    
                }
            },
            dataType : "html"
        });
    }
    function getModifSeanceList(gOrgan){
        var gURL = "IBUtilities?action=getorganmeetings&organId="+gOrgan+"&Template=apps/mobile/templates/inc_meeting.html";
        $.ajax( {
            type : 'POST',
            url : gURL,
            success : function(result) {
                $("#modifSeance_seance").html(result);
                $("#modifSeance_seance").show();
            },
            dataType : "html"
        });
    }
    function setInputValues(){
        selectAllUser();
        var gCompanyId = $("select#modifSeance_company").val();
        var gOrganId = $("select#modifSeance_organ").val();
        var gSeanceFullDate = $("select#modifSeance_seance").val();
        $("#section-creation").show();
        if(gSeanceFullDate != ""){
            var gMeetingId = $('option:selected', $("select#modifSeance_seance")).attr('csKey');
            var gMeetingVisibility = $('option:selected', $("select#modifSeance_seance")).attr('csVisibility');
            var idx = gSeanceFullDate.indexOf("/");
            var idx1 = gSeanceFullDate.indexOf("/",parseInt(idx+1));
            var idx2 = gSeanceFullDate.indexOf(".");
            var idx3 = gSeanceFullDate.indexOf(":");
            var gSeanceDay = gSeanceFullDate.substring(0 , idx);
            var gSeanceMonth = gSeanceFullDate.substring(idx+1 , idx1);
            var gSeanceYear = gSeanceFullDate.substring(idx1+1 , idx1+5);
            var gSeanceHour = gSeanceFullDate.substring(idx2+1 , idx3);
            var gSeanceMinute = gSeanceFullDate.substring(idx3+1 , gSeanceFullDate.length);
            var gFormatedDate = gSeanceDay+"/"+gSeanceMonth+"/"+gSeanceYear+" "+gSeanceHour+":"+gSeanceMinute;
            if(gSeanceHour.length == 1){
                gSeanceHour = "0"+gSeanceHour;
            }
            if(gSeanceMonth.length == 1){
                gSeanceMonth = "0"+gSeanceMonth;
            }
            if(gSeanceDay.length == 1){
                gSeanceDay = "0"+gSeanceDay;
            }
            $('#action').val("modifymeeting");
            $('#initDisplay').show();
            $('#meetingId').val(gMeetingId);
            $('#datetimepicker_mask').val(gFormatedDate);
            $('#visibility').val(gMeetingVisibility);
            if(gMeetingVisibility == '1'){
                $('#visibility_chkbx').prop('checked',true);
            }else{
                $('#visibility_chkbx').prop('checked',false);
            }
            $(".section-creation").show();
            var gURL = "IBUtilities?action=getcompanyorgans&companyId="+gCompanyId+"&Template=apps/mobile/templates/inc_organ.html";
            $.ajax( {
                type : 'POST',
                url : gURL,
                success : function(result) {
                    $("#modifSeance_organ").html(result);
                    $("select#companyId").val(gCompanyId);
                    $("select#modifSeance_organ").val(gOrganId);
                    $("select#modifSeance_organ").show();
                    $("#buttonprovide").show();
                    $.ajax( {
                        type : 'POST',
                        url : "IBUtilities?action=getspecificmeeting&Template=apps/mobile/templates/inc_meetingUsers.html&meetingId="+gMeetingId,
                        success : function(result) {
                            $('#result').html(result);
                        },
                        dataType : "html"
                    });
                },
                dataType : "html"
            });
        }else{
            openSeance_edit();
        }
    }
    function getUsers(rolename){
        var containerDiv = rolename+"_user";
        if($("#"+containerDiv).is(':visible')){
            $("#"+containerDiv).find('[type=checkbox]').each( function(){
                $(this).attr("checked", false);
            });
            $("#"+containerDiv).hide();
        }else{
            $.ajax( {
                type : 'POST',
                url : "CoreMng?Category=Role&Action=GetUsers&Template=apps/mobile/templates/inc_useronerole.html&FieldsName=lastname,firstname&RoleName="+rolename,
                success : function(result) {
                    $("#"+containerDiv).html(result);
                    $("#"+containerDiv).show();
                },
                dataType : "html"
            });
        }
    }
    function setMeetingUsers(){
        var user_list = "";
        var user_count = 0;
        $('#userlist').find('[type=checkbox]').each( function(){
            if($(this).is(':checked') && $(this).attr("csUserId")){
                var user_toFind = "/"+$(this).attr("csUserId")+"/";
                if(user_list.indexOf(user_toFind) == -1){
                    if(user_count != 0){
                        user_list = user_list+"/";
                    }
                    user_list += $(this).attr('csUserId');
                    user_count += 1;
                }
            }
        });
        $('#usersToAdd').val(user_list);
    }
    function sendForm(mMode){
        var gSeanceFullDate = $('#datetimepicker_mask').val();
        var chkVisibility = $('#visibility_chkbx').is(':checked'); 
        var gVisibility= $('#visibility');
        var idx = gSeanceFullDate.indexOf("/");
        var idx1 = gSeanceFullDate.indexOf("/",parseInt(idx+1));
        var idx2 = gSeanceFullDate.indexOf(" ");
        var idx3 = gSeanceFullDate.indexOf(":");
        var gSeanceDay = gSeanceFullDate.substring(0 , idx);
        var gSeanceMonth = gSeanceFullDate.substring(idx+1 , idx1);
        var gSeanceYear = gSeanceFullDate.substring(idx1+1 , idx1+5);
        var gSeanceHour = gSeanceFullDate.substring(idx2+1 , idx3);
        var gSeanceMinute = gSeanceFullDate.substring(idx3+1 , gSeanceFullDate.length);
        var gFormatedDate = gSeanceYear+"-"+gSeanceMonth+"-"+gSeanceDay+" "+gSeanceHour+":"+gSeanceMinute;
        if(chkVisibility == true){
            gVisibility.val('1');
        }else{
            gVisibility.val('0');
        }
        if(gSeanceHour.length == 1){
            gSeanceHour = "0"+gSeanceHour;
        }
        if(gSeanceMonth.length == 1){
            gSeanceMonth = "0"+gSeanceMonth;
        }
        if(gSeanceDay.length == 1){
            gSeanceDay = "0"+gSeanceDay;
        }
        var gOrgan = $("select#modifSeance_organ").val();
        document.forms.send.date.value = gFormatedDate;
        setMeetingUsers();
        if($("#organId").val() == ""){
            $("#modal-window-label").html("${tr.PleaseEnterAValidOrgan}");
            $( "#modal-window-bg" ).fadeIn( "fast", function() {
                $("#modal-window-frame").fadeIn();
            });
        }else if($("#datetimepicker_mask").val() == "__/__/____ __:__"){
            $("#modal-window-label").html("${tr.PleaseFillAValidDate}");
            $( "#modal-window-bg" ).fadeIn( "fast", function() {
                $("#modal-window-frame").fadeIn();
            });
        }else{
            $.ajax( {
                type : 'POST',
                url : $('#send').attr('Action'),
                data : $('#send').serialize(),
                success : function(result) {
                    var error = $(result).text();
                    if(error.indexOf("Exception") != -1){
                        alert("${tr.SavingFailed} : "+error);
                    }else{
                        openmodal('SeanceEdit');
                        jQuery('#datetimepicker_mask').datetimepicker('hide');
                        if(mMode == 'create'){
                            openSeance_create();
                        }else{
                            openSeance_edit();
                        }
                    }
                },
                dataType : "html"
            });
        }
    }
    function closemodal(){
        $( "#modal-window-frame" ).fadeOut( "fast", function() {
            // Animation complete
            $("#modal-window-bg").fadeOut();
        });
    }
    function filterByRole(rSelect){
        if(rSelect.value == "showAll"){
            var inputList = document.getElementById("userlist").getElementsByTagName("input");
            for( var i=0 ; i<inputList.length ; i++){
                inputList[i].parentNode.style.display = "block";
            }
        }else{
            var role_name = rSelect.value;
            $.ajax( {
                type : 'POST',
                url : "CoreMng?Category=Role&Action=GetUsers&Template=apps/mobile/templates/inc_filterUsersByRole.html&FieldsName=lastname,firstname&RoleName="+role_name,
                data : $('#send').serialize(),
                success : function(result) {
                	$('#result').html(result);
                },
                dataType : "html"
            });
    	}
    }
    function selectAllUser(obj){
        var inputList = document.getElementById("userlist").getElementsByTagName("input");
        if(obj){
            var chkbx = obj;
            for( var i=0 ; i<inputList.length ; i++){
                if(inputList[i].parentNode.style.display == "block" || inputList[i].parentNode.style.display == ""){
                    if( chkbx.checked == true ){
                       inputList[i].checked = true;
                    }else{
                        inputList[i].checked = false;
                    }
                }
            }
        }else{
            var chkbx = document.getElementById("checkAll");
            for( var i=0 ; i<inputList.length ; i++){
                inputList[i].checked = false;
            }
        }
    }
    function deleteMeeting(){
        var deleteConfirm = confirm("${tr.DoYouWantToDeleteMeeting}");
        if(deleteConfirm == true){
        	var gMeetingId = $('option:selected', $("select#modifSeance_seance")).attr('csKey');
            var gURL = "IBUtilities?action=deletemeeting&meetingId="+gMeetingId;
            $.ajax( {
                type : 'POST',
                url : gURL,
                success : function(result) {
                    alert("${tr.SuccessfullyDeleted}");
                    openSeance_edit();
                },
                dataType : "xml"
            });
        }
    }
    function closeSection(divSection,spanSection){
        if(divSection == "section-edition"){
            var orgHeight = original_editionHeight;
        }else{
            var orgHeight = original_creationHeight;
        }
        var section = $('.'+divSection);
        var sectionHeight = section.height();
        if(sectionHeight != "30"){
            section.animate({
                  height: "30px"
              }, 400, function() {
                  spenObj = $(spanSection); 
                  spenObj.attr('class','toggle-close');
              });
        }else{
            section.animate({
                  height: orgHeight+"px"
              }, 400, function() {
                  spenObj = $(spanSection); 
                  spenObj.attr('class','toggle-open');
              });
        }
    }
    function ProvideMeeting(){
        var gCompanyId = $('option:selected', $("select#modifSeance_company")).val();
        var gOrganId = $('option:selected', $("select#modifSeance_organ")).val();
        var gMeetingId = $('option:selected', $("select#modifSeance_seance")).attr('csKey');
        openDossier(gCompanyId, gOrganId, gMeetingId);
    }
    function openmodal(section){
        $("#modal-window-label").html("${tr.SuccessfullySaved}");
        $( "#modal-window-bg" ).fadeIn( "fast", function() {
            $("#modal-window-frame").fadeIn();
        });
    }