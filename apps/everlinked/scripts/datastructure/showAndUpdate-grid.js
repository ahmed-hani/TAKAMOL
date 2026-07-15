
Ext.onReady(function(){
    Ext.QuickTips.init();

    var fm = Ext.form;
	
var xmlDS="<?xml version='1.0' encoding='ISO-8859-1'?>"
	xmlDS +="<records>"
	<list fmroot.el.records.record as record>
			xmlDS += "<record>"
			xmlDS += "<DS-DKEY>${record.@DSDKEY._text}</DS-DKEY>";
				<list record._children as c>
					xmlDS += "<${c.@fieldName._text}><![CDATA["+Ext.util.Format.htmlDecode(ESdecode('${c.@jsValue._text}'))+"]]></${c.@fieldName._text}>";
				</list>
			xmlDS += "</record>"
	</list>
	xmlDS +="</records>";
    // the column model has information about grid columns
    // dataIndex maps the column to the specific data field in
    // the data store (created below)
    var cm = new Ext.grid.ColumnModel([
	<list fmroot.el.fields.field as field>  
	            {
				   id:'DS-DKEY',
				   header: 'DS-DKEY',
				   dataIndex: 'DS-DKEY',
				   hidden:true,
				   hideable : false,
				   editor: new fm.TextField({
					   allowBlank: false
				   })
			    },
				{ 
				
			   id:"${field.fieldName._text}",
			   header: ESdecode("${field.fieldName._text}"),
			   dataIndex: ESdecode("${field.fieldName._text}"),
			    <if field.fieldType._text != "DATE" && field.fieldType._text != "NUMERIC">
				   renderer:function(data,metadata,record,rowIndex){
							return Ext.util.Format.htmlDecode(data);
				   },
			   </if>
			   hideable : <if field.mandatory._text == "0" >true <else> false </if>,
			   <if field.fieldType._text == "ALPHANUMERIC">
			    width: <if field.sizeMax._plaintext?number &gt; 50> 300 <else>"${field.sizeMax._text}" * 5</if>,
			    editor: new fm.TextField({
				   allowBlank: <if field.mandatory._text == "0" >true <else> false</if>
			   })}</if>
			   <if field.fieldType._text == "NUMERIC">
			    width: <if field.sizeMax._plaintext?number &gt; 50> 300 <else>"${field.sizeMax._text}" * 5</if>,
				editor: new fm.NumberField({
				   allowBlank: <if field.mandatory._text == "0" >true <else> false</if>,
				   allowNegative: true
			   })}</if>
			   <if field.fieldType._text == "DATE">
			       width: 125,
				   editor: new Ext.form.DateField({format: 'd/m/Y'}),
				   renderer:function renderLast(value, p, r){ 
						
						if(typeof(value)=="string"){
							return ESdecode(value);
						}else{
						var dt = new Date(ESdecode(value));
						return dt.format('d/m/Y');
						}
				   }
				}</if>
			, </list> 
			{
           header: "<img src='apps/everlinked/images/delete.gif'>",
           dataIndex: 'deleterecord',
		   id:'deleterecord',
           width: 40,
           align: 'center',
		   sortable: false,
		   resizable: true,
		   hideable : false,
		   hidden:<if fmroot.el.@right._text =="2" || fmroot.el.@right._text =="1"> false <else> true</if>,
		   renderer: function(data,metadata,record,rowIndex) {
			return data + '<img src="apps/everlinked/images/delete.gif" onmouseover="this.style.cursor=\'pointer\'; " border=0 >';
					}

          }]);
		
    
	<if !(fmroot.el.@right._text =="2" || fmroot.el.@right._text =="1")>
		<list fmroot.el.fields.field as field> 
			cm.setEditable(cm.findColumnIndex(ESdecode("${field.fieldName._text}")), false);
		</list>
	</if>
	// by default columns are sortable
    cm.defaultSortable = true;
    cm.setEditable(cm.findColumnIndex("DS-DKEY"), false);
    // this could be inline, but we want to define the DataStructure record
    // type so we can add records dynamically
    var Field = Ext.data.Record.create([
	{name: 'DS-DKEY', type: 'int', sortType: 'asInt'},
	<list fmroot.el.fields.field as field>
           {name: ESdecode('${field.fieldName._text}'), <if field.fieldType._text == "date">mapping: 'availability', </if> type: <if field.fieldType._text =="date"> 'date' <elseif field.fieldType._text =="NUMERIC"> 'float'  <else> 'string' </if>},
    </list>
	{name: 'deleterecord', type: 'auto'}
      ]);
	  
    // create the Data Store
	if (window.ActiveXObject)
			{
				var doc=new ActiveXObject("Microsoft.XMLDOM");
				doc.async="false";
				//doc.loadXML(ESdecode(document.getElementById('xmlRecords').value.replace(/;esquot;/g,"\'")));
				doc.loadXML(xmlDS);
			}
			//load XML string code for Mozilla, Firefox, Opera, etc.
	else
			{					
				var parser=new DOMParser();
				//var doc=parser.parseFromString(ESdecode(document.getElementById('xmlRecords').value.replace(/;esquot;/g,"\'")),"text/xml");
				var doc=parser.parseFromString(xmlDS,"text/xml");
			}
		xmlObject = doc.documentElement;
	
     var store = new Ext.data.Store({
      
		
		proxy: new Ext.data.MemoryProxy(xmlObject),
        // the return will be XML, so lets set up a reader
        reader: new Ext.data.XmlReader({
               // records will have a "record" tag
               record: 'record'
           }, Field),
	    sortInfo:{field:'DS-DKEY', direction:'DESC',sortType: 'asInt'}
    });
	
	function refreshStore(store){
		var recordCount = store.getCount();
		var record;
		for(var i = 0 ; i < recordCount ; i++){
			 record = store.getAt(i);
			 record.set('DS-DKEY',ESdecode(record.get('DS-DKEY')));
			<list fmroot.el.fields.field as field>
					record.set('${field.fieldName._text}',record.get('${field.fieldName._text}'));
			</list>
		}
	}

	<assign fldcounter = 0>
	<assign gridwidth = 0 >
	<list fmroot.el.fields.field as field>
		<if field.fieldType._text == "DATE">
			<assign gridwidth = 120 + gridwidth>
		<elseif field.sizeMax._plaintext?number &gt; 50>
			<assign gridwidth = 300 + gridwidth> 
		<else>
			<assign gridwidth = field.sizeMax._plaintext?number * 5 + gridwidth>
		</if>
		
	</list>
	 var grid = new Ext.grid.EditorGridPanel({
        store: store,
        cm: cm,
        renderTo: 'editor-grid',
        width: <if gridwidth?number &lt; 600> 600<else> ${gridwidth} + 42 </if>,
        height:500,
        clicksToEdit:1,
		frame:true,
        tbar: [{
            text: "${tr.addNewRow}",
			iconCls: 'icon_add',
			disabled: <if fmroot.el.@right._text =="2" || fmroot.el.@right._text =="1"> false <else> true</if>,
			handler : function(){
                var p = new Field({
				    <assign fldcounter = fldcounter + 1> 
					<list fmroot.el.fields.field as field>
					 "${field.fieldName._text}": <if field.fieldType._text == "date"> (new Date()).clearTime() <else>''</if> , 
					</list>
					deleterecord: ''
                });
                grid.stopEditing();
                store.insert(0, p);
                grid.startEditing(0, 0);
            }
        },{
            text: "${tr.Submit}",
			iconCls: 'icon_submit',
			disabled: <if fmroot.el.@right._text =="2" || fmroot.el.@right._text =="1"> false <else> true</if>,
			id : 'btnsubmit',
            handler : function(){
					var records = store.getModifiedRecords();;
					var xmlData = '';
					   xmlData = '<?xml version="1.0" encoding="UTF-8"?>\n';
					   xmlData += "<records>\n";
					 for( var i = records.length - 1 ; i >= 0 ; i--){
					 //alert("i :" + i);
					 var recKey = records[i].get('DS-DKEY');
					 if( recKey ){
					    xmlData += "<record DSDKEY=\""+recKey +"\">\n";
					 }else{
					    xmlData += "<record>\n";
					 }
							<list fmroot.el.fields.field as field>
							if( records[i].get(ESdecode("${field.fieldName._text}")).length <1  && "${field.mandatory._text}" =='true'&& (ESdecode("${field.fieldName._text}")!="DS-DKEY")){
								Ext.MessageBox.show({
													   title:"${tr.WrongInput}",
													   msg: "${tr.fieldismandatory} : "+ESdecode("${field.fieldName._text}"),
													   buttons:  Ext.MessageBox.OK,
													   //fn: setFocus.createCallback(i ,ESdecode("${field.fieldName._text}")),
													   icon: Ext.MessageBox.ERROR
													   });
													   return;
					        }
							else if((records[i].get(ESdecode("${field.fieldName._text}")).length < "${field.sizeMin._text}" || records[i].get(ESdecode("${field.fieldName._text}")).length > "${field.sizeMax._text}")&& (ESdecode("${field.fieldName._text}") !="date") && (ESdecode("${field.fieldName._text}")!="DS-DKEY")){
							     Ext.MessageBox.show({
													   title:"${tr.WrongInput}",
													   msg: "${tr.The} ${tr.Value} \""+records[i].get(ESdecode("${field.fieldName._text}"))+"\" ${tr.For} ${tr.The} ${tr.Field:} ${field.fieldName._text} ${tr.Is} ${tr.Wrong}.  ${tr.datahastobebetween} : ${field.sizeMin._text} ${tr.and} ${field.sizeMax._text} ${tr.oflength}",
													   buttons:  Ext.MessageBox.OK,
													   //fn: setFocus.createCallback(i ,ESdecode("${field.fieldName._text}")),
													   icon: Ext.MessageBox.ERROR
													   });
													   return;
							}
							else{
							 xmlData += '<'+ESdecode('${field.fieldName._text} fieldName="${field.fieldName._text}" dataType="${field.fieldType._text}" jsValue="'+escape(Ext.util.Format.htmlEncode(records[i].get(ESencode("${field.fieldName._text}")).toString()))+'"')+'>';
							 <if field.fieldType._text == "DATE">
							 if(typeof(records[i].get(ESdecode("${field.fieldName._text}")))=="string"){
							       xmlData += unescape(records[i].get(ESdecode("${field.fieldName._text}")));
							 }else{
								   xmlData += escape(records[i].get(ESdecode("${field.fieldName._text}")).dateFormat('d/m/Y').toString());
							 }
							<else>
								   xmlData += '<![CDATA['+records[i].get(ESencode("${field.fieldName._text}")).toString()+']]>'
							</if>
							 xmlData +='</'+ESdecode('${field.fieldName._text}')+'>\n';
							}
							</list>
							xmlData += "</record>\n";
					 }
					   xmlData += "</records>\n";
						var form = document.forms.fieldform;
						form.XMLData.value = xmlData;
						//alert(xmlData)
						form.submit();
				    }  
            },{
            text: "${tr.reset}",
			iconCls: 'icon_refresh',
			disabled: false,
			handler : function(){
						var vURL = "ELUtilities?Service=DataStructure&action=showAndUpdate&SpaceId=${SpaceId}&tableName=${ fmroot.el.tablename._text}&TemplateError=apps/everlinked/templates/datastructure/noSpaceTB.htm&Template=apps/everlinked/templates/datastructure/showAndUpdate.htm"
						window.open(vURL, "_self");
					}
            },
			 {
				text: " &nbsp;&nbsp;&nbsp;| ${fmroot.el.tablename._text}",
				disabled: true
			 }
			]
    });
    store.load();
	refreshStore(store);
	store.commitChanges() ;
	store.sort('DS-DKEY','DESC');
	grid.on("cellclick", function(grid, rowIndex, column, e) {
		var colIndx = grid.getColumnModel().getDataIndex(column);
		if(colIndx =="deleterecord"){
				Ext.MessageBox.show({
				   title:"${tr.DeleteRow}",
				   msg: "${tr.AreYouSureYouWantToDeleteRow}?",
				   buttons: Ext.MessageBox.YESNO,
				   fn: deleterow.createDelegate(this,rowIndex,true),
			       icon: Ext.MessageBox.QUESTION
				   });
		}
	});
	
	function deleterow(btn , e , n){
	 if(btn == "yes"){
		   var form = document.forms.deletefield;
		   var dsdkey = store.getAt(n).get("DS-DKEY");
		   if(!dsdkey){
				store.remove(store.getAt(n));
		   }
		   else{
			   form.DSDKEY.value = store.getAt(n).get("DS-DKEY");
			   form.tableName.value = '${fmroot.el.tablename._text}';
			  
			   form.submit();
		   }
		}
    };
	
	function setFocus( rowIndex , colIndex){
		   grid.startEditing(rowIndex, grid.getColumnModel().findColumnIndex(colIndex));
		  
	 };

});


Ext.grid.CheckColumn = function(config){
    Ext.apply(this, config);
    if(!this.id){
        this.id = Ext.id();
    }
    this.renderer = this.renderer.createDelegate(this);
};

Ext.grid.CheckColumn.prototype ={
    init : function(grid){
        this.grid = grid;
        this.grid.on('render', function(){
            var view = this.grid.getView();
            view.mainBody.on('mousedown', this.onMouseDown, this);
        }, this);
    },

    onMouseDown : function(e, t){
        if(t.className && t.className.indexOf('x-grid3-cc-'+this.id) != -1){
            e.stopEvent();
            var index = this.grid.getView().findRowIndex(t);
            var record = this.grid.store.getAt(index);
            record.set(this.dataIndex, !record.data[this.dataIndex]);
        }
    },

    renderer : function(v, p, record){
        p.css += ' x-grid3-check-col-td'; 
        return '<div class="x-grid3-check-col'+(v?'-on':'')+' x-grid3-cc-'+this.id+'">&#160;</div>';
    }
};