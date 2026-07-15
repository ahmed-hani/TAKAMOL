Ext.onReady(function(){

    Ext.QuickTips.init();

    // turn on validation errors beside the field globally
	
	var fm = Ext.form;
  
	
    var formPanel = new Ext.FormPanel({
        labelWidth: 165, // label settings here cascade unless overridden
        
		 frame:true,
        //title: '${tr.adddata}',
        bodyStyle:'padding:5px 5px 0',
        width: 450,
		//collapsible : true,
        defaults: {width: 230},
        defaultType: 'textfield',
        items: [<list fmroot.el.Fields.DataStructureImpl as field><if field.fieldName._text != "DSDKEY">{
				id:'${field.id._text}',
                fieldLabel: '${field.fieldName._text}',
                name: '${field.fieldName._text}',
                allowBlank: <if field.mandatory._text == "0" >true <else> false</if>,
				xtype:  <if field.fieldType._text == "DATE">'datefield'<elseif field.fieldType._text == "NUMERIC"> 'numberfield' <else> 'textfield'</if>
            }<if field_has_next>,</if></if></list>
        ],

        buttons: [{
            text: '${tr.SaveNAdd}',
			iconCls: 'icon_add',
			handler : function(){
                var RecordXml = '';
					   RecordXml = '<?xml version="1.0" encoding="UTF-8"?>\n';
					   RecordXml += "<root _type='user'>\n";
					        RecordXml += "<record>\n";
							<list fmroot.el.Fields.DataStructureImpl as field><if field.fieldName._text!="DSDKEY">
							if( formPanel.getForm().findField('${field.id._text}').getValue().length < 1&& "${field.fieldName._text}"!="DSDKEY" && "${field.mandatory._text}" =='1'){
								Ext.MessageBox.show({
													   title:'${tr.WrongInput}',
													   msg: '${tr.FiedIsMandatory} : '+"${field.fieldName._text}",
													   buttons:  Ext.MessageBox.OK,
													   icon: Ext.MessageBox.ERROR
													   });
													   return;
					        }
							else if((formPanel.getForm().findField('${field.id._text}').getValue().length < "${field.sizeMin._text}" || formPanel.getForm().findField('${field.id._text}').getValue().length > "${field.sizeMax._text}")&& ("${field.fieldName._text}" =="date")){
							     Ext.MessageBox.show({
													   title:'${tr.WrongInput}',
													   msg: '${tr.DataHasToBeBetween} : ${field.sizeMin._text} ${tr.And} ${field.sizeMax._text} ${tr.OfLength}',
													   buttons:  Ext.MessageBox.OK,
													   icon: Ext.MessageBox.ERROR
													   });
													   return;
							}
							else{
							  <if field.fieldName._text != "DSDKEY">
					            RecordXml += '<${field.fieldName._text} fieldName="${field.fieldName._text}" dataType="${field.fieldType._text}">'+formPanel.getForm().findField('${field.id._text}').getValue().toString()+'</${field.fieldName._text}>\n';
							  </if>
							}							  
						  </if></list>
						   RecordXml +='<DSDKEY fieldName="DSDKEY" dataType="ALPHANUMERIC"></DSDKEY>\n';
							RecordXml += "</record>\n";
					   RecordXml += "</root>\n";
					var form = document.forms.fieldform;
						form.XMLData.value = RecordXml;
						form.submit();
            }
        },{
            text: '${tr.SaveNExit}',
			iconCls: 'icon_submit',
			handler : function(){
                var RecordXml = '';
					   RecordXml = '<?xml version="1.0" encoding="UTF-8"?>\n';
					   RecordXml += "<root _type='user'>\n";
					        RecordXml += "<record>\n";
							<list fmroot.el.Fields.DataStructureImpl as field><if field.fieldName._text!="DSDKEY">
							if( formPanel.getForm().findField('${field.id._text}').getValue().length < 1&& "${field.fieldName._text}"!="DSDKEY" && "${field.mandatory._text}" =='1'){
								Ext.MessageBox.show({
													   title:'${tr.WrongInput}',
													   msg: '${tr.FiedIsMandatory} : '+"${field.fieldName._text}",
													   buttons:  Ext.MessageBox.OK,
													   icon: Ext.MessageBox.ERROR
													   });
													   return;
					        }
							else if((formPanel.getForm().findField('${field.id._text}').getValue().length < "${field.sizeMin._text}" || formPanel.getForm().findField('${field.id._text}').getValue().length > "${field.sizeMax._text}")&& ("${field.fieldName._text}" =="date")){
							     Ext.MessageBox.show({
													   title:'${tr.WrongInput}',
													   msg: '${tr.DataHasToBeBetween} : ${field.sizeMin._text} ${tr.And} ${field.sizeMax._text} ${tr.OfLength}',
													   buttons:  Ext.MessageBox.OK,
													   icon: Ext.MessageBox.ERROR
													   });
													   return;
							}
							else{
							  <if field.fieldName._text != "DSDKEY">
					            RecordXml += '<${field.fieldName._text} fieldName="${field.fieldName._text}" dataType="${field.fieldType._text}">'+formPanel.getForm().findField('${field.id._text}').getValue().toString()<if fmroot.el.rootXML.SaveMode._text =="DataBase">.replace(/'/g, "\'\'")</if>+'</${field.fieldName._text}>\n';
							  </if>
							}							  
						  </if></list>
						   RecordXml +='<DSDKEY fieldName="DSDKEY" dataType="ALPHANUMERIC"></DSDKEY>\n';
							RecordXml += "</record>\n";
					   RecordXml += "</root>\n";
					var form = document.forms.fieldform;
						form.XMLData.value = RecordXml;
						form.action.value = "updateData";
						form.Template.value  = "apps/everlinked/templates/datastructure/showAndUpdate.htm";						
						form.submit();
            }
        }]
    });

    formPanel.render(document.body);

  });