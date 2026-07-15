    function showDocumentaryDoc(){
        var companyLabel = $("option:selected", $('#companyId')).attr("cslabel");
        var companyId = $("#companyId").val();
        $('#parentId').val(companyId);
        $('#ActiveValue').val(companyId);
        var gURL = "IBUtilities?action=getdocuments&parentId="+companyId+"&Template=apps/mobile/templates/inc_organFond.html&context=company";
        $.ajax( {
            type : 'POST',
            url : gURL,
            success : function(result) {
                $("#sourceFields").html(result);
                $('#doclist').show();
                $('#choseseance').hide();
                var $sourceFields = $("#sourceFields");
                var $chooser = $("#fieldChooser").fieldChooser(sourceFields);
            },
            dataType : "html"
        });
        var gDesc = "${tr.Company} : "+companyLabel;
        $("#folderTooltip").attr("title",gDesc);
    }
    var active_folder;
    function getOrganList(gCompany){
        var gURL = "IBUtilities?action=getcompanyorgans&companyId="+gCompany+"&Template=apps/mobile/templates/inc_organ.html&organId=${ActiveValue}";
        $.ajax( {
            type : 'POST',
            url : gURL,
            success : function(result) {
                $("#organId").html(result);
                $("#organId").show();
            },
            dataType : "html"
        });
    }
    function enableEdition(docId){
        currentDocId = docId;
        $('#DocumentActionLabel').text("${tr.EditDescription}");
        $('#Browse').hide();
        $('#cancelbutton').show();
        $('#docId').val(docId);
        $('#DocAttachLabel').hide();
        var itemName;
        if($('#'+docId).attr("csDescription") != ""){
            itemName = $('#'+docId).attr("csDescription");
        }else{
            itemName = $('#'+docId).attr("csName");
        }
        $('#posteur [name="description"]').val(itemName);
    }
    function disableDescEdition(){
        $('#DocumentActionLabel').text("${tr.AddDocuments}");
        $('#Browse').show();
        $('#cancelbutton').hide();
        $('#docId').val('');
        $('#description').val('');
        $('#DocAttachLabel').show();
    }
    function deleteDoc(docId){
        var gURL = "IBUtilities?action=deletedocs&context=company&recordKeys="+docId+"&Template=apps/mobile/templates/inc_organFond.html&UseFM=yes";
        $.ajax( {
            type : 'POST',
            url : gURL,
            success : function(result) {
                showDocumentaryDoc();
            },
            dataType : "html"
        });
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
