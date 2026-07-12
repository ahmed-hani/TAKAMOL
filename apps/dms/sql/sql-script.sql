CREATE OR REPLACE FORCE VIEW DMSBLANK.V_DOCUMENT_TYPES_PRIVILEGES AS 
  SELECT dtp."PRIVLIGES_ID",dtp."ORGANIZATION_ID",dtp."DOCTYPE_ID",dtp."PRIVILEGED_ORGANIZATION_ID",dtp."PRIVILEGED_USER_ID",HDSNODE.NAME as DOCTYPE_NAME, r.DESCRIPTION as ORGANIZATION_NAME, rp.DESCRIPTION as PRIVILEGED_ORGANIZATION_NAME
  from DOCUMENT_TYPES_PRIVILEGES dtp
  left join es52Blank.CSROLE r
  on r.DKEY = dtp.ORGANIZATION_ID
  left join es52Blank.CSROLE rp
  on rp.DKEY = dtp.PRIVILEGED_ORGANIZATION_ID
  left join HDSNODE
  on HDSNODE.DKEY = dtp.DOCTYPE_ID
 ;
 
-- attachment type scripts sss
  CREATE TABLE "DMSBLANK"."DMS_ATTACHMENT_TYPE" 
   (	"DKEY" NUMBER, 
	"TYPE_EN" VARCHAR2(100 BYTE), 
	"TYPE_AR" VARCHAR2(100 BYTE), 
	"DESCRIPTION" VARCHAR2(500 BYTE)
   ) SEGMENT CREATION IMMEDIATE 
  PCTFREE 10 PCTUSED 40 INITRANS 1 MAXTRANS 255 NOCOMPRESS LOGGING
  STORAGE(INITIAL 65536 NEXT 1048576 MINEXTENTS 1 MAXEXTENTS 2147483645
  PCTINCREASE 0 FREELISTS 1 FREELIST GROUPS 1 BUFFER_POOL DEFAULT FLASH_CACHE DEFAULT CELL_FLASH_CACHE DEFAULT)
  TABLESPACE "USERS" ;
 
CREATE TABLE "DMSBLANK"."DMS_ATTACHMENT_TYPE_NODE" 
   (	"DKEY" NUMBER, 
	"NODE_ID" NUMBER, 
	"ATT_TYPE_ID" NUMBER
   ) SEGMENT CREATION DEFERRED 
  PCTFREE 10 PCTUSED 40 INITRANS 1 MAXTRANS 255 NOCOMPRESS LOGGING
  TABLESPACE "USERS" ;
 
CREATE OR REPLACE FORCE VIEW "DMSBLANK"."V_DMS_NODE_PROFILE" ("NODE_ID", "NODE_NAME", "HDSPROFILE") AS 
  select node_id, name as node_name, hdsprofile  from dms_cttype2 ct2, dmsnode_cttype2 ct, hdsnode hn 
  where ct.node_id = hn.dkey
  and ct2.dkey = ct.contenttype_id
  and ct2.type = 'R'
  and ct2.CT_NAME not in ('FOLDER','REC','DFLTDOC');
 
CREATE SEQUENCE "DMSBLANK"."ATTTYPE_NODE_SEQ"  MINVALUE 1 MAXVALUE 9999999999999999999999999999 INCREMENT BY 1 START WITH 1 CACHE 20 NOORDER  NOCYCLE ;
CREATE TRIGGER "DMSBLANK"."DMS_ATTTYPE_NODE_TRIGGER" BEFORE INSERT ON DMS_ATTACHMENT_TYPE_NODE FOR EACH ROW 
WHEN (new.dKey is null) begin 
select ATTTYPE_NODE_SEQ.nextval into :new.DKEY from dual; 
end;

-- is content cabinet
alter table DMSNDPROP add ISCONTENT NUMBER;
update DMSNDPROP set ISCONTENT = 1;
synchronise the table and reload in DMS

