	
Ext.onReady(function(){
    Ext.QuickTips.init();

   
    // shorthand alias
    var fm = Ext.form;
	
	function goToCreateTable(tableName , tableId){
		vURL = "ShowPage?Service=DataStructure&action=createAndModify&SpaceId=${SpaceId}&tableId="+tableId+"&tableName="+tableName+"&Template=apps/everlinked/templates/datastructure/createAndModify.htm";
		window.open(vURL, "_self");
   }
	
	var xmlDS="<?xml version='1.0' encoding='ISO-8859-1'?>"
		xmlDS +="<fields>"
		<list fmroot.el.fields.field as f>
				xmlDS += "<field>"
				xmlDS += "<fieldName>${f.fieldName._text}</fieldName>";
				xmlDS += "<fieldType>${f.fieldType._text}</fieldType>";
				xmlDS += "<sizeMin>${f.sizeMin._text}</sizeMin>";
				xmlDS += "<sizeMax>${f.sizeMax._text}</sizeMax>";
				xmlDS += "<mandatory>${f.mandatory._text}</mandatory>";
				xmlDS += "</field>"
		</list>
		xmlDS +="</fields>";
	
	var tableNames = "";
	<list fmroot.el.xmltables.table as table>
			tableNames+= ' ${table._text} ';
	</list>
	
    // custom column plugin example
    var checkColumn = new Ext.grid.CheckColumn({
       header: "${tr.Mandatory}",
	   hideable : false, 
       dataIndex: 'mandatory',
	   menuDisabled : true,
       width: 70
    });
	
	var comboListData = new Ext.data.SimpleStore({
        fields: ['val','desc'],
        data : [['ALPHANUMERIC','ALPHANUMERIC'],['NUMERIC','NUMERIC'],['DATE','DATE']]
     });
	 
	 var tableComboListData = new Ext.data.SimpleStore({
        fields: ['val','desc'],
        data : [
					['--newtable--','-- ${tr.NewTable} --']
					<list fmroot.el.xmltables.table as table>
				   ,['${table.@id._text}','${table._text}']
				   </list>
			   ]
     });
	 
	var comboBox = new Ext.form.ComboBox({
					   typeAhead: true,
                       triggerAction: 'all',
					   store: tableComboListData,
					   mode : 'local',
					   lazyRender:true,
					   valueField: 'val',
					   editable:false,
					   displayField: 'desc',
					   listClass: 'x-combo-list-small',
					   listeners :{ 
						'select':function(combo, record, idx){
								    var tableName = combo.getRawValue();
									var tableId   = combo.getValue();
									if(combo.getValue() == "--newtable--"){
										tableName  = "";
										tableId    = "";
									}
									 goToCreateTable(tableName , tableId);
                                }
                       } 
				});
				
	 
    // the column model has information about grid columns
    // dataIndex maps the column to the specific data field in
    // the data store (created below)
    var cm = new Ext.grid.ColumnModel([{
           id:'fieldName',
           header: "${tr.FieldName}",
           dataIndex: 'fieldName',
           width: 160,
		   menuDisabled : true,
		   sortable: true,
		   hideable : false,
		   renderer:function renderLast(value, p, r){
                        return  Ext.util.Format.htmlEncode(value);
                    },
		   editor: new fm.TextField({
						allowBlank: false
			              })
        },{
           header: "${tr.FieldType}",
           dataIndex: 'fieldType',
           id: 'fieldType',
           width: 130,
		   menuDisabled : true,
		   hideable : false, 
			editor: new Ext.form.ComboBox({
					   typeAhead: true,
                       triggerAction: 'all',
					   store: comboListData,
					   mode : 'local',
					   lazyRender:true,
					   valueField: 'val',
					   displayField: 'desc',
					   listClass: 'x-combo-list-small'
				   
				})
		},{
           header: "${tr.SizeMin}",
           dataIndex: 'sizeMin',
           id: 'sizeMin',
		   menuDisabled : true,
           width: 90,
		   hideable : false, 
           align: 'center',
           editor: new fm.NumberField({
               allowBlank: false,
               allowNegative: false
           })
        },{
           header: "${tr.SizeMax}",
           dataIndex: 'sizeMax',
           id: 'sizeMax',
           width: 90,
		   menuDisabled : true,
		   hideable : false, 
           align: 'center',
           editor: new fm.NumberField({
               allowBlank: false,
               allowNegative: false
           })
          }, checkColumn ,{
           header: "<img src='apps/everlinked/images/delete.gif'>",
           dataIndex: 'deletefield',
		   id: 'deletefield',
           width: 40,
		   menuDisabled : true,
		   hideable : false,
		   hidden:<if fmroot.el.updated._text == "disableUpdate"> true <else> false</if>,		   
           align: 'center',
		   sortable: false,
		   hidden:<if fmroot.el.@right._text =="2" || fmroot.el.@right._text =="1"> false <else> true</if>,
		   resizable: true,
		   renderer: function(data,metadata,record,rowIndex) {
			return data + '<img src="apps/everlinked/images/delete.gif" onmouseover="this.style.cursor=\'pointer\'; " border=0 >';
					}
          }
    ]);

	<if !(fmroot.el.@right._text =="2" || fmroot.el.@right._text =="1")>
		<list fmroot.el.rootXML.Fields.DataStructureImpl as field> 
			cm.setEditable(cm.findColumnIndex("${field.fieldName._text}"), false);
		</list>
	</if>
    // by default columns are sortable
    cm.defaultSortable = true;

    // this could be inline, but we want to define the DataStructure record
    // type so we can add records dynamically
    var Field = Ext.data.Record.create([
           {name: 'fieldName', type: 'string'},
           {name: 'fieldType', type: 'string'},
           {name: 'sizeMin',  type: 'int'},
           {name: 'sizeMax',  type: 'int'},         
           {name: 'mandatory', type: 'bool'},
           {name: 'deletefield', type: 'auto'}
      ]);

    // create the Data Store
	if (window.ActiveXObject)
			{
				var doc=new ActiveXObject("Microsoft.XMLDOM");
				doc.async="false";
				doc.loadXML(xmlDS);
			}
			//load XML string code for Mozilla, Firefox, Opera, etc.
			else
			{
				var parser=new DOMParser();
				var doc=parser.parseFromString(xmlDS,"text/xml");
			}
				
        //url: 'apps/everlinked/scripts/datastructure/Fields.xml',
		xmlObject = doc.documentElement;
	
   var store = new Ext.data.Store({
        // load using HTTP
		
		proxy: new Ext.data.MemoryProxy(xmlObject),
        // the return will be XML, so lets set up a reader
        reader: new Ext.data.XmlReader({
               // records will have a "DataStructureImpl" tag
               record: 'field'
           }, Field),
			
        sortInfo:{field:'fieldName', direction:'ASC'}
    });
	
    var grid = new Ext.grid.EditorGridPanel({
        store: store,
        cm: cm,
        renderTo: 'editor-grid',
        width:600,
        height:500,
        //autoExpandColumn:'common',
       // title:'${tr.createAndModify}',
       frame:true,
        plugins:checkColumn,
		//collapsible: true,
        clicksToEdit:1,

        tbar: [{
            text: "${tr.AddNewRow}",
			iconCls: 'icon_add',
			disabled: <if fmroot.el.updated._text == "disableUpdate"> true <else> false</if>,
			handler : function(){
                var p = new Field({
                    fieldName: '',
                    fieldType: 'ALPHANUMERIC',
                    sizeMin: 0,
                    sizeMax: 30,
                    mandatory: false,
					deletefield: ''
                });
                grid.stopEditing();
                store.insert(store.getCount(), p);
                grid.startEditing(store.getCount() - 1, 0);
            }
        
        },{
            text: "${tr.Submit}",
			iconCls: 'icon_submit',
			id : 'btnsubmit',
			disabled: <if fmroot.el.updated._text == "disableUpdate"> true <else> false</if>,
            handler : function(){
			
			var tableName;
			var bTableAccepted;
					  Ext.Msg.prompt('TableName', '${tr.TableName}:', function(btn, text){
						 if (btn == 'ok'){
							tableName = text.replace(/^\s+|\s+$/g,"");
							
							if( tableName.length > 0 <if fmroot.el.updated._text != "disableUpdate"> && isTableValidated(tableName) == "true" </if>){
								  bTableAccepted = "true";
								  var count  = store.getCount();
								  var RecordsXml = '';
								   RecordsXml = '<?xml version="1.0" encoding="UTF-8"?>\n';
								   RecordsXml += "<root _type='user'>\n";
								   RecordsXml += "<tablename>"+tableName+"</tablename>\n";;
								   if(count==0){
									Ext.MessageBox.show({
																   title:"${tr.WrongInput}",
																   msg: "${tr.YouDidNotEnterAnyData}",
																   buttons:  Ext.MessageBox.OK,
																   icon: Ext.MessageBox.ERROR
																   });
									return;
								   }
								   var fieldsNames="";
								   for(var i = 0 ; i < count; i++){
										RecordsXml += "<record>\n";
										if(!(store.getAt(i).get('fieldName').length==0||store.getAt(i).get('fieldName')==null)){
										RecordsXml += "<fieldName><![CDATA["+store.getAt(i).get('fieldName')+"]]></fieldName>\n";
											if( fieldsNames.match("%"+store.getAt(i).get('fieldName')+"%")!=null){
											Ext.MessageBox.show({
																   title:"${tr.WrongInput}",
																   msg: "${tr.YouEnteredTwoFieldsWithTheSameName}\n",
																   fn: setFocus.createCallback(i,"fieldName"),
																   buttons:  Ext.MessageBox.OK,
																   icon: Ext.MessageBox.ERROR
																   });
												return;
											}
										fieldsNames = fieldsNames + "%"+store.getAt(i).get('fieldName')+ "%";
										if(store.getAt(i).get('fieldName').replace(/^\s+|\s+$/g,"").indexOf(' ') > 0 ){
											 Ext.MessageBox.show({
																   title:"${tr.WrongInput}",
																   msg: "${tr.TheSpaceIsNotAcceptableInThisField}\n",
																   buttons:  Ext.MessageBox.OK,
																   fn: setFocus.createCallback(i,"fieldName"),
																   icon: Ext.MessageBox.ERROR
																   });
																   return;
										}else if(store.getAt(i).get('fieldName').replace(/^\s+|\s+$/g,"").indexOf("'") > 0){
										Ext.MessageBox.show({
																   title:"${tr.WrongInput}",
																   msg: "${tr.InvalidCharacter}: \' \n",
																   buttons:  Ext.MessageBox.OK,
																   fn: setFocus.createCallback(i,"fieldName"),
																   icon: Ext.MessageBox.ERROR
																   });
																   return;
										}else if(store.getAt(i).get('fieldName').replace(/^\s+|\s+$/g,"").indexOf("\"") > 0){
										Ext.MessageBox.show({
																   title:"${tr.WrongInput}",
																   msg: "${tr.InvalidCharacter}: \" \n",
																   buttons:  Ext.MessageBox.OK,
																   fn: setFocus.createCallback(i,"fieldName"),
																   icon: Ext.MessageBox.ERROR
																   });
																   return;
										}else if(store.getAt(i).get('fieldName').replace(/^\s+|\s+$/g,"").length > 25){
										Ext.MessageBox.show({
																   title:"${tr.WrongInput}",
																   msg: "${tr.LengthOfAFieldIsTooLong} \n",
																   buttons:  Ext.MessageBox.OK,
																   fn: setFocus.createCallback(i,"fieldName"),
																   icon: Ext.MessageBox.ERROR
																   });
																   return;
										}else if(store.getAt(i).get('sizeMin') > store.getAt(i).get('sizeMax') ){
										Ext.MessageBox.show({
																   title:"${tr.WrongInput}",
																   msg: "${tr.SizeMinIsGreaterThanSizeMax} \n",
																   buttons:  Ext.MessageBox.OK,
																   fn: setFocusSizeMin.createDelegate(this,i,true),
																   icon: Ext.MessageBox.ERROR
																   });
																   return;
										}
										RecordsXml += "<fieldType>"+store.getAt(i).get('fieldType')+"</fieldType>\n";
										RecordsXml += "<sizeMin>"+store.getAt(i).get('sizeMin')+"</sizeMin>\n";
										RecordsXml += "<sizeMax>"+store.getAt(i).get('sizeMax')+"</sizeMax>\n";
										RecordsXml += "<mandatory>"+store.getAt(i).get('mandatory')+"</mandatory>\n";
										RecordsXml += "</record>\n";
									}
									else{
										Ext.MessageBox.show({
																   title:"${tr.WrongInput}",
																   msg: "${tr.FieldIsMandatory} : "+"${tr.FieldName}",
																   buttons:  Ext.MessageBox.OK,
																   fn: setFocus.createCallback(i,"fieldName"),
																   icon: Ext.MessageBox.ERROR
																   });
																   return;
									}}
									RecordsXml += "</root>\n";
									var form = document.forms.fieldform;
									form.fieldXML.value = RecordsXml;
									form.submit();
									
								}else if (tableName.length == 0){
									Ext.Msg.alert('${tr.Alert}', '${tr.WrongTableName}');
							    }else{
									Ext.Msg.alert('${tr.Alert}', '${tr.TableAlreadyExists} ${tr.Or} ${tr.WrongTableName}');
							    }
							}
						}
				)
             }
            },{
            text: "${tr.Reset}",
			iconCls: 'icon_refresh',
			disabled: false,
			handler : function(){
						var vURL = "ShowPage?Service=DataStructure&action=createAndModify&SpaceId=${SpaceId}&tableName=${fmroot.el.tableName._text}&Template=apps/everlinked/templates/datastructure/createAndModify.htm";
						window.open(vURL, "_self");
					}
            },{
            text: "${tr.Drop}",
			iconCls: 'icon_delete',
			disabled: <if (fmroot.el.@right._text =="2" || fmroot.el.@right._text =="1")&& fmroot.el.fields.field> false <else> true</if>,
			handler : function(){
               Ext.MessageBox.show({
				   title:"${tr.DropTable}",
				   msg: "${tr.AreYouSureYouWantTodropTable}?",
				   buttons: Ext.MessageBox.YESNO,
				   fn: dropTable.createDelegate(this),
			       icon: Ext.MessageBox.QUESTION
				   }); 
            }
        
			},{
					text: " &nbsp;&nbsp; <b>${tr.Tables}</b> :",
					disabled: false
			},comboBox
			<if fmroot.el.tableName >,
				{
					text: " &nbsp;&nbsp;&nbsp;| ${fmroot.el.tableName._text}",
					disabled: true
				}
			</if>
	 ]
    });	
	
    store.load();
	store.filterBy(function myfilter(record) {
	    if(record.get("fieldName").toString() == "DSDKEY"){
			return false;
		} else {
			return true;
		}
	});
	
		
	function dropTable(btn){
	 if(btn == "yes"){
		   var form = document.forms.dropTable;
	    	   form.submit();
		}
    };
	 
	   
	grid.on("cellclick", function(grid, rowIndex, column, e) {
		var colIndx = grid.getColumnModel().getDataIndex(column);
		if(colIndx =="deletefield"){
				Ext.MessageBox.show({
				   title:"${tr.DeleteRow}",
				   msg: "${tr.AreYouSureYouWantToDeleteRow}?",
				   buttons: Ext.MessageBox.YESNO,
				   fn: deleterow.createDelegate(this,rowIndex,true),
			       icon: Ext.MessageBox.QUESTION
				   });
		}
	});
	
	grid.on("afteredit", handlefunc , this); 
		
		function handlefunc(e){
			if(e.field == "sizeMax"){
				if(e.record.get("fieldType") == "DATE"){
					e.record.set("sizeMax" , "100");
				}
			}else if(e.field == "fieldType"){
				if(e.value == "DATE"){
					e.record.set("sizeMax" , "100");
				}
				else{
					e.record.set("sizeMax" , "30");
				}
			}else if(e.field =="fieldName"){
			var iChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz_1234567890";
			  for (var i = 0; i < iChars.length; i++) {
				if (iChars.indexOf(e.record.get("fieldName").charAt(i)) == -1) 
				{
				Ext.MessageBox.show({
				   title:"${tr.WrongInput}",
				   msg: "${tr.TheFieldName} :"+ e.record.get("fieldName") +" ${tr.NotAccepted.}",
				   buttons: Ext.MessageBox.OK,
			       icon: Ext.MessageBox.ERROR
				   });
				   e.record.set("fieldName" , "");
				return;
					}
				 }	
				 }
		};
		
		function IsSpecialChar(e)	{
             var nbr = (window.event)?event.keyCode:e.which;
             if(nbr == 32 || nbr == 39)
                             return true;
             return false;
		};
	
	function deleterow(btn , e , n){
	 if(btn == "yes"){
	       	store.remove(store.getAt(n));
		}
    };
	
	function setFocus(btn , e , rowIndex){
		   grid.startEditing(btn, grid.getColumnModel().findColumnIndex('fieldName'));
	 };
	 
	 function setFocusSizeMin(btn , e , rowIndex){
		   grid.startEditing(rowIndex, grid.getColumnModel().findColumnIndex('sizeMin'));
	 };
	 
	 function filterIncomingData(record){
		return true;
	 }

});
function isTableValidated(tableName){
  
		var iChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz_1234567890";
		var bReturn = "true";
		
		for (var i = 0; i < tableName.length; i++) {
			if (iChars.indexOf(tableName.charAt(i)) == -1) {
				bReturn =  "false";
			}
		}
		
		var tableNames = "";
		<list esportlet.eldatastructure.xmltables.table as table>
				tableNames+= ' ${table._text} ';
		</list>
		
		if(bReturn == "true"){
			if(tableNames.indexOf(" " +tableName+" ") > 0){
				bReturn =  "false";
			}
		}
	return bReturn;
  };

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