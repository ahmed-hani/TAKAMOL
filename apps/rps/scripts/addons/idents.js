function recordset_afterInit(rs) {
    rpsAddOn.dbname = rs.getDBName();
    rpsAddOn.referentialId = rs.getContext().getParam("ReferentialId");
    rpsAddOn.ruleId = rs.getContext().getParam("RuleId");
    var filter = [{name : rs.getContext().getParam("RPS.FilterAttribute"),
                  values : rs.getContext().getParam("RPS.FilterValues").split(",")}];
    rpsAddOn.filter = filter;
    rpsAddOn.filterSQL = rs.getWhere();
    rpsAddOn.context = rs.getContext().getParam("RPS.Context");
    
    
    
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
            }
            
        }
    });
};



if (!window.__recordSet_deleteRecords) {
    window.__recordSet_deleteRecords =  recordSet_deleteRecords;
}
recordSet_deleteRecords = function( RS) {
    if (RS.getTableName() == "CSRPS_RULE") {
        var keys = getSelectedKeys(RS, Record.escapeXML);
        if (confirm ("${tr.DoYouReallyWantToDeleteSelectedRules}")) {
            deleteRules(keys, false)
        }
    }
    else {
        __recordSet_deleteRecords(RS);
    }
}


function deleteRules(keys, force) {
    
    $.ajax({
        type : 'POST',
        url: "RPSUtils",
        dataType: "xml",
        contentType : "application/x-www-form-urlencoded; charset=ISO-8859-1",
        data: {
            Action: "deleteRules",
            RuleIds:keys,
            Force : force
        },
        success: function( data ) {
            var error = $(data).find("error");
            if (error.length>0) {
                var message = error.find("message").text();
                if (error.attr("interactive") == "true" ) {
                    if (confirm(message)) {
                        deleteRules(keys, true)
                    }
                }
                else {
                    alert(message)
                }
            }
            else {
                if (window.referentials) {
                    referentials.refresh();
                    backToList();                    
                }
            }
        }
    });
}