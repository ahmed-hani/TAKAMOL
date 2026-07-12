var linkAutoComplete ={
		initFromObj :  function(obj) {
			this.init(ESField.getFromObj(obj));
		},
		
        init : function(field) {
        	var self = this;
    		
        	if (!$(field).data("linkAutoComplete")) {
        		var obj = $(field.getObj()).find(".link_autoComplete");
        		$(field).data("linkAutoComplete", obj);
        		
	            
	            var divObj = $(field.getObj()).find(".RSRESULT");
	            if(divObj.children().length > 1) {
	                var rs = new RecordSet();
	                rs.initFromObj(divObj.get(0));
	                $(obj).data("RSRESULT", rs);
	            }
	            
	            $(obj).autocomplete({
	                minLength: 0,
	                source: self.sendAutoCompleteQuery,
	                select: self.onChangeLinkAutoComplete,
	                formatMatch: self.formatMatch,
	                
	                focus: function() {return false;},
	                autoFill: false,
	                scroll: true,
	                scrollHeight: '100' 
	            })
	        	.data("field", field);
        	}
                
       },

        formatMatch : function (row, i, max){
            var csMatch = "";
            for(var j=0; j < row.csArrFields.length; j++) {
                csMatch += row.csArrFields[j].csValue + " ";
            }
            return csMatch;
        },

        sendAutoCompleteQuery : function (request, response) {
        	var self = linkAutoComplete;
        	
            var $obj = $(this.element.get(0));
            var field =  $obj.data("field");

            $(".ui-autocomplete").css('top',$obj.offset().top + $obj.height()+10);
            $(".ui-autocomplete").css('left',$obj.offset().left);

            var csname = field.getName();
            var controlLink = field.getControl(ControlLink);


            var RECORDLINK = $obj.data("RECORDLINK");
            if(!RECORDLINK) {
                RECORDLINK = new Record();
                if(this.element.attr('csMode') == "FT") {
                    RECORDLINK.init('LKAUTO_' + csname, Record.MODE_SEARCH_FT);
                } else {
                    RECORDLINK.init('LKAUTO_' + csname, Record.MODE_SEARCH_SQL);
                }
                $obj.data("RECORDLINK", RECORDLINK);
            }
            criteria = request.term;
            if (RECORDLINK.getMode() == Record.MODE_SEARCH_FT) {
                if(criteria.lastIndexOf('*') != criteria.length-1) {
                    criteria += '*';
                }
            }
            else { //SQL
                if(criteria.lastIndexOf('%') != criteria.length-1) {
                    criteria += '%';
                }
            }

            var searchFields;
            var distinct = false;
            //analyze search fields control
            var searchFieldsName = controlLink.getSearchFields();
            if (searchFieldsName) {
                searchFields = new Array();
                for (var i=0; i<searchFieldsName.length; i++) {
                    var f = RECORDLINK.getField(searchFieldsName[i]);
                    searchFields.push(f);
                }
                distinct = controlLink.getDBName()==field.getRecord().getDBName()&&controlLink.getTableName()==field.getRecord().getTableName()&&searchFieldsName.length==1&&searchFieldsName[0]==csname?true:false;
            }
            //search on all fields
            else {
                searchFields = RECORDLINK.getAllFields();
            }

            for (var i=0; i<searchFields.length; i++) {
                var f = searchFields[i];
                if (f && f instanceof ESField) {
                    f.setRealValue(criteria);
                }
            }

            query = RECORDLINK.getSearchQuery("OR", "OR");
            var fieldLabel = self.getFieldLabel(controlLink);
            var sOccParam = controlLink.getParam("Occurences", "true");
            if (RECORDLINK.getMode() == Record.MODE_SEARCH_SQL) {
                var filter = controlLink.getFilterQuery(field);
                if(filter){
                    if (!query) {
                        query = filter;
                    }
                    else {
                        query = "(" + query  + ") AND " + filter;
                    }
                }
                $.ajax({
                    type : 'POST',
                    url : 'GetRecords',
                    data : {
                        "DBName" : controlLink.getDBName(),
                        "TableName" : controlLink.getTableName(),
                        "FieldLabel" : fieldLabel,
                        "Indicator" : searchFieldsName?"FieldList":"",
                        "FieldList" : searchFieldsName?searchFieldsName.toString():"allOrder",
                        "FilterQuery" : filter,
                        "Distinct" : distinct?"yes":"no",
                        "ContextParams" : "",
                        "MaxRows" : "10",
                        "Where" : query,
                        "OccDBName" : sOccParam?field.getRecord().getDBName():"",
                        "OccTableName" : sOccParam?field.getRecord().getTableName():"",
                        "OccFieldName" : sOccParam?csname:"",
                        "QueryMode" : field.getRecord().getMode(),
                        "Occurences" : sOccParam
                    },
                    dataType : "xml",
                    success : function(xml, textStatus, jqXHR) {
                        var ctrRec = 1;
                        var ctrField;
                        var rsFields = (controlLink.getSrcFields() + "," + controlLink.getReturnField() + "," + $(xml).find('UKField').text()).split(",");
                        var rsField;
                        var data = [];
                        var divs = "";

                        $(xml).find("record").each(function(){
                            ctrField = 1;
                            var arrFields = [];

                            divs += "<div id='RecordSet.LINKAUTOCOMPLETE." + csname + ".R" + ctrRec + "'  csIndex='" + ctrRec + "'  csCode='" + $(this).find('UniqueKeyValue').text() + "'>";

                            for(var j=0; j<rsFields.length; j++) {
                                rsField = $.trim(rsFields[j]);
                                if(rsField != "") {
                                    divs += "<div id='RecordSet.LINKAUTOCOMPLETE." + csname + ".R" + ctrRec + ".F" + ctrField + "' csName='" + rsField + "'>";
                                    divs += "<div id='"+rsField+"_real'>"+$(this).find(rsField).text()+"</div>";
                                    divs += "<div id='"+rsField+"'>"+$(this).find(rsField).text()+"</div>";
                                    divs += "</div>";
                                    ctrField++;
                                }
                            }
                            divs += "</div>";

                            for (var i=0; i<searchFields.length; i++) {
                                var f = searchFields[i];
                                if (f && f instanceof ESField) {
                                    arrFields.push({
                                        csLabel: f.getName(),
                                        csValue: $(this).find(f.getName()).text()
                                    });
                                }
                            }
                            data.push({
                                csArrFields: arrFields,
                                csIndex: ctrRec,
                                label: $(this).find(fieldLabel).text()
                            });
                            ctrRec++;
                        });
                        
                        document.getElementById("RecordSet.LINKAUTOCOMPLETE." + csname).innerHTML = divs;
                        response(data);
                    },
                    error : function(jqXHR, textStatus, errorThrown) {
                    }
                });
            }
            else {
                $.ajax({
                    type : 'POST',
                    url : 'FTSearch',
                    data : {
                        "DBName" : controlLink.getDBName(),
                        "TableName" : controlLink.getTableName(),
                        "FieldLabel" : fieldLabel,
                        "FieldList" : "allOrder",
                        "ContextParams" : "",
                        "Query" : query,
                        "MaxRows" : "10",
                        "OccDBName" : sOccParam?field.getRecord().getDBName():"",
                        "OccTableName" : sOccParam?field.getRecord().getTableName():"",
                        "OccFieldName" : sOccParam?csname:"",
                        "QueryMode" : field.getRecord().getMode(),
                        "Occurences" : sOccParam
                    },
                    dataType : "xml",
                    success : function(xml, textStatus, jqXHR) {
                        var ctrRec = 1;
                        var ctrField;
                        var rsFields = (controlLink.getSrcFields() + "," + controlLink.getReturnField() + "," + $(xml).find('UKField').text()).split(",");
                        var rsField;
                        var data = [];
                        var divs = "";

                        $(xml).find("record").each(function(){
                            ctrField = 1;
                            var arrFields = [];

                            divs += "<div id='RecordSet.LINKAUTOCOMPLETE." + csname + ".R" + ctrRec + "'  csIndex='" + ctrRec + "'  csCode='" + $(this).find('UniqueKeyValue').text() + "'>";

                            for(var j=0; j<rsFields.length; j++) {
                                rsField = $.trim(rsFields[j]);
                                if(rsField != "") {
                                    divs += "<div id='RecordSet.LINKAUTOCOMPLETE." + csname + ".R" + ctrRec + ".F" + ctrField + "' csName='" + rsField + "'>";
                                    divs += "<div id='"+rsField+"_real'>"+$(this).find(rsField).text()+"</div>";
                                    divs += "<div id='"+rsField+"'>"+$(this).find(rsField).text()+"</div>";
                                    divs += "</div>";
                                    ctrField++;
                                }
                            }
                            divs += "</div>";

                            for (var i=0; i<searchFields.length; i++) {
                                var f = searchFields[i];
                                if (f && f instanceof ESField) {
                                    arrFields.push({
                                        csLabel: f.getName(),
                                        csValue: $(this).find(f.getName()).text()
                                    });
                                }
                            }
                            data.push({
                                csArrFields: arrFields,
                                csIndex: ctrRec,
                                label: $(this).find(fieldLabel).text()
                            });
                            ctrRec++;
                        });
                        document.getElementById("RecordSet.LINKAUTOCOMPLETE." + csname).innerHTML = divs;
                        response(data);
                    },
                    error : function(jqXHR, textStatus, errorThrown) {
                    }
                });
            }
        },

        onChangeLinkAutoComplete : function(event, ui) {
        	var self = linkAutoComplete;
        	
            var realValues = "";
            var $obj = $(this);

            var field = $obj.data("field");

            var divObj = $(field.getObj()).find(".RSRESULT");
            var RSRESULT = $obj.data("RSRESULT");
            if(!RSRESULT) {
            	  RSRESULT = new RecordSet();
            	  RSRESULT.initFromObj(divObj.get(0));
            	  $obj.data("RSRESULT",  RSRESULT);
            }



            var csindex = ui.item.csIndex;
            var rs = self.getRsAutoComp(field);
            var selectedRecord = rs.getRecord(csindex);
            var controllink = field.getControl(ControlLink);
            field.setCurrentControl(controllink);

       
            var mode = field.getMode();
            if (mode == Record.MODE_SEARCH_FT) {
               isExpressionMode = true;
            }

            if(field.isMulti()){
                var addedToRS = self.addToRSResult(selectedRecord, field);
                if(addedToRS) {
                	self.addSpan(field, RSRESULT.getCount(), selectedRecord.getField(controllink.getReturnField(),false).getRealValue(), ui.item.label);
                	RSRESULT.selectAllRecords(true);
                    field.setControlValue(RSRESULT);
                }
            } else {
            	var obj =  $(field).data("linkAutoComplete");
            	var container = $(obj).parent();
            	$(container).children('span').remove();
            	
            	self.addSpan(field, RSRESULT, selectedRecord.getField(controllink.getReturnField(),false).getRealValue(), ui.item.label);
            	field.setControlValue(selectedRecord);
            }
            this.value = "";
            return false;
        },
        
        addSpan : function (field, index, realValue, visibleValue) {
            var obj =  $(field).data("linkAutoComplete");

            var d=obj.parent().get(0);
            var s=document.createElement("span");
            //s.setAttribute("id","div_" + csname + "_autoComplete_"+index);
            //s.setAttribute("csRealValue", realValue);
            s.setAttribute("csIndex", index);
            //s.setAttribute("csName", csname);
            s.setAttribute("class", "autocompSpan"); //For Most Browsers
            s.setAttribute("className", "autocompSpan");
            s.innerHTML = visibleValue + " <img style='cursor:pointer' title='${tr.Remove}' onclick='linkAutoComplete.removeRcrd(this.parentNode)' src='icons/icon12/delete.gif'/>  ";
            d.insertBefore(s,d.children[d.children.length-1]);
        },
        
        getFieldLabel : function (control) {
        	var returnField = control.getReturnField();

            var labelField = returnField;
            var srcFields = control.getSrcFields();

            if (srcFields && srcFields.length > 0) {
              	labelField = srcFields[0];
            }
            return labelField;
        },
        
        changeAutoCriteriaIds : function (rsId, obj, oldRecordIndex, newRecordIndex) {
        	var self = linkAutoComplete;
        	
          	if (obj.id) {
            	obj.id = obj.id.replace(rsId + ".R" + oldRecordIndex, rsId + ".R" + newRecordIndex);
          	}
          	var child = obj.firstChild;
          	while (child) {
          		self.changeAutoCriteriaIds(rsId, child, oldRecordIndex, newRecordIndex);
            	child = child.nextSibling;
          	}
        },
        
        reinit : function(field) {
        	var self = linkAutoComplete;
        	
            var la =  $(field).data("linkAutoComplete");
            var RSRESULT = $(la).data("RSRESULT");
            var divResult = RSRESULT.getObj();
            
            var rsId = RSRESULT.getId();
            
            $(divResult).children().each(function(index, item) {
            	self.changeAutoCriteriaIds(rsId, item, $(item).attr("csIndex"), index+1);
            	$(item).attr('csIndex', index+1);
            });
            
            $(field.getObj()).find(".autocompSpan").each(function(index, item) {
            	$(item).attr('csIndex', index+1);
            });    
        },
        
        getRsAutoComp : function(field){
            var rs=null;

            var div = document.getElementById("RecordSet.LINKAUTOCOMPLETE." + field.getName());
            if (div) {
            	rs = new RecordSet();
            	rs.initFromObj(div);
            }
            return rs;
        },
        
        addToRSResult : function (record, field) {
        	var self = linkAutoComplete;
        	
            var la =  $(field).data("linkAutoComplete");
            var RSRESULT = $(la).data("RSRESULT");


        	var addedToRS = false;
        	if (RSRESULT && !RSRESULT.contains(record)) {
        	    var divResult = RSRESULT.getObj();
        	    if (divResult.innerHTML == "") {
        	        RSRESULT.setFirstRecordIndex(1);
        	        RSRESULT.setCount(1);
        	    }
        	    else {
        	        RSRESULT.incCount();
        	    }

        	    var recordObj = self.createRecordObj(record, field);
        	    divResult.appendChild(recordObj);
        	    RSRESULT.selectOneRecord( RSRESULT.getCount(),true);
        	    addedToRS = true;
          	}
          	return addedToRS;
        },
        
        createRecordObj : function (record, field) {
        	var self = linkAutoComplete;
        	
            var la =  $(field).data("linkAutoComplete");
            var RSRESULT = $(la).data("RSRESULT");

            var fieldLabel = self.getFieldLabel(field.getControl(ControlLink));
          	var row = document.createElement("DIV");
          	row.id = RSRESULT.getId() + ".R" + RSRESULT.getCount();
          	row.setAttribute("csCode", record.getKey());
          	row.setAttribute("csIndex", RSRESULT.getCount());

        	var fieldLabelObj;
          	fieldLabelObj = document.createElement("DIV");
          	fieldLabelObj.id = row.id + ".F1";
          	fieldLabelObj.setAttribute("csName", fieldLabel);
          	if(fieldLabelObj.innerText !== undefined) {
            	fieldLabelObj.innerText = record.getField(fieldLabel).getRealValue();
          	} else {
            	fieldLabelObj.textContent = record.getField(fieldLabel).getRealValue();
          	}

          	row.appendChild(fieldLabelObj);

          	return row;
        },
        
        removeRcrd : function (eltSpan) {
        	var self = linkAutoComplete;
        	
        	//init RecordSet RSRESULT if first action is remove
        	self.initFromObj(eltSpan);
        	
        	var la = $(eltSpan.parentNode).children(".link_autoComplete");
        	var field =  la.data("field");
        	       	

            var RSRESULT = $(la).data("RSRESULT");

            var csindex = eltSpan.getAttribute("csIndex");

            eltSpan.parentNode.removeChild(eltSpan);
            var controllink = field.getControl(ControlLink);
            field.setCurrentControl(controllink );
            if(field.isMulti()) {
                var d = RSRESULT.getRecord(csindex).getObj();
                d.parentNode.removeChild(d);
                self.reinit(field);
                RSRESULT.decCount();
                RSRESULT.setFirstRecordIndex(1);
                field.setControlValue(RSRESULT);
            } else {
                field.setControlValue('');
            }
        },
        
        
        setFocus : function (obj) {
        	$(obj).children(".link_autoComplete").focus();
        }


};



function link_autocomplete_computeVisibleValue(field, newValue){
    field.refresh();
}














