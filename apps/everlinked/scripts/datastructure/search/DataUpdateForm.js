Ext.onReady(function(){

    Ext.QuickTips.init();

  
	
	var fm = Ext.form;

  
	
    var formPanel = new Ext.FormPanel({
        labelWidth: 165, 
        
		 frame:true,
        //title: '${tr.adddata}',
        bodyStyle:'padding:5px 5px 0',
        width:"100%" ,
		height:"100%",
		//collapsible : true,
        //defaults: {width: 230},
        defaultType: 'textfield',
        items: [<list fmroot.el.Fields.DataStructureImpl as field><if field.fieldName._text != "DSDKEY">{
				id:'${field.id._text}',
                fieldLabel: '${field.fieldName._text}', 
                name: '${field.fieldName._text}',
				<if field.fieldType._text == "DATE">
				value: ESdecode('${field.fieldvalue._text}'),
				<else>
				value: Ext.util.Format.htmlDecode(ESdecode('${field.fieldvalue._text}').replace(/;esquot;/g,"\'")),
				</if>
				
                allowBlank: <if field.mandatory._text == "0" >true <else> false</if>,
				xtype:  <if field.fieldType._text == "DATE">'datefield'<elseif field.fieldType._text == "NUMERIC"> 'numberfield' <else> 'textfield'</if>
            }<if field_has_next>,</if></if></list>
        ],

        buttons: [{
            text: "${tr.Save}",
			iconCls: 'icon_add',
			handler : function(){
                var RecordXml = '';
					   RecordXml = '<?xml version="1.0" encoding="UTF-8"?>\n';
					   RecordXml += "<root _type='user'>\n";
					        RecordXml += "<record>\n";
							<list fmroot.el.Fields.DataStructureImpl as field><if field.fieldName._text!="DSDKEY">
							if( formPanel.getForm().findField('${field.id._text}').getValue().length < 1&& "${field.fieldName._text}"!="DSDKEY" && "${field.mandatory._text}" =='1'){
								Ext.MessageBox.show({
													   title:"${tr.WrongInput}",
													   msg: "${tr.FiedIsMandatory} : "+"${field.fieldName._text}",
													   buttons:  Ext.MessageBox.OK,
													   icon: Ext.MessageBox.ERROR
													   });
													   return;
					        }
							else if((formPanel.getForm().findField('${field.id._text}').getValue().length < "${field.sizeMin._text}" || formPanel.getForm().findField('${field.id._text}').getValue().length > "${field.sizeMax._text}")&& ("${field.fieldName._text}" =="date")){
							     Ext.MessageBox.show({
													   title:"${tr.WrongInput}",
													   msg: "${tr.DataHasToBeBetween} : ${field.sizeMin._text} ${tr.And} ${field.sizeMax._text} ${tr.OfLength}",
													   buttons:  Ext.MessageBox.OK,
													   icon: Ext.MessageBox.ERROR
													   });
													   return;
							}
							else{
							  <if field.fieldName._text != "DSDKEY">
					            RecordXml += '<${field.fieldName._text} fieldName="${field.fieldName._text}" dataType="${field.fieldType._text}">';
								<if field.fieldType._text == "DATE">
									if(typeof(formPanel.getForm().findField('${field.id._text}').getValue())=="string"){
									   RecordXml += escape(formPanel.getForm().findField('${field.id._text}').getValue().toString());
									}else{
									   RecordXml += escape(formPanel.getForm().findField('${field.id._text}').getValue().dateFormat('d/m/Y').toString());
									}
								<else>
									RecordXml +='<![CDATA['+escape(formPanel.getForm().findField('${field.id._text}').getValue().toString())+']]>'
								</if>
								RecordXml +='</${field.fieldName._text}>\n';
							  </if>
							}							  
						  </if></list>
						    RecordXml +='<DSDKEY fieldName="DSDKEY" dataType="ALPHANUMERIC">${recId}</DSDKEY>\n';
							RecordXml += "</record>\n";
					   RecordXml += "</root>\n";
					var form = document.forms.fieldform;
						form.XMLData.value = RecordXml;
						form.submit();
            }
        },{
            text: "${tr.Exit}",
			iconCls: 'icon_back',
			handler : function(){
               parent.win.close();
            }
        }]
    });

    formPanel.render(document.body);

  });