-- audit trail report
-- add the view in core + link it to the dms application + reload dms
CREATE OR REPLACE FORCE VIEW "DMSBLANK"."V_DMS_AUDITTRAIL" ("DKEY", "ACTION_NAME", "ACTION_DATE", "ACTION_ROLE", "ACTION_USER", "CTTYPE_ID", "SOURCE_FOLDER", "REC_TABLENAME", "REC_PRFCODE", "REC_DKEY", "ATT_DKEY", "ACTOR", "PERM_ID", "REC_TABLENAME2", "REC_PRFCODE2", "REC_DKEY2", "ATT_DKEY2", "DESTINATION_FOLDER") AS 
  SELECT T1.DKEY
      ,ACTION_NAME
      ,ACTION_DATE
      ,ACTION_ROLE
      ,ACTION_USER
      ,CTTYPE_ID
      ,T2.NAME SOURCE_FOLDER
	  ,T4.PRFDBTABLE REC_TABLENAME
      ,T4.PRFLABEL REC_PRFCODE
	  ,SUBSTR(T1.REC_URI,INSTR(T1.REC_URI, '/', -1)+1) REC_DKEY
      ,SUBSTR(T1.ATT_URI,INSTR(T1.ATT_URI, '/', -1)+1) ATT_DKEY
      ,(CASE  
	  WHEN (ACTOR_TYPE =1 )  THEN (r.NAME) 
	  WHEN (ACTOR_TYPE =0 ) THEN (u.FIRSTNAME) 
	  ELSE NULL END) ACTOR
      ,PERM_ID
	  ,T5.PRFDBTABLE REC_TABLENAME2
      ,T5.PRFLABEL REC_PRFCODE2
      ,SUBSTR(T1.REC_URI2,INSTR(T1.REC_URI2, '/', -1)+1) REC_DKEY2
      ,SUBSTR(T1.ATT_URI2,INSTR(T1.ATT_URI2, '/', -1)+1) ATT_DKEY2
      ,T3.NAME DESTINATION_FOLDER
  FROM DMS_AUDITTRAIL T1 LEFT JOIN HDSNODE T2 ON T1.FOLDER_ID = T2.DKEY
  LEFT JOIN HDSNODE T3 ON T1.FOLDER_ID2 = T3.DKEY
  LEFT JOIN PRFPROFILES T4 ON T4.PRFCODE = SUBSTR(SUBSTR(T1.REC_URI, INSTR(T1.REC_URI, '/', 1,4)+1),0,INSTR(SUBSTR(T1.REC_URI, INSTR(T1.REC_URI, '/', 1,4)+1),'/')-1)
  LEFT JOIN PRFPROFILES T5 ON T5.PRFCODE = SUBSTR(SUBSTR(T1.REC_URI2, INSTR(T1.REC_URI2, '/', 1,4)+1),0,INSTR(SUBSTR(T1.REC_URI2, INSTR(T1.REC_URI2, '/', 1,4)+1),'/')-1)
  LEFT JOIN es52blank.CSROLE  r on T1.ACTOR_ID = r.DKEY AND T1.ACTOR_TYPE=1
  LEFT JOIN es52blank.CSUSER  u on T1.ACTOR_ID = u.DKEY AND T1.ACTOR_TYPE=0;

-- DMS_AUDITTRAIL 
alter table DMS_AUDITTRAIL add module VARCHAR2(100); -- synchronise and reload 
add the table to DMS application and DMS user and admin roles and add the permissions

-- Statistical report
go to the core : Functional administration - - > synchronise the menus and add ES-DMS-RPT-RPT1 and ES-DMS-SITE-RPT_GEN menus
add the menus to the application DMS and roles DMS USER and DMS ADMIN
create report StatisticalReport and attach the jrxml and jasper files

-- remove manage content type menu from right click on tree
remove ES-DMS-T-ManageContentTypesCabinet menu from DMS application in core

-- DMS department
synchronise the CSROLE and add min to APPNAME then reload
alter table HDSDATALST add "CREATED_BY_DEPT" VARCHAR2(100 BYTE);

-- add section column in csmenu to know each menu to any section
-- add min to section column in V_PERM_MENUS view
alter table es52blank.csmenu add (SECTION varchar2(100));
update es52blank.csmenu set section = '' where applic = 'DMS';
update csmenu set section = target where target is not null and applic = 'DMS';
update csmenu set section = 'section' where target is null and applic = 'DMS';

-- manage cabinet name ar
alter table HDSNODE add NAME_AR	VARCHAR2(250 BYTE);
update HDSNODE set name_ar = name where name_ar is null;

-- object rights add node id / date of create / date of delete / created by user / delete by user 
alter table HDSOBJECTRIGHT add HOR_NODEID number(10);
alter table HDSOBJECTRIGHT add DATECREAT VARCHAR2(30 BYTE);
alter table HDSOBJECTRIGHT add DATEDELET VARCHAR2(30 BYTE);
alter table HDSOBJECTRIGHT add USERCREAT VARCHAR2(50 BYTE);
alter table HDSOBJECTRIGHT add USERDELET VARCHAR2(50 BYTE);

