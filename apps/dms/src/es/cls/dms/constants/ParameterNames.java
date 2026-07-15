/**
 * 
 */
package es.cls.dms.constants;

/**
 * @author ara
 *
 */
public interface ParameterNames {
	//Default DMS Starting Node Id
	public static final String DMS_ROOT_FOLDER = "hdNodeId";
	//Default DMS Starting Pattern Node Id
	public static final String DMS_PATTERN_FOLDER = "dmsPatternRootId";
	//Dms Recycle Bin Node Id
	public static final String RECYCLE_BIN_FOLDER = "RecycleBinNode";
	//Default Separator Image
	public static final String SEPERATOR_IMAGE = "SeparatorImage";
	//Default Content Type when creating a new folder
	public static final String NODE_DEFAULT_CONTENT_TYPE = "nodeDefaultContentTypeId";
	//Node Default Folder Content Type when creating a new folder
	public static final String NODE_DEFAULT_FOLDER_CONTENT_TYPE = "nodeDefault_folder_ContentTypeid";
	//Default Prefix for profile added on each folder created
	public static final String DEFAULT_PREFIX_NAME = "nodeDefaultProfilePrefixName";
	//Default role to be assigned for ALL DMS Users (NOTE:Don't remove this role from any User that uses the DMS. When assigning tables to role dynamically)
	public static final String DEFAULT_DMS_ROLE = "defaultDMSRole";
	//The Default Permission DKEY From DMS Permission Level Table (DMS_HDS_PERMISSION_LEVEL)
	public static final String DEFAULT_DPERMISSION_ID = "deafultPermissionId";
	//Max Number of Nodes that can be added to the DMS
	public static final String MAX_FOLDER_NUMBER = "dmsMaxNumberOfNodes";
	//The Default DMS ContentType Profile (Must be created Profile and Assigned to hdsPRF)
	public static final String DEFAULT_PROFILE = "DmsDefaultContentTypeProfile";
	//The Default Number to Get in Recent Files
	public static final String RECENT_FILES_COUNT = "RecentFilesTopCount";
	//Index Name For Content Search
	public static final String CONTENT_SEARCH_INDEX = "ContentSearchIndexName";
	//SolrSuggesterIndex
	public static final String SOLR_SUGGESTER_INDEX = "SolrSuggesterIndex";
	//Show Signature on DMS Main Grid
	public static final String ALLOW_SIGNATURE = "AllowSignature";
	//DoOcrOnAttachedDocuments
	public static final String OCR_ATTACHED_ELEMENTS = "OCRAttachedElements";
}
