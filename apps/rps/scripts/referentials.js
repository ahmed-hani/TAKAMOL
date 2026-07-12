$(function() {
    referentials.dbname = $(".referentials").attr("dbname");
    referentials.inputs = [];
    var context = $(".referentials").attr("context");
    referentials.context = context;
    referentials.buildTree(context);
});

var current_url;

var referentials = {
        
        refresh : function() {
            if (this.context == "RULES_TREE") {
                var results = [];
                $(referentials.rootNode.getChildren()).each(function(index, dtnode) {
                    referentials._prepareRefresh(dtnode, results);
                });
                referentials._refresh(results, 0);
            }
        },
        
        
        _searchChildByKey : function(dtnode, key) {
            var found = null;
            $(dtnode.getChildren()).each(function(index, child) {
                if (child.data.key == key) {
                    found = child;
                    return true;
                }
            });
            return found;
        },
        
        
        
        _prepareRefresh : function(dtnode, results) {
            if (dtnode.hasChildren()) {
                $(dtnode.getChildren()).each(function(index, child) {
                    referentials._prepareRefresh(child, results);
                });
                result = referentials.getLazyURLAndType(dtnode);
                results.push(result);
            }
        },
        
        _refresh : function(results, i) {
            if (i < results.length) {
                var result = results[i];
                var dtnode = result.dtnode;
                $.ajax({url: result.url,
                    type: "POST",
                    dataType :"xml",
                   
                    success: function(xml) {
                        $(xml).find('record').each(
                            function(index, record) {
                                referentials._refreshNode(dtnode, index, record, result.type); 
                        });
                        referentials._removeObsoleteChildren(dtnode, xml);
                        referentials._refresh(results, ++i);
                    }
                });
            }
        },
        
        
        _removeObsoleteChildren : function(dtnode, xml) {
            $(dtnode.getChildren()).each(function(index, child) {
                var found = null;
                $(xml).find('record').each(function(index, record) {
                    var key = $(record).find('RP_DKEY').text();
                    if (key == child.data.key) {
                        found = child;
                        return true;
                    }
                });   
                if (!found) {
                    child.remove();
                }
            });
        },

        _refreshNode : function(dtnode, index, record, type) {
            var key = $(record).find('RP_DKEY').text();
            var child = referentials._searchChildByKey(dtnode, key);
            if (!child) {
                child = {"key" : key, "title" : ""};
                var beforeNode = null;
                var children = dtnode.getChildren();
                if (children != null && children.length>index) {
                    beforeNode = children[index];
                }
                child = dtnode.addChild(child, beforeNode);
            }
            
            
            var hasNotif = $(record).find('CNT2').text() != "0";
            if (dtnode.data.type != referentials.inputs[referentials.inputs.length-2]) {
                child.data.isFolder=true;
                child.data.isLazy=true;
            }
            var label = $(record).find('LABEL').text();
            child.data.tooltip = label;
            if (label.length>22) {
                label = label.substr(0,21) + "...";
            }
    
            var cnt = $(record).find('CNT').text();
            var icnt = parseInt(cnt);
            if (icnt && icnt>1) {
                label += " (" +  icnt + ")";
            }
            child.data.cnt = icnt;
    
    
    
            child.setTitle(label);
            child.data.type=type;
    
            if (dtnode.data.type != "LEVEL") {
                child.data.referentialId = $(record).find('REFERENTIAL').text();
            }
            else {
                child.data.referentialId = child.data.key;
            }
    
            var toggleClass = child.data.isFolder?"notif_folder":"notif_page";
            if (hasNotif) {
                child.data.addClass = toggleClass;
                $(child.span).addClass( toggleClass );
            }
            else {
                child.data.addClass = "";
                $(child.span).removeClass( toggleClass );
            }
        },
    
        
        
        displayRulesReferential : function(dtnode) {
            var filter =  {name:dtnode.data.type, values:dtnode.data.key};
            this.displayRules(filter, dtnode.data.cnt>1);
        },

        displayRules : function(filter, isList, context) {
            var filterName = filter.name;
            var filterValues;
            
            var ismultivalued = false;
            if ($.isArray(filter.values)) {
                filterValues = filter.values;
            }
            else {
                filterValues =  [filter.values];
            }
            
            ismultivalued = filterValues.length>1;
            var where = filterName + (ismultivalued?" in (":" = ") + filterValues.join(",") +  (ismultivalued?")":"");
            

            if (isList) {
                url = "ShowPage?UseFM=yes&Template=Records/frmIdents.htm&IsInclude=true&DBName=" + referentials.dbname + "&TableName=CSRPS_RULE&Where=" + where;

            }
            else  {
                url = "ShowPage?UseFM=yes&Template=Records/frmRecord.htm&IsInclude=true&DBName=" + referentials.dbname + "&TableName=CSRPS_RULE&Where=" + where;
            }
            url+= "&ContextParams=R.ServicesList=rps;AppScript=apps/rps/scripts/overide.js";
            if (referentials.id) {
                url += ";ReferentialId=" + referentials.id;
               
            }
            if (filter) {
                url += ";RPS.FilterAttribute=" + filterName;
                url += ";RPS.FilterValues=" + filterValues.join(",");
            }  
            if (context) {
                url += ";RPS.Context=" + context;
            }
            
            current_url = url;
            
            $.ajax({
                    type : 'POST',
                    url: url,
                    dataType: "html",
                    data: {
                        
                    },
                    success: function( data ) {
                        $(".rulesDetails").html(data);
                    }
                  });
        },

        showReferential : function() {
            var url = "ShowPage?UseFM=yes&Template=Records/frmRecord.htm&IsInclude=true&DBName=" + referentials.dbname + "&TableName=CSRPS_REFERENTIAL&Code=" + referentials.id;
            url += "&ContextParams=R.ServicesList=rps;AppScript=apps/rps/scripts/overide.js";
            $.ajax({

                    type : 'POST',
                    url: url,
                    dataType: "html",

                    data: {

                    },
                    success: function( data ) {
                        $(".rulesDetails").html(data);
                    }
                  });
        },



        buildTree : function(context) {
            if (context == "RULES_TREE") {
                if (context == "RULES_TREE") {
                    $.ajax({url: "RPSUtils?Action=getRuleDesc",
                        type: "POST",
                        dataType :"xml",
                        success: function(xml) {
                            $("#loader").hide();
                            $(xml).find('RuleAttribute').each(
                                    function(index, value) {
                                        referentials.inputs.push($(value).attr("name"));
                                    });
                            referentials.buildRulesTree();
                        }
                    });
                }
            }
            
            else if (context == "IMPACTS_TREE") {
                referentials.buildImpactsTree();
            }
            else if (context == "COMPARE_TREE") {
                referentials.buildCompareTree();
            }

        },


        buildCompareTree : function() {
            var referentialId = $(".referentials").attr("referentialId");
            this.id = referentialId;
            $("#loader").show();
            $.ajax({url: "RPSUtils?Action=compare&ReferentialId="+ referentialId,
                type: "POST",
                dataType :"xml",
                success: function(xml) {
                    $("#loader").hide();
                    var children =  [];
                    var modified = {title : "${tr.ModifiedRules}", ids :[]};
                    modified.addClass = "modified_folder";
                    modified.context = "COMPARE_MODIFIED";

                    var add = {title : "${tr.AddedRules}", ids :[]};
                    add.addClass = "added_folder";
                    add.context = "COMPARE_ADD";

                    var remove = {title : "${tr.RemovedRules}", ids :[]};
                    remove.addClass = "removed_folder";
                    remove.context = "COMPARE_DELETE";
                    
                    var orphan = {title : "${tr.OrphanRules}", ids :[]};
                    orphan.addClass = "orphan_folder";
                    orphan.context = "COMPARE_ORPHAN";

                    $(xml).children('CompareResult').children('Compare').each(
                        function(index, value) {
                            var type = $(this).attr("type");
                            var count = parseInt($(this).attr("count"));

                            var source = $(this).children('Source').children('Rule');
                            var ref = $(this).children('Reference').children('Rule');

                            if(type == "Update" && count>0) {
                                modified.ids.push(source.attr("id"));
                            }

                            if(type == "Add") {
                                add.ids.push(source.attr("id"));
                            }
                            
                            if(type == "Orphan") {
                                orphan.ids.push(source.attr("id"));
                            }

                            if(type == "Remove") {
                                remove.ids.push(ref.attr("id"));
                            }
                            
                            
                        }
                    );


                    var size = modified.ids.length;
                    if (size) {
                        modified.title += " (" + size + ")";
                        children.push(modified);

                    }
                    size = add.ids.length;
                    if (size>0) {
                        add.title += " (" + size + ")";
                        children.push(add);

                    }
                    size = remove.ids.length;
                    if (size>0) {
                        remove.title += " (" + size + ")";
                        children.push(remove);
                    }
                    
                    
                    size = orphan.ids.length;
                    if (size>0) {
                        orphan.title += " (" + size + ")";
                        children.push(orphan);
                    }


                    $(".rulesTree").dynatree({
                        rootVisible: true,
                        children :  children,
                        onClick: function(dtnode) {
                            var ids =  dtnode.data.ids;
                            var context =  dtnode.data.context;
                            referentials.displayRules({name : "RP_DKEY", values:ids}, ids.length>1, context );
                        },
                        onActivate: function(dtnode) {
                            var ids =  dtnode.data.ids;
                            var context =  dtnode.data.context;
                            referentials.displayRules({name : "RP_DKEY", values:ids}, ids.length>1, context );
                        }
                    });

                    var root = $(".rulesTree").dynatree("getRoot");
                    var cs = root.getChildren();
                    if (cs.length >0) {
                        var node = cs[0];
                        node.activate();
                    }

                }

            });
        },


        buildImpactsTree : function() {
            var ruleId = $(".referentials").attr("ruleId");
            var alias = $(".referentials").attr("alias");

            $("#loader").show();
            $.ajax({url: "RPSUtils?Action=getImpacts&Id="+ ruleId + "&Alias=" + alias,

                type: "POST",
                dataType :"xml",
                success: function(xml) {
                    $("#loader").hide();
                    var children =  [];


                    $(xml).find('Referential').each(
                        function(index, value) {
                            var child = {};
                            var label = $(this).children('Label').text();
                            child.tooltip = label;
                            if (label.length>22) {
                                label = label.substr(21) + "...";
                            }
                            var cnt = $(this).attr("count");
                            var icnt = parseInt(cnt);
                            if (icnt && icnt>1) {
                                label += " (" +  icnt + ")";
                            }
                            child.cnt = icnt;
                            child.ids = [];
                            $(this).children('Rule').each(function() {
                                child.ids.push($(this).attr("id"));
                            }) ;

                            child.title = label;
                            child.key =  $(this).attr('id');
                            children.push(child);
                        }
                    );


                    $(".rulesTree").dynatree({
                        rootVisible: true,
                        children :  children,
                        onActivate: function(dtnode) {
                            var ids =  dtnode.data.ids;
                            referentials.id = dtnode.data.key;
                            referentials.displayRules({name : "RP_DKEY", values:ids}, ids.length>1);
                        }
                    });
                }

            });
        },

        
        getLazyURLAndType: function(dtnode) {
            if (dtnode.data.type == "RP_LEVEL") {

                url = "GetRecords?DBName=" + referentials.dbname + "&TableName=CSRPS_REFERENTIAL&command=select count(distinct(ru.RP_DKEY)) as CNT, count(n.RP_DKEY) as CNT2, re.RP_DKEY , max(re.RP_LABEL) as LABEL from CSRPS_REFERENTIAL re  join CSRPS_RULE ru on re.RP_DKEY = ru.RP_DKEY_REF left join CSRPS_NOTIF n on ru.RP_DKEY = n.RP_DKEY_RULE and n.RP_ISOPEN = 1  where re.RP_LEVEL = " + dtnode.data.key + " group by (re.RP_DKEY) order by LABEL";
                type = "RP_DKEY_REF";


            }
            else if (dtnode.data.type == "RP_DKEY_REF") {
                url = "GetRecords?DBName=" + referentials.dbname + "&TableName=CSRPS_RULE&command=select count(distinct(r.RP_DKEY)) as CNT, count(n.RP_DKEY) as CNT2, max(a.RP_STRINGVALUE) as LABEL, a.RP_DKEY, max(a.RP_DKEY_REF) as REFERENTIAL from CSRPS_RULE r join CSRPS_ATTR a on r.RP_INPUT1 = a.RP_DKEY  left join CSRPS_NOTIF n on r.RP_DKEY = n.RP_DKEY_RULE and n.RP_ISOPEN = 1  where r.RP_DKEY_REF=" + dtnode.data.key + " group by (a.RP_DKEY) order by LABEL";
                type = referentials.inputs[0];
                dtnode.data.referentialId = dtnode.data.key;

            }
            else {
                var idx = -1;
                $(referentials.inputs).each(function(index, value) {
                    if (dtnode.data.type == value)  {
                        idx =  index;
                    }
                });
                if (idx>=0) {
                    var field = referentials.inputs[idx];
                    type = referentials.inputs[idx+1];
                    url = "GetRecords?DBName=" + referentials.dbname + "&TableName=CSRPS_RULE&command=select count(distinct(r.RP_DKEY)) as CNT, count(n.RP_DKEY) as CNT2, max(a.RP_STRINGVALUE) as LABEL, a.RP_DKEY, max(a.RP_DKEY_REF) as REFERENTIAL  from CSRPS_RULE r join CSRPS_ATTR a on r." + type + " = a.RP_DKEY  left join CSRPS_NOTIF n on r.RP_DKEY = n.RP_DKEY_RULE and n.RP_ISOPEN = 1   where r." + field + "=" + dtnode.data.key + " group by (a.RP_DKEY) order by LABEL";
                }
            }
            return {"url" : url, "type" : type, "dtnode" :  dtnode};
        },
        
        
        buildRulesTree: function() {
            $("#loader").show();
 

            $.ajax({url: "GetRecords?DBName=" + referentials.dbname + "&TableName=CSRPS_REFERENTIAL&command=select count(1) as CNT, l.RP_LEVEL, max(l.RP_LABEL_REF) as LABEL from CSRPS_REFERENTIAL r  join CSRPS_LEVEL  l on r.RP_LEVEL = l.RP_LEVEL group by (l.RP_LEVEL) order by l.RP_LEVEL",
                type: "POST",
                dataType :"xml",
                success: function(xml) {
                    $("#loader").hide();
                    var children =  [];

                    $(xml).find('record').each(
                        function(index, value) {
                            var child = { isFolder: true, isLazy: true};
                            var label = $(this).find('LABEL').text();
                            child.tooltip = label;
                            if (label.length>22) {
                                label = label.substr(0, 21) + "...";
                            }

                            child.title = label;
                            child.key =  $(this).find('RP_LEVEL').text();
                            child.type="RP_LEVEL";
                            children.push(child);
                        }
                    );

                     $(".rulesTree").dynatree({
                        title: "Lazy loading sample",
                        rootVisible: true,
                        children : children,
                        fx: { height: "toggle", duration: 200 },
                        // initAjax is hard to fake, so we pass the children as object array:
            //            initAjax: { .. },


                        onActivate: function(dtnode) {
                            if (dtnode.data.type != "RP_LEVEL") {
                                referentials.id = dtnode.data.referentialId;
                                referentials.displayRulesReferential(dtnode);
                            }
                        },


                        onLazyRead:function(dtnode) {
                            

                            var result = referentials.getLazyURLAndType(dtnode);
                            
                            $.ajax({url: result.url,
                                    type: "POST",
                                    dataType :"xml",
                                    success: function(xml) {
                                      
                                        $(xml).find('record').each(
                                            function(index, record) {
                                                referentials._refreshNode(dtnode, index, record, result.type); 
                                            });
                                            dtnode.setLazyNodeStatus(DTNodeStatus_Ok);

                                    }
                            });
                        }
                      });
                     
                     referentials.rootNode = $(".rulesTree").dynatree("getRoot");
   
                }
            });
        }
};

function backToList() {
    $.ajax({
        type : 'POST',
        url: current_url,
        dataType: "html",
        data: {   
        },
        success: function( data ) {
            $(".rulesDetails").html(data);
        }
    });
}
