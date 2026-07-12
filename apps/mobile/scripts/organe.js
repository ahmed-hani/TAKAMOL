    var original_editionHeight = $('.section-edition').height();
    $.ajax( {
        type : 'POST',
        url : "IBUtilities?action=listcompanies&Template=apps/mobile/templates/inc_company.html&bGetAll=true",
        success : function(result) {
            $("#companyId").html(result);
        },
        dataType : "html"
    });
    $.ajax( {
        type : 'POST',
        url : "CoreMng?Category=Role&Action=GetUsers&RoleName=${sd.MOBILE_STANDARDROLE}&Template=apps/mobile/templates/inc_useronerole.html&FieldsName=lastname,firstname",
        success : function(result){
            $("#userlist").html(result);
        },
        dataType : "html"
    });
    function setInputValues(org_name){
        if(org_name.value){
            var gOption = org_name.options[org_name.selectedIndex];  
            var gOrganFR = gOption.getAttribute("csLabelFR");
            var gOrganEN = gOption.getAttribute("csLabelEN");
            var gOrganStreet1 = gOption.getAttribute("csStreet1");
            var gOrganStreet2 = gOption.getAttribute("csStreet2");
            var gOrganZipCode = gOption.getAttribute("csZipCode");
            var gOrganCity = gOption.getAttribute("csCity");
            var gOrganCountry = gOption.getAttribute("csCountry");
            var gorganId = $("select#select_organList").val();
            var gCompany = gOption.getAttribute("csCompany");

            var docURI;
            $.ajax( {
                type : 'POST',
                url : "Doc?Action=SearchFromRecord&DBName=dPortal&TableName=IBORGAN&Code="+gorganId,
                success : function(result) {
                    docURI = $(result).find("URI").text();
                    if(docURI != ""){
                        var imgSrc = "AisManager?Action=ViewThumbnail&Location="+docURI+"&Page=0";
                    }else{
                        var imgSrc = "apps/mobile/images/nopreview.png";
                    }
                    $("#organ_logo").attr('src',imgSrc)
                },
                dataType : "xml"
            });
            $("#street1").val(gOrganStreet1);
            $("#street2").val(gOrganStreet2);
            $("#zipCode").val(gOrganZipCode);
            $("#city").val(gOrganCity);
            $("#country").val(gOrganCountry);
            $("#labelFR").val(gOrganFR);
            $("#labelEN").val(gOrganEN);
            $("select#companyId").val(gCompany);
            $("#organId").val(gorganId);
            $('#action').val("modifyorgan");
            $('#initDisplay').show();
            $('#create-organ-label').hide();
            $('.section-creation').show();
            $.ajax( {
                type : 'POST',
                url : "IBUtilities?action=getorganusers&organId="+gorganId+"&Template=apps/mobile/templates/inc_organusers.html",
                success : function(result) {
                    $("#result").html(result);
                    $('div.organRoleContainer').each(function () {
                        var user_affected = $(this).attr('id');
                        $('#userlist').find('input[type=checkbox]').each(function () {
                            var user_existing = $(this).attr('csuserid');
                            if(user_affected == user_existing){
                                $(this).attr('checked',true);
                            }
                        });
                    });
                },
                dataType : "html"
            });
        }else{
            openOrgan_create();
        }
    }
    function getOrganList(companyId, right){
        $.ajax({
            type : 'POST',
            url : 'IBUtilities?action=getcompanyorgans&companyId='+companyId+'&Template=apps/mobile/templates/inc_organ.html&right=' + right,
            success : function(result) {
                $("#select_organList").html(result);
                $("#select_organList").show();
            },
            dataType : "html"
        });
    }
    function isNumber(v) {
        return v.trim().length > 0 && v.trim().match(/^[0-9]*(\.[0-9]+)?$/);
    }
    function checkValues(){
        if($("#labelFR").val() != "" && $("#labelEN").val() != "" ){
            if($("#street1").val() != ""){
                var zipCode = $("#zipCode").val();
                if( zipCode != "" && isNumber(zipCode) != null ){
                    if($("#city").val() != ""){
                        if($("#country").val() != ""){
                            var userlist = document.getElementById("userlist").getElementsByTagName("input");
                            var userlist_is_ok = false;
                            for(var i = 0 ; i < userlist.length ; i++){
                                if(userlist[i].checked == true){
                                    userlist_is_ok = true;
                                }
                            }
                            if(userlist_is_ok == true){
                                return true;
                            }else{
                                alert("${tr.PleaseSelectAtLeastOneUser}");
                            }
                        }else{
                            alert("${tr.PleaseEnterAllMandatoryFields}");
                            $("#country").focus();
                        }
                    }else{
                        alert("${tr.PleaseEnterAllMandatoryFields}");
                        $("#city").focus();
                    }
                }else{
                    alert("${tr.InvalidZipCode}");
                    $("#zipCode").focus();
                }
            }else{
                alert("${tr.PleaseEnterAllMandatoryFields}");
                $("#street1").focus();
            }
        }else{
            alert("${tr.PleaseFillOrganLabel}");
        }
    }
    function sendForm(){
        if($("#multi_label").is(":visible") == false){ 
            var adminLang = "${se.language}";
            if(adminLang == "FR"){
                $("#labelEN").val($("#labelFR").val());
            }else{
                $("#labelFR").val($("#labelEN").val());
            }
        }
        if(checkValues()){
            var user_count = 0*1;
            var user_list = "";
            $('input[type=checkbox]').each(function () {
                if (this.checked) {
                    if(user_count > 0){
                    	user_list += "/";
                    }
                    if($(this).attr('csUserId')){
                    	user_count = user_count+1;
                    	user_list += $(this).attr('csUserId');
                    }
                }
             });
            $("#users").val(user_list);
            $.ajax( {
                type : 'POST',
                url : $('#send').attr('Action'),
                data : $('#send').serialize(),
                success : function(result) {
                    var error = $(result).text();
                    if(error.indexOf("Errors") != -1){
                        $('#modal-window-label').html('${tr.ErrorDuringOperation} : '+xmlresult);
                        $( "#modal-window-bg" ).fadeIn( "fast", function() {
                            $("#modal-window-frame").fadeIn();
                        });
                    }else{
                        $('#modal-window-label').html('${tr.OrganSuccessfullySaved}');
                        $( "#modal-window-bg" ).fadeIn( "fast", function() {
                            $("#modal-window-frame").fadeIn();
                        });
                        openOrgan_edit();
                    }
                },
                dataType : "xml"
            });
        }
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
    function selectAllUser(chkbx){
        var inputList = document.getElementById("userlist").getElementsByTagName("input");
        for( var i=0 ; i<inputList.length ; i++){
           if(inputList[i].parentNode.style.display == "block" || inputList[i].parentNode.style.display == ""){
                if( chkbx.checked == true ){
                   inputList[i].checked = true;
                }else{
                    inputList[i].checked = false;
                }
            }
        }
    }
    function deleteOrgan(){
        var gId = $("#organId").val();
        var gURL = "IBUtilities?action=deleteorgan&organId="+gId;
        $.ajax( {
            type : 'POST',
            url : gURL,
            success : function(result) {
                $('#modal-window-label').html('${tr.OrganSuccessfullyDeleted}');
                $( "#modal-window-bg" ).fadeIn( "fast", function() {
                    $("#modal-window-frame").fadeIn();
                });
                openOrgan_edit();
            },
            dataType : "xml"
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
    function manageMultiLang(check){
        if(check.checked == true){
            $("#multi_label").fadeIn();
            $("#multi_value").fadeIn();
        }else{
            $("#multi_label").fadeOut();
            $("#multi_value").fadeOut();
        }
    }
    function openModalAttachLogo(){
        var gId = $("#organId").val();
        $.ajax( {
            type : 'POST',
            url : "ShowPage?UseFM=yes&Template=apps/mobile/templates/inc_organlogo.html&DBName=dPortal&TableName=IBORGAN&DBTable=IBORGAN&UniqueKeyValue="+gId,
            success : function(result) {
                $('#modal-organ-frame').html(result);
                $('#modal-organ-frame').css('display','table');
            },
            dataType : "html"
        });
    }
    function attachLogoToOrgan(){
        $('#modal-organ-frame').html("<img src='images/loader2.gif'");
        $.ajax( {
            type : 'POST',
            url : $('#posteur').attr('Action'),
            data : $('#posteur').serialize(),
            success : function(result) {
                $('#modal-organ-frame').html(result);
                $('#modal-organ-frame').fadeOut( "slow", function() {
                    // Animation complete.
                });
            },
            dataType : "html"
        });
    }
