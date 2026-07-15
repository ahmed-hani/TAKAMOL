    var original_editionHeight = $('.section-edition').height();
    var modification_mode = false;
    function setInputValues(company_infos){
        modification_mode = true;
        var firstCharIndex = company_infos.indexOf(".");
        var lastCharIndex = company_infos.lastIndexOf(".");
        var company_label = company_infos.substring(0 , firstCharIndex);
        var company_id = company_infos.substring(firstCharIndex+1 , lastCharIndex);
        var company_lang = company_infos.substring(lastCharIndex+1 , company_infos.length);
        $('#label').val(company_label);
        $('#companyId').val(company_id);
        $('#countryCode').val(company_lang);
        $('#action').val("modifycompany");
        $("#create-company-label").hide();
        $('#updatelogo-button').show();
        $('#updatelabel-button').show();
        $('.section-creation').show();
        $.ajax( {
            type : 'POST',
            url : "IBUtilities?action=getspecificcompany&Template=apps/mobile/templates/inc_logocompany.html&UseFM=yes&companyId="+$('#companyId').val(),
            success : function(result) {
                $("#actual-logo-container").html(result);
            },
            dataType : "html"
        });
        
    }
    function manageCompany(cAction){
        if(cAction == "updateLogo"){
            $("#createcompany-button").hide();
            $("#updatelabel-button").hide();
            $("#buttondelete").hide();
            $("#cancel-button").hide();
            $.ajax( {
                type : 'POST',
                url : "Doc?Action=Delete&DocURI="+docURI,
                success : function(result) {
                    $.ajax( {
                        type : 'POST',
                        url : "ShowPage?Template=apps/mobile/templates/logoManager/ui/inc_main.html&UseFM=yes&Code="+$('#companyId').val()+"&docURI="+docURI,
                        success : function(result) {
                            $("#actual-logo-container").html(result);
                        },
                        dataType : "html"
                    });
                },
                dataType : "xml"
            });
        }
        if(cAction == "addLogo"){
            $("#createcompany-button").hide();
            $("#updatelabel-button").hide();
            $("#buttondelete").hide();
            $("#cancel-button").hide();
            $.ajax( {
                type : 'POST',
                url : "ShowPage?Template=apps/mobile/templates/logoManager/ui/inc_main.html&UseFM=yes&Code="+$('#companyId').val(),
                success : function(result) {
                    $("#actual-logo-container").html(result);
                },
                dataType : "html"
            });
        }
        if(cAction == "createCompany"){
            $.ajax( {
                type : 'POST',
                url : $('#send').attr('Action'),
                data : $('#send').serialize(),
                success : function(result) {
                    var xmlresult = $(result).text();
                    if(xmlresult.indexOf("Errors") != -1){
                        $('#modal-window-label').html('${tr.ErrorDuringOperation} : '+xmlresult);
                        $('#modal-window-frame').css('display','table');
                    }else{
                        var createdCompanyId = $(result).find("Id").text();
                        $('#modal-window-label').html('${tr.CompanySuccessfullySaved}');
                        $('#modal-window-frame').css('display','table');
                        $('#modal-window-bg').css('display','block');
                    }
                },
                dataType : "xml"
            });
        }
        if(cAction == "updateLabel"){
            $.ajax( {
                type : 'POST',
                url : $('#send').attr('Action'),
                data : $('#send').serialize(),
                success : function(result) {
                    var xmlresult = $(result).text();
                    if(xmlresult.indexOf("Errors") != -1){
                        $('#modal-window-label').html('${tr.ErrorDuringOperation} : '+xmlresult);
                        $('#modal-window-frame').css('display','table');
                    }else{
                        $('#modal-window-label').html('${tr.CompanySuccessfullyUpdated}');
                        $('#modal-window-frame').css('display','table');
                        $('#modal-window-bg').css('display','block');
                    }
                },
                dataType : "xml"
            });
        }
        if(cAction == "deleteCompany"){
            var deleteConfirm = confirm("${tr.DoYouWantToDeleteCompany}");
            if(deleteConfirm == true){
                var gId = $("#companyId").val();
                var gURL = "IBUtilities?action=deletecompany&companyId="+gId;
                $.ajax( {
                    type : 'POST',
                    url : gURL,
                    success : function(result) {
                        alert("${tr.SuccessfullyDeleted}");
                        openCompany_edit();
                    },
                    dataType : "xml"
                });
            }
        }
    }
    function initCompanyform(company_name,company_country){
        $('#label').val(company_name);
        $('#countryCode').val(company_country);
    }
    /* Create Company V1 */
    function showLogoUI(createdCompanyId){
        $.ajax( {
            type : 'POST',
            url : "ShowPage?Template=apps/mobile/templates/logoManager/ui/inc_main.html&UseFM=yes&Code="+createdCompanyId,
            success : function(result) {
                $(".section-creation").hide();
                $("#logo-manager").show();
                $("#logo-manager").html(result);
                if (modification_mode == true) {
                    $("#skipLogoButton").show();
                }else{
                    $("#skipLogoButton").hide();
                }
            },
            dataType : "html"
        });
    }
    function showLogoUI_V2(createdCompanyId){
        $.ajax( {
            type : 'POST',
            url : "ShowPage?Template=apps/mobile/templates/logoManager/ui/inc_main_V2.html&UseFM=yes",
            success : function(result) {
                $(".section-creation").hide();
                $("#logo-manager").show();
                $("#logo-manager").html(result);
                if (modification_mode == true) {
                    $("#skipLogoButton").show();
                }else{
                    $("#skipLogoButton").hide();
                }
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
    var validFilesTypes = ["bmp", "gif", "png", "jpg", "jpeg"];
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
            alert("${tr.BadFileExtension_ImageMandatory}");
        }
        return isValidFile;
    }
