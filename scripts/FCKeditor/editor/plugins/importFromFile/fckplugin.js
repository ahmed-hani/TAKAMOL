// Our method which is called during initialization of the toolbar.
function importFromFile()
{
}

// Disable button toggling.
importFromFile.prototype.GetState = function()
{
	return FCK_TRISTATE_OFF;
}

// Our method which is called on button click.
importFromFile.prototype.Execute = function()
{
	surl="../../../ShowPage?Template=apps/everlinked/templates/wiki/viewEdition/ImportTextFromFile.htm";
    var title = this.title;
    var width =500;
    var height = 100;
  
    var left =(screen.width - width)/2;
    var top  = (screen.height - height)/2; 
    var wd;
    if (window.showModalDialog) {
      var features = 'left=' +left+ ',top='+ top;
      features+= ',width=' + width + ',height=' + height;
      features+= ',toolbar=no,menubar=no,status=no,scrollbars=yes,resizable=yes,modal=yes';
      
      wd =  window.open(surl, title, features).focus();
    }
}

// Register the command.
FCKCommands.RegisterCommand('importFromFile', new importFromFile());

// Add the button.
var item = new FCKToolbarButton('importFromFile', 'Import From File');
item.IconPath = FCKPlugins.Items['importFromFile'].Path + 'importFromFile.png';
FCKToolbarItems.RegisterItem('importFromFile', item);