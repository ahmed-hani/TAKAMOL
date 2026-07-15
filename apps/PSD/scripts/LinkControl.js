
function LinkControl(window,document)
{
	this.ownerWin 	= window;
	this.ownerDoc 	= document;
	this.obj  		= null;
	this.values  	= null;
	this.ctrlType 	= "";
	this.linkType	= "";
	this.translatedName	= "";
	this.isMand		= "";
	this.name		= "";
	this.language	= "";
	this.objectValue 	= "";
	this.readonly 	= "";
	this.DBName 	= "";
	this.TableName 	= "";
	this.SrcFields 	= "";
	this.ReturnField 	= "";
	this.filleddata	= "";
	this.Default = "";
	this.filterOption  	= null;
	this.allowClear = "";
	this.tags = "";
	this.newOption="";
	
}


LinkControl.prototype.setFilterOption=function(value)
{
	this.filterOption = value;
}

LinkControl.prototype.setFilterQuery=function(value)
{
	this.filterQuery = value;
}

LinkControl.prototype.setDefault=function(value)
{
	this.Default = value;
}

LinkControl.prototype.setObjectValue=function(value)
{
	this.objectValue = value;
}

LinkControl.prototype.setreadonly=function(value)
{
	this.readonly = value;
}

LinkControl.prototype.setTranslatedName=function(value)
{
	this.translatedName = value;
}

LinkControl.prototype.setLanguage=function(value)
{
	this.language = value;
}

LinkControl.prototype.setName=function(value)
{
	this.name=value;
}

LinkControl.prototype.setId=function(value)
{
	this.obj=value;
}

LinkControl.prototype.setIsMand=function(value)
{
	this.isMand=value;
}

LinkControl.prototype.setValues=function(value)
{
	this.values=value;
}

LinkControl.prototype.setCtrlType=function(value)
{
	this.ctrlType=value;
}

LinkControl.prototype.setLinkType=function(value)
{
	this.linkType=value;
}

LinkControl.prototype.setDBName=function(value)
{
	this.DBName=value;
}

LinkControl.prototype.setTableName=function(value)
{
	this.TableName=value;
}

LinkControl.prototype.setSrcFields=function(value)
{
	this.SrcFields=value;
}

LinkControl.prototype.setReturnField=function(value)
{
	this.ReturnField=value;
}

LinkControl.prototype.setFilleddata=function(value)
{
	this.filleddata=value;
}


LinkControl.prototype.setAllowClear=function(value)
{
	this.allowClear=value;
}


LinkControl.prototype.setTags=function(value)
{
	this.tags=value;
}

LinkControl.prototype.setNewOption=function(value)
{
	this.newOption=value;
}




