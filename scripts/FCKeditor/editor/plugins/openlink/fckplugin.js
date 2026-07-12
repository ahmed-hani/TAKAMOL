// Our method which is called during initialization of the toolbar.
function OpenLink()
{
}

// Disable button toggling.
OpenLink.prototype.GetState = function()
{
	return FCK_TRISTATE_OFF;
}

// Our method which is called on button click.
OpenLink.prototype.Execute = function()
{
	surl="../../../ELUtilities?action=getWikiSpaces&Service=Wiki&Template=apps/everlinked/templates/wiki/viewEdition/listWikiLinks.htm";
    var title = this.title;
    var width =790;
    var height = 600;
  
    var left =(screen.width - width)/2;
    var top  = (screen.height - height)/2; 
    var wd;
    if (window.showModalDialog) {
/*
      var features = 'dialogHeight:' + height + 'px';
      features += ';dialogLeft:' + left + 'px';
      features += ';dialogTop:' + top + 'px';
      features += ';dialogWidth:' + width + 'px';
      features += ';status:no';
      features += ';resizable:yes';  
      features += ';help:no'; 
      var ret= window.showModalDialog(surl, window, features);
	  //var oEditor = FCKeditorAPI.GetInstance('wiki_content','','100%');
	 // var oLink = oEditor.CreateLink("javascript:"+ret);
    } else {*/
		
      var features = 'left=' +left+ ',top='+ top;
      features+= ',width=' + width + ',height=' + height;
      features+= ',toolbar=no,menubar=no,status=no,scrollbars=yes,resizable=yes,modal=yes';
      
      wd =  window.open(surl, title, features);
    }
}

// Register the command.
FCKCommands.RegisterCommand('openlink', new OpenLink());

// Add the button.
var item = new FCKToolbarButton('openlink', 'Open Link');
item.IconPath = FCKPlugins.Items['openlink'].Path + 'openlink.gif';
FCKToolbarItems.RegisterItem('openlink', item);