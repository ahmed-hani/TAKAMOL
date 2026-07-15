	var _cstInsertMode = "Insert"
	var _cstUpdateMode = "Update"
      ////////////////////////////////////////////////////////////////////////////////////
      ////////////////////////////////////////////////////////////////////////////////////
      /////////////////   INIT    ////////////////////////////////////////////////////////
      ////////////////////////////////////////////////////////////////////////////////////
      ////////////////////////////////////////////////////////////////////////////////////
      var bDebug = 0;
      var incDBName = "${inc#GetRecords?Template=${sd.hdsPrfPath}/templates/incDBName.htm&DbgTemplateName=no#}";
      var sd_hdsPath = "${sd.hdsPrfPath}";
      //var curDCharset = 'UTF-8';
      var curDCharset = '${se.dcharset}';
      if (curDCharset == '') {
        curDCharset = 'UTF-8';
      }
      var xmlHttpRpcCharset = curDCharset;
      xmlHttpRpcCharset = "UTF-8";

      var xmlHttpHdsTpl = XmlHttp.create();
      var asyncHdsTpl = false;
      var xmlResponseText;
      var fctXMLDoc = XmlDocument.create();
      fctXMLDoc.async=false;

      var _sNodeSortArg     = "${sd.hdsNodeSortArg}";     // Tri des noeuds (Nom de colonne de la table HDSNODE)
      var _sNodeSortAsc     = "${sd.hdsNodeSortAsc}";     // Ascendant ou non (True/False)
      var _sObjSortArg      = "${sd.hdsObjSortArg}";      // Tri des objets (Nom de colonne de la table HDSDATALST)
      var _sObjSortAsc      = "${sd.hdsObjSortAsc}";      // Ascendant ou non (True/False)
      var _sFieldList       = "${sd.hdsFieldList}";       // Liste des champs des objets affiches
      var _sModeUpdFile     = "${sd.ModeUpdFile}";        // Utiliser l'activeX ou Applet
      var _nCountPg         = "${sd.hdsCountPg}";         // Pagination Liste Objets
      var _nTreeCountPg     = "${sd.hdsTreeCountPg}";     // Pagination Arborescence
      var _bDispElt         = "${sd.hdsDispElt}";         // Afficher ou non les objets dans le TreeView
      var _ModePg           = "${sd.hdsModePg}";          // AppendMode (0) ou page a page (1)
      var _ListSize         = "${sd.hdsListSize}";        // Hauteur de la frame list (oblig en pourcentage)
      var _AllowDisplayDoc  = "${sd.hdsAllowDisplayDoc}"; // Afficher ou non au chargement les documents
      var _ModeShowObj      = "${sd.hdsModeShowObj}";     // Mode d'affichage des obj directement en modif ou consult
      var _ShowObjDoc       = "${sd.hdsShowObjDoc}";      // Mode d'affichage des obj ou des docs directement
      var _MaxLgthName      = "${sd.hdsMaxLgthName}";     // Longueur Max d'affichage des noms de noeuds et objets
      var _sModeShortLabel  = "${sd.hdsModeShortLabel}";  // Mode d'affichage des noms ( End:coupe a la fin , Middle:au milieu ou Begin:au debut)
      var _iDfltNodeType    = "${sd.hdsDfltNodeType}";    // Affichage de l'arborescence a partir d'un type de dossier -9 (aucun), -10 (tous) ou un identifiant de profil
      var _sShowBtnIdent1   = "${sd.hdsShowBtnIdent1}";   // Afficher ou non le bouton "afficher dans l'arbo" HDS dans le ident
      var _sShowBtnIdent2   = "${sd.hdsShowBtnIdent2}";   // Afficher ou non le bouton "gestion des Droits" HDS dans le ident
      var _sShowBtnIdent3   = "${sd.hdsShowBtnIdent3}";   // Afficher ou non le bouton "classer dans l'arbo" HDS dans le ident
      if (_iDfltNodeType == "")  {
        _iDfltNodeType == -10;
      }
      var _sCutString = "...";

      if (_sNodeSortArg == "") {
        _sNodeSortArg = "NAME";
      }
      if (_sNodeSortAsc == "") {
        _sNodeSortAsc = "True";
      }
      if (_sObjSortArg == "") {
        _sObjSortArg  = "NAME";
      }
      if (_sObjSortAsc == "") {
        _sObjSortAsc  = "True";
      }
      if (_sFieldList == "") {
        _sFieldList   = "min";
      }
      if (_sModeUpdFile == "") {
        _sModeUpdFile   = "Upload";
      }
      if (_nCountPg == "") {
        _nCountPg    = "20";
      }
      if (_nTreeCountPg == "") {
        _nTreeCountPg    = "50";
      }
      if (_bDispElt == "") {
        _bDispElt    = "False";
      }
      if (_ModePg == "") {
        _ModePg      = "1";
      }
      if (_ListSize == "") {
        _ListSize    = "35";
      }
      if (_AllowDisplayDoc == "") {
        _AllowDisplayDoc = "false";
      }
      if (_MaxLgthName == "") {
        _MaxLgthName = 40;
      }
      if (_sModeShortLabel == "") {
        _sModeShortLabel = "End";
      }
      if (_ModeShowObj == "") {
        _ModeShowObj = "Disp";
      }
      if (_ShowObjDoc == "") {
        _ShowObjDoc = "Object";
      }
      if (_sShowBtnIdent1 == "") {
        _sShowBtnIdent1 = "true";
      }
      if (_sShowBtnIdent2 == "") {
        _sShowBtnIdent2 = "true";
      }
      if (_sShowBtnIdent3 == "") {
        _sShowBtnIdent3 = "true";
      }

      var _gRecordTpl = "${sd.hdsPath}/templates/std/frmOneRecord.htm";
      ////////////////////////////////////////////////////////////////////////////////////
      ////////////////////////////////////////////////////////////////////////////////////
      /////////////////   INIT    ////////////////////////////////////////////////////////
      ////////////////////////////////////////////////////////////////////////////////////
      ////////////////////////////////////////////////////////////////////////////////////
      function shortLabel(sLabel,lMaxLgth) {
        var sRet;
        if (!lMaxLgth) {
          lMaxLgth = _MaxLgthName;
        }
        if (sLabel.length > lMaxLgth) {
          if (_sModeShortLabel == "End") {
            sRet = sLabel.substring(0,lMaxLgth) + " " +_sCutString;
          }
          else if (_sModeShortLabel == "Middle") {
            sRet = sLabel.substring(0,lMaxLgth/2) + " " + _sCutString + " " + sLabel.substring(sLabel.length-(lMaxLgth/2));
          }
          else if (_sModeShortLabel == "Begin") {
            sRet = _sCutString + " " + sLabel.substring(sLabel.length-lMaxLgth);
          }
        }
        else {
          sRet = sLabel;
        }
        return sRet;
      }

      ///////////////////////
      //     XMLHTTP       //
      ///////////////////////
      // EXECUTE URL IN THE SAME FRAME (RETURN A XMLDocument) //
      function OpenXmlHttpSync(urlToOpen) {
        xmlHttpHdsTpl.open("POST", urlToOpen, asyncHdsTpl);
        //xmlHttpHdsTpl.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
        xmlHttpHdsTpl.setRequestHeader('charset', xmlHttpRpcCharset);
        xmlHttpHdsTpl.setRequestHeader('RequestType', 'XmlHttpStream');
        xmlHttpHdsTpl.send('');
        fctXMLDoc.loadXML(xmlHttpHdsTpl.responseText);
        xmlResponseText = xmlHttpHdsTpl.responseText;
        if (bDebug) {
          alert(xmlResponseText);
        }

        // Tester le retour
        var resReturn = null;
        if (fctXMLDoc.documentElement != null) {
            resReturn = fctXMLDoc.documentElement;
        }
        return resReturn;
      }
      function getXmlRpcFooterHDS()
      {
        var xml = '';
        xml += '           </INPUT>\n'
        xml += '           ]]></string></value>\n';
        xml += '           </member>\n';
        xml += '           </struct>\n';
        xml += '         </value>\n';
        xml += '      </param>\n';
        xml += '   </params>\n';
        xml += '</methodCall>';
        return xml;
      }
      function getXmlRpcHeaderHDS(vMethodName,expand)
      {
        var xml = '';
        xml = '<?xml version="1.0" encoding="'+xmlHttpRpcCharset+'"?>\n';
        xml += '<methodCall>\n';
        xml += '   <methodName>' + vMethodName + '</methodName>\n';
        xml += '   <'+'params>\n';
        xml += '      <param>\n';
        xml += '         <value>\n';
        xml += '           <struct>\n';
        xml += '           <member>\n';
        xml += '           <name>Data</name>\n';
        xml += '           <value><string><![CDATA[\n';
        if(expand){
          xml += '           <INPUT expand="yes">\n'
        } else {
          xml += '           <INPUT>\n'
        }
        return xml;
      }
      function OpenXmlHttpRpcSync(vServlet,vParam) {
        var async = false;
        xmlHttpHdsTpl.open("POST", vServlet, async);
        //xmlHttpHdsTpl.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
        xmlHttpHdsTpl.setRequestHeader('charset', xmlHttpRpcCharset);
        //xmlHttpHdsTpl.setRequestHeader('Content-Type', 'text/html; charset='+xmlHttpRpcCharset+';');
        xmlHttpHdsTpl.setRequestHeader('RequestType', 'XmlHttpStream');
        if (vParam) {
          xmlHttpHdsTpl.send(vParam);
        } else {
          xmlHttpHdsTpl.send('');
        }

        fctXMLDoc.loadXML(xmlHttpHdsTpl.responseText);
        xmlResponseText = xmlHttpHdsTpl.responseText;
        if (bDebug) {
          alert(xmlResponseText);
        }
        // Tester le retour
        var resReturn = null;
        if (fctXMLDoc.documentElement != null) {
            resReturn = fctXMLDoc.documentElement;
        }
        return resReturn;
      }
      function OpenXmlHttpSync2(urlToOpen) {
        var resReturn = null;
        resReturn = OpenXmlHttpSync(urlToOpen)
        // Tester le retour
        if (resReturn != null) {
          onError(fctXMLDoc.documentElement);
        }
        return resReturn;
      }
      function OpenXmlHttpRpcSync2(vServlet,vParam) {
        var resReturn = null;
        resReturn = OpenXmlHttpRpcSync(vServlet,vParam)
        // Tester le retour
        if (resReturn != null) {
          onError(fctXMLDoc.documentElement);
        }
        return resReturn;
      }
      function onError(docElt) {
        var resReturn = null;
          if (docElt.nodeName == "ERROR") {
            if (docElt.firstChild.nodeValue == "ERROR") {
              alertES("OperationNotCorrectlyTerminated");
              resReturn = null;
            }
            if (docElt.firstChild.nodeValue == "LOCKED") {
              alertES("FolderCurrentlyInUse");
              resReturn = null;
            }
            if (docElt.firstChild.nodeValue == "NORIGHT") {
              alertES("YouDontHaveRightsForThisTask");
              resReturn = null;
            }
            if (docElt.firstChild.nodeValue == "ROOTELT") {
              alertES("ThisActionCannotBePerformedOnTheRootFolder");
              resReturn = null;
            }
            if (docElt.firstChild.nodeValue == "EVENT") {
              alertES("ThisActionCannotBePerformedBecauseOfDataFlowProblem");
              resReturn = null;
            }
            if (docElt.firstChild.nodeValue == "OK") {
              resReturn = docElt;
            }
          } else {
            resReturn = docElt;
          }
          return resReturn;
      }
      function getObjDblCickAction(idxObj,wndName) {
        var sReturn = webFXTreeConfig.defaultDblClick;
        if ("${sd.hdsObjDblClick}" == "true") {
          sReturn = "javascript:showDoc("+idxObj+",'"+wndName+"');";
        }
        return sReturn;
      }
      function showDoc(idxObj,wndName) {
        var objectURI  = _tabObj[idxObj].csObjectURI;
        var attrib = getRecordAttributes('', '', objectURI);
        var sURL = "Doc?Action=SearchFromRecord"
                 + "&Template=${sd.hdsPrfPath}/templates/FirstDoc.htm"
                 + "&ServiceName=HDS"
                 + "&DBName=" + attrib[0]
                 + "&TableName=" + attrib[1]
                 + "&Code=" + attrib[2]
                 + "&DBTable=" + _tabObj[idxObj].csObjectDBTable
                 + "&DocsDBName=" + _tabObj[idxObj].csDocsDBName;
        window.open(sURL,wndName);
      }

      ////////////////////////////////
      //     METHODES COMUNES       //
      ////////////////////////////////
      
      //rights on buttons Right and Delete for hds
      function getRights(objectURI,sPrfUri,dbName) {

          var record = getRecord();
          var dbtable = record.getDBTable();
          var sRights = "";
          var sReturn = "";
          
          if (sRights == "") {
              
              var vURL = 'HDSUtilities?HDSService=HDSData&DefaultDBName=';
              
                   vURL+= record.getDBName() ;
                  
               vURL+= '&Command=rightsObject' ;
              
                   vURL+= '&ObjectURI=';
              
                       vURL+= objectURI ;
                      
                       vURL+= '&ObjectPrfURI=' ;
                  
                           vURL+= sPrfUri;
              
              var xmlDoc = OpenXmlHttpSync(vURL);
              
              
              if (xmlDoc != null) {
                  if (xmlDoc.getAttribute("R_DEL") == "yes") {
                      sReturn += "1";
                  } else {
                      sReturn += "0";
                  }
                  if (xmlDoc.getAttribute("R_RIGHTS") == "yes") {
                      sReturn += "1";
                  } else {
                      sReturn += "0";
                  }

              } else {
                  sReturn = "00";
              }
          } else {
              sReturn = "00";
          }
          
          return sReturn;

      }
      function getRightsToShowObj(attributes,objectURI,sPrfUri,sRights,sRightLink) {
        var sReturn = "";
        if (sRights == "") {
          var vURL = 'HDSUtilities?HDSService=HDSData&DefaultDBName='+attributes[0]
                   + '&Command=rightsObject'
                   + '&ObjectURI='+ objectURI
                   + '&ObjectPrfURI='+ sPrfUri;
          var xmlDoc = OpenXmlHttpSync(vURL);
          if (xmlDoc != null) {
            //vURLToOpen += "&Rights=";
            if (xmlDoc.getAttribute("R_READ") == "yes") {
              sReturn += "1";
            } else {
              sReturn += "0";
            }
            if (xmlDoc.getAttribute("R_WRITE") == "yes") {
              sReturn += "1";
            } else {
              sReturn += "0";
            }
            if (xmlDoc.getAttribute("R_MOVE") == "yes") {
              sReturn += "1";
            } else {
              sReturn += "0";
            }
            if (xmlDoc.getAttribute("R_COPY") == "yes") {
              sReturn += "1";
            } else {
              sReturn += "0";
            }
            if (xmlDoc.getAttribute("R_DEL") == "yes") {
              sReturn += "1";
            } else {
              sReturn += "0";
            }
            if (xmlDoc.getAttribute("R_RIGHTS") == "yes") {
              sReturn += "1";
            } else {
              sReturn += "0";
            }
            sReturn += sRightLink;
          } else {
            sReturn = "000000"+sRightLink;
          }
        } else {
          sReturn = sRights+sRightLink;
        }
        return sReturn;
      }
      // Afficher l'objet
      // dbName : Nom de la base ou vide
      // tablename : Nom de la table ou vide
      // ukFieldValue : Identifiant de l'objet ou URI
      // sPrfUri : URI profile
      // lLinkID : Identifiant du lien entre objet et noeud
      // objName : Nom de l'objet
      // wndName : Nom de la fenetre (_self, ...)
      // Rights : chaine 0 et 1 pour droits modif/copy/mngrights/detach
      //
      // sManage : Mode admin ou consult (yes/no)
      function showObj(bModif,dbName, tableName, ukFieldValue,sPrfUri, sDBTable, sDocsDBName, lLinkID, lNodeID, objName, wndName, sRights,sRightLink,sManage) {
        var objectURI  = getObjectURI(dbName, tableName, ukFieldValue);
        var attributes = getRecordAttributes (dbName, tableName, ukFieldValue);
        var sModeDisp = "VIEW";
        if (bModif && sManage == "yes") {
          sModeDisp = "UPDATE";
        }
        var sVRights = getRightsToShowObj(attributes,objectURI,sPrfUri,sRights,sRightLink);
        if (sVRights.charAt(1) == '0') {
            sModeDisp = "VIEW";
        }

        var sShortObjName = shortLabel(objName);
        sShortObjName = sShortObjName.replace(/\"/g,"\\\"");
        sShortObjName = escape(sShortObjName);
        if (document.forms.sendShowObj) {
          document.forms.sendShowObj.Template.value       = _gRecordTpl;
          document.forms.sendShowObj.Code.value           = attributes[2];
          document.forms.sendShowObj.IsUKFieldAlpha.value = "no";
          document.forms.sendShowObj.DBName.value         = attributes[0];
          document.forms.sendShowObj.TableName.value      = attributes[1];
          document.forms.sendShowObj.DBTable.value        = sDBTable;
          document.forms.sendShowObj.ContextParams.value  = "R.ProfileURI="+sPrfUri+";R.ProfileContext=HDS,Tree;R.SERVICENAME=HDS;R.ServicesList=hds;HDS.NodeID="+lNodeID+";HDS.LinkID="+lLinkID+";HDS.Rights="+sVRights+";HDS.Manage="+sManage+";HDS.ObjName="+sShortObjName;
          document.forms.sendShowObj.Mode.value           = sModeDisp;
          document.forms.sendShowObj.submit();
        } else {
          var vURLToOpen = "ShowPage?Template="+_gRecordTpl
                         + "&Code="+attributes[2]
                         + "&IsUKFieldAlpha=no"
                         + "&DBName="+attributes[0]
                         + "&TableName="+attributes[1]
                         + "&DBTable="+sDBTable
                         + "&ContextParams=R.ProfileURI="+sPrfUri+";R.ProfileContext=HDS,Tree;R.SERVICENAME=HDS;R.ServicesList=hds;HDS.NodeID="+lNodeID+";HDS.LinkID="+lLinkID+";HDS.Rights="+sVRights+";HDS.ObjName="+sShortObjName+";HDS.Manage="+sManage
                         + "&Mode="+sModeDisp
                         + "&hdsShowObjDoc=${sd.hdsShowObjDoc}"
                         + "&hdsDisplayFirstDoc=${sd.hdsDisplayFirstDoc}"
                         + "&UseFM=yes";
          if (bDebug) {
            alert(vURLToOpen);
          }
          window.open(vURLToOpen,wndName);
        }
      }
      function getRightsToShowNode(nodeID, sRights) {
        var sReturn = "";
        if (sRights == "") {
          var vURL = "HDSTreeView?Command=GetLevelPage"
                   + "&DefaultDBName="+incDBName
                   + "&NodeID="+nodeID
                   + "&GetNode=False"
                   + "&GetObj=False"
                   + "&Count=0"
                   + "&First=0"
                   + "&NodeLst=False";
          var xmlDoc = OpenXmlHttpSync(vURL);
          if (xmlDoc != null) {
            if (xmlDoc.getAttribute("R_READ") == "yes") {
              sReturn += "1";
            } else {
              sReturn += "0";
            }
            if (xmlDoc.getAttribute("R_WRITE") == "yes") {
              sReturn += "1";
            } else {
              sReturn += "0";
            }
            if (xmlDoc.getAttribute("R_MOVE") == "yes") {
              sReturn += "1";
            } else {
              sReturn += "0";
            }
            if (xmlDoc.getAttribute("R_COPY") == "yes") {
              sReturn += "1";
            } else {
              sReturn += "0";
            }
            if (xmlDoc.getAttribute("R_DEL") == "yes") {
              sReturn += "1";
            } else {
              sReturn += "0";
            }
            if (xmlDoc.getAttribute("R_LINK") == "yes") {
              sReturn += "1";
            } else {
              sReturn += "0";
            }
            if (xmlDoc.getAttribute("R_LINKOBJ") == "yes") {
              sReturn += "1";
            } else {
              sReturn += "0";
            }
            if (xmlDoc.getAttribute("R_RIGHTS") == "yes") {
              sReturn += "1";
            } else {
              sReturn += "0";
            }
          } else {
            sReturn += "00000000";
          }

        } else {
          sReturn = sRights;
        }
        return sReturn;
      }

      // Afficher le noeud
      // nodeID : Identifiant du noeud
      // nodeName : Nom du noeud
      // dfltAssoc : Association par defaut
      // nodetype : Type de noeud
      // skelVal : Valeur du skeleton
      // dataURI : URI des attributs du noeud
      // wndName : Nom de la fenetre (_self, ...)
      // Rights : chaine 0 et 1 pour droits modif/copy/mngrights/detach
      // sManage : Mode admin ou consult (yes/no)
      function showNode(nodeID, nodeName, dfltAssoc, nodeType, skelVal, dataURI, wndName, sRights,sManage) {
        var sNodeName = nodeName.replace(/\"/g,"\\\"");
        sNodeName = escape(sNodeName);
        var sVRights = getRightsToShowNode(nodeID, sRights);
        if (document.forms.sendShowNode) {
          document.forms.sendShowNode.Template.value  = "${sd.hdsPrfPath}/templates/NodeFrame.htm";
          document.forms.sendShowNode.DBName.value    = "${sd.prfDBName}";
          document.forms.sendShowNode.NodeID.value    = nodeID;
          document.forms.sendShowNode.NodeName.value  = sNodeName;
          document.forms.sendShowNode.Manage.value    = sManage;
          document.forms.sendShowNode.DfltAssoc.value = dfltAssoc;
          document.forms.sendShowNode.NodeType.value  = nodeType;
          document.forms.sendShowNode.Skeleton.value  = skelVal;
          document.forms.sendShowNode.ObjectURI.value = dataURI;
          document.forms.sendShowNode.Rights.value    = sVRights;
          
           if(typeof _execMode != 'undefined')
           {
           		if(_execMode=="PrfAssoc")
          			{
          				document.forms.sendShowNode.target="FolderObjs";
          			}
          }
          document.forms.sendShowNode.submit();
        } else {
          var vURLToOpen = "ShowPage?Template=${sd.hdsPrfPath}/templates/NodeFrame.htm"
                         +"&DBName=${sd.prfDBName}"
                         +"&NodeID="+nodeID
                         +"&NodeName="+escape(sNodeName)
                         +"&Manage="+sManage
                         +"&DfltAssoc="+dfltAssoc
                         +"&NodeType="+nodeType
                         +"&Skeleton="+skelVal
                         +"&ObjectURI="+dataURI
                         +"&Rights="+sVRights;
          if (bDebug) {
            alert(vURLToOpen);
          }
          window.open(vURLToOpen,wndName);
        }
      }

      var urlUploadOpenerRedirect = "";
      var urlUploadOpenerTarget = "";
      // Afficher les fichiers attaches
      function fUploadForm(dbName,tableName,dbTable,sDocsDBName,vKey)
      {
        var vUrl = 'ShowPage?Template=Records/upload.htm&UseFM=yes&DBName='+dbName
                 + '&TableName='+tableName
                 + '&UniqueKeyValue=' + vKey
                 + '&ServiceName=HDS';
        vUrl += '&DBTable=' + dbTable
             +'&ModeUpdFile='+_sModeUpdFile
             +'&DocsDBName='+sDocsDBName
             +'&ShuntGroup=HDS'
             +'&FrameOpener=ObjToolBar';
        var currentUrl = ""+findFrame('ObjShow').location;
        if (currentUrl) {
          var idx = currentUrl.indexOf("ShowPage");
          if (idx > 0) {
            currentUrl = currentUrl.substring(idx);
            urlUploadOpenerRedirect = currentUrl;
            urlUploadOpenerTarget = "ObjShow";
          }
        }
        window.open(vUrl, 'ObjShow');
      }
      // Fixer le pointeur de souris
      function setCursor(sCursor) {
        document.body.style.cursor = sCursor;
      }
      // Afficher le contenu d'un noeud
      function showNodeContent(nodeID,nodeName,wndName,sManage) {
        var sNodeName = shortLabel(nodeName);
        if (document.forms.sendShowNodeContent) {
          var sNodeName1 = escape(sNodeName.replace(/\"/g,"\\\""));
          var sNodeName2 = escape(sNodeName.replace(/\"/g,""));
          document.forms.sendShowNodeContent.Template.value      = "${sd.hdsPrfPath}/templates/ObjLstFrame.htm";
          document.forms.sendShowNodeContent.DefaultDBName.value = incDBName;
          document.forms.sendShowNodeContent.NodeID.value        = nodeID;
          document.forms.sendShowNodeContent.ObjSortArg.value    = _sObjSortArg;
          document.forms.sendShowNodeContent.ObjSortAsc.value    = _sObjSortAsc;
          document.forms.sendShowNodeContent.ModePg.value        = _ModePg;
          document.forms.sendShowNodeContent.Manage.value        = sManage;
          document.forms.sendShowNodeContent.FieldList.value     = _sFieldList;
          document.forms.sendShowNodeContent.Count.value         = _nCountPg;
          document.forms.sendShowNodeContent.NodeName.value      = sNodeName2;
          document.forms.sendShowNodeContent.NodeName_.value     = sNodeName1;
          document.forms.sendShowNodeContent.ListSize.value      = _ListSize;
          document.forms.sendShowNodeContent.submit();
        } else {
          var sNodeName1 = escape(sNodeName.replace(/\"/g,"\\\""));
          var sNodeName2 = escape(sNodeName.replace(/\"/g,""));
          var vURL = "ShowPage?Template=${sd.hdsPrfPath}/templates/ObjLstFrame.htm"
                   + "&DefaultDBName="+incDBName
                   + "&NodeID="+nodeID
                   + "&ObjSortArg="+_sObjSortArg
                   + "&ObjSortAsc="+_sObjSortAsc
                   + "&ModePg="+_ModePg
                   + "&Manage="+sManage
                   + "&FieldList="+_sFieldList
                   + "&Count="+_nCountPg
                   + "&NodeName="+sNodeName2
                   + "&NodeName_="+sNodeName1
                   + "&ListSize="+_ListSize
                   + "&UseFM=yes";
          window.open(vURL,wndName);
        }
      }
      ////////////////////////
      // Gestion des droits //
      ////////////////////////
      var _gRightsTpl = "${sd.hdsPrfPath}/templates/hdsRights.htm";
      function MngRightObject(dbName, tableName, ukFieldValue,sPrfUri, objName) {
        var objURI = getObjectURI(dbName, tableName, ukFieldValue);
        var attributes = getRecordAttributes (dbName, tableName, ukFieldValue);
        var vUrlToOpen = "";
        var vURL = 'HDSUtilities?HDSService=HDSData&DefaultDBName='+incDBName
                   +'&Command=rightsObject'
                   +'&ObjectURI='+objURI
                   +'&ObjectPrfURI='+sPrfUri;
        var tmpXMLDoc = OpenXmlHttpSync(vURL);
        if (tmpXMLDoc != null && tmpXMLDoc.getAttribute("R_RIGHTS") == "yes") {
          vUrlToOpen = 'HDSUtilities?Template='+_gRightsTpl
                     + '&NewWnd=True&ProfilesRights=true'
                     + '&HDSService=HDSRights'
                     + '&HDSDBName='+incDBName
                     + '&Command=GetRights'
                     + '&Type=Object'
                     + '&ObjectPrfURI='+sPrfUri
                     + '&RecordDBName='+attributes[0]
                     + '&RecordTableName='+attributes[1]
                     + '&RecordDkey='+attributes[2]
                     + '&InfoTitle='+ shortLabel(objName);
        }
        if (vUrlToOpen != "") {
          window.open(vUrlToOpen, 'WndMngRight');
        } else {
          alertES("YouCannotModifyRights");
        }

      }
      function MngRightNode(nodeID, nodeName, wndtarget) {
        var vUrl = 'HDSUtilities?Template='+_gRightsTpl
                 + '&NewWnd=True&ProfilesRights=true'
                 + '&HDSService=HDSRights'
                 + '&HDSDBName='+incDBName
                 + '&Command=GetRights'
                 + '&Type=Node'
                 + '&RecordDkey='+nodeID
                 + '&InfoTitle='+ shortLabel(nodeName);

        if (vUrl != "") {
            if (!wndtarget) {
                wndtarget = 'WndMngRight';
            }
          window.open(vUrl, wndtarget);
        } else {
          alertES("YouCannotModifyRights");
        }
      }
      function Mng_RightNode(sNodeName,sNodeId,wndName,isRootNode) {
        var vUrl = 'HDSUtilities?NewWnd=False'
                 + '&Template=' + _gRightsTpl
                 + '&HDSService=HDSRights&ProfilesRights=true'
                 + '&HDSDBName='+incDBName
                 + '&Command=GetRights'
                 + '&Type=Node'
                 + '&RecordDkey='+sNodeId
                 + '&InfoTitle='+shortLabel(sNodeName);
        if(isRootNode != null){
            vUrl += "&isRootNode="+isRootNode;
        }
        window.open(vUrl, wndName);
      }
      function Mng_RightObject(sObjectName,sObjectURI,wndName,sPrfUri) {
        var attributes = getRecordAttributes ('', '', sObjectURI);
        var vUrl = 'HDSUtilities?NewWnd=False&ProfilesRights=true'
                 + '&Template='+_gRightsTpl
                 + '&HDSService=HDSRights'
                 + '&HDSDBName='+incDBName
                 + '&Command=GetRights'
                 + '&Type=Object'
                 + '&RecordDBName='+attributes[0]
                 + '&RecordTableName='+attributes[1]
                 + '&RecordDkey='+attributes[2]
                 + '&ObjectPrfURI='+sPrfUri
                 + '&InfoTitle='+shortLabel(sObjectName);
        window.open(vUrl, wndName);
      }
      function Mng_RightObjectType(sObjectTypeName,sObjectTypeURI,wndName,sPrfUri) {
        var attributes = getRecordAttributes ('', '', sObjectTypeURI+"/-1");
        var vUrl = 'HDSUtilities?Template=' + _gRightsTpl
                 + '&HDSService=HDSRights'
                 + '&HDSDBName='+incDBName
                 + '&Command=GetRights'
                 + '&Type=Object'
                 + '&ObjectPrfURI='+sPrfUri
                 + '&RecordDBName='+attributes[0]
                 + '&RecordTableName='+attributes[1]
                 + '&RecordDkey=-1'
                 + '&InfoTitle='+shortLabel(sObjectTypeName);
        window.open(vUrl, wndName);
      }
      function addObjFullRights(sDBName,sTableName,sDkey,sPrfUri) {
        var sStr = '<XmlRights>';
        sStr += '<ActorRight>';
        sStr += '<ActorType>0</ActorType>';
        sStr += '<ActorName>${se.usercode}</ActorName>';
        sStr += '<Rights>';
        sStr += '<R_READ>yes</R_READ>';
        sStr += '<R_WRITE>yes</R_WRITE>';
        sStr += '<R_MOVE>yes</R_MOVE>';
        sStr += '<R_COPY>yes</R_COPY>';
        sStr += '<R_DEL>yes</R_DEL>';
        sStr += '<R_RIGHTS>yes</R_RIGHTS>';
        sStr += '</Rights>';
        sStr += '</ActorRight>';
        sStr += '</XmlRights>';
        var sUrl = 'HDSUtilities?'
                 + '&HDSService=HDSRights'
                 + '&HDSDBName='+incDBName
                 + '&Command=SetRightsVerifParams'
                 + '&Type=Object'
                 + '&ObjectPrfURI='+sPrfUri
                 + '&RecordDBName='+sDBName
                 + '&RecordTableName='+sTableName
                 + '&RecordDkey='+sDkey
                 + '&XmlRights='+sStr;
        var xmlDoc = OpenXmlHttpSync(sUrl);
      }

      function trimStr(str){
        var sReturn;
        sReturn = str;
        sReturn = sReturn.replace(/^\s*|\s*$/g,"");
        sReturn = sReturn.replace(/\r*|\n*$/g,"");
        return sReturn;
      }

function objRules(sDBName, sTableName, sKey, lProfileID, bDetachObj,sRuleMode,sObjPrfUri) {
  var sUrl = "HDSUtilities?HDSDBName="+incDBName
           + "&HDSService=HDSRules"
           + "&Command=putObj"
           + "&ObjDBName="+sDBName
           + "&ObjTableName="+sTableName
           + "&ObjectId="+sKey
           + "&ObjDataType="+lProfileID
           + "&RuleMode="+sRuleMode;
  if (sObjPrfUri && sObjPrfUri != "") {
    sUrl = sUrl + "&ObjectPrfURI="+sObjPrfUri;
  }
  if (bDetachObj) {
    sUrl = sUrl + "&DetachObj=true";
  }
  var xmlDoc = OpenXmlHttpSync(sUrl);
  var vStr = xmlHttpHdsTpl.responseText;
  if (vStr.indexOf("OK") == -1) {
    // Erreur d'execution des regles de classement automatique
    alert("${tr.ErrorWhileAssociatingObject}");
  }
/*
    xmlHttpHdsTpl.open('POST', sUrl, true);
    xmlHttpHdsTpl.setRequestHeader('charset', 'UTF-8');
    xmlHttpHdsTpl.setRequestHeader('RequestType', 'XmlHttpStream');
    xmlHttpHdsTpl.onreadystatechange=function() {
      if (xmlHttpHdsTpl.readyState==4) {
        var vStr = xmlHttpHdsTpl.responseText;
        if (vStr.indexOf("OK") == -1) {
          // Erreur d'execution des regles de classement automatique
          alert("${tr.ErrorWhileAssociatingObject}");
        }
      }
    }
    xmlHttpHdsTpl.send(null);
*/
}


