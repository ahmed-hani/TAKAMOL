var organId;
var companyId;
var seanceId;
var active_folder;
    <if companyId != "">
        getOrganList(${companyId});
    </if>
    

    
    function getOrganList(gCompany, right){
    	$("#initDisplay").fadeIn();
        $("#organId").fadeOut();
        $("#seanceId").fadeOut();
        if(gCompany){
            var gURL = "IBUtilities?action=getcompanyorgans&companyId="+gCompany+"&Template=apps/mobile/templates/inc_organ.html&organId=${organId}&right="+ right;
            $.ajax( {
                type : 'POST',
                url : gURL,
                success : function(result) {
                    $("#organId").html(result);
                    var optionSize = $('#organId option').size();
                    if(optionSize == 2 && $("#organId option:last").val() != ""){
                        $("#organId").val($("#organId option:last").val());
                        getSeanceList($("#organId").val());
                    }
                    <if seanceId != "">
                        getSeanceList($("#organId").val());
                    </if>
                    $("#organId").fadeIn();
                },
            dataType : "html"
            });
        }
    }
    function getSeanceList(gOrgan){
        $("#seanceId").fadeOut();
        $("#folderlist").html("");
        var gURL = "IBUtilities?action=getorganmeetings&organId="+gOrgan+"&Template=apps/mobile/templates/inc_meeting.html&seanceId=${seanceId}";
        if(gOrgan){
            $.ajax( {
                type : 'POST',
                url : gURL,
                success : function(result) {
                    $("#seanceId").html(result);
                    $("#seanceId").fadeIn();
                    if("${seanceId}" != ""){
                        getFolder($("#seanceId"));
                    }
                },
                dataType : "html"
            });
        }
    }
    function createFolder(){
        var gMeetingId = $('option:selected', $("#seanceId")).attr('csKey');
        var gURL = "IBUtilities?action=getmeetingfolders&meetingId="+gMeetingId+"&Template=apps/mobile/templates/inc_newFolderRank.html&bGetBytes=false";
        $.ajax( {
            type : 'POST',
            url : gURL,
            success : function(result) {
                $("#console").html(result);
                var newFolderRank = $("#newFolderRank").html();
                var gFolderName = $("#addInput").val();
                var gMeetingId = $('option:selected', $("#seanceId")).attr('csKey');
                var gURL = "IBUtilities?action=createfolder&label="+gFolderName+"&meetingId="+gMeetingId+"&rank="+newFolderRank+"&status=Visible&Template=apps/mobile/templates/inc_meetingFolder.html";
                $.ajax( {
                    type : 'POST',
                    url : gURL,
                    success : function(result) {
                        $.ajax( {
                            type : 'POST',
                            url : 'IBUtilities?action=getmeetingfolders&meetingId='+gMeetingId+'&Template=apps/mobile/templates/inc_meetingFolder.html&bGetBytes=false&PastMeeting=false',
                            success : function(result) {
                                $("#folderlist").html(result);
                                $("#folderlist").fadeIn();
                            },
                            dataType : "html"
                        });
                    },
                    dataType : "html"
                });
            },
            dataType : "html"
        });
    }
    function showFolderDoc(obj, pastMeeting){
        $('#metaDescUpdate').hide();
        env_pastMeeting = pastMeeting;
        var gFoldLabel = obj.getAttribute('csLabel');
        var gFoldId = obj.getAttribute('csId');
    	active_folder = gFoldId;
        var gTime = $("#seanceId").val();
        var idx1 = gTime.indexOf(".");
        var idx2 = gTime.indexOf(":");
        var gHour = gTime.substring(idx1+1,idx2);
        var gMin = gTime.substring(idx2+1,gTime.length);
        var gDesc = "<b>${tr.Point} : </b>"+gFoldLabel+"<br/><b>${tr.Meeting} : </b>"+$("#seanceId").val();
        $("#folderDesc").html(gDesc);
        $.ajax( {
            type : 'POST',
            url : "IBUtilities?action=getfolderdocs&Template=apps/mobile/templates/inc_folderDocs.html&folderId="+gFoldId+"&PastMeeting="+pastMeeting,
            success : function(result) {
                $("#sourceFields").html(result);
                var $sourceFields = $("#sourceFields");
                var $chooser = $("#fieldChooser").fieldChooser(sourceFields);
                $('#chooseseance').fadeOut();
                $('#doclist').fadeIn();
                if(pastMeeting == 'true'){
                    $("#edit-doc-header").hide();
                    $("#formattach").hide();
                    $("#button-folder-rank").hide();
                }else{
                    $("#edit-doc-header").show();
                    $("#formattach").show();
                    $("#button-folder-rank").show();
                }
            },
            dataType : "html"
        });
    }
    var env_pastMeeting;
    function getFolder(obj){
        env_pastMeeting = false;
        var meeting_date = $('option:selected', obj).attr('csDate');
        var meeting_split = meeting_date.split('/');         
        var meeting_day = meeting_split[0];
        var meeting_month = meeting_split[1];
        var meeting_year = meeting_split[2];

        var toDay_date = new Date();
        var toDay_month = toDay_date.getMonth()+1;
        var toDay_day = toDay_date.getDate();
        var toDay_year = toDay_date.getFullYear();
        if(toDay_month<10){ toDay_month = "0"+ toDay_month}
        if(toDay_day<10){ toDay_day = "0"+ toDay_day}
        
        if(meeting_year < toDay_year){
            env_pastMeeting = true;
        }else if (meeting_year == toDay_year && meeting_month < toDay_month){
            env_pastMeeting = true;
        }else if (meeting_year == toDay_year && meeting_month == toDay_month && meeting_day < toDay_day){
            env_pastMeeting = true;
        }
        var gMeetingId = $('option:selected', obj).attr('csKey');
        if(gMeetingId){
            var gURL = "IBUtilities?action=getmeetingfolders&meetingId="+gMeetingId+"&Template=apps/mobile/templates/inc_meetingFolder.html&bGetBytes=false&PastMeeting="+env_pastMeeting;
            $.ajax( {
                type : 'POST',
                url : gURL,
               success : function(result) {
                    $("#folderlist").html(result);
                    $("#folderlist").fadeIn();
                },
                dataType : "html"
            });
        }else{
            $("#folderlist").html("");
        }
    }
    function modifFolder(folderId, folderObj){
        var folderLabel = document.getElementById("folderLabel_"+folderId).value;
        var folderRank = document.getElementById("folderRank_"+folderId).value;
        var folderMeeting = folderObj.getAttribute('csMeeting');
        var bURL = "IBUtilities?action=modifyfolder&folderId="+folderId+"&rank="+folderRank+"&label="+folderLabel+"&meetingId="+folderMeeting+"&status=Visible";
        $.ajax( {
            type : 'POST',
            url : bURL,
            success : function(result) {
                $.ajax( {
                    type : 'POST',
                    url : "IBUtilities?action=getmeetingfolders&meetingId="+folderMeeting+"&Template=apps/mobile/templates/inc_meetingFolder.html&bGetBytes=false",
                    success : function(result) {
                        $("#folderlist").html(result);
                        $("#folderlist").fadeIn();
                    },
                    dataType : "html"
                });
            },
            dataType : "html"
        });
    }
    
    function ShowUpdateDocument(docId){
        $('#metaDescUpdate').fadeOut();
        $('#formattach').fadeIn();
        currentDocId = docId;
        var gURL = "Doc?Action=SearchFromRecord&DBName=${sd.MOBILE_DBNAME}&TableName=IBDOCS&Code="+docId;
        $.ajax( {
            type : 'POST',
            url : gURL,
            success : function(result) {
                var dDesc = $(result).find('Description').text();
                var dURI = $(result).find('URI').text();
                $('#metadata_DESCRIPTION_update').val(dDesc);
                $('#DocURI_update').val(dURI);
            },
            dataType : "xml"
        });
    }
    function createRecordAndAttach(docId){
        var newFileAdded = document.getElementById("Browse").value;
        var form_doc_desc = document.forms.posteur.description.value;
        var version_check = document.getElementById("is_final").checked;
        var docVersion;
        if(version_check == false){
            docVersion = "WORKING";
        }else{
            docVersion = "FINAL";
        }
        document.forms.posteur.status.value = docVersion;
        if(docVersion == "FINAL") {
            var confirmAction = confirm("${tr.ConversionToFinalVersion}");
        }else{
            var confirmAction = true;
        }
        if(docVersion == "WORKING" || confirmAction == true){
            $("#savebutton").hide();
            $("#waitingUpload").show();
            if(newFileAdded != ""){
                if( form_doc_desc == "" || form_doc_desc == "${tr.Description}"){
                    alert("${tr.PleaseEnterADescription}");
                }else{
                    var restURL = "rest/board/folders/"+active_folder+"/docs";
                    if(docId){
                        restURL += "/"+docId;
                    }
                    $("#posteur").attr('action',restURL);
                    document.forms.posteur.submit();
                }
            }else{
                var docDescription = $("#description").val();
                var docRank = $("#docContainer_"+docId).attr("csRank");
                var restURL = "rest/board/folders/"+active_folder+"/docs";
                if(docId){
                    restURL += "/"+docId;
                }
                var docData = "{\"description\": \" "+docDescription+"\",\"status\": \""+docVersion+"\",\"rank\": "+docRank+",\"parentId\": "+active_folder+"}";
                var settings = {
                 "url": restURL,
                 "method": "PUT",
                 "headers": {
                   "content-type": "application/json"
                   },
                 "processData": false,
                 "data": docData
                };
                $.ajax( settings ).complete( function(result) {
                    reloadDocList();
                });
            }
        }
    }
    function reloadDocList(){
        $.ajax( {
            type : 'POST',
            url : "IBUtilities?action=getfolderdocs&Template=apps/mobile/templates/inc_folderDocs.html&folderId="+active_folder+"&PastMeeting=false",
            success : function(result) {
                $("#sourceFields").html(result);
                $('#doclist').fadeIn();
                var $sourceFields = $("#sourceFields");
                var $chooser = $("#fieldChooser").fieldChooser(sourceFields);
                $("#waitingUpload").hide();
                $("#savebutton").show();
                document.getElementById("posteur").reset();
            },
            dataType : "html"
        });
    }
    function setDocsRank(){
        var doclist = document.getElementsByClassName("fc-field");
        for( var i=0 ; i<doclist.length ; i++){
        	var gURL = "IBUtilities?action=setdocrank&recordKey="+doclist[i].id+"&rank="+ i+1;
            $.ajax( {
                type : 'POST',
                url : gURL,
                success : function(result) {
                    $.ajax( {
                        type : 'POST',
                        url : "IBUtilities?action=getfolderdocs&Template=apps/mobile/templates/inc_folderDocs.html&folderId="+active_folder,
                        success : function(result) {
                            $("#sourceFields").html(result);
                            $('#chooseseance').fadeOut();
                            $('#doclist').fadeIn();
                            var $sourceFields = $("#sourceFields");
                            var $chooser = $("#fieldChooser").fieldChooser(sourceFields);
                        },
                        dataType : "html"
                    });
                },
                dataType : "html"
            });
        }
        alert("${tr.SuccessfullySaved}");
    }
    function manageLoader(lSet){
        if(lSet == "show"){
            $( "#loader_bg" ).fadeIn( "fast", function() {
                $( "#loader_img" ).fadeIn( "fast", function() {});
            });
        }else{
            $( "#loader_bg" ).fadeOut( "fast", function() {
                $( "#loader_img" ).fadeOut( "fast", function() {});
            });
        }
    }
    function showDoc(docUri){
        var d = new Date();
        var month = d.getMonth()+1;
        var day = d.getDate();
        var output = (day<10 ? '0' : '') + day + '/' +
            (month<10 ? '0' : '') + month + '/' +
            d.getFullYear();
        var docURL = "Doc?Action=MergeFromURI&DocURI="+docUri+"&StampMessage=${tr.DoNotCopy}&NotPrintable=yes&CreditMessage=${se.firstname} ${se.lastname} - "+output+"&URIEncoding=UTF-8&TemplateError=apps/mobile/templates/errorMsg.html";
        window.open(docURL, "_blank");
    }
    function closeDoc(){
        $( "#docPreview" ).fadeOut( "slow", function() {});
        $( "#closeDocPreview" ).fadeOut( "slow", function() {});
    }
    var currentDocId;
    function enableEdition(docId){
        $('#labelDoc_updateFile').html('${tr.updateDocument_optional}');
        $('#labelDoc_updateDescription').show();
        $('#posteur').fadeIn();
        currentDocId = docId;

        var docDesc = $("#docContainer_"+docId).attr('csDescription');
        var docUri = $("#docContainer_"+docId).attr('csUri');

        document.getElementById('description').value = docDesc; 
        $('#docId').val(docId);
        $("#savebutton").attr("onclick","createRecordAndAttach("+docId+")");
    }
    function editDescription(){
        var doc_desc = document.forms.posteur.description.value;
        if( doc_desc == "" || doc_desc == "${tr.DocumentDescription}"){
            alert("${tr.PleaseEnterADescription}");
        }else{
        $.ajax( {
            type : 'POST',
            url : 'SetDescription',
            data : $('#setdescription').serialize(),
            success : function(result) {
                $.ajax( {
                    type : 'POST',
                    url : "IBUtilities?action=getfolderdocs&Template=apps/mobile/templates/inc_folderDocs.html&folderId="+active_folder+"&PastMeeting="+env_pastMeeting,
                    success : function(result) {
                        $("#sourceFields").html(result);
                        $('#chooseseance').fadeOut();
                        $('#doclist').fadeIn();
                        
                        $('#formattach').fadeIn();
                        $('#metaDescUpdate').fadeOut();
                        
                        
                        var $sourceFields = $("#sourceFields");
                        var $chooser = $("#fieldChooser").fieldChooser(sourceFields);
                    },
                    dataType : "html"
                });
            },
            dataType : "html"
        });
    }
    }
    function goToMeeting(){
        var gMeetingId = $('option:selected', $("#seanceId")).attr('csKey');
        var gURL = "IBUtilities?action=getmeetingfolders&meetingId="+gMeetingId+"&Template=apps/mobile/templates/inc_meetingFolder.html&bGetBytes=false&PastMeeting="+env_pastMeeting;
        $.ajax( {
            type : 'POST',
            url : gURL,
            success : function(result) {
                $("#folderlist").html(result);
                $("#doclist").fadeOut();
                $("#folderlist").fadeIn();
                $("#chooseseance").fadeIn();
            },
            dataType : "html"
        });
    }
    function deleteFolder(folderId){
        var confirmMsg = confirm("${tr.DoYouWantToDeleteFolder}");
        if(confirmMsg == true){
            var gURL = "IBUtilities?action=deletemeetingfolder&folderId="+folderId;
            $.ajax( {
                type : 'POST',
                url : gURL,
                success : function(result) {
                    var gMeetingId = $('option:selected', $("#seanceId")).attr('csKey');
                    var gURL = "IBUtilities?action=getmeetingfolders&meetingId="+gMeetingId+"&Template=apps/mobile/templates/inc_meetingFolder.html&bGetBytes=false&PastMeeting=false";
                    $.ajax( {
                        type : 'POST',
                        url : gURL,
                        success : function(result) {
                            $("#folderlist").html(result);
                            $("#folderlist").fadeIn();
                        },
                        dataType : "html"
                    });
                },
                dataType : "xml"
            });
        }
    }
    function deleteDoc(docId){
        var confirmMsg = confirm("${tr.DoYouWantToDeleteDocument}");
        if(confirmMsg == true){

            var restDelURL = "rest/board/folders/"+active_folder+"/docs/"+docId;

            $.ajax( {
                type : 'DELETE',
                url : restDelURL,
                success : function(result) {
                    reloadDocList();
                }
            });

/* V1 */
/*
            var gURL = "IBUtilities?action=deletedocs&recordKeys="+docId+"&context=folder";
            $.ajax( {
                type : 'POST',
                url : gURL,
                success : function(result) {
                    $.ajax( {
                        type : 'POST',
                        url : "IBUtilities?action=getfolderdocs&Template=apps/mobile/templates/inc_folderDocs.html&folderId="+active_folder+"&PastMeeting="+env_pastMeeting,
                        success : function(result) {
                            $("#sourceFields").html(result);
                            $('#chooseseance').fadeOut();
                            $('#doclist').fadeIn();
                            $('#metaDescUpdate').hide();
                            $('#formattach').show();
                            var $sourceFields = $("#sourceFields");
                            var $chooser = $("#fieldChooser").fieldChooser(sourceFields);
                        },
                        dataType : "html"
                    });
                },
                dataType : "html"
            });
*/
        }
    }
    function uploadDocument(){
        var inputfile = document.getElementById("Browse");
        if( CheckExtension(inputfile) == true){
            createRecordAndAttach();
        }
    }
    var validFilesTypes = ["doc","docx","ppt","pptx","xls","xlx","pdf", "odt", "ods", "odp"];
    //var validFilesTypes = ["pdf"];
    function CheckExtension(file) {
        var filePath = file.value;
        var ext = filePath.substring(filePath.lastIndexOf('.') + 1).toLowerCase();
        var isValidFile = false;
        for (var i = 0; i < validFilesTypes.length; i++) {
            if (ext == validFilesTypes[i]) {
                isValidFile = true;
                break;
            }
        }
        if (!isValidFile) {
            file.value = null;
            alert("${tr.BadFileExtension}");
        }
        return isValidFile;
    }

    function orderFolders(){
        var folderList = $('#liste li div');
        var folderRank = 0;
        $('#liste li div').each(function(){
            var folderId = $(this).attr('id');
            if(folderId && folderId.indexOf('_') == -1){
                var folderLabel = $(this).attr('csLabel');
                    var meetingId = $('option:selected', $("#seanceId")).attr('csKey');
                    folderRank = folderRank+1;
                    var gURL = "IBUtilities?action=modifyfolder&folderId="+folderId+"&rank="+folderRank+"&label="+folderLabel+"&meetingId="+meetingId+"&status=Visible";
                    $.ajax( {
                        type : 'POST',
                        url : gURL,
                        success : function(result) {
                        openmodal('folderRank');
                        },
                        dataType : "html"
                    });
                }
        });
            }
    
    function openmodal(section){
        if(section == 'folderRank'){
            $("#modal-window-folder-frame").html("${tr.SuccessfullySaved}");
            $("#modal-window-folder-frame").animate({
                bottom: "0px"
            }, 350, function() {
                $("#modal-window-folder-frame").animate({
                    bottom: "-40px"
                }, 2000, function() {
                    $("#modal-window-folder-frame").stop(true);
                });
            });
        }
    }
    
    function editFolderLabel(cmd,folder,obj){
        var folderRead = document.getElementById(folder+"_label_read");
        var folderEdit = document.getElementById(folder+"_label_edit");
        if(cmd == 'edit'){
            folderRead.style.display = "none";
            folderEdit.style.display = "block";
        }else if(cmd == 'read'){
            folderRead.style.display = "block";
            folderEdit.style.display = "none";
        }else if(cmd == 'save'){
            var folderId = folder;
            var folderRank = obj.getAttribute("csRank");
            var meetingId = obj.getAttribute("csMeeting");
            var folderLabel = document.getElementById("folderLabel_"+folder).value;
            var gURL = "IBUtilities?action=modifyfolder&folderId="+folderId+"&rank="+folderRank+"&label="+folderLabel+"&meetingId="+meetingId+"&status=Visible";
            $.ajax( {
                type : 'POST',
                url : gURL,
                success : function(result) {
                    var gURL = "IBUtilities?action=getmeetingfolders&meetingId="+meetingId+"&Template=apps/mobile/templates/inc_meetingFolder.html&bGetBytes=false&PastMeeting="+env_pastMeeting;
                    $.ajax( {
                        type : 'POST',
                        url : gURL,
                       success : function(result) {
                            $("#folderlist").html(result);
                            $("#folderlist").fadeIn();
                        },
                        dataType : "html"
                    });
                },
                dataType : "html"
            });
        }
    }
    
    function clearFocus(obj){
        if(obj.value == "${tr.AddPoint}"){
           obj.value = ""; 
        }
    }
