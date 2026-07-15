    var context= {};

    $( document ).ready(function() {
        var vURL = "IBUtilities?action=listcompanies";
        $.ajax( {
            type : 'POST',
            url : vURL,
            success : function(result){
                context.user_company_id = $(result).find("Company").children("Id").text();
                context.user_company_label = $(result).find("Company").children("Label").text();
                $("#frame_loader").hide();
                $("#frame_container").show();
            },
            dataType : "xml"
        });
    });
    
    function getCompanyId() {
        return context.user_company_id;
        
    }
    function getCompanyLabel() {
        return context.user_company_label;
    }

    $(function () {
        $( document ).tooltip();
        $(document).tooltip({
            content: function () {
                return $(this).prop('title');
            }
        });
    });
    function getNextMeeting(){
    	var mURL = "IBUtilities?action=getnextmeeting";
        $.ajax({
            type : 'POST',
            url : mURL,
            success : function(result) {
                $("#result").html(result);
            },
            dataType : "html"
        });
    }
    function showDoc(docUri){
        var d = new Date();
        var month = d.getMonth()+1;
        var day = d.getDate();
        var output = d.getFullYear() + '/' +
            (month<10 ? '0' : '') + month + '/' +
            (day<10 ? '0' : '') + day;
        var docURL = "Doc?Action=MergeFromURI&DocURI="+docUri+"&StampMessage=${tr.DoNotCopy}&NotPrintable=yes&CreditMessage=${tr.downloadDocBy} ${se.firstname} ${se.lastname} - "+output;
        window.open(docURL, "_blank");
    }
    function closeDoc(){
        $( "#docPreview" ).fadeOut( "slow", function() {});
        $( "#closeDocPreview" ).fadeOut( "slow", function() {});
    }
    function goToMeeting(){
        window.open("IBUtilities?action=getnextmeeting&Template=apps/mobile/templates/webUI/meeting.html&UseFM=yes","_self");
    }
    function goToCalendar(timeline){
        if(!timeline){
            timeline = "agendaWeek";
        }
        window.open("IBUtilities?action=getUserMeetings&Template=apps/mobile/templates/calendar/default.html&UseFM=yes&Timeline="+timeline,"_self");
    }
    function goToOrgans(){
        window.open("IBUtilities?action=getcompanyorgans&Template=apps/mobile/templates/webUI/organs.html&UseFM=yes&companyId="+getCompanyId(),"_self");
    }
    function openmodal(section,opts,obj){
        $("#modal-window-frame").html("");
        if(section == 'mail'){
            var docId = obj.getAttribute('csDocId');
            $("#modal-window-frame").animate({
                top: "10%",
                bottom: "10%"
            }, 400, function() {
                var vURL = "GetRecords?Template=apps/mobile/templates/webUI/templates/inc_sendMailDoc.htm&DBName=dPortal&TableName=IBDOCS&Data="+docId+"&meetingId="+opts;
                $.ajax( {
                    type : 'POST',
                    url : vURL,
                    success : function(result){
                        $("#modal-window-frame").html(result);
                    },
                    dataType : "html"
                });
            });
        }
        if(section == 'message'){
            $("#modal-window-frame").animate({
                top: "10%",
                bottom: "10%"
            }, 400, function() {
                var vURL = "GetRecords?Template=apps/mobile/templates/webUI/templates/inc_sendMessage.htm&DBName=dPortal&TableName=IBDOCS&meetingId="+opts;
                $.ajax( {
                    type : 'POST',
                    url : vURL,
                    success : function(result){
                        $("#modal-window-frame").html(result);
                    },
                    dataType : "html"
                });
            });
        }
        if(section == 'holdingCompanySearch'){
            $("#modal-window-frame").animate({
                top: "25%",
                bottom: "25%"
            }, 400, function() {
                var vURL = "ShowPage?UseFM=yes&Template=apps/mobile/templates/webUI/templates/inc_holdingSearch.html&companyId="+opts;
                $.ajax( {
                    type : 'POST',
                    url : vURL,
                    success : function(result){
                        $("#modal-window-frame").html(result);
                    },
                    dataType : "html"
                });
            });
        }
        if(section == 'holdingOrganSearch'){
            $("#modal-window-frame").animate({
                top: "25%",
                bottom: "25%"
            }, 400, function() {
                var vURL = "ShowPage?UseFM=yes&Template=apps/mobile/templates/webUI/templates/inc_holdingSearch.html&organId="+opts;
                $.ajax( {
                    type : 'POST',
                    url : vURL,
                    success : function(result){
                        $("#modal-window-frame").html(result);
                    },
                    dataType : "html"
                });
            });
        }
        if(section == 'search'){
            $("#modal-window-frame").animate({
                top: "25%",
                bottom: "25%"
            }, 400, function() {
                var vURL = "ShowPage?UseFM=yes&Template=apps/mobile/templates/webUI/templates/inc_meetingSearch.html&meetingId="+opts+"&Context=meeting";
                $.ajax( {
                    type : 'POST',
                    url : vURL,
                    success : function(result){
                        $("#modal-window-frame").html(result);
                    },
                    dataType : "html"
                });
            });
        }
        if(section == 'globalsearch'){
            $("#modal-window-frame").animate({
                top: "25%",
                bottom: "25%"
            }, 400, function() {
                var vURL = "ShowPage?UseFM=yes&Template=apps/mobile/templates/webUI/templates/inc_meetingSearch.html&Context=global";
                $.ajax( {
                    type : 'POST',
                    url : vURL,
                    success : function(result){
                        $("#modal-window-frame").html(result);
                    },
                    dataType : "html"
                });
            });
        }
        if(section == 'emptyResult'){
            $("#modal-window-frame").animate({
                top: "25%",
                bottom: "25%"
            }, 400, function() {
                    var vUrl = "ShowPage?Template=apps/mobile/templates/webUI/templates/inc_emptyResultSet.html&Msg=emptyResult&UseFM=yes";
                    $.ajax( {
                        type : 'POST',
                        url : vUrl,
                        success : function(result){
                            $("#modal-window-frame").html(result);
                        },
                        dataType : "html"
                    });
            });
        }
        if(section == 'noSearchCriteria'){
            $("#modal-window-frame").animate({
                top: "25%",
                bottom: "25%"
            }, 400, function() {
                    var vUrl = "ShowPage?Template=apps/mobile/templates/webUI/templates/inc_emptyResultSet.html&Msg=noSearchCriteria&UseFM=yes&Context="+opts;
                    if(opts == "company"){
                        vUrl += "&companyId="+obj;
                    }else{
                        vUrl += "&organId="+obj;
                    }
                    $.ajax( {
                        type : 'POST',
                        url : vUrl,
                        success : function(result){
                            $("#modal-window-frame").html(result);
                        },
                        dataType : "html"
                    });
            });
        }
        if(section == 'configuration'){
            $("#modal-window-frame").animate({
                top: "15%",
                bottom: "15%"
            }, 400, function() {
                    var vUrl = "ShowPage?Template=apps/mobile/templates/webUI/configuration.html&UseFM=yes";
                    $.ajax( {
                        type : 'POST',
                        url : vUrl,
                        success : function(result){
                            $("#modal-window-frame").html(result);
                        },
                        dataType : "html"
                    });
            });
        }
        if(section == 'userinfos'){
            $("#modal-window-frame").animate({
                top: "30%",
                bottom: "30%"
            }, 400, function() {
                var cUserURL = "CoreMng?Category=User&Action=Get&Template=apps/mobile/templates/webUI/templates/inc_userInfos.html&UserCode="+opts;
                $.ajax( {
                    type : 'POST',
                    url : cUserURL,
                    success : function(result){
                        $("#modal-window-frame").html(result);
                    },
                    dataType : "html"
                });
            });
        }
        $( "#modal-window-bg" ).fadeIn( "fast", function() {
            $("#modal-window-frame").fadeIn();
        });
    }
    function closemodal(){
        $( "#modal-window-frame" ).fadeOut( "fast", function() {
            // Animation complete
            $("#modal-window-bg").fadeOut();
        });
    }
    function loader(state,opts){
        if(state == "show"){
            $("#loader-label").html(opts);
        }else{
            $("#loader-container").fadeOut();
            $("#meeting-main-container").fadeIn();
        }
    }
    var opened_folder = "";
    function expandFolder(folderCount){
        var img_opened = document.getElementById("img_"+opened_folder);
        var img_toOpen = document.getElementById("img_"+folderCount);
        if(opened_folder != folderCount){
            var folder = "folder_"+folderCount;
            if(opened_folder != ""){
                $( "#folder_"+opened_folder).fadeOut( "fast", function() {
                    $("#"+folder).fadeIn();
                    $( img_opened ).removeClass('expand');
                    $( img_opened ).addClass('collapse');
                    $( img_toOpen ).removeClass('collapse');
                    $( img_toOpen ).addClass('expand');
                });
            }else{
                $("#"+folder).fadeIn();
                $( "#img_"+folderCount ).removeClass('collapse');
                $( "#img_"+folderCount ).addClass('expand');
            }
            opened_folder = folderCount;
        }else{
            $( "#folder_"+opened_folder).fadeOut();
            $( img_opened ).removeClass('expand');
            $( img_opened ).addClass('collapse');
            opened_folder = "";
        }
    }
    function showMsgIcon(obj){
        var msgicon = $(obj).find(">:first-child");
        msgicon.stop().fadeIn();
    }
    function hideMsgIcon(obj){
        var msgicon = $(obj).find(">:first-child");
        msgicon.stop().fadeOut();
    }
    function getOrganMeetings(organId){
        var vUrl = "IBUtilities?action=getorganmeetings&Template=apps/mobile/templates/webUI/templates/inc_organMeetings.html&organId="+organId;
        $.ajax( {
            type : 'POST',
            url : vUrl,
            success : function(result){
                $("#meeting_list_"+organId).stop().fadeToggle(500);
                $("#meeting_list_"+organId).html(result);
            },
            dataType : "html"
        });
    }
    function getSpecificMeeting(meetingId){
        window.open("IBUtilities?action=getspecificmeeting&Template=apps/mobile/templates/webUI/meeting.html&UseFM=yes&meetingId="+meetingId,"_self");
    }
    function showUserInfos(obj){
        var cUserCode = $(obj).attr('csUser');
        openmodal('userinfos',cUserCode);
    }
    function getMeeting(tPeriod,mId){
        $( "#frame_container" ).fadeOut( "fast", function() {
            $( "#frame_loader" ).fadeIn();
            var action = "get"+tPeriod;
            var mURL = "IBUtilities?action="+action+"&meetingId="+mId;
            $.ajax( {
                type : 'POST',
                url : mURL,
                success : function(result){
                    var error = $(result).text();
                    var meetingId = $(result).find('Meeting').children('Id').text();
                    if(error.indexOf("Errors") == -1){
                        getSpecificMeeting(meetingId);
                    }
                    $( "#frame_loader" ).fadeOut( "fast", function() {
                        $( "#frame_container" ).fadeIn();
                    });
                },
                dataType : "xml"
            });
        });
    }
    function checkIfMeetingExist(meetingId){
        var lURL = "IBUtilities?action=getlastmeeting&meetingId="+meetingId;
        $.ajax( {
            type : 'POST',
            url : lURL,
            success : function(result){
                    var error = $(result).text();
                    var meetingExist = $(result).find('Meeting').text();
                    if(meetingExist.length == 0){
                        $("#button-get-last-meeting").attr('onclick','');
                        $("#button-get-last-meeting").css('opacity','0.3');
                        $("#button-get-last-meeting").css('cursor','auto');
                        $("#button-get-last-meeting").attr('title','${tr.NoPreviousMeeting}');
                    }
            },
            dataType : "xml"
        });
        var nURL = "IBUtilities?action=getnextmeeting&meetingId="+meetingId;
        $.ajax( {
            type : 'POST',
            url : nURL,
            success : function(result){
                    var error = $(result).text();
                    var meetingExist = $(result).find('Meeting').text();
                    if(meetingExist.length == 0){
                        $("#button-get-next-meeting").attr('onclick','');
                        $("#button-get-next-meeting").css('opacity','0.3');
                        $("#button-get-next-meeting").css('cursor','auto');
                        $("#button-get-next-meeting").attr('title','${tr.NoNextMeeting}');
                    }
            },
            dataType : "xml"
        });
        var tURL = "IBUtilities?action=getnextmeeting";
        $.ajax( {
            type : 'POST',
            url : tURL,
            success : function(result){
                    var userNextMeeting = $(result).find('Meeting').children('Id').text();
                    if(userNextMeeting != meetingId){
                        $("#button-get-imminent-meeting").show();
                    }
            },
            dataType : "xml"
        }); 
    }
