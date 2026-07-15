From: "Saved by Internet Explorer 11"
Subject: 
Date: Fri, 8 Apr 2016 10:47:58 +0300
MIME-Version: 1.0
Content-Type: text/html;
	charset="Windows-1252"
Content-Transfer-Encoding: quoted-printable
Content-Location: https://cdn.datatables.net/buttons/1.0.1/js/dataTables.buttons.js
X-MimeOLE: Produced By Microsoft MimeOLE V6.1.7601.17609

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.0 Transitional//EN">
<HTML><HEAD><META content=3D"IE=3D5.0000" =
http-equiv=3D"X-UA-Compatible">

<META http-equiv=3D"Content-Type" content=3D"text/html; =
charset=3Dwindows-1252">
<META name=3D"GENERATOR" content=3D"MSHTML 11.00.9600.18163"></HEAD>
<BODY>/*! Buttons for DataTables 1.0.1 * =C2=A92015 SpryMedia Ltd -=20
datatables.net/license */ (function(window, document, undefined) { var =
factory =3D=20
function( $, DataTable ) { "use strict"; // Used for namespacing events =
added to=20
the document by each instance, so they // can be removed on destroy var=20
_instCounter =3D 0; // Button namespacing counter for namespacing events =
on=20
individual buttons var _buttonCounter =3D 0; var _dtButtons =3D=20
DataTable.ext.buttons; /** * [Buttons description] * @param {[type]} * =
@param=20
{[type]} */ var Buttons =3D function( dt, config ) {	// Allow a boolean =
true for=20
defaults	if ( config =3D=3D=3D true ) {		config =3D {};	}	// For easy =
configuration of=20
buttons an array can be given	if ( $.isArray( config ) ) {		config =3D { =
buttons:=20
config };	}	this.c =3D $.extend( true, {}, Buttons.defaults, config );	=
// Don't=20
want a deep copy for the buttons	if ( config.buttons ) {		this.c.buttons =
=3D=20
config.buttons;	}	this.s =3D {		dt: new DataTable.Api( dt ),		buttons: =
[],
		subButtons: [],		listenKeys: '',		namespace: 'dtb'+(_instCounter++)	};
	this.dom =3D {		container: $('&lt;'+this.c.dom.container.tag+'/&gt;')
			.addClass( this.c.dom.container.className )	};	this._constructor(); =
};
 $.extend( Buttons.prototype, {	/* * * * * * * * * * * * * * * * * * * * =
* * * *=20
* * * * * * * * * * * * * *	 * Public methods	 */	/**	 * Get the action =
of a=20
button	 * @param  {int|string} Button index	 * @return {function}	 *//**	=
 * Set=20
the action of a button	 * @param  {int|string} Button index	 * @param =20
{function} Function to set	 * @return {Buttons} Self for chaining	 */	=
action:=20
function ( idx, action )	{		var button =3D this._indexToButton( idx =
).conf;		if (=20
action =3D=3D=3D undefined ) {			return button.action;		}		button.action =
=3D action;
		return this;	},	/**	 * Add an active class to the button to make to =
look=20
active	 * @param  {int|string} Button index	 * @param  {boolean} =
[flag=3Dtrue]=20
Enable / disable flag	 * @return {Buttons} Self for chaining	 */	active: =

function ( idx, flag ) {		var button =3D this._indexToButton( idx );
		button.node.toggleClass(			this.c.dom.button.active,			flag =3D=3D=3D =
undefined ?=20
true : flag		);		return this;	},	/**	 * Add a new button	 * @param =
{int|string}=20
Button index for where to insert the button	 * @param {object} Button=20
configuration object, base string name or function	 * @return {Buttons} =
Self for=20
chaining	 */	add: function ( idx, config )	{		if ( typeof idx =3D=3D=3D =
'string'=20
&amp;&amp; idx.indexOf('-') !=3D=3D -1 ) {			var idxs =3D =
idx.split('-');
			 this.c.buttons[idxs[0]*1].buttons.splice( idxs[1]*1, 0, config );		}	=
	else {
			this.c.buttons.splice( idx*1, 0, config );		}		=
this.dom.container.empty();
		this._buildButtons( this.c.buttons );		return this;	},	/**	 * Get the=20
container node for the buttons	 * @return {jQuery} Buttons node	 */	=
container:=20
function ()	{		return this.dom.container;	},	/**	 * Disable a button	 * =
@param =20
{int|string} Button index	 * @return {Buttons} Self for chaining	 */	=
disable:=20
function ( idx ) {		var button =3D this._indexToButton( idx );
		button.node.addClass( this.c.dom.button.disabled );		return this;	},	=
/**	 *=20
Destroy the instance, cleaning up event handlers and removing DOM	 * =
elements	 *=20
@return {Buttons} Self for chaining	 */	destroy: function ()	{		// Key =
event=20
listener		$('body').off( 'keyup.'+this.s.namespace );		// Individual =
button=20
destroy (so they can remove their own events if		// needed		var buttons =
=3D=20
this.s.buttons;		var subButtons =3D this.s.subButtons;		var i, ien, j, =
jen;				for=20
( i=3D0, ien=3Dbuttons.length ; i<ien i=3D"" ;=3D"" (=3D"" for=3D"" =
j;=3D"" ien,=3D"" i,=3D"" var=3D""=20
subbuttons=3D"this.s.subButtons;" buttons=3D"" {=3D"" ()=3D"" =
function=3D"" *=3D"" chaining=3D""=20
self=3D"" {buttons}=3D"" @return=3D"" index=3D"" button=3D"" =
{int|string}=3D"" @param=3D""=20
them.=3D"" removing=3D"" while=3D"" indexes=3D"" the=3D"" upsetting=3D"" =
without=3D"" removed=3D""=20
be=3D"" can=3D"" multiple=3D"" so=3D"" required=3D"" is=3D"" this=3D"" =
removal.=3D"" scheduled=3D""=20
been=3D"" have=3D"" that=3D"" any=3D"" up=3D"" tidy=3D"" **=3D"" },=3D"" =
button.node;=3D"" return=3D""=20
);=3D"" idx=3D"" )=3D"" element=3D"" {jquery}=3D"" node=3D"" =
button's=3D"" a=3D"" get=3D""=20
this.c.name;=3D"" name=3D"" instance=3D"" {string}=3D"" selector=3D"" =
set=3D"" this;=3D""=20
this.c.dom.button.disabled=3D"" button.node.removeclass(=3D"" }=3D"" =
this.disable(=3D""=20
false=3D"" flag=3D"" if=3D"" idx,=3D"" disable=3D"" enable=3D"" =
[flag=3D"true]" {boolean}=3D""=20
break;=3D"" 1=3D"" buttoninsts.splice(=3D"" buttoninsts.inst=3D"=3D=3D" =
i++=3D"" i<ien=3D"" ien=3D"buttonInsts.length"=20
buttoninsts=3D"this.s.dt.settings()[0];" collection=3D"" object=3D"" =
settings=3D"" from=3D""=20
remove=3D"" this.dom.container.remove();=3D"" container=3D"" =
this.removecommit();=3D""=20
i+'-'+j=3D"" this.removeprep(=3D"" j++=3D"" j<0=3D"" =
jen=3D"subButtons[i].length;"=20
j=3D"0,">=3D0 ; i-- ) {			if ( buttons[i] =3D=3D=3D null ) {				=
buttons.splice( i, 1 );
				subButtons.splice( i, 1 );				this.c.buttons.splice( i, 1 );			}		}		=
for (=20
i=3D0, ien=3DsubButtons.length ; i<ien ;=3D"" (=3D"" for=3D"" {=3D"" =
)=3D"" i++=3D"" j=3D"subButtons[i].length-1">=3D0=20
; j-- ) {				if ( subButtons[i][j] =3D=3D=3D null ) {					=
subButtons[i].splice( j, 1=20
);					this.c.buttons[i].buttons.splice( j, 1 );				}			}		}		return =
this;	},
	/**	 * Scheduled a button for removal. This is required so multiple =
buttons can
	 * be removed without upsetting the button indexes while removing them.	=
 *=20
@return {Buttons} Self for chaining	 */	removePrep: function ( idx )	{		=
var=20
button;		var dt =3D this.s.dt;		if ( typeof idx =3D=3D=3D 'number' || =
idx.indexOf('-')=20
=3D=3D=3D -1 ) {			// Top level button			button =3D this.s.buttons[ =
idx*1 ];			if (=20
button.conf.destroy ) {				button.conf.destroy.call( dt.button(idx), dt, =
button,=20
button.conf );			}			button.node.remove();			this._removeKey( =
button.conf );
			this.s.buttons[ idx*1 ] =3D null;		}		else {			// Collection button			=
var idxs=20
=3D idx.split('-');			button =3D this.s.subButtons[ idxs[0]*1 ][ =
idxs[1]*1 ];			if (=20
button.conf.destroy ) {				button.conf.destroy.call( dt.button(idx), dt, =
button,=20
button.conf );			}			button.node.remove();			this._removeKey( =
button.conf );
			this.s.subButtons[ idxs[0]*1 ][ idxs[1]*1 ] =3D null;		}		return =
this;	},	/**	=20
* Get the text for a button	 * @param  {int|string} Button index	 * =
@return=20
{string} Button text	 *//**	 * Set the text for a button	 * @param =20
{int|string|function} Button index	 * @param  {string} Text	 * @return =
{Buttons}=20
Self for chaining	 */	text: function ( idx, label )	{		var button =3D=20
this._indexToButton( idx );		var linerTag =3D =
this.c.dom.buttonLiner.tag;		var dt=20
=3D this.s.dt;		var text =3D function ( opt ) {			return typeof opt =
=3D=3D=3D 'function' ?
				opt( dt, button.node, button.conf ) :				opt;		};		if ( label =
=3D=3D=3D undefined=20
) {			return text( button.conf.text );		}		button.conf.text =3D label;		=
if (=20
linerTag ) {			button.node.children( linerTag ).html( text(label) );		}		=
else {
			button.node.html( text(label) );		}		return this;	},	/**	 * Calculate =
button=20
index from a node	 * @param  {node} Button node (_not_ a jQuery object)	 =
*=20
@return {string} Index. Undefined if not found	 */	toIndex: function ( =
node )	{
		var i, ien, j, jen;		var buttons =3D this.s.buttons;		var subButtons =
=3D=20
this.s.subButtons;		// Loop the main buttons first		for ( i=3D0,=20
ien=3Dbuttons.length ; i<ien i=3D"0," ;=3D"" (=3D"" for=3D"" var=3D"" =
buttons=3D"" {=3D"" ()=3D""=20
function=3D"" *=3D"" button=3D"" @param=3D"" the=3D"" be=3D"" is=3D"" =
this=3D"" that=3D"this;" **=3D""=20
},=3D"" return=3D"" );=3D"" )=3D"" {jquery}=3D"" node=3D"" a=3D"" }=3D"" =
false=3D"" if=3D"" i++=3D""=20
i<ien=3D"" ien=3D"subButtons.length" collection=3D"" object=3D"" =
from=3D"" container=3D""=20
j++=3D"" jen=3D"subButtons[i].length" j=3D"0," =
conf._collection=3D"$('<'+collectionDom.tag+'/"=20
collectiondom=3D"this.c.dom.collection;" conf.buttons=3D"" =
button.inserter=3D"" conf,=3D""=20
buttonnode,=3D"" ].push(=3D"" collectioncounter=3D"" =
this.s.subbuttons[=3D"" else=3D"" []=3D""=20
this.s.subbuttons.push(=3D"" this.s.buttons.push(=3D"" undefined=3D""=20
container.append(=3D"" buttonnode=3D"button.node;" continue;=3D"" !=3D"" =
true=3D"" ?=3D""=20
collectioncounter!=3D"=3Dundefined" container,=3D"" =
this._buildbuttons(=3D"" conf=3D""=20
$.isarray(=3D"" point=3D"" at=3D"" expand=3D"" then=3D"" array,=3D"" =
an=3D"" configuration=3D""=20
buttons[i]=3D"" this.s.subbuttons=3D"[];" this.s.buttons=3D"[];" =
dt=3D"this.s.dt;"=20
buttons,=3D"" @private=3D"" in=3D"" stored=3D"" to=3D"" sub-buttons=3D"" =
counter=3D"" {int}=3D""=20
inserted.=3D"" should=3D"" created=3D"" which=3D"" into=3D"" create=3D"" =
{array}=3D"" of=3D""=20
array=3D"" conf.key;=3D"" conf.key.key=3D"" conf.key=3D"" =
+=3D"$.isPlainObject("=20
this.s.listenkeys=3D"" resolved=3D"" {object}=3D"" listener=3D"" =
press=3D"" key=3D"" new=3D""=20
add=3D"" methods=3D"" private=3D"" e=3D"" character,=3D"" =
that._keypress(=3D"" -1=3D""=20
character=3D"String.fromCharCode(e.keyCode).toLowerCase();"=20
that.s.listenkeys.tolowercase().indexof(=3D"" handle=3D"" need=3D"" =
we=3D"" lookup=3D""=20
fast=3D"" characters=3D"" string=3D"" suse=3D"" document.body=3D"" =
document.activeelement=3D""=20
||=3D"" 'keyup.'+this.s.namespace,=3D"" $('body').on(=3D"" keys=3D"" =
listen=3D"" binding=3D""=20
event=3D"" global=3D"" that.destroy();=3D"" 'destroy',=3D"" dt.on(=3D"" =
this.c.buttons=3D""=20
this.c.name=3D"" this,=3D"" dtsettings._buttons.push(=3D"" =
dtsettings._buttons=3D""=20
dtsettings=3D"dt.settings()[0];" constructor=3D"" i+'-'+j;=3D""=20
subbuttons[i][j].node[0]=3D"=3D=3D" j<jen=3D"" i+'';=3D"" =
buttons[i].node[0]=3D"=3D=3D">')
					.addClass( collectionDom.className );				this._buildButtons( =
conf.buttons,=20
conf._collection, i );			}			// init call is made here, rather than =
buildButton=20
as it needs to			// have been added to the buttons / subButtons array =
first			if=20
( conf.init ) {				conf.init.call( dt.button( buttonNode ), dt, =
buttonNode, conf=20
);			}		}	},	/**	 * Create an individual button	 * @param  {object} =
config      =20
     Resolved button configuration	 * @param  {boolean} collectionButton =
`true`=20
if a collection button	 * @return {jQuery} Created button node (jQuery)	 =
*=20
@private	 */	_buildButton: function ( config, collectionButton )	{		var =
that =3D=20
this;		var buttonDom =3D this.c.dom.button;		var linerDom =3D=20
this.c.dom.buttonLiner;		var collectionDom =3D this.c.dom.collection;		=
var dt =3D=20
this.s.dt;		var text =3D function ( opt ) {			return typeof opt =
=3D=3D=3D 'function' ?
				opt( dt, button, config ) :				opt;		};		if ( collectionButton =
&amp;&amp;=20
collectionDom.button ) {			buttonDom =3D collectionDom.button;		}		if (=20
collectionButton &amp;&amp; collectionDom.buttonLiner ) {			linerDom =3D =

collectionDom.buttonLiner;		}		// Make sure that the button is available =
based=20
on whatever requirements		// it has. For example, Flash buttons require =
Flash
		if ( config.available &amp;&amp; ! config.available( dt, config ) ) {		=
	return=20
false;		}		var button =3D $('&lt;'+buttonDom.tag+'/&gt;')			.addClass(=20
buttonDom.className )			.attr( 'tabindex', =
this.s.dt.settings()[0].iTabIndex )
			.attr( 'aria-controls', this.s.dt.table().node().id )			.on( =
'click.dtb',=20
function (e) {				e.preventDefault();				if ( ! button.hasClass(=20
buttonDom.disabled ) &amp;&amp; config.action ) {					=
config.action.call(=20
dt.button( button ), e, dt, button, config );				}				button.blur();			} =
)
			.on( 'keyup.dtb', function (e) {				if ( e.keyCode =3D=3D=3D 13 ) {			=
		if ( !=20
button.hasClass( buttonDom.disabled ) &amp;&amp; config.action ) {
						config.action.call( dt.button( button ), e, dt, button, config );		=
			}
				}			} );		if ( linerDom.tag ) {			button.append(
				$('&lt;'+linerDom.tag+'/&gt;')					.html( text( config.text ) )
					.addClass( linerDom.className )			);		}		else {			button.html( =
text(=20
config.text ) );		}		if ( config.enabled =3D=3D=3D false ) {			=
button.addClass(=20
buttonDom.disabled );		}		if ( config.className ) {			button.addClass(=20
config.className );		}		if ( ! config.namespace ) {			config.namespace =
=3D=20
'.dt-button-'+(_buttonCounter++);		}		var buttonContainer =3D=20
this.c.dom.buttonContainer;		var inserter;		if ( buttonContainer ) {			=
inserter=20
=3D $('&lt;'+buttonContainer.tag+'/&gt;')				.addClass( =
buttonContainer.className=20
)				.append( button );		}		else {			inserter =3D button;		}		=
this._addKey( config=20
);		return {			node: button,			inserter: inserter		};	},	/**	 * Get a =
button's=20
host information from a button index	 * @param  {int|string} Button =
index	 *=20
@return {object} Button information - object contains `node` and `conf`	 =
*  =20
properties	 * @private	 */	_indexToButton: function ( idx )	{		if ( =
typeof idx=20
=3D=3D=3D 'number' || idx.indexOf('-') =3D=3D=3D -1 ) {			return =
this.s.buttons[ idx*1 ];		}
		var idxs =3D idx.split('-');		return this.s.subButtons[ idxs[0]*1 ][ =
idxs[1]*1=20
];	},	/**	 * Handle a key press - determine if any button's key =
configured=20
matches	 * what was typed and trigger the action if so.	 * @param  =
{string} The=20
character pressed	 * @param  {object} Key event that triggered this call	=
 *=20
@private	 */	_keypress: function ( character, e )	{		var i, ien, j, jen;	=
	var=20
buttons =3D this.s.buttons;		var subButtons =3D this.s.subButtons;		var =
run =3D=20
function ( conf, node ) {			if ( ! conf.key ) {				return;			}			if ( =
conf.key=20
=3D=3D=3D character ) {				node.click();			}			else if ( =
$.isPlainObject( conf.key ) )=20
{				if ( conf.key.key !=3D=3D character ) {					return;				}				if (=20
conf.key.shiftKey &amp;&amp; ! e.shiftKey ) {					return;				}				if (=20
conf.key.altKey &amp;&amp; ! e.altKey ) {					return;				}				if (=20
conf.key.ctrlKey &amp;&amp; ! e.ctrlKey ) {					return;				}				if (=20
conf.key.metaKey &amp;&amp; ! e.metaKey ) {					return;				}				// Made =
it this=20
far - it is good				node.click();			}		};		// Loop the main buttons =
first		for (=20
i=3D0, ien=3Dbuttons.length ; i<ien i=3D"0," ;=3D"" (=3D"" for=3D"" =
i,=3D"" var=3D"" buttons=3D""=20
{=3D"" function=3D"" *=3D"" @return=3D"" button=3D"" @param=3D"" =
while=3D"" the=3D"" be=3D""=20
multiple=3D"" is=3D"" this=3D"" have=3D"" **=3D"" },=3D"" return=3D"" =
);=3D"" idx=3D"$.inArray("=20
)=3D"" a=3D"" instance=3D"" }=3D"" if=3D"" idx,=3D"" 1=3D"" i++=3D"" =
i<ien=3D"" ien=3D"subButtons.length"=20
from=3D"" remove=3D"" j++=3D"" jen=3D"subButtons[i].length" j=3D"0," =
else=3D"" !=3D"" ?=3D""=20
conf=3D"" then=3D"" an=3D"" configuration=3D"" dt=3D"this.s.dt;" to=3D"" =
sub-buttons=3D"" of=3D""=20
array=3D"" conf.key;=3D"" conf.key.key=3D"" conf.key=3D"" =
this.s.listenkeys=3D"a.join('');"=20
resolved=3D"" {object}=3D"" listener=3D"" key=3D"" character,=3D"" =
character=3D"$.isPlainObject("=20
we=3D"" j<jen=3D"" loop=3D"0;" loop++;=3D"" ];=3D"" base=3D"" =
'+base;=3D"" 'unknown=3D"" throw=3D""=20
]=3D"" _dtbuttons[=3D"" 'string'=3D"" typeof=3D"" false;=3D"" dt,=3D"" =
'function'=3D""=20
$.isarray(base)=3D"" &&=3D"" $.isplainobject(base)=3D"" separately)=3D"" =
iterated=3D""=20
will=3D"" (which=3D"" configurations=3D"" or=3D"" configuration,=3D"" =
until=3D""=20
toconfobject=3D"function" ien;=3D"" resolve=3D"" config=3D"" =
{string|function|object}=3D""=20
a.splice(=3D"" listening=3D"" same=3D"" could=3D"" as=3D"" one=3D"" =
only=3D"" removed)=3D""=20
when=3D"" used=3D"" (to=3D"" subbuttons[i][j].node=3D"" =
subbuttons[i][j].conf,=3D"" run(=3D""=20
buttons[i].node=3D"" buttons[i].conf,=3D""> 30 ) {					// Protect =
against=20
misconfiguration killing the browser					throw 'Buttons: Too many =
iterations';
				}			}			return $.isArray( base ) ?				base :				$.extend( {}, base =
);		};
		conf =3D toConfObject( conf );		while ( conf &amp;&amp; conf.extend ) =
{			// Use=20
`toConfObject` in case the button definition being extended			// is =
itself a=20
string or a function			var objArray =3D toConfObject( _dtButtons[ =
conf.extend ] );
			if ( $.isArray( objArray ) ) {				return objArray;			}			// Stash the =
current=20
class name			var originalClassName =3D objArray.className;			conf =3D =
$.extend( {},=20
objArray, conf );			// The extend will have overwritten the original =
class name=20
if the			// `conf` object also assigned a class, but we want to =
concatenate			//=20
them so they are list that is combined from all extended buttons			if (=20
originalClassName &amp;&amp; conf.className !=3D=3D originalClassName ) =
{
				conf.className =3D originalClassName+' '+conf.className;			}			// =
Buttons to=20
be added to a collection  -gives the ability to define			// if buttons =
should be=20
added to the start or end of a collection			var postfixButtons =3D=20
conf.postfixButtons;			if ( postfixButtons ) {				if ( ! conf.buttons ) =
{
					conf.buttons =3D [];				}				for ( i=3D0, =
ien=3DpostfixButtons.length ; i<ien i=3D"0,"=20
;=3D"" (=3D"" for=3D"" i,=3D"" var=3D"" {=3D"" *=3D"" @param=3D"" =
the=3D"" be=3D"" **=3D"" return=3D""=20
);=3D"" )=3D"" a=3D"" {string}=3D"" }=3D"" flag=3D"" if=3D"" =
{boolean}=3D"" i++=3D"" i<ien=3D"" ien=3D"prefixButtons.length"=20
collection=3D"" object=3D"" from=3D"" conf.buttons=3D"" undefined=3D"" =
!=3D"" to=3D"" should=3D""=20
of=3D"" we=3D"" or=3D"" $('<div=3D"" show=3D"" fade=3D"" classname,=3D"" =
show,=3D""=20
buttons.background=3D"function" @static=3D"" background=3D"" assign=3D"" =
hidden=3D""=20
shown=3D"" indicate=3D"" behind=3D"" layer=3D"" hide=3D"" statics=3D"" =
conf;=3D"" conf.extend=3D"objArray.extend;"=20
extended=3D"" being=3D"" come=3D"" property=3D"" `extend`=3D"" =
extended,=3D"" properties=3D""=20
all=3D"" almost=3D"" overwrite=3D"" `conf`=3D"" want=3D"" although=3D"" =
conf.prefixbuttons=3D"null;"=20
prefixbuttons[i]=3D"" 0,=3D"" conf.buttons.splice(=3D"" =
prefixbuttons=3D"conf.prefixButtons;"=20
conf.postfixbuttons=3D"null;" postfixbuttons[i]=3D"" =
conf.buttons.push(=3D"">')
			.addClass( className )			.css( 'display', 'none' )			.appendTo( =
'body' )
			.fadeIn( fade );	}	else {		$('body &gt; div.'+className)			.fadeOut( =
fade,=20
function () {				$(this).remove();			} );	} }; /** * Instance selector - =
select=20
Buttons instances based on an instance selector * value from the buttons =

assigned to a DataTable. This is only useful if * multiple instances are =

attached to a DataTable. * @param  {string|int|array} Instance selector =
- see=20
`instance-selector` *   documentation on the DataTables site * @param  =
{array}=20
Button instance array that was attached to the DataTables *   settings =
object *=20
@return {array} Buttons instances * @static */ Buttons.instanceSelector =
=3D=20
function ( group, buttons ) {	if ( ! group ) {		return $.map( buttons, =
function=20
( v ) {			return v.inst;		} );	}	var ret =3D [];	var names =3D $.map( =
buttons,=20
function ( v ) {		return v.name;	} );	// Flatten the group selector into =
an=20
array of single options	var process =3D function ( input ) {		if ( =
$.isArray(=20
input ) ) {			for ( var i=3D0, ien=3Dinput.length ; i<ien i=3D"0," =
;=3D"" (=3D"" for=3D""=20
ien,=3D"" i,=3D"" var=3D"" buttons=3D"" {=3D"" ()=3D"" function=3D"" =
*=3D"" @return=3D"" index=3D""=20
button=3D"" @param=3D"" them.=3D"" the=3D"" be=3D"" can=3D"" so=3D"" =
this=3D"" that=3D"" **=3D"" },=3D""=20
return=3D"" );=3D"" idx=3D"$.inArray(" )=3D"" node=3D"" a=3D"" name=3D"" =
instance=3D"" {string}=3D""=20
selector=3D"" }=3D"" if=3D"" i++=3D"" i<ien=3D"" ien=3D"selector.length" =
from=3D"" else=3D""=20
undefined=3D"" !=3D"=3D" $.isarray(=3D"" buttons,=3D"" to=3D"" =
should=3D"" which=3D"" {array}=3D""=20
of=3D"" array=3D"" +=3D"" {object}=3D"" -1=3D"" string=3D"" ||=3D"" =
]=3D"" 'string'=3D"" typeof=3D""=20
dt,=3D"" &&=3D"" or=3D"" config=3D"" one=3D"" run(=3D"" =
buttons[i].node=3D"" @static=3D""=20
properties=3D"" all=3D"" 0,=3D"" listright=3D"hostOffset.left" =
tablecontainer.width();=3D""=20
tableright=3D"tableContainer.offset().left" =
config._collection.outerwidth();=3D""=20
hostoffset.left=3D"" host.outerheight(),=3D"" hostoffset.top=3D""=20
config._collection.css(=3D"" 'absolute'=3D"" 'position'=3D"" =
config.fade=3D"" .fadein(=3D""=20
'body'=3D"" .appendto(=3D"" 'none'=3D"" 'display',=3D"" .css(=3D""=20
config.collectionlayout=3D"" .addclass(=3D"" config._collection=3D""=20
dt.table().container()=3D"" tablecontainer=3D"$(" =
hostoffset=3D"host.offset();" host=3D"button;"=20
background;=3D"" button,=3D"" e,=3D"" 'buttons-collection',=3D"" =
'collection'=3D""=20
'buttons.collection',=3D"" dt.i18n(=3D"" _dtbuttons,=3D"" $.extend(=3D"" =

buttons.version=3D"1.0.1" @type=3D"" information=3D"" version=3D"" =
};=3D"" ''=3D"" 'span',=3D""=20
'disabled'=3D"" 'active',=3D"" 'dt-button',=3D"" 'a',=3D"" =
'dt-button-collection'=3D""=20
'div',=3D"" 'dt-buttons'=3D"" 'main',=3D"" ],=3D"" 'print'=3D"" =
'pdf',=3D"" 'csv',=3D""=20
'excel',=3D"" 'copy',=3D"" [=3D"" buttons.defaults=3D"{" site.=3D"" =
datatables=3D""=20
directory=3D"" option=3D"" docs=3D"" refer=3D"" please=3D"" =
documentation,=3D"" full=3D""=20
defaults.=3D"" ret;=3D"" inst=3D"" selector,=3D"" nodes[=3D"" =
inst.toindex(=3D"" inst,=3D""=20
ret.push(=3D"" nodes=3D"$.map(" selector.nodename=3D"" 'object'=3D"" =
).each(=3D""=20
).filter(=3D"" $(=3D"" on=3D"" jquery=3D"" buttons[i].name=3D"=3D=3D" =
':name',=3D"" ':name'=3D""=20
selector.indexof(=3D"" sub-button=3D"" ^\d+(\-\d+)?$=3D"" =
selector.match(=3D""=20
$.trim(a[i]),=3D"" split=3D"" ','=3D"" main=3D"" 'number'=3D"" =
select=3D"" '*'=3D"" null=3D""=20
return;=3D"" selector[i],=3D"" $=3D"" instanceof=3D"" v.node;=3D"" =
(v)=3D"" w.name=3D""=20
w.node[0],=3D"" buttons.push(=3D"" w=3D"" w)=3D"" (j,=3D"" v,=3D"" =
$.each(=3D"" v)=3D"" (i,=3D""=20
inst.s.subbuttons,=3D"" v.name=3D"" v.node[0],=3D"" v=3D"" =
inst.s.buttons,=3D"" jen;=3D""=20
j,=3D"" run=3D"function" ret=3D"[];" insts,=3D"" =
buttons.buttonselector=3D"function" to.=3D""=20
belongs=3D"" each=3D"" know=3D"" you=3D"" selected=3D"" `idx`=3D"" =
and=3D"" `inst`=3D""=20
containing=3D"" objects=3D"" site=3D"" documentation=3D"" =
`button-selector`=3D"" see=3D"" -=3D""=20
{string|int|node|jquery|array}=3D"" operate=3D"" instances=3D"" =
performed=3D""=20
operation=3D"" some=3D"" input=3D"=3D=3D" more=3D"" group=3D"" =
process(=3D"" ].inst=3D"" buttons[=3D""=20
names=3D"" $.trim(input),=3D"" individual=3D"" input.split(',')=3D"" =
list=3D""=20
input.indexof(=3D"" input[i]=3D""> tableRight ) {					=
config._collection.css(=20
'left', hostOffset.left - ( listRight - tableRight ) );				}			}			else =
{				//=20
Fix position - centre on screen				var top =3D =
config._collection.height() / 2;
				if ( top &gt; $(window).height() / 2 ) {					top =3D =
$(window).height() / 2;
				}				config._collection.css( 'marginTop', top*-1 );			}			if (=20
config.background ) {				Buttons.background( true, =
config.backgroundClassName,=20
config.fade );			}			// Need to break the 'thread' for the collection =
button=20
being			// activated by a click - it would also trigger this event			=
setTimeout(=20
function () {				$(document).on( 'click.dtb-collection', function (e) {		=
			if (=20
! $(e.target).parents().andSelf().filter( config._collection ).length ) =
{
						config._collection							.fadeOut( config.fade, function () {
								config._collection.detach();							} );						Buttons.background( =
false,=20
config.backgroundClassName, config.fade );						$(document).off(=20
'click.dtb-collection' );					}				} );			}, 10 );		},		background: =
true,
		collectionLayout: '',		backgroundClassName: 'dt-button-background',		=
fade: 400
	},	copy: function ( dt, conf ) {		if ( conf.preferHtml &amp;&amp;=20
_dtButtons.copyHtml5 ) {			return 'copyHtml5';		}		// Common option that =
will=20
use the HTML5 or Flash export buttons		// For copy, the Flash option =
gets=20
priority since it is one click only		if ( _dtButtons.copyFlash =
&amp;&amp;=20
_dtButtons.copyFlash.available( dt, conf ) ) {			return 'copyFlash';		}		=
if (=20
_dtButtons.copyHtml5 ) {			return 'copyHtml5';		}	},	csv: function ( dt, =
conf )=20
{		// Common option that will use the HTML5 or Flash export buttons		if =
(=20
_dtButtons.csvHtml5 &amp;&amp; _dtButtons.csvHtml5.available( dt, conf ) =
) {
			return 'csvHtml5';		}		if ( _dtButtons.csvFlash &amp;&amp;=20
_dtButtons.csvFlash.available( dt, conf ) ) {			return 'csvFlash';		}	},	=
excel:=20
function ( dt, conf ) {		// Common option that will use the HTML5 or =
Flash=20
export buttons		if ( _dtButtons.excelHtml5 &amp;&amp;=20
_dtButtons.excelHtml5.available( dt, conf ) ) {			return 'excelHtml5';		=
}		if (=20
_dtButtons.excelFlash &amp;&amp; _dtButtons.excelFlash.available( dt, =
conf ) ) {
			return 'excelFlash';		}	},	pdf: function ( dt, conf ) {		// Common =
option=20
that will use the HTML5 or Flash export buttons		if ( =
_dtButtons.pdfHtml5=20
&amp;&amp; _dtButtons.pdfHtml5.available( dt, conf ) ) {			return =
'pdfHtml5';		}
		if ( _dtButtons.pdfFlash &amp;&amp; _dtButtons.pdfFlash.available( dt, =
conf )=20
) {			return 'pdfFlash';		}	} } ); /* * * * * * * * * * * * * * * * * * =
* * * *=20
* * * * * * * * * * * * * * * * * * * DataTables API * * For complete=20
documentation, please refer to the docs/api directory or the * =
DataTables site=20
*/ // Buttons group and individual button selector =
DataTable.Api.register(=20
'buttons()', function ( group, selector ) {	// Argument shifting	if ( =
selector=20
=3D=3D=3D undefined ) {		selector =3D group;		group =3D undefined;	}	=
return this.iterator(=20
true, 'table', function ( ctx ) {		if ( ctx._buttons ) {			return=20
Buttons.buttonSelector(				Buttons.instanceSelector( group, ctx._buttons =
),
				selector			);		}	}, true ); } ); // Individual button selector
 DataTable.Api.register( 'button()', function ( group, selector ) {	// =
just run=20
buttons() and truncate	var buttons =3D this.buttons( group, selector );	=
if (=20
buttons.length &gt; 1 ) {		buttons.splice( 1, buttons.length );	}	return =

buttons; } ); // Active buttons DataTable.Api.register( =
['buttons().active()',=20
'button().active()'], function ( flag ) {	return this.each( function ( =
set ) {
		set.inst.active( set.idx, flag );	} ); } ); // Get / set button action
 DataTable.Api.registerPlural( 'buttons().action()', =
'button().action()',=20
function ( action ) {	if ( action =3D=3D=3D undefined ) {		return =
this.map( function (=20
set ) {			 return set.inst.action( set.idx );		} );	}	return this.each( =
function=20
( set ) {		set.inst.action( set.idx, action );	} ); } ); // Enable / =
disable=20
buttons DataTable.Api.register( ['buttons().enable()', =
'button().enable()'],=20
function ( flag ) {	return this.each( function ( set ) {		=
set.inst.enable(=20
set.idx, flag );	} ); } ); // Disable buttons DataTable.Api.register(=20
['buttons().disable()', 'button().disable()'], function () {	return =
this.each(=20
function ( set ) {		set.inst.disable( set.idx );	} ); } ); // Get button =
nodes
 DataTable.Api.registerPlural( 'buttons().nodes()', 'button().node()', =
function=20
() {	var jq =3D $();	// jQuery will automatically reduce duplicates to a =
single=20
entry	$( this.each( function ( set ) {		jq =3D jq.add( set.inst.node( =
set.idx ) );
	} ) );	return jq; } ); // Get / set button text (i.e. the button =
labels)
 DataTable.Api.registerPlural( 'buttons().text()', 'button().text()', =
function (=20
label ) {	if ( label =3D=3D=3D undefined ) {		return this.map( function =
( set ) {			=20
return set.inst.text( set.idx );		} );	}	return this.each( function ( =
set ) {
		set.inst.text( set.idx, label );	} ); } ); // Trigger a button's =
action
 DataTable.Api.registerPlural( 'buttons().trigger()', =
'button().trigger()',=20
function () {	return this.each( function ( set ) {		set.inst.node( =
set.idx=20
).trigger( 'click' );	} ); } ); // Get the container elements for the =
button=20
sets selected DataTable.Api.registerPlural( 'buttons().containers()',=20
'buttons().container()', function () {	var jq =3D $();	// jQuery will=20
automatically reduce duplicates to a single entry	$( this.each( function =
( set )=20
{		jq =3D jq.add( set.inst.container() );	} ) );	return jq; } ); // Add =
a new=20
button DataTable.Api.register( 'button().add()', function ( idx, conf ) =
{	if (=20
this.length =3D=3D=3D 1 ) {		this[0].inst.add( idx, conf );	}	return =
this.button( idx=20
); } ); // Destroy the button sets selected DataTable.Api.register(=20
'buttons().destroy()', function ( idx ) {	this.pluck( 'inst' =
).unique().each(=20
function ( inst ) {		inst.destroy();	} );	return this; } ); // Remove a =
button
 DataTable.Api.registerPlural( 'buttons().remove()', =
'buttons().remove()',=20
function () {	// Need to split into prep and commit so the indexes =
remain=20
constant during the remove	this.each( function ( set ) {		=
set.inst.removePrep(=20
set.idx );	} );	this.pluck( 'inst' ).unique().each( function ( inst ) {
		inst.removeCommit();	} );	return this; } ); // Information box that =
can be=20
used by buttons var _infoTimer; DataTable.Api.register( =
'buttons.info()',=20
function ( title, message, time ) {	var that =3D this;	if ( title =
=3D=3D=3D false ) {
		$('#datatables_buttons_info').fadeOut( function () {			=
$(this).remove();		} );
		clearTimeout( _infoTimer );		_infoTimer =3D null;		return this;	}	if ( =

_infoTimer ) {		clearTimeout( _infoTimer );	}	if (=20
$('#datatables_buttons_info').length ) {
		$('#datatables_buttons_info').remove();	}	title =3D title ? '
<H2>'+title+'</H2>' : '';	$('
<DIV class=3D"dt-button-info" id=3D"datatables_buttons_info">')		.html( =
title )
		.append( $('
<DIV>')[ typeof message =3D=3D=3D 'string' ? 'html' : 'append' ]( =
message ) )		.css(=20
'display', 'none' )		.appendTo( 'body' )		.fadeIn();	if ( time !=3D=3D =
undefined=20
&amp;&amp; time !=3D=3D 0 ) {		_infoTimer =3D setTimeout( function () {
			that.buttons.info( false );		}, time );	}	return this; } ); // Get =
data from=20
the table for export - this is common to a number of plug-in // buttons =
so it is=20
included in the Buttons core library DataTable.Api.register(=20
'buttons.exportData()', function ( options ) {	if ( this.context.length =
) {
		return _exportData( new DataTable.Api( this.context[0] ), options );	} =
} );
 var _exportData =3D function ( dt, inOpts ) {	var config =3D $.extend( =
true, {}, {
		rows:          null,		columns:       '',		modifier:      {			search:=20
'applied',			order:  'applied'		},		orthogonal:    'display',		=
stripHtml:    =20
true,		stripNewlines: true,		trim:          true	}, inOpts );	var strip =
=3D=20
function ( str ) {		if ( typeof str !=3D=3D 'string' ) {			return str;		=
}		if (=20
config.stripHtml ) {			str =3D str.replace( /&lt;.*?&gt;/g, '' );		}		if =
(=20
config.trim ) {			str =3D str.replace( /^\s+|\s+$/g, '' );		}		if ( =
config.trim )=20
{			str =3D str.replace( /\n/g, ' ' );		}		return str;	};	var header =3D =
dt.columns(=20
config.columns ).indexes().map( function (idx, i) {		return strip( =
dt.column(=20
idx ).header().innerHTML );	} ).toArray();	var footer =3D =
dt.table().footer() ?
		dt.columns( config.columns ).indexes().map( function (idx, i) {			var =
el =3D=20
dt.column( idx ).footer();			return el ?				strip( el.innerHTML ) :				=
'';		}=20
).toArray() :		null;	var body =3D dt.rows( config.rows, config.modifier=20
).indexes().map( function (rowIdx, i) {		return dt.cells( rowIdx, =
config.columns=20
).indexes().map( function (cellIdx) {			return strip( dt.cell( cellIdx =
).render(=20
config.orthogonal ) );		} ).toArray();	} ).toArray();	return {		header: =
header,
		footer: footer,		body:   body	}; }; /* * * * * * * * * * * * * * * * * =
* * * *=20
* * * * * * * * * * * * * * * * * * * * DataTables interface */ // =
Attach to=20
DataTables objects for global access $.fn.dataTable.Buttons =3D Buttons;
 $.fn.DataTable.Buttons =3D Buttons; // DataTables creation - check if =
the buttons=20
have been defined for this table, // they will have been if the `B` =
option was=20
used in `dom`, otherwise we should // create the buttons instance here =
so they=20
can be inserted into the document // using the API $(document).on(=20
'init.dt.dtb', function (e, settings, json) {	if ( e.namespace !=3D=3D =
'dt' ) {
		return;	}	var opts =3D settings.oInit.buttons || =
DataTable.defaults.buttons;	if=20
( opts &amp;&amp; ! settings._buttons ) {		new Buttons( settings, opts=20
).container();	} } ); // DataTables `dom` feature option
 DataTable.ext.feature.push( {	fnInit: function( settings ) {		var api =
=3D new=20
DataTable.Api( settings );		var opts =3D api.init().buttons;		return new =
Buttons(=20
api, opts ).container();	},	cFeature: "B" } ); return Buttons; }; // =
/factory //=20
Define as an AMD module if possible if ( typeof define =3D=3D=3D =
'function' &amp;&amp;=20
define.amd ) {	define( ['jquery', 'datatables'], factory ); } else if ( =
typeof=20
exports =3D=3D=3D 'object' ) {    // Node/CommonJS    factory( =
require('jquery'),=20
require('datatables') ); } else if ( jQuery &amp;&amp;=20
!jQuery.fn.dataTable.Buttons ) {	// Otherwise simply initialise as =
normal,=20
stopping multiple evaluation	factory( jQuery, jQuery.fn.dataTable ); }
 })(window, document);=20
</DIV></DIV></ien></ien></ien></ien></ien></ien></BODY></HTML>
