package es.cls.dms.exception;

import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;

public enum DMS_ERROR {
     
	ATTACHMENTS_MANDATORY(78, "AttachmentsMandatory"),FILE_SIZE_LIMIT_EXCEEDED(77, "FileSizeLimitExceeded"),FILE_EXIST(66, "FileAlreadyExist"), CANT_UPLOAD(1, "CouldntUpload"), ERROR(2, "UnkownError"), FILE_LOCKED(3, "FileLocked"), NO_RIGHT(4, "NoRight"), HDS_OBJ_ERROR(
               5, "HDS_OBJECT_ERROR"), ATTACH_PROBLEM(5, "AttachmentProblem"), CHKIN_ERROR(6, "CheckInError"), CHKOUT_ERROR(7, "CheckInError"), DBSAVE_ERROR(
               8, "SaveDBError"), CONTENTTYPE_GET(9, "GetContentTypeError"), GetNodeContenTypeSelected(10, "GetNodeContenTypeSelected"), COPY_ERROR(
               11, "CopyError"), CUT_ERROR(12, "CutError"), DELETE_ERROR(13, "DeleteError"), RBRestoreERROR(14, "ERROR_IN_Recycle_Bin_Restore"), GetRecycleBinRecordsERROR(
               15, "ERROR_IN_Recycle_Bin_in_Get_all_Records"), QUERY_BUILD_ERROR(16, "QUERY_BUILD_ERROR"), PARSE_DATA_ERROR(17, "PARSE_DATA_ERROR"), NameIsDuplicate(18,
               "NameIsDuplicate"), SET_CONTENT_TYPE_ERROR(12, "SET_CONTENT_TYPE_ERROR"), PERMISSON_ERROR(12, "PERMISSION_ERROR"), VERSION_HISTORY_DATATABLE_ERROR(1,"VERSION_HISTORY_DATATABLE_ERROR"),
     CONTENT_TYPE_ORDER_DATATABLE_ERROR(1,"CONTENT_TYPE_ORDER_DATATABLE_ERROR"), 
     MENU_PERMISSION(1,"MENU_PERMISSION"),GetContenTypeOfNode_Error(1,"GetContenTypeOfNode_Error")  ,
     DMS_INTERPRET_ERROR(5,"DMS_INTERPRET_ERROR"),
     FIELD_ERROR(5,"FIELD_ERROR"),
     VIEW_FIELDS_ERROR(6,"VIEW_FIELDS_ERROR"),
     GRID_VIEW_ERROR(6,"GRID_VIEW_ERROR"),
     GET_INFO(8,"GET_INFO"), 
     FOLDER_SEARCH_ERROR(8,"FOLDER_SEARCH_ERROR"),
     SET_CONTENTTYPE_DEFAULT(10,"SET_CONTENTTYPE_DEFAULT"),
     CANT_DELET_CONTENTTYPE(11,"CANT_DELET_CONTENTTYPE"),
     CONTENTTYPE_CREATE(12,"CONTENTTYPE_CREATE"),
     FOLDERCOPY(13,"FOLDERCOPY"),
     ERRORROUTE(14,"ERRORROUTE"),
     ATTACH_Error(15,"ATTACH_Error"), FOLDERCOPY_EXIST(16,"FolderExists"), GET_LINKS_ERROR(17,"GetLinksError"), ADD_LINKS_ERROR(18,"AddLinksError"),CANT_MODIFY_DEFAULT(18,"MODIFY_DEFAULT"), MULTI_UPLOAD_ERROR(19,"MultiUploadError"), RECORD_QUERY_ERROR(20,"RecorQueryBuildError")
     , SUBFOLDEROFPARENT(20,"SUBFOLDEROFPARENT"), VERSON_RECORD_ERROR (21,"VERSONRECORDERROR"),
     DIFFERENTTYPEFOLDERS(21,"DIFFERENTTYPEFOLDERS"), FILE_EXIST_RESTORE(22,"FileAlreadyExistRestore"),
     RESTORE_CAB_FILE(23,"RESTORE_CAB_FILE"), RESTORE_CAB_FOLDER(24,"RESTORE_CAB_FOLDER"),
     CUT_ERROR_ALREADY_EXIST(25,"CUT_ERROR_ALREADY_EXIST"), CABINET_ALREADY_EXIST (26,"CABINET_ALREADY_EXIST"),
     PLAN_FIELD_NOT_STAISFIED(27,"PLAN_FIELD_NOT_STAISFIED"), 
     NO_PLAN_FOR_CT(28,"NO_PLAN_FOR_CT"), CHECK_IN_PERMISSION(29,"CHECK_IN_PERMISSION"),
     DUPLICATE_DOCUMENT(33,"DUPLICATE_DOCUMENT"),
     CHECK_OUT_PERMISSION(30,"CHECK_OUT_PERMISSION"),DISCARD_CHECK_OUT_PERMISSION(31,"DISCARD_CHECK_OUT_PERMISSION"),MAX_NUMBER_EXCEEDED(32,"MaxNumberOfNodesExceeded"),
     CANT_MODIFY_VIEW(34,"CANT_MODIFY_VIEW");     
     private int    status;
     private String message;
     
     private DMS_ERROR(int status, String message)
     {
          this.status = status;
          this.message = message;
     }
     
     public int getStatus()
     {
          return status;
     }
     
     public void setStatus(int status)
     {
          this.status = status;
     }
     
     public String getMessage()
     {
          return clsStaticData.transKeyWord(this.message , CurrentESSession.getPreferedUserLanguage());
     }
     
     public void setMessage(String message)
     {
          this.message = message;
     }
     
}