LinkControl.prototype.initiate=function()
{
	var tr = document.createElement("tr");
	tr.id="tr_"+this.name;
	
	 var td1 = document.createElement("td")
	 tr.append(td1);
	 var span = document.createElement("span");
	 span.setAttribute("class","title_span");
	 
	 span.innerHTML=this.translatedName;
	 td1.append(span);
	 
		if(this.isMand =="1")
		{
			var man = document.createElement("span");
			man.setAttribute("class","sp_mandatory");
			man.innerHTML="*";
			td1.append(man)
		}
		
		
	var td2 = document.createElement("td");
	tr.append(td2);
	td2.className ="custom-td";
	
	var singleInput = document.createElement("select");
	singleInput.setAttribute("type","text");
	singleInput.setAttribute("isMand",this.isMand);
	/*Added By Mohammad*/
	singleInput.setAttribute("data-allow-clear", this.allowClear);
	singleInput.setAttribute("data-tags", this.tags);
	/*singleInput.setAttribute("data-close-on-select", this.allowClear);*/
	/*singleInput.setAttribute("data-new-option", this.newOption);*/
	
	singleInput.id=this.name;
	singleInput.className = "slelecttoCustomClass";
	td2.append(singleInput);
	
	this.ownerWin.document.getElementById(this.obj).append(tr);
	
	if(this.linkType == "combo" )
	{
		var values = this.values!=null?this.values:"";
		for(k in values)
		{
			for(var j in values[k])
			{
				var option = document.createElement("option");
				option.value=j;
				option.innerHTML=values[k][j];
				
				
				if(j == this.filleddata )
				{
					$("#"+this.name).append("<option selected value='"+j+"'>"+values[k][j]+"</option>");
					$("#"+this.name).trigger('change.select2');
				}

				singleInput.append(option);
			}
		}
		if(!this.filleddata)
		{
			if(this.Default)
			{
				$("#"+this.name).append("<option selected value='"+this.Default+"'>"+values[this.Default]+"</option>");
				$("#"+this.name).trigger('change.select2');
			}
		}
	}
	else if(this.ctrlType == "list")
	{
		var values = this.values!=null?this.values:"";
			for(var j in values)
			{
				var option = document.createElement("option");
				option.value=j;
				option.innerHTML=values[j];
				
				
				if(j == this.filleddata )
				{
					$("#"+this.name).append("<option selected value='"+j+"'>"+values[j]+"</option>");
					$("#"+this.name).trigger('change.select2');
				}
				else {
					singleInput.append(option);
				}
			}
		if(!this.filleddata)
		{
			if(this.Default)
			{
				$("#"+this.name).append("<option selected value='"+this.Default+"'>"+values[this.Default]+"</option>");
				$("#"+this.name).trigger('change.select2');
			}
		}
	}
	else if(this.linkType == "autocomplete")
	{
		debugger;
		initializeSelectLink(this.name,this.DBName,this.SrcFields,this.ReturnField,this.TableName,this.filterOption);
		if(this.filleddata)
		{
			var values = this.values!=null?this.values:"";
			$("#"+this.name).append("<option selected value='"+this.filleddata+"'>"+values[this.filleddata]+"</option>");
			$("#"+this.name).trigger('change.select2');
		}
		else if(this.Default)
		{
			var values = this.values!=null?this.values:"";
			$("#"+this.name).append("<option selected value='"+this.Default+"'>"+values[this.Default]+"</option>");
			$("#"+this.name).trigger('change.select2');
		}
	}
	if(this.readonly == 'true')
	{
		singleInput.disabled = true;
	}
}

function initializeSelectLink(id,DBName,SrcFields,ReturnField,TableName,filterOption)
{
	var rtlVal = "rtl";
	var operator  =  '';
	var mainField =  '';
	var linkField =  '';
//	var select 	= "SELECT "+SrcFields+","+ReturnField+" FROM "+TableName;
	
//	var filter	= "";
	if(filterOption != null)
	{
		operator  =  filterOption.operator;
		mainField =  filterOption.mainField;
		linkField =  filterOption.linkField;
	}
	
//	if(filter != "")
//	{
//		select = select + filter;
//	}
	$("#"+id).select2({
        minimumInputLength: 3,
        dir: rtlVal,
        ajax: { 
            url: "CTSC?C=GetLinkComboData",
    		dataType: "json",
    		delay: 250,
    		data: function (params) {
    			debugger;
                var query = {
                        search: params.term,
                        page: params.page || 1,
                        SrcFields:SrcFields,
                        ReturnField:ReturnField,
                        DBName:DBName,
                        TableName:TableName,
                        operator:operator,
                        linkField:linkField,
                        filterQuery:filterQuery!=null?filterQuery:"",
                        mainField:mainField!=null?document.getElementById(mainField).value:""
                      } 
                      return query;
                    }
    		,
    		cache: true ,
    		async:   false,
    		params: { contentType: 'application/json; charset=utf-8' },
    		processResults: function (result) { 
    			debugger;
                var valuesObj 	= [];
                for (var i = 0; i < result.length ; i++) 
                {
                	valuesObj.push({ id: result[i].rtrnfld, text: result[i].srcfld});
                }
                return { results: valuesObj };
            },
        }
    });

}
