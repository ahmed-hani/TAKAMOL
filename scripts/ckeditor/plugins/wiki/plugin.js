

(function()
{
	
	CKEDITOR.plugins.add( 'wiki',
	{
		
 		requires : [ 'iframedialog' ], 
		init : function( editor )
		{
			
		
			var lang = editor.lang.div;	
			editor.addCommand( 'linkWiki', new CKEDITOR.dialogCommand( 'linkWiki' ) );
			
			editor.addCommand( 'importFromFile', new CKEDITOR.dialogCommand( 'importFromFile' ) );
			 			
			editor.addCommand( 'addWiki',
				{
					exec : function( editor )
					{
						var selectedText = ''; 
						try{
							var selection = editor.getSelection(); 
							if (selection.getType() == CKEDITOR.SELECTION_TEXT) { 
								if (CKEDITOR.env.ie) { 
									selection.unlock(true); 
									selectedText = selection.getNative().createRange().text; 
								} else { 
									selectedText = selection.getNative(); 
								} 
							}
						}catch(ex){
							selectedText="";
						} 
						url=editor.config.baseHref+"/ELUtilities?SpaceId="+editor.config.SPACE_ID+"&Service=Wiki&action=newWiki&removeSysCat=false&Template=apps/everlinked/templates/wiki/viewEdition/newWiki.htm&UseFM=yes&CKEDITOR="+editor.name+"&selectedText="+escape(selectedText);
						openAWindow(url,"wiki",800,600);	
					}
				} );

			editor.addCommand( 'linkDoc', new CKEDITOR.dialogCommand( 'linkDoc' ) );
				
			editor.ui.addButton( 'linkWiki',
			{
				label : "wiki link",
				command :'linkWiki',
				icon: this.path + '/wiki.gif'
			} );	
			
			editor.ui.addButton( 'addWiki',
			{
				label : "add link",
				command :'addWiki',
				icon: this.path + '/newWiki.gif'
			} );	
			
			editor.ui.addButton( 'importFromFile',
			{
				label : "import from file",
				command :'importFromFile',
				icon: this.path + '/import.gif'
			} );	
			
			editor.ui.addButton( 'linkDoc',
			{
				label : "add doc link",
				command :'linkDoc',
				icon: this.path + '/doc_link.gif'
			} );
			
			CKEDITOR.dialog.add( 'linkWiki', this.path + 'dialogs/linkWiki.js' );
			CKEDITOR.dialog.add( 'importFromFile', this.path + 'dialogs/importFromFile.js' );
			CKEDITOR.dialog.add( 'linkDoc', this.path + 'dialogs/linkDoc.js' );
		}
	} );
})();

function openAWindow(url,title,width,height){
	var left =(screen.width - width)/2;
	var top  = (screen.height - height)/2; 
	var wd;
	
	var features = 'left=' +left+ ',top='+ top;
	features+= ',width=' + width + ',height=' + height;
	features+= ',toolbar=no,menubar=no,status=no,scrollbars=yes,resizable=no';
	
	wd =  window.open(url, title, features);
	wd.focus();
	return wd;
}

function getSelectedText(editor) { 
	var selectedText = ''; 
	var selection = editor.getSelection(); 
	if (selection.getType() == CKEDITOR.SELECTION_TEXT) { 
		if (CKEDITOR.env.ie) { 
			selection.unlock(true); 
			selectedText = selection.getNative().createRange().text; 
		} else { 
			selectedText = selection.getNative(); 
		} 
	} 
	return selectedText; 
}