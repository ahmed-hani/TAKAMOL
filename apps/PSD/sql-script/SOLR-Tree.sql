Three new fields are added "ACCEPT_ORIGINAL", "CIRCULAR_BRANCH","TRUE_CONST"
Update in core and  in Solr document. And then reindex all.
(Note: Put default value tree to TRUE_CONST after you import the new fields in everteam_analytics)


 
  CREATE OR REPLACE FORCE VIEW "PSD_CTS"."CTS_FOLDER_TRANSFER_SOLR" ("FOLDER_ID", "REFERENCE_NUMBER", "LABEL", "SERVICE_TYPE", "NOTE", "CREATION_DATE", "TYPE", "STATUS", "CREATED_BY", "MODIFIED_BY", "CREATED_BY_ID", "TARGET", "PRIVACY", "PRIORITY", "RECEIVE_DATE", "SOURCE", "FOLDER_DUEDATE", "TRANSFER_ID", "TRANSFER_FROM", "TRANSFER_FROM_DEPT", "TRANSFER_FROM_DEPT_ID", "TRANSFER_TO", "TRANSFER_TO_DEPT", "TRANSFER_RECIPIENT_ENGLISH", "TRANSFER_RECIPIENT_ARABIC", "PURPOSE_NAME_ENGLISH", "PURPOSE_NAME_ARABIC", "TRANSFER_NOTE", "TRANSFER_DATE", "TRANSFER_TYPE_ARABIC", "TRANSFER_SUBJECT", "TRANSFER_STATUS", "TRANSFER_TYPE", "TRANSFER_TYPE_TEXT", "TRANSFER_PURPOSE", "DUEDATE", "TRANSFER_PRIORITY", "TRANSFER_FOLLOWUP", "DELEGATE_FOR", "ON_BEHALF", "SOURCE_NAME", "TARGET_NAME", "IS_NEW", "BODY", "REGISTERED_DATE", "CLASSIFICATION", "POSITION", "CLASSIFICATION_EN", "CLASSIFICATION_ARABIC", "EXTERNAL_REF_DATE", "TRANSFER_FROM_DEPT_ARABIC", "TRANSFER_TO_DEPT_ARABIC", "TRANSFER_FROM_ARABIC", "TRANSFER_TO_ARABIC", "LOCKEDNAME_ENGLISH", "LOCKEDNAME_ARABIC", "LOCKEDBY", "LOCKEDBY_ID", "CLOSEDBY_ID", "TRANSFER_HIJRI_DATE", "ATTACHMENT_NUM", "FOLLOWUP_END_DATE", "FOLLOWUP_END_DATE_HIJRI", "IS_FOLLOWUP_CLOSED", "FOLLOWUP_CLOSE_COMMENT", "DOCCOUNT", "HAS_LINKED_CORRESPONDENCE", "IS_CIRCULAR", "IS_REGULATION", "OLD_ISCIRCULAR", "PARENT_TRANSFER", "ISEXTERNAL", "PHONE_NUMBER", "NATIONAL_ID", "SEND_SMS_NOTIFICATION", "REMARK", "PHYSICAL_LOCATION", "MAIN_SUBJECT", "SUB_SUBJECT", "FILE_NUMBER", "ID_TYPE", "SIGNED_BY", "EDITED_BY", "CREATOR_ID", "SECRET_NUMBER", "ACCEPTED", "REJECTED", "EXTERNAL_REFERENCE", "EXTERNAL_REF_DATE_HIJRI", "CREATION_DATE_HIJRI", "ATTACHMENT_DESCRIPTION", "TO_DELIVERY_TYPE", "TO_SIDE_FLAG", "MIGRATED_SEQ_YEAR", "DIRECT_RESPONSIBLE", "PHYSICAL_RECIPIENT", "YEAR", "TRANSFER_TIME", "TEMPLATE_VIEW", "IS_ELECTRONIC", "TRANSFER_FROM_BRANCH", "TRANSFER_TO_BRANCH", "PRIVACY_NAME", "SERVICE_NAME", "ACCEPT_ORIGINAL", "CIRCULAR_BRANCH", "TRUE_CONST") AS 
  SELECT f.dkey AS Folder_id,
      f.reference_number,
      f.label,
      f.service_type,
      f.note,
      f.creation_date,
      f.TYPE,
      f.status,
      f.created_by,
      f.MODIFIED_BY,
      f.created_by_id,
      f.target,
      f.privacy,
      f.priority,
      f.receive_date,
      f.source,
      NVL2(f.folder_duedate ,TO_CHAR(TO_DATE(f.folder_duedate , 'dd/MM/yyyy') , 'YYYY-MM-DD"T"hh24:mi:ss"Z"'),TO_CHAR(TO_DATE(f.CREATION_DATE , 'dd/MM/yyyy') , 'YYYY-MM-DD"T"hh24:mi:ss"Z"'))folder_duedate,
      t.dkey AS transfer_id,
      t.transfer_from,
      t.transfer_from_dept,
      t.transfer_from_dept_id,
      t.transfer_to,
      t.transfer_to_dept,
      '' as transfer_recipient_ENGLISH,
      nvl(TO_DEP.DESCRIPTION_AR,EXT.ORG_NAME_AR) transfer_recipient_ARABIC,
      t_purpose.PURPOSE_NAME_EN PURPOSE_NAME_ENGLISH,
	    t_purpose.PURPOSE_NAME_AR PURPOSE_NAME_ARABIC,
      t.transfer_note,
      TO_CHAR(t.transfer_date , 'YYYY-MM-DD"T"hh24:mi:ss"Z"')transfer_date,
     decode(f.type, 'Incoming', 'وارد', 'Internal', 'داخلى', 'Outgoing', 'صادر')  as transfer_type_arabic,
      t.transfer_subject,
      t.transfer_status,
      t.transfer_type,
      t.transfer_type as transfer_type_text,
       t.transfer_purpose,
      t.duedate,
      t.transfer_priority,
      t.transfer_followup,
      t.delegate_for,
      t.TRANSFER_FROM AS On_Behalf,
      f.source_name,
      f.target_name,
      t.is_new,
      F.description as BODY,
      F.REGISTERED_DATE,
      F.CLASSIFICATION,
     '' POSITION,
      '' AS CLASSIFICATION_EN,
      '' AS CLASSIFICATION_ARABIC,
      F.EXTERNAL_REF_DATE,
      FROM_DEP.DESCRIPTION_AR AS transfer_from_dept_ARABIC,
      TO_DEP.DESCRIPTION_AR AS TRANSFER_TO_DEPT_ARABIC,
      FROM_USER.FIRSTNAME_AR || ' ' || FROM_USER.LASTNAME_AR   AS TRANSFER_FROM_ARABIC,
       TO_USER.FIRSTNAME_AR || ' ' || TO_USER.LASTNAME_AR    AS TRANSFER_TO_ARABIC,
      '' as LOCKEDNAME_ENGLISH,
      '' as LOCKEDNAME_ARABIC,
      '' as LOCKEDBY,
      '' as LOCKEDBY_ID,
      t.closedby_id,
      t.transfer_hijri_Date,
      t.attachment_num,
      t.FOLLOWUP_END_DATE,
      t.FOLLOWUP_END_DATE_HIJRI,
      t.IS_FOLLOWUP_CLOSED,
      t.FOLLOWUP_CLOSE_COMMENT,
     (0)  docCount,
     (0) HAS_LINKED_CORRESPONDENCE,
          f.is_circular,
          f.is_regulation,
          t.old_iscircular,
          t.PARENT_TRANSFER,
          t.ISEXTERNAL,
          f.PHONE_NUMBER,
          f.NATIONAL_ID,
          f.SEND_SMS_NOTIFICATION,
          f.REMARK,
          f.PHYSICAL_LOCATION,
          f.MAIN_SUBJECT,
          f.SUB_SUBJECT,
          f.FILE_NUMBER,
          f.ID_TYPE,
          f.SIGNED_BY,
          f.EDITED_BY,
          f.CREATOR_ID,
          f.SECRET_NUMBER,
          t.accepted,
          t.rejected,
          f.external_reference,
          f.EXTERNAL_REF_DATE_HIJRI,
          F.CREATION_DATE_HIJRI,
          f.attachment_description,
          TO_DEP.DELIVERY_TYPE as TO_DELIVERY_TYPE,
          TO_DEP.SIDE_FLAG as TO_SIDE_FLAG,
          F.MIGRATED_SEQ_YEAR,
          t.DIRECT_RESPONSIBLE,
          t.PHYSICAL_RECIPIENT,
          F.year,
          t.transfer_time,
          F.TEMPLATE_VIEW,
		  t.IS_ELECTRONIC,
          t.TRANSFER_FROM_BRANCH_ID,
          t.transfer_to_branch_id,
          P.PRIVACY_NAME_AR AS PRIVACY_NAME,
          DS.NAME_AR AS SERVICE_NAME,
          t.ACCEPT_ORIGINAL,
          t.CIRCULAR_BRANCH,
          'true' as TRUE_CONST
          
    FROM PSD_CTS.cts_transfer t
      JOIN PSD_CTS.CSFOLDER F ON t.FOLDER_ID = F.DKEY
      -- EACH TRANSFER SHOULD HAVE A SENDER DEPARTMENT
      JOIN PORTAL_MOMRA.CSROLE FROM_DEP
      ON T.transfer_from_dept_ID = FROM_DEP.DKEY
      -- EACH TRANSFER SHOULD HAVE A SENDER USER
      left JOIN PORTAL_MOMRA.CSUSER FROM_USER
      ON T.TRANSFER_FROM_ID = FROM_USER.DKEY
      -- TRANSFER NOT NECESSARILY HAS A RECIPIENT USER
       LEFT JOIN PORTAL_MOMRA.CSUSER TO_USER
       ON T.TRANSFER_TO_ID = TO_USER.DKEY

      LEFT JOIN PSD_CTS.CTS_EXT_ORGANIZATION EXT
      ON T.TRANSFER_TO_DEPT = EXT.DKEY
      and t.TRANSFER_TO_DEPT is not null
        and t.isExternal = 1
      LEFT JOIN PORTAL_MOMRA.CSROLE TO_DEP
      ON T.transfer_to_dept = TO_DEP.NAME and (t.isexternal is null or t.isexternal =0)
      LEFT JOIN  PSD_CTS.CTS_TRANSFER_PURPOSE t_purpose ON t_purpose.dkey = t.TRANSFER_PURPOSE
      LEFT JOIN PSD_CTS.CTS_DOCUMENT_SERVICE_TYPE DS ON (DS.SERVICE_ID = F.SERVICE_TYPE)
      LEFT JOIN PSD_CTS.CTS_PRIVACY P ON (P.DKEY = F.PRIVACY);
 


