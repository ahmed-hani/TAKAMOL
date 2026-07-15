    $(function () {
        $( document ).tooltip(); 
    });
    
    
    
    function openConfiguration(mURL) {
        $("#main-menu-cfg-button").css("background-color","#f1f1f1");
        $("#main-menu-cfg-img").attr("src","apps/mobile/images/menu-config-active.png");
        if(mURL == null){
            var mURL = "IBUtilities?action=getrights&Template=apps/mobile/templates/configuration.html";
        }
        openSection(mURL,'configMain');
    }
    
    function openCompany() {
        $("#main-menu-cfg-button").css("background-color","#f1f1f1");
        $("#main-menu-cfg-img").attr("src","apps/mobile/images/menu-config-active.png");
        var mURL = "IBUtilities?action=listcompanies&Template=apps/mobile/templates/company.html&bGetAll=true";
        openConfigSection(mURL);
    }
    function openOrgan_edit() {
        $("#main-menu-cfg-button").css("background-color","#f1f1f1");
        $("#main-menu-cfg-img").attr("src","apps/mobile/images/menu-config-active.png");
        var mURL = "IBUtilities?action=listcompanies&Template=apps/mobile/templates/organe_edit.html&bGetAll=true";
        openConfigSection(mURL);
    }
    function openOrgan_create() {
        $("#main-menu-cfg-button").css("background-color","#f1f1f1");
        $("#main-menu-cfg-img").attr("src","apps/mobile/images/menu-config-active.png");
        var mURL = "IBUtilities?action=listcompanies&Template=apps/mobile/templates/organe_create.html&bGetAll=true";
        openConfigSection(mURL);
    }
    function openSeance_edit() {
        $("#main-menu-cfg-button").css("background-color","transparent");
        $("#main-menu-cfg-img").attr("src","apps/mobile/images/menu-config.png");
        var mURL = "IBUtilities?action=listcompanies&Template=apps/mobile/templates/seance_edit.html&bGetAll=true";
        openSection(mURL);
    }
    function openSeance_create() {
        $("#main-menu-cfg-button").css("background-color","transparent");
        $("#main-menu-cfg-img").attr("src","apps/mobile/images/menu-config.png");
        var mURL = "IBUtilities?action=listcompanies&Template=apps/mobile/templates/seance_create.html&bGetAll=true";
        openSection(mURL);
    }
    function openDossier(companyId,organId,seanceId){
        $("#main-menu-cfg-button").css("background-color","transparent");
        $("#main-menu-cfg-img").attr("src","apps/mobile/images/menu-config.png");
        var mURL = "IBUtilities?action=listcompanies&Template=apps/mobile/templates/dossier.html&bGetAll=true";
            if(companyId) mURL += "&companyId="+companyId;
            if(organId) mURL += "&organId="+organId;
            if(seanceId) mURL += "&seanceId="+seanceId;
        openSection(mURL);
    }
    function openFond(){
        $("#main-menu-cfg-button").css("background-color","transparent");
        $("#main-menu-cfg-img").attr("src","apps/mobile/images/menu-config.png");
        var mURL = "IBUtilities?action=listcompanies&Template=apps/mobile/templates/fond.html&bGetAll=true&ActiveValue=${ActiveValue}";
        openSection(mURL);
    }
    function openCompanyFond(){
        $("#main-menu-cfg-button").css("background-color","transparent");
        $("#main-menu-cfg-img").attr("src","apps/mobile/images/menu-config.png");
        var mURL = "IBUtilities?action=listcompanies&Template=apps/mobile/templates/fondCompany.html&bGetAll=true&ActiveValue=${ActiveValue}";
        openSection(mURL);
    }
    function openUser(){
        $("#main-menu-cfg-button").css("background-color","#f1f1f1");
        $("#main-menu-cfg-img").attr("src","apps/mobile/images/menu-config-active.png");
        var mURL = "CoreMng?Category=Role&Action=GetUsers&RoleName=${sd.MOBILE_STANDARDROLE}&Template=apps/mobile/templates/user.html&FieldsName=lastname,firstname";
        openConfigSection(mURL);
    }
    function openUser_edit(){
        $("#main-menu-cfg-button").css("background-color","#f1f1f1");
        $("#main-menu-cfg-img").attr("src","apps/mobile/images/menu-config-active.png");
        $(".cfgmn-menu-container").css("width","310px");
        var mURL = "CoreMng?Category=Role&Action=GetUsers&RoleName=${sd.MOBILE_STANDARDROLE}&Template=apps/mobile/templates/user.html&FieldsName=lastname,firstname";
        openConfigSection(mURL);
    }
    function openIndex(){
        $("#main-menu-cfg-button").css("background-color","##f1f1f1");
        $("#main-menu-cfg-img").attr("src","apps/mobile/images/menu-config-active.png");
        var mURL = "SisManager?Action=GetIndexList&Template=apps/mobile/templates/indexManager.html&AppName=&AppKey=&RoleName=&RoleKey=&UserCode=&MaxSize=";
        openConfigSection(mURL);
    }
    
    
    function openStats(){
        $("#main-menu-cfg-button").css("background-color","transparent");
        $("#main-menu-cfg-img").attr("src","apps/mobile/images/menu-config.png");
        var mURL = "ShowPage?Template=apps/mobile/templates/stats.html&StrQry=SELECT CSDOCS.DESCRIPTION,COUNT(DISTINCT(CSBAMLOG.BLOUSERCODE,CSBAMLOG.BLOOBJURI)) as COUNTDOCGET FROM CSBAMLOG, CSDOCS WHERE CSBAMLOG.BLOACTION = 'DOCGET' AND CSBAMLOG.BLOSERVICE = 'CORE' AND CSBAMLOG.BLOTIME > '2015' AND CSDOCS.DKEY=CAST(SUBSTRING(CSBAMLOG.BLOOBJURI, 33) AS INTEGER) GROUP BY CSDOCS.DESCRIPTION ORDER BY 2 DESC&SrvAction=SimpleChart&SearchChart=false&MaxCount=10";
        openSection(mURL);
    }
    function openConvoke(){
        $("#main-menu-cfg-button").css("background-color","transparent");
        $("#main-menu-cfg-img").attr("src","apps/mobile/images/menu-config.png");
        var mURL = "IBUtilities?action=listcompanies&Template=apps/mobile/templates/convoke.html&bGetAll=true";
        openSection(mURL);
    }
    function openMain(){
        $("#main-menu-cfg-button").css("background-color","transparent");
        $("#main-menu-cfg-img").attr("src","apps/mobile/images/menu-config.png");
        
        $form = $('<form></form>');
        $form.attr('action','ShowPage');
        $form.attr('target','_self');
        $form.append('<input type="hidden" name="UseFM" value="yes" />');
        $form.append('<input type="hidden" name="Template" value="apps/mobile/templates/main.html" />');
        $form.submit();
    }
    function openSection(mURL,navOpt) {
        if(navOpt){
            $("#page_container").css("left","0px");
            $("#page_container").css("width","100%");
        }else{
            $("#page_container").css("left","250px");
            $("#page_container").css('width', '100%').css('width', '-=250px');
        }
        $("#logo-manager").hide();
        $("#modal-backdrop").hide();
        $.ajax({
            type : 'POST',
            url : mURL,
            success : function(result) {
                $("#page_container").html(result);
            },
            dataType : "html"
        });
    }
    function openConfigSection(mURL) {
        var configContainer = document.getElementById("cfg-container-main");
        if(configContainer){
            $("#page_container").css("left","0px");
            $("#page_container").css("width","100%");
            $("#logo-manager").hide();
            $("#modal-backdrop").hide();
            $.ajax({
                type : 'POST',
                url : mURL,
                success : function(result) {
                    $("#cfg-container-main").html(result);
                },
                dataType : "html"
            });
        }else{
            openConfiguration(mURL);
        }
    }
    function closemodal(){
        $( "#modal-window-frame" ).fadeOut( "fast", function() {
            // Animation complete
            $("#modal-window-bg").fadeOut();
        });
    }