-- object permission view
 CREATE OR REPLACE FORCE VIEW "DMSBLANK"."V_DMS_OBJECT_PERMISSIONS" ("HOR_DKEY", "PERM_DKEY", "HOR_OBJDKEY", "HOR_OBJTABLENAME", "ACTOR_NAME", "ACTOR_TYPE", "PERM_NAME", "HOR_NODEID", "DATECREAT", "DATEDELET", "USERCREAT", "USERDELET") AS 
  SELECT OBJRIGHT.HOR_DKEY,PERMLVL.DKEY PERM_DKEY, OBJRIGHT.HOR_OBJDKEY, OBJRIGHT.HOR_OBJTABLENAME, 
CASE 
	WHEN OBJRIGHT.HOR_ACTORTYPE = '0' THEN
		(SELECT U.USERCODE
		FROM es52Blank.CSUSER U
		WHERE U.DKEY = OBJRIGHT.HOR_ACTORID) 
	WHEN OBJRIGHT.HOR_ACTORTYPE = '1' THEN
		(SELECT R.NAME
		FROM es52Blank.CSROLE R
		WHERE R.DKEY = OBJRIGHT.HOR_ACTORID) 
END ACTOR_NAME, 
CASE 
	WHEN OBJRIGHT.HOR_ACTORTYPE = '0' THEN 
		'USER' 
	ELSE 
		'ROLE' 
END ACTOR_TYPE, PERMLVL.PERM_NAME, 
HOR_NODEID, DATECREAT, DATEDELET, USERCREAT, USERDELET
FROM HDSOBJECTRIGHT OBJRIGHT 
INNER JOIN DMSHDS_PERMLVL PERMLVL 
ON OBJRIGHT.HOR_RIGHT0 = PERMLVL.READ_RIGHT 
	AND OBJRIGHT.HOR_RIGHT1 = PERMLVL.WRITE_RIGHT 
	AND OBJRIGHT.HOR_RIGHT2 = PERMLVL.MOVE_RIGHT 
	AND OBJRIGHT.HOR_RIGHT3 = PERMLVL.COPY_RIGHT 
	AND OBJRIGHT.HOR_RIGHT4 = PERMLVL.DELETE_RIGHT 
	AND OBJRIGHT.HOR_RIGHT5 = PERMLVL.MNGACCESS_RIGHT
  AND OBJRIGHT.HOR_RIGHT8 = PERMLVL.HNR_RIGHT8
  AND OBJRIGHT.HOR_RIGHT9 = PERMLVL.HNR_RIGHT9
 ;
 
 -- fix alert in menu permission dialog
 update csmenu set section = 'section' where name like 'ES-DMS%' and (section is null or section = '');
 
 -- add column to be filled with the department combo selected samir
 alter table ES52BLANK.csuser add DMS_DEFAULT_DEPT VARCHAR2(50 BYTE);
 
 
--trigger on csrole if app name = DMS to assign rights on main DMS folder
CREATE OR REPLACE TRIGGER dms_node_right
AFTER
    INSERT ON csrole
    FOR EACH ROW
        WHEN (new.APPNAME = 'DMS')
BEGIN
    insert into DMSBLANK.HDSNODERIGHT (HNR_DKEY, HNR_ACTORTYPE, HNR_ACTORID, HNR_NODEID, HNR_RIGHT0, HNR_RIGHT1, HNR_RIGHT2, 
    HNR_RIGHT3, HNR_RIGHT4, HNR_RIGHT5, HNR_RIGHT6, HNR_RIGHT7, HNR_RIGHT8, HNR_RIGHT9)
    values ((select max(HNR_DKEY)+1 from DMSBLANK.hdsnoderight), 1, :NEW.DKEY, 2, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0);
    insert into DMSBLANK.HDSNODERIGHT (HNR_DKEY, HNR_ACTORTYPE, HNR_ACTORID, HNR_NODEID, HNR_RIGHT0, HNR_RIGHT1, HNR_RIGHT2, 
    HNR_RIGHT3, HNR_RIGHT4, HNR_RIGHT5, HNR_RIGHT6, HNR_RIGHT7, HNR_RIGHT8, HNR_RIGHT9)
    values ((select max(HNR_DKEY)+1 from DMSBLANK.hdsnoderight), 1, :NEW.DKEY, 4, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0);
