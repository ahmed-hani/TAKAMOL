    var original_editionHeight;
    $(document).ready(function () {
        $.ajax( {
            type : 'POST',
            url : "ShowPage?Template=apps/mobile/templates/inc_userCreate.html&UseFM=yes",
            success : function(result) {
                $(".section-creation").html(result);
                original_editionHeight = $('.section-edition').height();
            },
            dataType : "html"
        });
    });
    function setInputValues(usr_name){
        active_usercode = usr_name;
        $.ajax( {
            type : 'POST',
            url : "CoreMng?Category=User&Template=apps/mobile/templates/inc_userEdit.html&Action=Get&UserCode="+$('#UserCode').val(),
            success : function(result){
                $(".section-creation").html(result);
                $.ajax( {
                    type : 'POST',
                    url : "CoreMng?Category=User&Action=Get&UserCode="+active_usercode,
                    success : function(result) {
                        var active_userKey = $(result).find('DKEY').text();
                        var active_usercode = $(result).find('USERCODE').text();
                        var active_firstname = $(result).find('FIRSTNAME').text();
                        var active_lastname = $(result).find('LASTNAME').text();
                        var active_language = $(result).find('LANGUAGE').text();
                        var active_phonenbr = $(result).find('PHONENBR').text();
                        var active_mobile = $(result).find('MOBILE').text();
                        var active_biography = $(result).find('INFOS').text();
                        var active_mail = $(result).find('EMAIL').text();
                        var active_firstmenu = $(result).find('FIRSTMENU').text();
                        var active_userdisabled = $(result).find('USRSTATUS').text();
                        $('#UserDKey').val(active_userKey);
                        $('#UserLastName').val(active_lastname);
                        $('#UserFirstName').val(active_firstname);
                        $('#UserCode').val(active_usercode);
                        $('#UserEMail').val(active_mail);
                        $('#UserPhoneNbr').val(active_phonenbr);
                        $('#UserMobile').val(active_mobile);
                        $('#UserBiography').text(active_biography);
                        $('#UserFirstMenu').val(active_firstmenu);
                        if(active_language.length != 0){
                            $('#UserLanguage').val(active_language);
                        }else{
                            $('#UserLanguage').val('FR');
                        }
                        if(active_userdisabled.length != 0){
                            $('#unbuttonblock').show();
                            $('#userdisabled').show();
                        }else{
                            $('#buttonblock').show();
                        }
                        var docURI;
                        $.ajax( {
                            type : 'POST',
                            url : "Doc?Action=SearchFromRecord&DBName=dPortal&TableName=CSUSER&Code="+active_userKey,
                            success : function(result) {
                                docURI = $(result).find("URI").text();
                                if(docURI != ""){
                                    var imgSrc = "AisManager?Action=ViewThumbnail&Location="+docURI+"&Page=0";
                                }else{
                                    var imgSrc = "apps/mobile/images/noavatar.png";
                                }
                                $("#user_avatar").attr('src',imgSrc)
                            },
                            dataType : "xml"
                        });
                    },
                    dataType : "xml"
                });
            },
            dataType : "html"
        });
    }
    function deleteUser(){
        var msgConfirm = confirm("${tr.DoYouWantToDeleteThisUser}");
        var userId = $('option:selected', $("#userSelectList")).attr('userId');
        if(msgConfirm){
            $.ajax( {
                type : 'POST',
                url : "IBUtilities?action=deleteuser&userId="+userId,
                success : function(result){
                    $('#modal-window-label').html('${tr.UserDeleted}');
                    $( "#modal-window-bg" ).fadeIn( "fast", function() {
                        $("#modal-window-frame").fadeIn();
                    });
                    openUser();
                },
                dataType : "html"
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
    function openModalAttachAvatar(){
        var userDKey = $("#UserDKey").val();
        $.ajax( {
            type : 'POST',
            url : "ShowPage?UseFM=yes&Template=apps/mobile/templates/inc_userAvatar.html&DBName=dPortal&TableName=CSUSER&DBTable=CSUSER&userDKey="+userDKey,
            success : function(result) {
                $('#modal-window-frame').html(result);
                $( "#modal-window-bg" ).fadeIn( "fast", function() {
                    $("#modal-window-frame").fadeIn();
                });
            },
            dataType : "html"
        });
    }
    function checkValue(){
        var usercode_is_ok = false;
        var usermail_is_ok = false;
        var userfirstname_is_ok = false;
        var userlastname_is_ok = false;
        var userMobNumber_is_ok = false;
        /* UserCode checking */
        var checkString = document.editUser.UserCode.value;
        if (checkString != "") {
            if ( /[^A-Za-z\d\-\_]/.test(checkString)) {
                alert("${tr.OnlyFollowingCharactersAuthorized_}");
                document.editUser.UserCode.focus();
            }else{
                usercode_is_ok = true;
                /* FirstName checking */
                var firstname_input = $('#UserFirstName').val();
                if (firstname_input == ""){
                    alert("${tr.PleaseFillUserFirstName}");
                    document.editUser.UserFirstName.focus();
                }else{
                    userfirstname_is_ok = true;
                    /* Lastname checking */
                    var lastname_input = $('#UserLastName').val();
                    if (lastname_input == ""){
                        alert("${tr.PleaseFillUserLastName}");
                        document.editUser.UserLastName.focus();
                    }else{
                        userlastname_is_ok = true;
                        /* Mail checking */
                        var usermail_input = $('#UserEMail').val();
                        if (usermail_input != ""){
                            var re = /^([\w-]+(?:\.[\w-]+)*)@((?:[\w-]+\.)*\w[\w-]{0,66})\.([a-z]{2,6}(?:\.[a-z]{2})?)$/i;
                            usermail_is_ok = re.test(usermail_input);
                            if(usermail_is_ok) {
                                /* Mobile checking */
                                var mobNum = $('#UserMobile').val();
                                var mobReg = /^((\+|00)(33|32)\s?)[1-9](\s?\d{2}){4}$/;
                                userMobNumber_is_ok = mobReg.test(mobNum);
                                if(userMobNumber_is_ok){
                                    if(mobNum.indexOf(' ') != -1){
                                        var value = $("#UserMobile").val();
                                        value = value.replace(/\s/g, '');
                                        $("#UserMobile").val(value);
                                    }
                                    if(mobNum.indexOf('00') == '0'){
                                        return true;
                                    }else if(mobNum.indexOf('+') == '0'){
                                        var value = $("#UserMobile").val();
                                        value = value.replace("+", "00");
                                        $("#UserMobile").val(value);
                                        return true;
                                    }else{
                                        alert("${tr.InvalidMobileFormat}");
                                        document.editUser.UserMobile.focus();
                                        return false;
                                    }
                                }else{
                                    alert("${tr.InvalidMobileFormat}");
                                    document.editUser.UserMobile.focus();
                                    return false;
                                }
                            }else{
                                alert("${tr.InvalidMailFormat}");
                                document.editUser.UserEMail.focus();
                                return false;
                            }
                        }else{
                            alert("${tr.PleaseFillUserMail}");
                            document.editUser.UserEMail.focus();
                        }
                    }
                }
            }
        }else{
            alert("${tr.PleaseFillUserCode}");
            document.editUser.UserCode.focus();
        }
    }
    function openmodal(){
        $("#modal-window-label").html("${tr.SuccessfullySaved}");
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
