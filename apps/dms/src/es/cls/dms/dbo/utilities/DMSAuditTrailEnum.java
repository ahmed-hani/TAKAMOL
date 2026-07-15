/**
 * 
 */
package es.cls.dms.dbo.utilities;

/**
 * @author ara
 *
 */
public enum DMSAuditTrailEnum {
	savemodifycontenttype,
	manipulatecabinet,
	savefolder,
	savefolderfromrules,
	permadeleteallitems,
	permadeleteitems,
	deletefolder,
	softdeletefolderorcabinet,
	renamecontainer,
	renamecontainerandcheckchange,
	multipleupload,
	uploadnewversion,
	multipleuploadsimul,
	softdeleterecords,
	restoredeleteditems,
	addtosinglelink,
	savenewlink,
	deletelink,
	editlink,
	deletepermission,
	setdefaultcontenttypes,
	deletecontenttype,
	setcontenttype,
	saveeditpermission,
	inviteuser,
	deleteuserfromfolderpermission,
	scanmultidocument,
	savescannedimagestopdf,
	skipscan,
	uploadimages,
	savequery,
	deletesavedquery,
	closeroute,
	copydocument,
	copyfolder,
	cutdocument,
	cutfolder,
	emptyclipboard,
	pasteactions,
	savemenuitempermission,//not used
	downloadfolderzip,
	downloaddocumentszip,
	downloaddocuments,
	savefields,//not used
	deleteview,//not used
	savepermissionmenues,//not used
	prepareupload,
	doupload,//not used
	contenttypechange,//not used
	deleteattachemnts,
	createtable,//not used
	mergepdf,//not used
	downloadrecorddocuments,
	openviewer,//begin viewer 
	printviewer,
	insertblankabove,
	insertblankbelow,
	insertfileabove,
	insertfilebelow,
	deletepage,
	rotateright,
	rotatedown,
	rotateleft,
	originalorientation,
	changeposition,//end viewer
	
}