END;

-- create view for dms saved query to display selected view on node
-- add view to core and add min to all columns
CREATE OR REPLACE FORCE VIEW DMSBLANK.V_DMS_SAVED_QUERY as
select dsq.dkey, dsq.query, dsq.node_id, dsq.content_type_id, dsq.query_name, dsq.query_desc,
dsq.include_sub, dsq.tablename, dsq.user_code, dgv.dkey as viewId
from dms_saved_query dsq
left join dms_grid_views dgv
on dsq.node_id = dgv.node_id and dsq.user_code = dgv.user_code;

-- create new view of csuser with csuser_usercode as name

-- modify hdsdatalst
-- set control for USERCREAT column >> link:DBName=dPortal;TableName=CSUSER_USERCODE;PrfURI=;SrcFields=FIRSTNAME;DestFields=USERCREAT_lbl;ReturnField=USERCODE;StyleKeys=hide;TemplateType=standard;
-- set control for DATECREAT column >> date:;VisibleFormat=dd/MM/yyyy;InternalFormat=yyyyMMdd;SearchFormat=;
-- set control for DATEMODIF column >> date:;VisibleFormat=dd/MM/yyyy;InternalFormat=yyyyMMdd;SearchFormat=;
-- set control for CREATED_BY_DEPT column >> link:DBName=dPortal;TableName=CSROLE;PrfURI=;SrcFields=DESCRIPTION;DestFields=CREATED_BY_DEPT_lbl;ReturnField=DKEY;StyleKeys=hide;TemplateType=standard;
-- check the show checkbox for the columns above

-- hijri date control samir 
insert into ES52BLANK.csparams (USERCODE,PARAMCODE,PARAMSEQ,DESCRIPTION,CONTENT)
values ('all','CONTROL','hijridate','Authorized tags list for date control','insert,update,relatedField,internalFormat,visibleFormat,default');
insert into ES52BLANK.csparams (USERCODE,PARAMCODE,PARAMSEQ,DESCRIPTION,CONTENT)
values ('all','HTMLC','hijridate','	CTS date control','${inc#ShowPage?Template=Templates/assistants/calendar/calendarInclude.htm#}<img onclick="executeControl(this);" src="icons/icon16/icon_calendar.png" class="control-icon"/>');

  CREATE OR REPLACE FORCE VIEW "DMSBLANK"."V_DMS_NODE_PERMISSIONS" ("PERM_DKEY", "ACTOR_ID", "HNR_NODEID", "ACTOR_NAME", "ACTOR_TYPE", "PERM_NAME") AS 
  SELECT PERMLVL.DKEY PERM_DKEY,
    NODERIGHT.HNR_ACTORID as ACTOR_ID,
    NODERIGHT.HNR_NODEID,
    CASE
      WHEN NODERIGHT.HNR_ACTORTYPE = '0'
      THEN
        (SELECT U.USERCODE
        FROM es52blank.CSUSER U
        WHERE U.DKEY = NODERIGHT.HNR_ACTORID
        )
      WHEN NODERIGHT.HNR_ACTORTYPE = '1'
      THEN
        (SELECT R.NAME FROM es52blank.CSROLE R WHERE R.DKEY = NODERIGHT.HNR_ACTORID
        )
    END ACTOR_NAME,
    CASE
      WHEN NODERIGHT.HNR_ACTORTYPE = '0'
      THEN 'USER'
      ELSE 'ROLE'
    END ACTOR_TYPE,
    PERMLVL.PERM_NAME
  FROM HDSNODERIGHT NODERIGHT
  INNER JOIN DMSHDS_PERMLVL PERMLVL
  ON NODERIGHT.HNR_RIGHT0  = PERMLVL.READ_RIGHT
  AND NODERIGHT.HNR_RIGHT1 = PERMLVL.WRITE_RIGHT
  AND NODERIGHT.HNR_RIGHT2 = PERMLVL.LINK_FOLDER_RIGHT
  AND NODERIGHT.HNR_RIGHT3 = PERMLVL.LINK_OBJECT_RIGHT
  AND NODERIGHT.HNR_RIGHT4 = PERMLVL.MOVE_RIGHT
  AND NODERIGHT.HNR_RIGHT5 = PERMLVL.COPY_RIGHT
  AND NODERIGHT.HNR_RIGHT6 = PERMLVL.DELETE_RIGHT
  AND NODERIGHT.HNR_RIGHT7 = PERMLVL.MNGACCESS_RIGHT
  AND NODERIGHT.HNR_RIGHT8 = PERMLVL.HNR_RIGHT8
  and NODERIGHT.HNR_RIGHT9 = PERMLVL.HNR_RIGHT9 ;
  
  
  
