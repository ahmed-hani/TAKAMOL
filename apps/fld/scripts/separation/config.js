//params
	var PLI_DBNAME="${sd.fldDBName}";
	var PLI_TBNAME="${sd.fldDBTable}";
	var PLI_SEARCH="${sd.fldSearchViewName}";
	var PRF_DBNAME="${sd.prfDBName}";
	//Translations

	var tr= new Object();
	tr["Overview"]="${tr.Overview}";
	tr["OpenFolder"]="${tr.OpenFolder}";
	tr["OpenFullPage"]="${tr.OpenFullPage}";
	tr["Open"]="${tr.Open}";
	tr["Delete"]="${tr.Delete}";
	tr["New"]="${tr.New}";
	tr["MultiEditMode"]="${tr.MultiEditMode}";
	tr["MultiEditModeTip"]="${tr.MultiEditModeTip}";
	tr["Viewer"]="${tr.Viewer}";
	tr["Documents"]="${tr.Documents}";
	tr["Pli"]="${tr.Folder}";
	tr["Cfs"]="${tr.Cfs}";
	tr["ClickADocument"]="${tr.ClickADocument}";
	tr["ClickAFILE"]="${tr.ClickAFILE}";
	tr["NoFilesFound"]="${tr.NoFilesFound}";
	tr["Metadata"]="${tr.Metadata}";
	tr["TreeView"]="${tr.TreeView}";
	tr["Commit"]="${tr.Commit}";
	tr["DocumentList"]="${tr.DocumentList}";
	tr["Update"]="${tr.Update}";
	tr["OpenInWebdav"]="${tr.OpenInWebdav}";
	tr["Modify"]="${tr.Modify}";
	tr["Rights"]="${tr.Rights}";
	tr["Signature"]="${tr.Signature}";
	tr["PDFToolbox"]="${tr.PDFToolbox}";
	tr["TIFFToolbox"]="${tr.TIFFToolbox}";
	tr["ImageMetadata"]="${tr.ImageMetadata}";
	tr["UnknownError"]="${tr.UnknownError}";
	tr["Unknown"]="${tr.Unknown}";
	tr["PliAlreadyOpened"]="${tr.PliAlreadyOpened}";
	tr["Cut"]="${tr.Cut}";
	tr["Copy"]="${tr.Copy}";
	tr["Paste"]="${tr.Paste}";
	tr["Rename"]="${tr.Rename}";
	tr["Refresh"]="${tr.Refresh}";
	tr["MoveDown"]="${tr.MoveDown}";
	tr["MoveUp"]="${tr.MoveUp}";
	tr["Down"]="${tr.Down}";
	tr["Up"]="${tr.Up}";
	tr["Ok"]="${tr.Ok}";
	tr["AttachToPrevious"]="${tr.AttachToPrevious}";
	tr["AttachToNext"]="${tr.AttachToNext}";
	tr["Cancel"]="${tr.Cancel}";
	tr["Merge"]="${tr.Merge}";
	tr["Editor"]="${tr.Editor}";
	tr["Save"]="${tr.Save}";
	tr["whichActionYouWantToPerformforThisDocumentFiles?"]="${tr.whichActionYouWantToPerformforThisDocumentFiles?}";
	tr["Working"]="${tr.Working}";
	tr["Above"]="${tr.Above}";
	tr["Below"]="${tr.Below}";
	tr["Replace"]="${tr.Replace}";
	tr["AddDocument"]="${tr.AddDocument}";
	tr["PleaseEnterALabel"]="${tr.PleaseEnterALabel}";
	tr["GED"]="${tr.GED}";
	tr["Upload"]="${tr.Upload}";
	tr["Scan"]="${tr.Scan}";
	tr["SelectaTable"]="${tr.SelectaTable}";
	tr["SelectaDataBase"]="${tr.SelectaDataBase}";
	tr["YouMustOpenTwoPli"]="${tr.YouMustOpenTwoPli}";  
	tr["MergePli"]="${tr.MergePli}";
	tr["AreYousureYouWantToMergeBothPli?"]="${tr.AreYousureYouWantToMergeBothPli?}"; 
	tr["LicenseErrorDisconnexion"]="${tr.LicenseErrorDisconnexion}";
	tr["DisconnectedAlertMessage"]="${tr.DisconnectedAlertMessage}";
	tr["MakeCfs"]="${tr.StartDemand}";
	tr["Others"]="${tr.Others}";
	tr["AreYouSureYouWantToDeleteIt?"]="${tr.AreYouSureYouWantToDeleteIt?}";
	tr["Others"]="${tr.Others}";
	tr["TableName"]="${tr.TableName}";
	tr["UsePrf"]="${tr.UsePrf}";
	tr["DBName"]="${tr.DBName}";
	tr["DeleteCurrentPageOnly"]="${tr.DeleteCurrentPageOnly}";
	tr["DeletingFile..."]="${tr.DeletingFile...}";
	tr["DeleteFile"]="${tr.DeleteFile}";
	tr["PliEmpty.DeleteIt?"]="${tr.PliEmpty.DeleteIt?}";
	tr["ShowAllPages?"]="${tr.ShowAllPages?}";
	tr["yes"]="${tr.Yes}";
	tr["no"]="${tr.No}";
	tr["Question"]="${tr.Question}";
	tr["ChooseSqlTarget"]="${tr.ChooseSqlTarget}";
	tr["Duplicate"]="${tr.duplicate}";
	tr["DoYouWantToOpenTheDuplicatedFolder"]="${tr.DoYouWantToOpenTheDuplicatedFolder}";
	
	
	/*<!--
    <params>
      <param>
        <Mode>query</Mode>
        <command>select * from CSMENU where PARENTMENU='topSplitFolder' order by RANK</command>
        <TableName>CSMENU</TableName>
        <rs>CSMENU</rs>
        <Count>yes</Count>    
      </param>
    </params>
    -->*/
   
   <if CSMENU_RecordCount &gt; 0>
    
   
	__OTHERS=new  Ext.Toolbar.SplitButton ({ 
							
													
							iconCls:'icon_go',					        
					        tooltip: {text:t("Others"), autoHide:true},	 
					       	menu : {items:[
					       	<assign i=0>
					       	<foreach record in CSMENU>
					       	<if i &gt; 0>
					       	,
					       	</if>
   							{ 
								
								text:"${record.CAPTION}",
								icon: "${record.ICON}", 
								cls: "x-btn-text-icon",					        
						        tooltip: {text:"${record.CAPTION}", autoHide:true}, 
						       	handler:  function(){
						       		var sAction="${record.ACTION}";
						       		if(sAction.indexOf("url:")==0){
						       			sAction=sAction.substr(4);
						       		}
						       		window.open(sAction,"${record.TARGET}");
						       	
						       	}			           
					    	}
					    		<assign i=i+1>
					    	
   					 	</foreach>
					       	] }        
					    })
<else>
__OTHERS=" ";//it's a spacer
</if>				    
