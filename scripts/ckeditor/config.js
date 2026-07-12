/*
Copyright (c) 2003-2011, CKSource - Frederico Knabben. All rights reserved.
For licensing, see LICENSE.html or http://ckeditor.com/license
*/

CKEDITOR.editorConfig = function( config )
{
	// Define changes to default configuration here. For example:
	// config.language = 'fr';
	// config.uiColor = '#AADC6E';
	config.resize_enabled = false;
	config.toolbar_wiki =
    [
        ['Source','Maximize','-','Save','NewPage','Preview','-','Templates'],
		['Cut','Copy','Paste','PasteText','PasteFromWord','-','Print'],
		['Undo','Redo','-','Find','Replace','-','SelectAll','RemoveFormat'],
		['BidiLtr', 'BidiRtl'],
		
		'/',
		['Bold','Italic','Underline','Strike','-','Subscript','Superscript'],
		['NumberedList','BulletedList','-','Outdent','Indent','Blockquote','CreateDiv'],
		['JustifyLeft','JustifyCenter','JustifyRight','JustifyBlock'],
		['Image','Table','HorizontalRule','Smiley','SpecialChar','PageBreak'],
		
		'/',
		['Link','Unlink','linkWiki','addWiki','importFromFile','linkDoc'],
		['Styles','Format','Font','FontSize','TextColor','BGColor']
		

    ];
/*FCKConfig.ToolbarSets["WikiV2Default"] = [
	['Source','DocProps','-','Templates'],
	['Cut','Copy','Paste','PasteText','PasteWord','-','Print','SpellCheck'],
	['-','Find','Replace','-','SelectAll','RemoveFormat'],
	['Bold','Italic','Underline','StrikeThrough','-','Subscript','Superscript'],
	['OrderedList','UnorderedList','-','Outdent','Indent'],
	['JustifyLeft','JustifyCenter','JustifyRight','JustifyFull'],
	['Image','Table','Rule','Smiley','SpecialChar','PageBreak'],
	['TextColor','BGColor'],
	'/',['openlink','Unlink','createWiki'],
	['Style','FontFormat','FontName','FontSize']
	
] ;*/
};