-- add date picker control
Insert into es52blank.CSPARAMS (DKEY,USERCODE,PARAMCODE,PARAMSEQ,DESCRIPTION,CONTENT,CUSTOMISABLE,CONTROL) values ((select max(dkey)+1 from es52blank.CSPARAMS),'all','CONTROL','date_picker','Authorized tags list for date control','Default,DateFormat,IsHijri,IsGregorian,RelatedField',null,null);
Insert into es52blank.CSPARAMS (DKEY,USERCODE,PARAMCODE,PARAMSEQ,DESCRIPTION,CONTENT,CUSTOMISABLE,CONTROL) values ((select max(dkey)+1 from es52blank.CSPARAMS),'all','HTMLC','date_picker','date picker control','<input style="display:none" size="${size}" id="${name}_real" value="${value}"/>${inc#ShowPage?Template=webcomp/DatePickerControl.htm;UseFM=yes;name=${name};separ=${separ};multi=${multi};value=${value_url};size=${size};mandatory=${mandatory};${control}#}',null,null);

--  merge pattern whit filing plan
alter table HDSRULESOBJ add HRO_PATTERN number(10);

-- import excel DMS 15/07/2020
update csmenu set section = 'DMS_GRID' where name = 'ES-DMS-G-ImportExcel';
update portal_rc.csparams set content = 'DMS' where paramseq = 'hdsDBName';

-- viewmerged DMS 16/07/2020

Insert into CSMENU (NAME,CAPTION,TITLE,ICON,RANK,TARGET,APPLIC,JSBLOC,EXMODE,SECTION) 
values ('ES-DMS-W-A-T-VIEWMERGED','viewMerged','viewMerged','Preview.svg',3,'DMS_WORKSPACE_ATTACHMENT_TOOLBAR',
'DMS','viewMerged();','WorkspaceAttachmentToolbar','DMS_WORKSPACE_ATTACHMENT_TOOLBAR');

insert into PORTAL_RC.CSAPPMENUS(APPKEY,MENUKEY, PERM)
select APPKEY, (select dkey from PORTAL_RC.csmenu where name = 'ES-DMS-W-A-T-VIEWMERGED') MENUKEY, PERM
from PORTAL_RC.CSAPPMENUS
where MENUKEY = (select dkey from PORTAL_RC.csmenu where name = 'ES-DMS-W-A-T-UploadMultiple');

-- RETENTION DATE DMS 16/07/2020
CREATE TABLE "DMS_RC"."RETENTION_PERIODS"
(	"DKEY" NUMBER(10,0) NOT NULL ENABLE, 
  "NAME" VARCHAR2(2000 BYTE),
	"NAME_AR" VARCHAR2(2000 BYTE),
  "NB_DAYS" VARCHAR2(2000 BYTE),
  "IS_ACTIVE" NUMBER(1,0),
  PRIMARY KEY ("DKEY")
);

