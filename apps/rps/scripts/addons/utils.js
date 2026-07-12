    var rpsAddOn = {

     initAddOns : function() {
        var record = this.record; 
        if (record.getTableName() == "CSRPS_RULE") {
            var url = "RPSUtils?Action=getRule&RuleId=" + record.getKey();
            $.ajax({
                type : 'POST',
                url : url,
                dataType : "xml",
                data : {},
                success : function(xml) {
                    var count = $(xml).find('Notifications').attr("count");
                    if (count != "0") {
                        $("#btnNotifications").show();
                    }
                    else {
                        $("#btnNotifications").hide();
                    }
                    var hasSecurity = $(xml).find('Rule').attr("hasSecurity");
                    if (hasSecurity == "true") {
                        $("#btnRights").show();
                    }
                    else {
                        $("#btnRights").hide();
                    }
                    var reference = $(xml).find('Reference Rule');
                    if (reference.length>0) {
                        var referenceActive = reference.attr("active");
                        if (referenceActive == "true") {
                            $("#btnReference").show();
                            $("#btnReferenceInactive").hide();
                        }
                        else {
                            $("#btnReferenceInactive").show();
                            $("#btnReference").hide();
                        }

                    }

                }
            });
            rpsAddOn.ruleId = record.getKey();
            rpsAddOn.referenceId = record.getField("RP_DKEY_SRC").getRealValue();
            rpsAddOn.referentialId = record.getField("RP_DKEY_REF").getRealValue();
            
            var filter = [{name : "RP_DKEY", values : [record.getKey()]}];
            rpsAddOn.filter = filter;
            
            

        } else if (record.getTableName().indexOf("CSRPS_REFERENTIAL")>=0) {
            rpsAddOn.referentialId = record.getKey();
        }
    },        
            
            
            
    showRights : function() {
        var url = "RPSUtils?Action=getPermitions&Template=apps/rps/templates/permitions/referential.htm&ReferentialId="
                + this.referentialId;
        if ($(".rulesDetails").length > 0) {
            this.showDialog("referential-rights", "${tr.Permissions}", url, 600,  650);
        } else {
            window.open(url);
        }


    },

    showRules : function() {
        var template;
        var ajax = false;
        var target = $(".rulesDetails");
        if (target.length > 0) {
            template = "Records/frmIdents.htm";
            ajax = true;
        } else {
            template = "Records/frmRecords.htm";
        }
        var url = "ShowPage?UseFM=yes&Template=" + template + "&DBName="
                + this.dbname
                + "&TableName=CSRPS_RULE&Where=RP_DKEY_REF="
                + this.referentialId;
        url += "&ContextParams=R.ServicesList=rps;AppScript=apps/rps/scripts/overide.js";
        if (this.referentialId) {
            url += ";ReferentialId=" + this.referentialId;
        }

        if (ajax) {
            this.showInternal(url);
        } else {
            window.open(url);
        }
    },

    showRuleRights : function() {
        var url = "RPSUtils?Action=getPermitions&Template=apps/rps/templates/permitions/rights.htm&RuleId="
                + this.ruleId;
        this.showDialog("rights-form", "${tr.Permissions}", url, 600, 650);
    },

    showHistoric : function() {
        var url = "ShowPage?UseFM=yes&Template=Records/frmIdents.htm&DBName="
                + this.dbname + "&TableName=CSRPS_LOG&ContextParams=R.LIST.OrderBy=RP_CREATE_ desc;R.LIST.Where=<CRITERIA><CRITERION><FIELD>RP_DKEY_RULE</FIELD><OPERATOR>EQ</OPERATOR><VALUE>" + this.ruleId + "</VALUE></CRITERION></CRITERIA>";
        if ($(".rulesDetails").length > 0) {
            this.showDialog("rule-rights", "${tr.Historic}", url, 400, 1000);
        } else {
            window.open(url);
        }
    },

    showNotifications : function() {
        var url = "ShowPage?UseFM=yes&ContextParams=R.ServicesList=rps;AppScript=apps/rps/scripts/overide.js;RuleId=" + this.ruleId + "&Template=Records/frmIdents.htm&DBName="
                + this.dbname
                + "&TableName=CSRPS_LOG&Where= RP_DKEY_TT in (select RP_DKEY_TT from CSRPS_NOTIF  where RP_DKEY_RULE ="
                + this.ruleId + " and RP_ISOPEN = 1)";
        if ($(".rulesDetails").length > 0) {
            this.showDialog("rule-notifications", "${tr.Notifications}", url,
                    400, 1000);
        } else {
            window.open(url);
        }
    },

    showReference : function() {
        var url = "ShowPage?UseFM=yes&ContextParams=R.ServicesList=rps;AppScript=apps/rps/scripts/overide.js&Template=Records/frmRecord.htm&DBName="
                + this.dbname
                + "&TableName=CSRPS_RULE&Code="
                + this.referenceId;
        if ($(".rulesDetails").length > 0) {
            this.showInternal(url);
        } else {
            window.open(url);
        }
    },

    showReferential : function() {
        var url = "ShowPage?UseFM=yes&ContextParams=R.ServicesList=rps;AppScript=apps/rps/scripts/overide.js&Template=Records/frmRecord.htm&DBName="
                + this.dbname
                + "&TableName=CSRPS_REFERENTIAL&Code="
                + this.referentialId;
        if ($(".rulesDetails").length > 0) {
            this.showInternal(url);
        } else {
            window.open(url);
        }
    },


    acquite : function() {
         $.ajax({
            type : 'POST',
            url : "RPSUtils",
            dataType : "xml",
            data : {
                "Action" : "acquite",
                "RuleId" : this.ruleId
            },
            complete : function(data) {
                var parent =  window.parent;
                if (parent) {
                    if (parent.referentials) {
                        var addon = parent.rpsAddOn;
                        if (parent.referentials) {
                            parent.referentials.refresh();
                        }
                        addon.initAddOns();
                        addon.closeDialog("rule-notifications");
                    }
                    else {
                        parent.close();
                    }
                }
            }
        });
    },

    importRules : function() {
        openPopup("ShowPage?Template=InfoMessage&message=${tr.RPSRulesImportStarted}");
        $.ajax({
            type : 'POST',
            url : "RPSUtils",
            dataType : "xml",
            data : {
                "Action" : "import",
                "ReferentialId" : this.referentialId,
            },
            
            
            
            
            
            success : function(data) {
                
                openPopup("ShowPage?Template=InfoMessage&message=${tr.RPSRulesImportOK}");
            },
            
            error :  function() {
                openPopup("ShowPage?Template=InfoMessage&message=${tr.ErrorDuringRPSRulesImport}");
            }
            
            
        });

    },
    
    
    exportRules : function(configurationId) {
        openPopup("ShowPage?Template=InfoMessage&message=${tr.RPSRulesExportStarted}");
        $.ajax({
            type : 'POST',
            url : "RPSUtils",
            dataType : "xml",
            data : {
                "ReferentialId" : this.referentialId,
                "Action" : "export",
                "ConfigurationId" : configurationId,
                "Filter" : $.toJSON(this.filter),
                //Context parameter can't be null
                "Context" : this.context || ""
            },
            
            success : function(data) {
                var location = $(data).find("Export").attr("url");
                if (location) {
                    openPopup("ShowPage?Template=InfoMessage&message=${tr.RPSRulesExportOK}");
                    window.open(location, '_self');
                }
                else {
                    openPopup("ShowPage?Template=InfoMessage&message=${tr.ErrorDuringRPSRulesExport}");
                }
            },
            
            error :  function() {
                openPopup("ShowPage?Template=InfoMessage&message=${tr.ErrorDuringRPSRulesExport}");
            }
        });

    },

    copyRules : function() {
        openPopup("ShowPage?Template=InfoMessage&message=${tr.RPSRulesCopyStarted}");
        $.ajax({
            type : 'POST',
            url : "RPSUtils",
            dataType : "xml",
            data : {
                "Action" : "copyRules",
                "ReferentialId" : this.referentialId,
            },
            success : function(data) {
                if ($(data).find("error").length>0) {
                    openPopup("ShowPage?Template=InfoMessage&message=${tr.ErrorDuringRPSRulesCopy}");
                }
                else {
                    openPopup("ShowPage?Template=InfoMessage&message=${tr.RPSRulesCopyOK}");
                }
            },
            error :  function() {
                openPopup("ShowPage?Template=InfoMessage&message=${tr.ErrorDuringRPSRulesCopy}");
            }
        });

    },

    showDialog : function(id, title, url, height, width) {
        var $m = $("#" + id);
        if ($m.length == 0) {
            $m = $('<div id="' + id + '"></div>');
        }
        $m.attr("title", title);
        
        if (window.__ESSecurity) {
            url = window.__ESSecurity.addSecurityToken( url )
        }
        $m.html(
                $("<iframe frameborder='0' border='0'>").attr("src", url).attr(
                        "height", "100%").attr("width", "100%")

        ).dialog({
            modal : true,
            height : height,
            width : width
        });
    },

    closeDialog : function(id) {
        
        $("#" + id).dialog("close");
    },

    showInternal : function(url) {
        $.ajax({
            type : 'POST',
            url : url,
            dataType : "html",
            data : {},
            success : function(data) {
                $(".rulesDetails").html(data);
            }
        });
    },

    compareReferential : function() {
        var url = "ShowPage?UseFM=yes&Template=apps/rps/templates/referentials.htm&Context=COMPARE_TREE&ReferentialId=" + this.referentialId;
        window.open(url);
    }

};