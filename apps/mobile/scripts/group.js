    $(document).ready(function () {
        getSectionHeight();
    });
    var original_editionHeight;
    var original_creationHeight;
    function getSectionHeight(){
        original_editionHeight = $('.section-edition').height();
        original_creationHeight = $('.section-creation').height();
    }
    function setInputValues(grp_name){
        var role_desc = $('option:selected', grp_name).attr('csDesc');
        var role_name = $('option:selected', grp_name).attr('csName');
        $('#RoleName').val(role_name);
        $('#dKey').val(role_key);
        $('#RoleDesc').val(role_desc);
        $('#Action').val("Update");
        $('#RoleName').attr('readonly', true);
        updateUserList(role_key,role_name);
        $("#buttondelete").show();
        $("#buttoncancel").show();
    }
    function checkValue(){
        var input_is_ok = false;
        var checkString = document.send.RoleName.value;
        if (checkString != "") {
            if ( /[^A-Za-z\d\-\_]/.test(checkString)) {
                alert("${tr.OnlyFollowingCharactersAuthorized_}");
                document.send.RoleName.focus();
            }else{
            	input_is_ok = true;
            }
        }
        return input_is_ok;
    }
    function sendForm(){
    	
        $.ajax( {
            type : 'POST',
            url : "DynCounter?Template=apps/mobile/templates/inc_roleNameByCounter.html&DBName=dPortal&TableName=CSROLE&FieldName=ROLENAME&CounterName=BoardGroup",
            success : function(result) {
                $("#rolename_bycounter").html(result);
                if(checkValue() && $('#RoleName').val() != ""){
                    $.ajax( {
                        type : 'POST',
                        url : $('#send').attr('Action'),
                        data : $('#send').serialize(),
                        success : function(result) {
                            var roleName = $(result).find('NAME').text();
                            var error = $(result).text();
                            if(error.length == 0 ){
                                alert("${tr.SavingFailedCheckValues}");
                            }else{
                                $.ajax( {
                                    type : 'POST',
                                    url : "CoreMng?Category=Role&Action=AffectTable&RoleName="+roleName+"&TableTableName=IBORGAN&QueryPerm=yes",
                                    success : function(result) {
                                        var roleName = $('#RoleName').val();
                                        $.ajax( {
                                            type : 'POST',
                                            url : "CoreMng?Category=Role&Action=AffectApplication&RoleName="+roleName+"&AppName=BOARD",
                                            success : function(result) {
                                                alert("${tr.SuccessfullySaved}");
                                            },
                                            dataType : "xml"
                                        });
                                    },
                                    dataType : "xml"
                                });
                            }
                        },
                        dataType : "xml"
                    });
                }else{
                    alert("${tr.PleaseEnterAllMandatoryFields}");
                }
            },
            dataType : "html"
        });
    }
    function updateUserList(roleID,roleName){
        $.ajax( {
            type : 'POST',
            url : "CoreMng?Category=Role&Action=GetUsers&RoleName=${sd.MOBILE_STANDARDROLE}&Template=apps/mobile/templates/inc_user.html&FieldsName=lastname,firstname",
            success : function(result) {
                $("#destinationFields").html(result);
                $.ajax( {
                    type : 'POST',
                    url : "CoreMng?Category=Role&Action=GetUsers&RoleName="+roleName+"&RoleKey="+roleID+"&Template=apps/mobile/templates/inc_user.html&is_group=yes&FieldsName=lastname,firstname",
                    success : function(result) {
                        $("#sourceFields").html(result);
                        var $sourceFields = $("#sourceFields");
                        var $destinationFields = $("#destinationFields");
                        var $chooser = $("#fieldChooser")
                        .fieldChooser(sourceFields, destinationFields)
                        .on( "listChanged", function(event, selection, list) {
                            $("#responseLoaderContainer").show();
                            var loadingSize = $(selection).size();
                            selection.each(function(index, obj) {
                                var loadingIndex = index+1;
                                var loaderSize = (loadingIndex*400)/loadingSize + "px";
                                if(list.attr("id") == "sourceFields"){
                                    var coreAction = "CoreMng?Category=User&Action=AffectRole"; 
                                }else{
                                    var coreAction = "CoreMng?Category=User&Action=RemoveRole";
                                }
                                var coreURL = coreAction + "&UserCode=" + $(obj).attr("csCode") + "&RoleName=" + $('#RoleName').val();
                                $.ajax({
                                    type : 'POST',
                                    url : coreURL,
                                    success : function(result) {
                                        $("#responseLoaderBar").width(loaderSize);
                                        if(loadingIndex == loadingSize){
                                            $("#responseLoaderBar").width("400");                                            
                                            $("#responseLoaderLabel").html("${tr.SaveSuccessfull}")
                                            setTimeout(function() {
                                                $("#responseLoaderContainer").fadeOut();
                                            }, 2000);
                                        }
                                    },
                                    dataType : "html"
                                });
                            });
                        });
                        var sfH = $("#sourceFields").height();
                        var dfH = $("#destinationFields").height();
                        if(sfH<dfH){
                            $("#sourceFields").height(dfH);
                        }else{
                            $("#destinationFields").height(sfH);
                        }
                    },
                    dataType : "html"
                });
            },
            dataType : "html"
        });
    }
    function closeSection(divSection,spanSection){
        if(divSection == "section-edition"){
            var orgHeight = original_editionHeight;
        }else{
            var orgHeight = original_creationHeight;
        }
        var section = $('.'+divSection);
        var sectionHeight = section.height();
        if(sectionHeight != "28"){
            section.animate({
                  height: "28px"
              }, 400, function() {
                  spenObj = $(spanSection); 
                  spenObj.attr('class','toggle-close');
              });
        }else{
            section.animate({
                  height: "88px"
              }, 400, function() {
                  spenObj = $(spanSection); 
                  spenObj.attr('class','toggle-open');
              });
        }
    }