insert into DMS_RC.RETENTION_PERIODS(DKEY, NAME, NAME_AR, NB_DAYS,IS_ACTIVE) VALUES (1, '1 Year', 'سنة واحدة', 365, 1);
insert into DMS_RC.RETENTION_PERIODS(DKEY, NAME, NAME_AR, NB_DAYS,IS_ACTIVE) VALUES (2, '2 Years', 'سنتان', 730, 1);
insert into DMS_RC.RETENTION_PERIODS(DKEY, NAME, NAME_AR, NB_DAYS,IS_ACTIVE) VALUES (3, '3 Years', '3 سنوات', 1095, 1);
insert into DMS_RC.RETENTION_PERIODS(DKEY, NAME, NAME_AR, NB_DAYS,IS_ACTIVE) VALUES (4, '4 Years', '4 سنوات', 1460, 1);
insert into DMS_RC.RETENTION_PERIODS(DKEY, NAME, NAME_AR, NB_DAYS,IS_ACTIVE) VALUES (5, '5 Years', '5 سنوات', 1825, 1);
insert into DMS_RC.RETENTION_PERIODS(DKEY, NAME, NAME_AR, NB_DAYS,IS_ACTIVE) VALUES (6, '6 Years', '6 سنوات', 2190, 1);
insert into DMS_RC.RETENTION_PERIODS(DKEY, NAME, NAME_AR, NB_DAYS,IS_ACTIVE) VALUES (7, '7 Years', '7 سنوات', 2555, 1);
insert into DMS_RC.RETENTION_PERIODS(DKEY, NAME, NAME_AR, NB_DAYS,IS_ACTIVE) VALUES (8, '8 Years', '8 سنوات', 2920, 1);
insert into DMS_RC.RETENTION_PERIODS(DKEY, NAME, NAME_AR, NB_DAYS,IS_ACTIVE) VALUES (9, '9 Years', '9 سنوات', 3285, 1);
insert into DMS_RC.RETENTION_PERIODS(DKEY, NAME, NAME_AR, NB_DAYS,IS_ACTIVE) VALUES (10, '10 Years', '10 سنوات', 3650, 1);
insert into DMS_RC.RETENTION_PERIODS(DKEY, NAME, NAME_AR, NB_DAYS,IS_ACTIVE) VALUES (11, '11 Years', '11 سنة', 4015, 1);
insert into DMS_RC.RETENTION_PERIODS(DKEY, NAME, NAME_AR, NB_DAYS,IS_ACTIVE) VALUES (12, '12 Years', '12 سنة', 4380, 1);
insert into DMS_RC.RETENTION_PERIODS(DKEY, NAME, NAME_AR, NB_DAYS,IS_ACTIVE) VALUES (13, '13 Years', '13 سنة', 4745, 1);
insert into DMS_RC.RETENTION_PERIODS(DKEY, NAME, NAME_AR, NB_DAYS,IS_ACTIVE) VALUES (14, '14 Years', '14 سنة', 5110, 1);
insert into DMS_RC.RETENTION_PERIODS(DKEY, NAME, NAME_AR, NB_DAYS,IS_ACTIVE) VALUES (15, '15 Years', '15 سنة', 5475, 1);
insert into DMS_RC.RETENTION_PERIODS(DKEY, NAME, NAME_AR, NB_DAYS,IS_ACTIVE) VALUES (16, '16 Years', '16 سنة', 5840, 1);
insert into DMS_RC.RETENTION_PERIODS(DKEY, NAME, NAME_AR, NB_DAYS,IS_ACTIVE) VALUES (17, '17 Years', '17 سنة', 6205, 1);
insert into DMS_RC.RETENTION_PERIODS(DKEY, NAME, NAME_AR, NB_DAYS,IS_ACTIVE) VALUES (18, '18 Years', '18 سنة', 6570, 1);
insert into DMS_RC.RETENTION_PERIODS(DKEY, NAME, NAME_AR, NB_DAYS,IS_ACTIVE) VALUES (19, '19 Years', '19 سنة', 6935, 1);
insert into DMS_RC.RETENTION_PERIODS(DKEY, NAME, NAME_AR, NB_DAYS,IS_ACTIVE) VALUES (20, '20 Years', '20 سنة', 7300, 1);

alter table DMS_RC.HDSNODE ADD RETENTIONID VARCHAR2(50); 
alter table DMS_RC.EVDTT_GNRL_MNTNNC add RETENTION_DATE VARCHAR2(30);
alter table DMS_RC.EVDTT_GNRL_MNTNNC add RETENTION_DATE_HIJRI VARCHAR2(30);
alter table DMS_RC.HDSDATALST add RETENTION_DATE VARCHAR2(30);
alter table DMS_RC.HDSDATALST add RETENTION_DATE_HIJRI VARCHAR2(30);

Insert into portal_rc.CSPARAMS (USERCODE,PARAMCODE,PARAMSEQ,DESCRIPTION,CONTENT,CUSTOMISABLE,CONTROL) values ('all','CONTROL','date_picker','Authorized tags list for date control','Default,DateFormat,IsHijri,IsGregorian,IsRetention,RelatedField',null,null);
Insert into portal_rc.CSPARAMS (USERCODE,PARAMCODE,PARAMSEQ,DESCRIPTION,CONTENT,CUSTOMISABLE,CONTROL) values ('all','HTMLC','date_picker','date picker control','<input style="display:none" size="${size}" id="${name}_real" value="${value}"/>${inc#ShowPage?Template=webcomp/DatePickerControl.htm;UseFM=yes;name=${name};separ=${separ};multi=${multi};value=${value_url};size=${size};mandatory=${mandatory};${control}#}',null,null);
