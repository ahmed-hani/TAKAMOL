//<!-- Template : ${Template} -->
//<!-- Version : $Revision$ -->

var vObj = null;

function SearchChildsNode(adkey) {
	if (adkey) {
		vObj = adkey;
	}
	window.status = "Loading ...";
	SearchChildsNodeXMLHttp(adkey, "${se.language}", "TS", "");
}

// -------------------------------------- //
// R&eacute;cup&eacute;ration des valeurs en relation //
// Avec utilisation de formulaire cach&eacute; //
// -------------------------------------- //
/* Version 1 */
function Testing() {
	if (!windRep || !windRep.document.forms[0]) {
		window.setTimeout("Testing();", 250);
		return;
	}
	if (windRep.document.forms[0].elements[0].value == "yes") {
		vObj.csLoaded = true;
		for ( var i = 1; i < windRep.document.forms.length; i++) {
			for ( var j = 0; j < windRep.document.forms[i].elements.length; j++) {
				var vName = windRep.document.forms[i].elements[j].name;
				var vValue = windRep.document.forms[i].elements[j].value;
				var vAction = windRep.document.forms[i].elements[j].csAction;
				var vCsId = windRep.document.forms[i].elements[j].csId;

				var tName = new WebFXTreeItem(vValue);
				tName.action = vAction;
				tName.csId = vCsId;
				tName.csLoaded = false;
				vObj.add(tName); // ajouter au terme en cours

				var taName = new WebFXTreeItem("Loading....  (wait)");
				taName.action = "javascript:void(0);";
				tName.add(taName); // ajouter au terme principal
			}// for
		}// for

		if (vObj.childNodes.length >= 1) {
			vObj.childNodes[0].remove(); // Delete "Loading..."
		}
	} else {
		window.setTimeout("Testing();", 250);
		return;
	}
}// function Testing

// ------------------------------------------- //
// Cr&eacute;ation d'un niveau n+1 dans le Treeview
// ------------------------------------------- //
function fCreateNEW(vObj, vValue, vCsId) {
	var tName = new WebFXTreeItem(vValue);
	tName.action = "javascript:ViewNode('" + vCsId + "');";
	tName.csId = vCsId;
	tName.csLoaded = false;
	tName.folder = true;
	tName.icon = webFXTreeConfig.folderIcon;
	tName.openIcon = webFXTreeConfig.openFolderIcon;

	vObj.add(tName); // ajouter au terme en cours
	var taName = new WebFXTreeItem("Loading....  (wait)");
	taName.action = "javascript:void(0);";
	tName.add(taName); // ajouter au terme principal
}

// -------------------------------------- //
// R&eacute;cup&eacute;ration des valeurs en relation //
// Utilisation de XMLHttp //
// -------------------------------------- //
function SearchChildsNodeXMLHttp(adkey, selanguage, sdRelTree, DBName) {
	if (adkey) {
		vObj = adkey;
	}
	if (vObj.csLoaded != true) {
		document.forms[0].elements[0].value = vObj.csId;
		var vUrl = "GetRecords?Template=apps/ads/templates/readTreeXMLhttp&key="
				+ vObj.csId;
		vUrl += "&mode=query&command=Select T.DKEY, T.T" + selanguage
				+ ", X.R_DKEY from CSTM_RT X, CSTM_T T where X.T1 = "
				+ vObj.csId + " AND T.DKEY = X.T2 AND R_DKEY in (select DKEY from CSTM_R where REL_CODE = '" + sdRelTree
				+ "') order by T.T" + selanguage + "&TableName=CSTM_RT&DBName="
				+ DBName + "&rs=CSTM_RT";
		var xmlHttp = XmlHttp.create();
		var bAsync = false;
		xmlHttp.open('POST', vUrl, bAsync);
		xmlHttp.setRequestHeader('Content-Type',
				'application/x-www-form-urlencoded');
		xmlHttp.setRequestHeader('charset', 'UTF-8');
		xmlHttp.setRequestHeader('RequestType', 'XmlHttpStream');
		xmlHttp.send(null);
		var vStr = xmlHttp.responseText;

		vTr = vStr.split('?');

		vObj.EraseTextHTML();

		var ctr = 0;
		for ( var j = 0; j < vTr.length; j++) { // Sortir des donnees utiles
			vT = vTr[j];
			vT = vT.split('|');
			for ( var i = 0; i < vT.length - 1; i++) { // boucle sur les
														// records
				ctr++;
				var vT2 = vT[i];
				vT2 = vT2.split('/');
				vCsId = vT2[1];
				vValue = vT2[2];
				fCreateNEW(vObj, vValue, vCsId);
			}// for i
		} // for j

		vObj.insertHTMLBeforeEnd();
		vObj.csLoaded = true;

		if (vObj.childNodes.length >= 1 && ctr > 0) {
			vObj.childNodes[0].remove(); // Delete "Loading..."
		}// if

		if (ctr == 0) {
			document.getElementById(vObj.id + "-cont").style.display = "none";
		}

	}// if
}// function SearchChildsNodeXMLHttp

/* ------------------------------------------------------------------- */
/* ------------------------------------------------------------------- */

