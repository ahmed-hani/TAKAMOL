// Our method which is called during initialization of the toolbar.
function CreateWiki()
{
}

// Disable button toggling.
CreateWiki.prototype.GetState = function()
{
	return FCK_TRISTATE_OFF;
}

// Our method which is called on button click.
CreateWiki.prototype.Execute = function()
{
	parent.openNewWikiLink();
}

// Register the command.
FCKCommands.RegisterCommand('createWiki', new CreateWiki());

// Add the button.
var item = new FCKToolbarButton('createWiki', 'Create New Wiki');
item.IconPath = FCKPlugins.Items['createWiki'].Path + 'LinkNewWiki.gif';
FCKToolbarItems.RegisterItem('createWiki', item);