set define off;
Insert into csfilter (DKEY,FILTERNAME,ROLENAME,USERCODE,DBNAME,TABLENAME,FILTERTEXT,FILTERTYPE,INDEXNAME) values ((select max(dkey)+1 from csfilter),'CTS_FOLDER_TRANSFER_CLOSED_AR_FT',null,null,'CTS','CTS_FOLDER_TRANSFER_CLOSED_AR_FT','((TRANSFER_TO:${se.ctsActiveUser} AND CLOSEDBY_ID:${se.ctsUserId}) OR (TRANSFER_TO_DEPT:(${se.ctsDepartment}) AND TRUE_CONST:${se.cts_user_is_receiver}  AND CLOSEDBY_ID:[* TO *]) ) AND TRANSFER_STATUS:Closed &facet=true','FT','SOLR_DOCUMENT');
Insert into csfilter (DKEY,FILTERNAME,ROLENAME,USERCODE,DBNAME,TABLENAME,FILTERTEXT,FILTERTYPE,INDEXNAME) values ((select max(dkey)+1 from csfilter),'CTS_FOLDER_TRANSFER_DRAFT_AR_FT',null,null,'CTS','CTS_FOLDER_TRANSFER_DRAFT_AR_FT','!TYPE:Circular AND (TRANSFER_FROM:${se.ctsActiveUser} OR TRUE_CONST:${se.STRUC_SENDER} ) AND TRANSFER_STATUS:Created AND TRANSFER_FROM_DEPT:${se.ctsDepartment} AND TRANSFER_FROM:${se.ctsActiveUser}  AND (REFERENCE_NUMBER:[* TO *] OR LABEL:[* TO *]) &facet=true
','FT','SOLR_DOCUMENT');
Insert into csfilter (DKEY,FILTERNAME,ROLENAME,USERCODE,DBNAME,TABLENAME,FILTERTEXT,FILTERTYPE,INDEXNAME) values ((select max(dkey)+1 from csfilter),'CTS_FOLDER_TRANSFER_SENT_AR_FT',null,null,'CTS','CTS_FOLDER_TRANSFER_SENT_AR_FT','!TYPE:Circular AND (TRUE_CONST:${se.cts_user_is_receiver} AND TRANSFER_FROM:${se.ctsActiveUser} ) AND  PRIVACY:[* TO ${se.ctsUserDepartmentPrivacy}] AND PARENT_TRANSFER:[* TO *] AND TRANSFER_FROM_DEPT:(${se.ctsDepartment}) AND ((*:* NOT TRANSFER_TO:*) OR !TRANSFER_TO:${se.ctsActiveUser} )  AND !TRANSFER_STATUS:Deactivated &facet=true','FT','SOLR_DOCUMENT');
Insert into csfilter (DKEY,FILTERNAME,ROLENAME,USERCODE,DBNAME,TABLENAME,FILTERTEXT,FILTERTYPE,INDEXNAME) values ((select max(dkey)+1 from csfilter),'CTS_FOLDER_TRANSFER_DRAFTINBOX_AR_FT',null,null,'CTS','CTS_FOLDER_TRANSFER_DRAFTINBOX_AR_FT','TYPE:Internal_Draft AND TRANSFER_STATUS:Inbox AND (((*:* NOT TRANSFER_TO:*) AND TRANSFER_TO_DEPT:(${se.ctsDepartment})  AND  PRIVACY:[* TO ${se.ctsUserDepartmentPrivacy}]) OR (TRANSFER_TO_DEPT:(${se.ctsDepartment}) AND TRANSFER_TO:${se.ctsActiveUser} AND  PRIVACY:[* TO ${se.ctsUserDepartmentPrivacy}])) &facet=true
','FT','SOLR_DOCUMENT');
Insert into csfilter (DKEY,FILTERNAME,ROLENAME,USERCODE,DBNAME,TABLENAME,FILTERTEXT,FILTERTYPE,INDEXNAME) values ((select max(dkey)+1 from csfilter),'CTS_FOLDER_TRANSFER_NONARCHIVEDINBOX_AR_FT',null,null,'CTS','CTS_FOLDER_TRANSFER_NONARCHIVEDINBOX_AR_FT','ACCEPT_ORIGINAL:1 AND TRANSFER_STATUS:(Inbox OR Deactivated) AND TRANSFER_TYPE:TO AND (( (TRANSFER_TO_DEPT:(${se.ctsDepartment}) AND ( (*:* NOT TRANSFER_TO:*) OR  TRANSFER_TO:${se.ctsActiveUser} ) ) AND  PRIVACY:[* TO ${se.ctsUserDepartmentPrivacy}])) &facet=true
','FT','SOLR_DOCUMENT');
Insert into csfilter (DKEY,FILTERNAME,ROLENAME,USERCODE,DBNAME,TABLENAME,FILTERTEXT,FILTERTYPE,INDEXNAME) values ((select max(dkey)+1 from csfilter),'CTS_FOLDER_TRANSFER_INBOX_AR_FT',null,null,'CTS','CTS_FOLDER_TRANSFER_INBOX_AR_FT','ACCEPT_ORIGINAL:0 AND  !TYPE:Internal_Draft AND TRANSFER_STATUS:(Inbox OR Deactivated) AND TRANSFER_TYPE:TO AND (((*:* NOT TRANSFER_TO:*) AND TRANSFER_TO_DEPT:(${se.ctsDepartment})  AND  PRIVACY:[* TO ${se.ctsUserDepartmentPrivacy}])) 
&facet=true
','FT','SOLR_DOCUMENT');
Insert into csfilter (DKEY,FILTERNAME,ROLENAME,USERCODE,DBNAME,TABLENAME,FILTERTEXT,FILTERTYPE,INDEXNAME) values ((select max(dkey)+1 from csfilter),'CTS_FOLDER_TRANSFER_CIRCULAR_DRAFT_AR_FT',null,null,'CTS','CTS_FOLDER_TRANSFER_CIRCULAR_DRAFT_AR_FT','TYPE:Circular AND (TRANSFER_STATUS:Created AND  TRANSFER_FROM_DEPT:${se.ctsDepartment} AND  PRIVACY:[* TO ${se.ctsUserDepartmentPrivacy}]) &facet=true
','FT','SOLR_DOCUMENT');
Insert into csfilter (DKEY,FILTERNAME,ROLENAME,USERCODE,DBNAME,TABLENAME,FILTERTEXT,FILTERTYPE,INDEXNAME) values ((select max(dkey)+1 from csfilter),'CTS_FOLDER_TRANSFER_CIRCULAR_OUTGOING_AR_FT',null,null,'CTS','CTS_FOLDER_TRANSFER_CIRCULAR_OUTGOING_AR_FT','TYPE:Circular AND  (TRANSFER_STATUS:(Inbox_All OR Inbox) AND  TRANSFER_FROM_DEPT:${se.ctsDepartment}) AND PRIVACY:[* TO ${se.ctsUserDepartmentPrivacy}] &facet=true
','FT','SOLR_DOCUMENT');
Insert into csfilter (DKEY,FILTERNAME,ROLENAME,USERCODE,DBNAME,TABLENAME,FILTERTEXT,FILTERTYPE,INDEXNAME) values ((select max(dkey)+1 from csfilter),'CTS_FOLDER_TRANSFER_CIRCULAR_AR_FT',null,null,'CTS','CTS_FOLDER_TRANSFER_CIRCULAR_INCOMING_AR_FT','TYPE:Circular AND ((TRANSFER_STATUS:Inbox_All AND  ((*:* NOT CIRCULAR_BRANCH:*)  OR CIRCULAR_BRANCH:${se.branch_id})) OR (TRANSFER_STATUS:(Inbox OR Deactivated) AND ((*:*  NOT TRANSFER_TO:*) AND TRANSFER_TO_DEPT:(${se.ctsDepartment}) ))) and PRIVACY:[* TO ${se.ctsUserDepartmentPrivacy}] &facet=true 
','FT','SOLR_DOCUMENT');
Insert into csfilter (DKEY,FILTERNAME,ROLENAME,USERCODE,DBNAME,TABLENAME,FILTERTEXT,FILTERTYPE,INDEXNAME) values ((select max(dkey)+1 from csfilter),'CTS_FOLDER_TRANSFER_PERSONALINBOX_AR_FT',null,null,'CTS','CTS_FOLDER_TRANSFER_PERSONALINBOX_AR_FT','ACCEPT_ORIGINAL:0 AND  !TYPE:Internal_Draft AND TRANSFER_STATUS :  (Inbox OR Deactivated) AND TRANSFER_TYPE:TO AND (TRANSFER_TO : ${se.ctsActiveUser} AND PRIVACY:[* TO ${se.ctsUserDepartmentPrivacy}] AND  TRANSFER_TO_DEPT :(${se.ctsDepartment})  ) &facet=true
','FT','SOLR_DOCUMENTS');

