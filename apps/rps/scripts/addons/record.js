function record_afterInitFields(record) {
    rpsAddOn.dbname = record.getDBName();
    rpsAddOn.record = record;
    rpsAddOn.initAddOns();
    
    $("#btnGroupEdition").hide();
    
    
    

    var url = "RPSUtils?Action=getReferential&ReferentialId=" + rpsAddOn.referentialId;
    $.ajax({
        type : 'POST',
        url : url,
        dataType : "xml",
        data : {},
        success : function(xml) {
            var hasRight = $(xml).find('Roles').attr("updateRight");
            if (hasRight == "true") {
                $("#btnGroupEdition").show();
                $("li.needupdateright").show();
            }
            var rcount = $(xml).find('Referential').attr("referencesCount");
            if (rcount && parseInt(rcount)>0) {
                $("#btnCompareReferential").show();
            };
        }
    });
};



