    $.ajax( {
        type : 'POST',
        url : "CoreMng?Category=Role&Action=GetUsers&RoleName=${sd.MOBILE_STANDARDROLE}&Template=apps/mobile/templates/inc_useronerole.html&FieldsName=lastname,firstname",
        success : function(result){
        	$("#userlist").html(result);
        },
        dataType : "html"
    });
    function getCreateOrganList(gCompany){
        var gURL = "IBUtilities?action=getcompanyorgans&companyId="+gCompany+"&Template=apps/mobile/templates/inc_organ.html";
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
        var gURL = "IBUtilities?action=getcompanyorgans&companyId="+gCompany+"&Template=apps/mobile/templates/inc_organ.html&right="+right;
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
        $("#template_label").show();
        $("#mail_msg_convoke").hide();
        $("#mail_msg_notif").hide();
        $("#button-sendMsg").hide();

        var organLabel = $('option:selected', $("select#modifSeance_organ")).attr('csLabel');
        var meetingDate = $("select#modifSeance_seance").val();
        meetingDate = meetingDate.replace(".", " ${tr.at} ");
        

        var AdmConvokeMsg = "${tr.Organ} : " + organLabel + " , ${tr.Meeting} : "+ meetingDate;
        var AdmNotifMsg = "${tr.Organ} : " + organLabel + " , ${tr.Meeting} : "+ meetingDate;
        $("#mail_msg_convoke").val( $("#mail_msg_convoke").val() + AdmConvokeMsg);
        $("#mail_msg_notif").val($("#mail_msg_notif").val() + AdmNotifMsg);


        selectAllUser();

        var gCompanyId = $("select#modifSeance_company").val();
        var gOrganId = $("select#modifSeance_organ").val();
        var gSeanceFullDate = $("select#modifSeance_seance").val();
        $("#section-creation").show();
        if(gSeanceFullDate != ""){
            var gMeetingId = $('option:selected', $("select#modifSeance_seance")).attr('csKey');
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
                    $.ajax( {
                        type : 'POST',
                        url : "IBUtilities?action=getspecificmeeting&Template=apps/mobile/templates/inc_meetingUsers.html&meetingId="+gMeetingId,
                        success : function(result) {
                            if(compareDate(gFormatedDate) == "future"){
                                $('#result').html(result);
                                $('#questionnaire').hide();
                                $('#button-convoke').fadeIn();
                                $('#button-notif').fadeIn(); 
                            }else{
                                $('#result').html(result);
                                $('#button-convoke').hide();
                                $('#button-notif').hide(); 
                                $('#questionnaire').fadeIn();
                            }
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
    function compareDate(meetingDate){
        var period;
        var currentDate = new Date();
        var currentDay = currentDate.getDate();
        var currentMonth = currentDate.getMonth()+1;
        var currentYear = currentDate.getFullYear();

        var firstIdx = meetingDate.indexOf("/");
        var lastIdx = meetingDate.lastIndexOf("/");
        var meetingDay = meetingDate.substring(0,firstIdx);
        var meetingMonth = meetingDate.substring(firstIdx+1,lastIdx);
        var meetingYear = meetingDate.substring(lastIdx+1,lastIdx+5);
        if (meetingDay.length == 1) meetingDay = "0"+meetingDay;
        if (currentDay< 10) currentDay = "0"+currentDay;
        if (meetingMonth.length == 1) meetingMonth = "0"+meetingMonth;
        if (currentMonth< 10) currentMonth = "0"+currentMonth;
        if ( (""+currentYear + currentMonth + currentDay) < (meetingYear + meetingMonth + meetingDay) ){
            period = "future";
            return period;
        }else{
            period = "past";
            return period;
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
        $.ajax( {
            type : 'POST',
            url : $('#send').attr('Action'),
            data : $('#send').serialize(),
            success : function(result) {
                var error = $(result).text();
                if(error.indexOf("Exception") != -1){
                    alert("${tr.SavingFailed} : "+error);
                }else{
                    alert("${tr.SuccessfullySaved}");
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