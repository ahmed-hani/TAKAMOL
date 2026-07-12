Ext.onReady(function(){
		Ext.QuickTips.init();
		var tb = new Ext.Toolbar();
		tb.render('toolbar');
		tb.add({
			id:'save_btn',
			icon: 'apps/everlinked/images/save.gif', // icons can also be specified inline
			cls: 'x-btn-icon',
			tooltip: '${tr.Save}',
			 handler: function(){
            getXML();
			}
		}, '-',{
			id:'reset_btn',
			icon: 'apps/everlinked/images/table_refresh.png', // icons can also be specified inline
			cls: 'x-btn-icon',
			tooltip: '${tr.Reset}',
			 handler: function(){
					Ext.MessageBox.show({
				   title:'${tr.Reset}',
				   msg: '${tr.AreYouSureYouWantToResetTheForm?}',
				   buttons: Ext.MessageBox.YESNO,
				   fn: showResult,
				   animEl: 'reset_btn',
				   icon: Ext.MessageBox.QUESTION
			   });
			}
		});

  
    
     function showResult(btn){
	 if(btn=="yes"){
	 
       document.forms.work.reset();
	   }
    };

});