package es.data.source;

import java.io.Serializable;

import es.cls.core.clsStaticData;
import es.cls.services.CTSCService;

public class MainRoleInfo implements Serializable {

	private String name;
	private String totalTransfers;
	private String completedTransfers;
	private String workingTransfers;
	private String delayTranfsers;
	private String savedTransfers;
	private String manjasTransfers;
	 public String query="";
	

	public String getQuery(String fromDate,String toDate) {
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
        String query = " ( SELECT   r2.name, r2.description,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'A_LLer' THEN 1 END) AS A_LLer,\n" +
                "    COUNT(CASE s.TRANSFER_STATUSw  WHEN 'NL_Closed' THEN 1 END) AS NL_Closed,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'L_Closed' THEN 1 END) AS L_Closed,\n" +
                "   COUNT( CASE s.TRANSFER_STATUSw  WHEN 'Inbox' THEN 1 END) AS Inbox ,\n" +
                "     COUNT(CASE s.TRANSFER_STATUSw  WHEN 'delagted' THEN 1 END) AS delagted\n" +
                "FROM\n" +
                "  (      \n" +
                "   SELECT distinct(f.dkey),'A_LLer' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey and  t4.transfer_type = 'TO' where \n" +
                "    t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '22' connect by prior o.role_name = o.parent_role)  \n" +
                " and f.type='Incoming'  and  f.Reference_Number  is  not  null \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "      UNION   \n" +
                "   \n" +
                "   SELECT distinct(f.dkey),      'Inbox' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '22'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "   AND  t4.transfer_status   in ('Inbox','Created') and f.STATUS<>'Closed'\n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                " UNION\n" +
                "  SELECT distinct(f.dkey),      'delagted' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '22'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming'   and  f.Reference_Number  is  not  null    and  TRUNC(sysdate) >TRUNC(to_date(f.Folder_Duedate, 'dd/MM/yyyy'))  and f.Is_Reply_Required=1\n" +
                "   AND  t4.transfer_status   in ('Inbox','Created')   \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )  \n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'L_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t3  join "+ctsSchema+".Csfolder f on f.dkey= t3.Folder_Id   \n" +
                "join "+ctsSchema+".cts_transfer t\n" +
                "        on f.dkey= t.Folder_Id  and f.dkey= t3.Folder_Id and    t.Folder_Id= t3.Folder_Id    and  t3.dkey <>   t.PARENT_TRANSFER \n" +
                "     where t3.transfer_type = 'TO'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  AND t3.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '22'\n" +
                "              connect by prior o.role_name = o.parent_role) and t3.transfer_status = 'Closed' and  f.STATUS = 'Closed'\n" +
                "  and f.dkey    in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "    and     t3.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t3.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t3.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t3.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'NL_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t5  join "+ctsSchema+".Csfolder f on f.dkey= t5.Folder_Id \n" +
                "     where t5.transfer_type = 'TO'\n" +
                "  AND t5.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '22'\n" +
                "              connect by prior o.role_name = o.parent_role) and t5.transfer_status = 'Closed' and f.STATUS = 'Closed'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  and f.dkey   not  in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "  and     t5.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t5.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t5.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t5.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  ) s\n" +
                "   JOIN "+portalSchema+".csrole r2 ON r2.name =  '22' GROUP BY r2.name,r2.description )\n" +
                "   union \n" +
                "   ( SELECT   r2.name, r2.description,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'A_LLer' THEN 1 END) AS A_LLer,\n" +
                "    COUNT(CASE s.TRANSFER_STATUSw  WHEN 'NL_Closed' THEN 1 END) AS NL_Closed,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'L_Closed' THEN 1 END) AS L_Closed,\n" +
                "   COUNT( CASE s.TRANSFER_STATUSw  WHEN 'Inbox' THEN 1 END) AS Inbox ,\n" +
                "     COUNT(CASE s.TRANSFER_STATUSw  WHEN 'delagted' THEN 1 END) AS delagted\n" +
                "FROM\n" +
                "  (      \n" +
                "   SELECT distinct(f.dkey),'A_LLer' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey and  t4.transfer_type = 'TO' where \n" +
                "    t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '27' connect by prior o.role_name = o.parent_role)  \n" +
                " and f.type='Incoming'  and  f.Reference_Number  is  not  null \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "      UNION   \n" +
                "   SELECT distinct(f.dkey),      'Inbox' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '27'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "   AND  t4.transfer_status   in ('Inbox','Created') and f.STATUS<>'Closed'\n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                " UNION\n" +
                "  SELECT distinct(f.dkey),      'delagted' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '27'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming'   and  f.Reference_Number  is  not  null    and  TRUNC(sysdate) >TRUNC(to_date(f.Folder_Duedate, 'dd/MM/yyyy'))  and f.Is_Reply_Required=1\n" +
                "   AND  t4.transfer_status   in ('Inbox','Created')   \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )  \n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'L_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t3  join "+ctsSchema+".Csfolder f on f.dkey= t3.Folder_Id   \n" +
                "join "+ctsSchema+".cts_transfer t\n" +
                "        on f.dkey= t.Folder_Id  and f.dkey= t3.Folder_Id and    t.Folder_Id= t3.Folder_Id    and  t3.dkey <>   t.PARENT_TRANSFER \n" +
                "     where t3.transfer_type = 'TO'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  AND t3.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '27'\n" +
                "              connect by prior o.role_name = o.parent_role) and t3.transfer_status = 'Closed' and  f.STATUS = 'Closed'\n" +
                "  and f.dkey    in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "    and     t3.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t3.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t3.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t3.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'NL_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t5  join "+ctsSchema+".Csfolder f on f.dkey= t5.Folder_Id \n" +
                "     where t5.transfer_type = 'TO'\n" +
                "  AND t5.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '27'\n" +
                "              connect by prior o.role_name = o.parent_role) and t5.transfer_status = 'Closed' and f.STATUS = 'Closed'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  and f.dkey   not  in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "  and     t5.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t5.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t5.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t5.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  ) s\n" +
                "   JOIN "+portalSchema+".csrole r2 ON r2.name =  '27' GROUP BY r2.name,r2.description )\n" +
                "   union \n" +
                "    ( SELECT   r2.name, r2.description,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'A_LLer' THEN 1 END) AS A_LLer,\n" +
                "    COUNT(CASE s.TRANSFER_STATUSw  WHEN 'NL_Closed' THEN 1 END) AS NL_Closed,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'L_Closed' THEN 1 END) AS L_Closed,\n" +
                "   COUNT( CASE s.TRANSFER_STATUSw  WHEN 'Inbox' THEN 1 END) AS Inbox ,\n" +
                "     COUNT(CASE s.TRANSFER_STATUSw  WHEN 'delagted' THEN 1 END) AS delagted\n" +
                "FROM\n" +
                "  (      \n" +
                "   SELECT distinct(f.dkey),'A_LLer' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey and  t4.transfer_type = 'TO' where \n" +
                "    t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '300' connect by prior o.role_name = o.parent_role)  \n" +
                " and f.type='Incoming'  and  f.Reference_Number  is  not  null \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "      UNION    \n" +
                "   SELECT distinct(f.dkey),      'Inbox' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '300'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "   AND  t4.transfer_status   in ('Inbox','Created') and f.STATUS<>'Closed'\n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                " UNION\n" +
                "  SELECT distinct(f.dkey),      'delagted' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '300'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming'   and  f.Reference_Number  is  not  null    and  TRUNC(sysdate) >TRUNC(to_date(f.Folder_Duedate, 'dd/MM/yyyy'))  and f.Is_Reply_Required=1\n" +
                "   AND  t4.transfer_status   in ('Inbox','Created')   \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )  \n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'L_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t3  join "+ctsSchema+".Csfolder f on f.dkey= t3.Folder_Id   \n" +
                "join "+ctsSchema+".cts_transfer t\n" +
                "        on f.dkey= t.Folder_Id  and f.dkey= t3.Folder_Id and    t.Folder_Id= t3.Folder_Id    and  t3.dkey <>   t.PARENT_TRANSFER \n" +
                "     where t3.transfer_type = 'TO'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  AND t3.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '300'\n" +
                "              connect by prior o.role_name = o.parent_role) and t3.transfer_status = 'Closed' and  f.STATUS = 'Closed'\n" +
                "  and f.dkey    in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "    and     t3.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t3.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t3.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t3.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'NL_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t5  join "+ctsSchema+".Csfolder f on f.dkey= t5.Folder_Id \n" +
                "     where t5.transfer_type = 'TO'\n" +
                "  AND t5.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '300'\n" +
                "              connect by prior o.role_name = o.parent_role) and t5.transfer_status = 'Closed' and f.STATUS = 'Closed'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  and f.dkey   not  in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "  and     t5.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t5.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t5.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t5.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  ) s\n" +
                "   JOIN "+portalSchema+".csrole r2 ON r2.name =  '300' GROUP BY r2.name,r2.description )\n" +
                "   union \n" +
                "    ( SELECT   r2.name, r2.description,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'A_LLer' THEN 1 END) AS A_LLer,\n" +
                "    COUNT(CASE s.TRANSFER_STATUSw  WHEN 'NL_Closed' THEN 1 END) AS NL_Closed,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'L_Closed' THEN 1 END) AS L_Closed,\n" +
                "   COUNT( CASE s.TRANSFER_STATUSw  WHEN 'Inbox' THEN 1 END) AS Inbox ,\n" +
                "     COUNT(CASE s.TRANSFER_STATUSw  WHEN 'delagted' THEN 1 END) AS delagted\n" +
                "FROM\n" +
                "  (      \n" +
                "   SELECT distinct(f.dkey),'A_LLer' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey and  t4.transfer_type = 'TO' where \n" +
                "    t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '63' connect by prior o.role_name = o.parent_role)  \n" +
                " and f.type='Incoming'  and  f.Reference_Number  is  not  null \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "      UNION    \n" +
                "   SELECT distinct(f.dkey),      'Inbox' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '63'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "   AND  t4.transfer_status   in ('Inbox','Created') and f.STATUS<>'Closed'\n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                " UNION\n" +
                "  SELECT distinct(f.dkey),      'delagted' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '63'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming'   and  f.Reference_Number  is  not  null    and  TRUNC(sysdate) >TRUNC(to_date(f.Folder_Duedate, 'dd/MM/yyyy'))  and f.Is_Reply_Required=1\n" +
                "   AND  t4.transfer_status   in ('Inbox','Created')   \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )  \n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'L_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t3  join "+ctsSchema+".Csfolder f on f.dkey= t3.Folder_Id   \n" +
                "join "+ctsSchema+".cts_transfer t\n" +
                "        on f.dkey= t.Folder_Id  and f.dkey= t3.Folder_Id and    t.Folder_Id= t3.Folder_Id    and  t3.dkey <>   t.PARENT_TRANSFER \n" +
                "     where t3.transfer_type = 'TO'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  AND t3.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '63'\n" +
                "              connect by prior o.role_name = o.parent_role) and t3.transfer_status = 'Closed' and  f.STATUS = 'Closed'\n" +
                "  and f.dkey    in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "    and     t3.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t3.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t3.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t3.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'NL_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t5  join "+ctsSchema+".Csfolder f on f.dkey= t5.Folder_Id \n" +
                "     where t5.transfer_type = 'TO'\n" +
                "  AND t5.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '63'\n" +
                "              connect by prior o.role_name = o.parent_role) and t5.transfer_status = 'Closed' and f.STATUS = 'Closed'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  and f.dkey   not  in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "  and     t5.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t5.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t5.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t5.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  ) s\n" +
                "   JOIN "+portalSchema+".csrole r2 ON r2.name =  '63' GROUP BY r2.name,r2.description )\n" +
                "   union \n" +
                "    ( SELECT   r2.name, r2.description,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'A_LLer' THEN 1 END) AS A_LLer,\n" +
                "    COUNT(CASE s.TRANSFER_STATUSw  WHEN 'NL_Closed' THEN 1 END) AS NL_Closed,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'L_Closed' THEN 1 END) AS L_Closed,\n" +
                "   COUNT( CASE s.TRANSFER_STATUSw  WHEN 'Inbox' THEN 1 END) AS Inbox ,\n" +
                "     COUNT(CASE s.TRANSFER_STATUSw  WHEN 'delagted' THEN 1 END) AS delagted\n" +
                "FROM\n" +
                "  (      \n" +
                "   SELECT distinct(f.dkey),'A_LLer' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey and  t4.transfer_type = 'TO' where \n" +
                "    t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '10445' connect by prior o.role_name = o.parent_role)  \n" +
                " and f.type='Incoming'  and  f.Reference_Number  is  not  null \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "      UNION   \n" +
                "   SELECT distinct(f.dkey),      'Inbox' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '10445'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "   AND  t4.transfer_status   in ('Inbox','Created') and f.STATUS<>'Closed'\n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                " UNION\n" +
                "  SELECT distinct(f.dkey),      'delagted' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '10445'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming'   and  f.Reference_Number  is  not  null    and  TRUNC(sysdate) >TRUNC(to_date(f.Folder_Duedate, 'dd/MM/yyyy'))  and f.Is_Reply_Required=1\n" +
                "   AND  t4.transfer_status   in ('Inbox','Created')   \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )  \n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'L_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t3  join "+ctsSchema+".Csfolder f on f.dkey= t3.Folder_Id   \n" +
                "join "+ctsSchema+".cts_transfer t\n" +
                "        on f.dkey= t.Folder_Id  and f.dkey= t3.Folder_Id and    t.Folder_Id= t3.Folder_Id    and  t3.dkey <>   t.PARENT_TRANSFER \n" +
                "     where t3.transfer_type = 'TO'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  AND t3.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '10445'\n" +
                "              connect by prior o.role_name = o.parent_role) and t3.transfer_status = 'Closed' and  f.STATUS = 'Closed'\n" +
                "  and f.dkey    in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "    and     t3.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t3.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t3.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t3.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'NL_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t5  join "+ctsSchema+".Csfolder f on f.dkey= t5.Folder_Id \n" +
                "     where t5.transfer_type = 'TO'\n" +
                "  AND t5.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '10445'\n" +
                "              connect by prior o.role_name = o.parent_role) and t5.transfer_status = 'Closed' and f.STATUS = 'Closed'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  and f.dkey   not  in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "  and     t5.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t5.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t5.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t5.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  ) s\n" +
                "   JOIN "+portalSchema+".csrole r2 ON r2.name =  '10445' GROUP BY r2.name,r2.description )\n" +
                "   union \n" +
                "    ( SELECT   r2.name, r2.description,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'A_LLer' THEN 1 END) AS A_LLer,\n" +
                "    COUNT(CASE s.TRANSFER_STATUSw  WHEN 'NL_Closed' THEN 1 END) AS NL_Closed,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'L_Closed' THEN 1 END) AS L_Closed,\n" +
                "   COUNT( CASE s.TRANSFER_STATUSw  WHEN 'Inbox' THEN 1 END) AS Inbox ,\n" +
                "     COUNT(CASE s.TRANSFER_STATUSw  WHEN 'delagted' THEN 1 END) AS delagted\n" +
                "FROM\n" +
                "  (      \n" +
                "   SELECT distinct(f.dkey),'A_LLer' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey and  t4.transfer_type = 'TO' where \n" +
                "    t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '31' connect by prior o.role_name = o.parent_role)  \n" +
                " and f.type='Incoming'  and  f.Reference_Number  is  not  null \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "      UNION    \n" +
                "   SELECT distinct(f.dkey),      'Inbox' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '31'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "   AND  t4.transfer_status   in ('Inbox','Created') and f.STATUS<>'Closed'\n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                " UNION\n" +
                "  SELECT distinct(f.dkey),      'delagted' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '31'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming'   and  f.Reference_Number  is  not  null    and  TRUNC(sysdate) >TRUNC(to_date(f.Folder_Duedate, 'dd/MM/yyyy'))  and f.Is_Reply_Required=1\n" +
                "   AND  t4.transfer_status   in ('Inbox','Created')   \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )  \n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'L_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t3  join "+ctsSchema+".Csfolder f on f.dkey= t3.Folder_Id   \n" +
                "join "+ctsSchema+".cts_transfer t\n" +
                "        on f.dkey= t.Folder_Id  and f.dkey= t3.Folder_Id and    t.Folder_Id= t3.Folder_Id    and  t3.dkey <>   t.PARENT_TRANSFER \n" +
                "     where t3.transfer_type = 'TO'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  AND t3.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '31'\n" +
                "              connect by prior o.role_name = o.parent_role) and t3.transfer_status = 'Closed' and  f.STATUS = 'Closed'\n" +
                "  and f.dkey    in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "    and     t3.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t3.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t3.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t3.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'NL_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t5  join "+ctsSchema+".Csfolder f on f.dkey= t5.Folder_Id \n" +
                "     where t5.transfer_type = 'TO'\n" +
                "  AND t5.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '31'\n" +
                "              connect by prior o.role_name = o.parent_role) and t5.transfer_status = 'Closed' and f.STATUS = 'Closed'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  and f.dkey   not  in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "  and     t5.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t5.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t5.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t5.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  ) s\n" +
                "   JOIN "+portalSchema+".csrole r2 ON r2.name =  '31' GROUP BY r2.name,r2.description )\n" +
                "    union \n" +
                " ( SELECT   r2.name, r2.description,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'A_LLer' THEN 1 END) AS A_LLer,\n" +
                "    COUNT(CASE s.TRANSFER_STATUSw  WHEN 'NL_Closed' THEN 1 END) AS NL_Closed,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'L_Closed' THEN 1 END) AS L_Closed,\n" +
                "   COUNT( CASE s.TRANSFER_STATUSw  WHEN 'Inbox' THEN 1 END) AS Inbox ,\n" +
                "     COUNT(CASE s.TRANSFER_STATUSw  WHEN 'delagted' THEN 1 END) AS delagted\n" +
                "FROM\n" +
                "  (      \n" +
                "   SELECT distinct(f.dkey),'A_LLer' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey and  t4.transfer_type = 'TO' where \n" +
                "    t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '135' connect by prior o.role_name = o.parent_role)  \n" +
                " and f.type='Incoming'  and  f.Reference_Number  is  not  null \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "      UNION   \n" +
                "   SELECT distinct(f.dkey),      'Inbox' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '135'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "   AND  t4.transfer_status   in ('Inbox','Created') and f.STATUS<>'Closed'\n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                " UNION\n" +
                "  SELECT distinct(f.dkey),      'delagted' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '135'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming'   and  f.Reference_Number  is  not  null    and  TRUNC(sysdate) >TRUNC(to_date(f.Folder_Duedate, 'dd/MM/yyyy'))  and f.Is_Reply_Required=1\n" +
                "   AND  t4.transfer_status   in ('Inbox','Created')   \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )  \n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'L_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t3  join "+ctsSchema+".Csfolder f on f.dkey= t3.Folder_Id   \n" +
                "join "+ctsSchema+".cts_transfer t\n" +
                "        on f.dkey= t.Folder_Id  and f.dkey= t3.Folder_Id and    t.Folder_Id= t3.Folder_Id    and  t3.dkey <>   t.PARENT_TRANSFER \n" +
                "     where t3.transfer_type = 'TO'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  AND t3.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '135'\n" +
                "              connect by prior o.role_name = o.parent_role) and t3.transfer_status = 'Closed' and  f.STATUS = 'Closed'\n" +
                "  and f.dkey    in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "    and     t3.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t3.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t3.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t3.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'NL_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t5  join "+ctsSchema+".Csfolder f on f.dkey= t5.Folder_Id \n" +
                "     where t5.transfer_type = 'TO'\n" +
                "  AND t5.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '135'\n" +
                "              connect by prior o.role_name = o.parent_role) and t5.transfer_status = 'Closed' and f.STATUS = 'Closed'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  and f.dkey   not  in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "  and     t5.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t5.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t5.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t5.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  ) s\n" +
                "   JOIN "+portalSchema+".csrole r2 ON r2.name =  '135' GROUP BY r2.name,r2.description )\n" +
                "    union \n" +
                " ( SELECT   r2.name, r2.description,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'A_LLer' THEN 1 END) AS A_LLer,\n" +
                "    COUNT(CASE s.TRANSFER_STATUSw  WHEN 'NL_Closed' THEN 1 END) AS NL_Closed,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'L_Closed' THEN 1 END) AS L_Closed,\n" +
                "   COUNT( CASE s.TRANSFER_STATUSw  WHEN 'Inbox' THEN 1 END) AS Inbox ,\n" +
                "     COUNT(CASE s.TRANSFER_STATUSw  WHEN 'delagted' THEN 1 END) AS delagted\n" +
                "FROM\n" +
                "  (      \n" +
                "   SELECT distinct(f.dkey),'A_LLer' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey and  t4.transfer_type = 'TO' where \n" +
                "    t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '97' connect by prior o.role_name = o.parent_role)  \n" +
                " and f.type='Incoming'  and  f.Reference_Number  is  not  null \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "      UNION   \n" +
                "   SELECT distinct(f.dkey),      'Inbox' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '97'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "   AND  t4.transfer_status   in ('Inbox','Created') and f.STATUS<>'Closed'\n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                " UNION\n" +
                "  SELECT distinct(f.dkey),      'delagted' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '97'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming'   and  f.Reference_Number  is  not  null    and  TRUNC(sysdate) >TRUNC(to_date(f.Folder_Duedate, 'dd/MM/yyyy'))  and f.Is_Reply_Required=1\n" +
                "   AND  t4.transfer_status   in ('Inbox','Created')   \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )  \n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'L_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t3  join "+ctsSchema+".Csfolder f on f.dkey= t3.Folder_Id   \n" +
                "join "+ctsSchema+".cts_transfer t\n" +
                "        on f.dkey= t.Folder_Id  and f.dkey= t3.Folder_Id and    t.Folder_Id= t3.Folder_Id    and  t3.dkey <>   t.PARENT_TRANSFER \n" +
                "     where t3.transfer_type = 'TO'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  AND t3.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '97'\n" +
                "              connect by prior o.role_name = o.parent_role) and t3.transfer_status = 'Closed' and  f.STATUS = 'Closed'\n" +
                "  and f.dkey    in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "    and     t3.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t3.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t3.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t3.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'NL_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t5  join "+ctsSchema+".Csfolder f on f.dkey= t5.Folder_Id \n" +
                "     where t5.transfer_type = 'TO'\n" +
                "  AND t5.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '97'\n" +
                "              connect by prior o.role_name = o.parent_role) and t5.transfer_status = 'Closed' and f.STATUS = 'Closed'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  and f.dkey   not  in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "  and     t5.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t5.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t5.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t5.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  ) s\n" +
                "   JOIN "+portalSchema+".csrole r2 ON r2.name =  '97' GROUP BY r2.name,r2.description )\n" +
                "    union \n" +
                " ( SELECT   r2.name, r2.description,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'A_LLer' THEN 1 END) AS A_LLer,\n" +
                "    COUNT(CASE s.TRANSFER_STATUSw  WHEN 'NL_Closed' THEN 1 END) AS NL_Closed,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'L_Closed' THEN 1 END) AS L_Closed,\n" +
                "   COUNT( CASE s.TRANSFER_STATUSw  WHEN 'Inbox' THEN 1 END) AS Inbox ,\n" +
                "     COUNT(CASE s.TRANSFER_STATUSw  WHEN 'delagted' THEN 1 END) AS delagted\n" +
                "FROM\n" +
                "  (      \n" +
                "   SELECT distinct(f.dkey),'A_LLer' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey and  t4.transfer_type = 'TO' where \n" +
                "    t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '324' connect by prior o.role_name = o.parent_role)  \n" +
                " and f.type='Incoming'  and  f.Reference_Number  is  not  null \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "      UNION    \n" +
                "   SELECT distinct(f.dkey),      'Inbox' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '324'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "   AND  t4.transfer_status   in ('Inbox','Created') and f.STATUS<>'Closed'\n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                " UNION\n" +
                "  SELECT distinct(f.dkey),      'delagted' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '324'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming'   and  f.Reference_Number  is  not  null    and  TRUNC(sysdate) >TRUNC(to_date(f.Folder_Duedate, 'dd/MM/yyyy'))  and f.Is_Reply_Required=1\n" +
                "   AND  t4.transfer_status   in ('Inbox','Created')   \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )  \n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'L_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t3  join "+ctsSchema+".Csfolder f on f.dkey= t3.Folder_Id   \n" +
                "join "+ctsSchema+".cts_transfer t\n" +
                "        on f.dkey= t.Folder_Id  and f.dkey= t3.Folder_Id and    t.Folder_Id= t3.Folder_Id    and  t3.dkey <>   t.PARENT_TRANSFER \n" +
                "     where t3.transfer_type = 'TO'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  AND t3.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '324'\n" +
                "              connect by prior o.role_name = o.parent_role) and t3.transfer_status = 'Closed' and  f.STATUS = 'Closed'\n" +
                "  and f.dkey    in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "    and     t3.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t3.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t3.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t3.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'NL_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t5  join "+ctsSchema+".Csfolder f on f.dkey= t5.Folder_Id \n" +
                "     where t5.transfer_type = 'TO'\n" +
                "  AND t5.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '324'\n" +
                "              connect by prior o.role_name = o.parent_role) and t5.transfer_status = 'Closed' and f.STATUS = 'Closed'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  and f.dkey   not  in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "  and     t5.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t5.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t5.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t5.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  ) s\n" +
                "   JOIN "+portalSchema+".csrole r2 ON r2.name =  '324' GROUP BY r2.name,r2.description )\n" +
                "    union \n" +
                " ( SELECT   r2.name, r2.description,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'A_LLer' THEN 1 END) AS A_LLer,\n" +
                "    COUNT(CASE s.TRANSFER_STATUSw  WHEN 'NL_Closed' THEN 1 END) AS NL_Closed,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'L_Closed' THEN 1 END) AS L_Closed,\n" +
                "   COUNT( CASE s.TRANSFER_STATUSw  WHEN 'Inbox' THEN 1 END) AS Inbox ,\n" +
                "     COUNT(CASE s.TRANSFER_STATUSw  WHEN 'delagted' THEN 1 END) AS delagted\n" +
                "FROM\n" +
                "  (      \n" +
                "   SELECT distinct(f.dkey),'A_LLer' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey and  t4.transfer_type = 'TO' where \n" +
                "    t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '204' connect by prior o.role_name = o.parent_role)  \n" +
                " and f.type='Incoming'  and  f.Reference_Number  is  not  null \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "      UNION   \n" +
                "   SELECT distinct(f.dkey),      'Inbox' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '204'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "   AND  t4.transfer_status   in ('Inbox','Created') and f.STATUS<>'Closed'\n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                " UNION\n" +
                "  SELECT distinct(f.dkey),      'delagted' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '204'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming'   and  f.Reference_Number  is  not  null    and  TRUNC(sysdate) >TRUNC(to_date(f.Folder_Duedate, 'dd/MM/yyyy'))  and f.Is_Reply_Required=1\n" +
                "   AND  t4.transfer_status   in ('Inbox','Created')   \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )  \n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'L_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t3  join "+ctsSchema+".Csfolder f on f.dkey= t3.Folder_Id   \n" +
                "join "+ctsSchema+".cts_transfer t\n" +
                "        on f.dkey= t.Folder_Id  and f.dkey= t3.Folder_Id and    t.Folder_Id= t3.Folder_Id    and  t3.dkey <>   t.PARENT_TRANSFER \n" +
                "     where t3.transfer_type = 'TO'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  AND t3.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '204'\n" +
                "              connect by prior o.role_name = o.parent_role) and t3.transfer_status = 'Closed' and  f.STATUS = 'Closed'\n" +
                "  and f.dkey    in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "    and     t3.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t3.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t3.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t3.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'NL_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t5  join "+ctsSchema+".Csfolder f on f.dkey= t5.Folder_Id \n" +
                "     where t5.transfer_type = 'TO'\n" +
                "  AND t5.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '204'\n" +
                "              connect by prior o.role_name = o.parent_role) and t5.transfer_status = 'Closed' and f.STATUS = 'Closed'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  and f.dkey   not  in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "  and     t5.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t5.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t5.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t5.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  ) s\n" +
                "   JOIN "+portalSchema+".csrole r2 ON r2.name =  '204' GROUP BY r2.name,r2.description )\n" +
                "    union \n" +
                " ( SELECT   r2.name, r2.description,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'A_LLer' THEN 1 END) AS A_LLer,\n" +
                "    COUNT(CASE s.TRANSFER_STATUSw  WHEN 'NL_Closed' THEN 1 END) AS NL_Closed,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'L_Closed' THEN 1 END) AS L_Closed,\n" +
                "   COUNT( CASE s.TRANSFER_STATUSw  WHEN 'Inbox' THEN 1 END) AS Inbox ,\n" +
                "     COUNT(CASE s.TRANSFER_STATUSw  WHEN 'delagted' THEN 1 END) AS delagted\n" +
                "FROM\n" +
                "  (      \n" +
                "   SELECT distinct(f.dkey),'A_LLer' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey and  t4.transfer_type = 'TO' where \n" +
                "    t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '38' connect by prior o.role_name = o.parent_role)  \n" +
                " and f.type='Incoming'  and  f.Reference_Number  is  not  null \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "      UNION    \n" +
                "   SELECT distinct(f.dkey),      'Inbox' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '38'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "   AND  t4.transfer_status   in ('Inbox','Created') and f.STATUS<>'Closed'\n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                " UNION\n" +
                "  SELECT distinct(f.dkey),      'delagted' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '38'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming'   and  f.Reference_Number  is  not  null    and  TRUNC(sysdate) >TRUNC(to_date(f.Folder_Duedate, 'dd/MM/yyyy'))  and f.Is_Reply_Required=1\n" +
                "   AND  t4.transfer_status   in ('Inbox','Created')   \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )  \n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'L_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t3  join "+ctsSchema+".Csfolder f on f.dkey= t3.Folder_Id   \n" +
                "join "+ctsSchema+".cts_transfer t\n" +
                "        on f.dkey= t.Folder_Id  and f.dkey= t3.Folder_Id and    t.Folder_Id= t3.Folder_Id    and  t3.dkey <>   t.PARENT_TRANSFER \n" +
                "     where t3.transfer_type = 'TO'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  AND t3.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '38'\n" +
                "              connect by prior o.role_name = o.parent_role) and t3.transfer_status = 'Closed' and  f.STATUS = 'Closed'\n" +
                "  and f.dkey    in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "    and     t3.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t3.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t3.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t3.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'NL_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t5  join "+ctsSchema+".Csfolder f on f.dkey= t5.Folder_Id \n" +
                "     where t5.transfer_type = 'TO'\n" +
                "  AND t5.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '38'\n" +
                "              connect by prior o.role_name = o.parent_role) and t5.transfer_status = 'Closed' and f.STATUS = 'Closed'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  and f.dkey   not  in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "  and     t5.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t5.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t5.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t5.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  ) s\n" +
                "   JOIN "+portalSchema+".csrole r2 ON r2.name =  '38' GROUP BY r2.name,r2.description )\n" +
                " union \n" +
                " ( SELECT   r2.name, r2.description,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'A_LLer' THEN 1 END) AS A_LLer,\n" +
                "    COUNT(CASE s.TRANSFER_STATUSw  WHEN 'NL_Closed' THEN 1 END) AS NL_Closed,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'L_Closed' THEN 1 END) AS L_Closed,\n" +
                "   COUNT( CASE s.TRANSFER_STATUSw  WHEN 'Inbox' THEN 1 END) AS Inbox ,\n" +
                "     COUNT(CASE s.TRANSFER_STATUSw  WHEN 'delagted' THEN 1 END) AS delagted\n" +
                "FROM\n" +
                "  (      \n" +
                "   SELECT distinct(f.dkey),'A_LLer' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey and  t4.transfer_type = 'TO' where \n" +
                "    t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '10121' connect by prior o.role_name = o.parent_role)  \n" +
                " and f.type='Incoming'  and  f.Reference_Number  is  not  null \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "      UNION   \n" +
                "   SELECT distinct(f.dkey),      'Inbox' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '10121'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "   AND  t4.transfer_status   in ('Inbox','Created') and f.STATUS<>'Closed'\n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                " UNION\n" +
                "  SELECT distinct(f.dkey),      'delagted' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '10121'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming'   and  f.Reference_Number  is  not  null    and  TRUNC(sysdate) >TRUNC(to_date(f.Folder_Duedate, 'dd/MM/yyyy'))  and f.Is_Reply_Required=1\n" +
                "   AND  t4.transfer_status   in ('Inbox','Created')   \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )  \n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'L_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t3  join "+ctsSchema+".Csfolder f on f.dkey= t3.Folder_Id   \n" +
                "join "+ctsSchema+".cts_transfer t\n" +
                "        on f.dkey= t.Folder_Id  and f.dkey= t3.Folder_Id and    t.Folder_Id= t3.Folder_Id    and  t3.dkey <>   t.PARENT_TRANSFER \n" +
                "     where t3.transfer_type = 'TO'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  AND t3.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '10121'\n" +
                "              connect by prior o.role_name = o.parent_role) and t3.transfer_status = 'Closed' and  f.STATUS = 'Closed'\n" +
                "  and f.dkey    in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "    and     t3.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t3.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t3.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t3.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'NL_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t5  join "+ctsSchema+".Csfolder f on f.dkey= t5.Folder_Id \n" +
                "     where t5.transfer_type = 'TO'\n" +
                "  AND t5.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '10121'\n" +
                "              connect by prior o.role_name = o.parent_role) and t5.transfer_status = 'Closed' and f.STATUS = 'Closed'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  and f.dkey   not  in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "  and     t5.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t5.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t5.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t5.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  ) s\n" +
                "   JOIN "+portalSchema+".csrole r2 ON r2.name =  '10121' GROUP BY r2.name,r2.description )   \n" +
                "    union \n" +
                " ( SELECT   r2.name, r2.description,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'A_LLer' THEN 1 END) AS A_LLer,\n" +
                "    COUNT(CASE s.TRANSFER_STATUSw  WHEN 'NL_Closed' THEN 1 END) AS NL_Closed,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'L_Closed' THEN 1 END) AS L_Closed,\n" +
                "   COUNT( CASE s.TRANSFER_STATUSw  WHEN 'Inbox' THEN 1 END) AS Inbox ,\n" +
                "     COUNT(CASE s.TRANSFER_STATUSw  WHEN 'delagted' THEN 1 END) AS delagted\n" +
                "FROM\n" +
                "  (      \n" +
                "   SELECT distinct(f.dkey),'A_LLer' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey and  t4.transfer_type = 'TO' where \n" +
                "    t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '2' connect by prior o.role_name = o.parent_role)  \n" +
                " and f.type='Incoming'  and  f.Reference_Number  is  not  null \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "      UNION   \n" +
                "   SELECT distinct(f.dkey),      'Inbox' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '2'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "   AND  t4.transfer_status   in ('Inbox','Created') and f.STATUS<>'Closed'\n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                " UNION\n" +
                "  SELECT distinct(f.dkey),      'delagted' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '2'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming'   and  f.Reference_Number  is  not  null    and  TRUNC(sysdate) >TRUNC(to_date(f.Folder_Duedate, 'dd/MM/yyyy'))  and f.Is_Reply_Required=1\n" +
                "   AND  t4.transfer_status   in ('Inbox','Created')   \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )  \n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'L_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t3  join "+ctsSchema+".Csfolder f on f.dkey= t3.Folder_Id   \n" +
                "join "+ctsSchema+".cts_transfer t\n" +
                "        on f.dkey= t.Folder_Id  and f.dkey= t3.Folder_Id and    t.Folder_Id= t3.Folder_Id    and  t3.dkey <>   t.PARENT_TRANSFER \n" +
                "     where t3.transfer_type = 'TO'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  AND t3.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '2'\n" +
                "              connect by prior o.role_name = o.parent_role) and t3.transfer_status = 'Closed' and  f.STATUS = 'Closed'\n" +
                "  and f.dkey    in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "    and     t3.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t3.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t3.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t3.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'NL_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t5  join "+ctsSchema+".Csfolder f on f.dkey= t5.Folder_Id \n" +
                "     where t5.transfer_type = 'TO'\n" +
                "  AND t5.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '2'\n" +
                "              connect by prior o.role_name = o.parent_role) and t5.transfer_status = 'Closed' and f.STATUS = 'Closed'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  and f.dkey   not  in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "  and     t5.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t5.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t5.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t5.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  ) s\n" +
                "   JOIN "+portalSchema+".csrole r2 ON r2.name =  '2' GROUP BY r2.name,r2.description )\n" +
                "    union \n" +
                " ( SELECT   r2.name, r2.description,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'A_LLer' THEN 1 END) AS A_LLer,\n" +
                "    COUNT(CASE s.TRANSFER_STATUSw  WHEN 'NL_Closed' THEN 1 END) AS NL_Closed,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'L_Closed' THEN 1 END) AS L_Closed,\n" +
                "   COUNT( CASE s.TRANSFER_STATUSw  WHEN 'Inbox' THEN 1 END) AS Inbox ,\n" +
                "     COUNT(CASE s.TRANSFER_STATUSw  WHEN 'delagted' THEN 1 END) AS delagted\n" +
                "FROM\n" +
                "  (      \n" +
                "   SELECT distinct(f.dkey),'A_LLer' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey and  t4.transfer_type = 'TO' where \n" +
                "    t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '237' connect by prior o.role_name = o.parent_role)  \n" +
                " and f.type='Incoming'  and  f.Reference_Number  is  not  null \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "      UNION  \n" +
                "   SELECT distinct(f.dkey),      'Inbox' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '237'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "   AND  t4.transfer_status   in ('Inbox','Created') and f.STATUS<>'Closed'\n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                " UNION\n" +
                "  SELECT distinct(f.dkey),      'delagted' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '237'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming'   and  f.Reference_Number  is  not  null    and  TRUNC(sysdate) >TRUNC(to_date(f.Folder_Duedate, 'dd/MM/yyyy'))  and f.Is_Reply_Required=1\n" +
                "   AND  t4.transfer_status   in ('Inbox','Created')   \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )  \n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'L_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t3  join "+ctsSchema+".Csfolder f on f.dkey= t3.Folder_Id   \n" +
                "join "+ctsSchema+".cts_transfer t\n" +
                "        on f.dkey= t.Folder_Id  and f.dkey= t3.Folder_Id and    t.Folder_Id= t3.Folder_Id    and  t3.dkey <>   t.PARENT_TRANSFER \n" +
                "     where t3.transfer_type = 'TO'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  AND t3.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '237'\n" +
                "              connect by prior o.role_name = o.parent_role) and t3.transfer_status = 'Closed' and  f.STATUS = 'Closed'\n" +
                "  and f.dkey    in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "    and     t3.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t3.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t3.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t3.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'NL_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t5  join "+ctsSchema+".Csfolder f on f.dkey= t5.Folder_Id \n" +
                "     where t5.transfer_type = 'TO'\n" +
                "  AND t5.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '237'\n" +
                "              connect by prior o.role_name = o.parent_role) and t5.transfer_status = 'Closed' and f.STATUS = 'Closed'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  and f.dkey   not  in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "  and     t5.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t5.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t5.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t5.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  ) s\n" +
                "   JOIN "+portalSchema+".csrole r2 ON r2.name =  '237' GROUP BY r2.name,r2.description )\n" +
                "   \n" +
                "    union \n" +
                " ( SELECT   r2.name, r2.description,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'A_LLer' THEN 1 END) AS A_LLer,\n" +
                "    COUNT(CASE s.TRANSFER_STATUSw  WHEN 'NL_Closed' THEN 1 END) AS NL_Closed,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'L_Closed' THEN 1 END) AS L_Closed,\n" +
                "   COUNT( CASE s.TRANSFER_STATUSw  WHEN 'Inbox' THEN 1 END) AS Inbox ,\n" +
                "     COUNT(CASE s.TRANSFER_STATUSw  WHEN 'delagted' THEN 1 END) AS delagted\n" +
                "FROM\n" +
                "  (      \n" +
                "   SELECT distinct(f.dkey),'A_LLer' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey and  t4.transfer_type = 'TO' where \n" +
                "    t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '339' connect by prior o.role_name = o.parent_role)  \n" +
                " and f.type='Incoming'  and  f.Reference_Number  is  not  null \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "      UNION    \n" +
                "   SELECT distinct(f.dkey),      'Inbox' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '339'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "   AND  t4.transfer_status   in ('Inbox','Created') and f.STATUS<>'Closed'\n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                " UNION\n" +
                "  SELECT distinct(f.dkey),      'delagted' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '339'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming'   and  f.Reference_Number  is  not  null    and  TRUNC(sysdate) >TRUNC(to_date(f.Folder_Duedate, 'dd/MM/yyyy'))  and f.Is_Reply_Required=1\n" +
                "   AND  t4.transfer_status   in ('Inbox','Created')   \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )  \n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'L_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t3  join "+ctsSchema+".Csfolder f on f.dkey= t3.Folder_Id   \n" +
                "join "+ctsSchema+".cts_transfer t\n" +
                "        on f.dkey= t.Folder_Id  and f.dkey= t3.Folder_Id and    t.Folder_Id= t3.Folder_Id    and  t3.dkey <>   t.PARENT_TRANSFER \n" +
                "     where t3.transfer_type = 'TO'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  AND t3.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '339'\n" +
                "              connect by prior o.role_name = o.parent_role) and t3.transfer_status = 'Closed' and  f.STATUS = 'Closed'\n" +
                "  and f.dkey    in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "    and     t3.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t3.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t3.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t3.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'NL_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t5  join "+ctsSchema+".Csfolder f on f.dkey= t5.Folder_Id \n" +
                "     where t5.transfer_type = 'TO'\n" +
                "  AND t5.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '339'\n" +
                "              connect by prior o.role_name = o.parent_role) and t5.transfer_status = 'Closed' and f.STATUS = 'Closed'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  and f.dkey   not  in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "  and     t5.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t5.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t5.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t5.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  ) s\n" +
                "   JOIN "+portalSchema+".csrole r2 ON r2.name =  '339' GROUP BY r2.name,r2.description )\n" +
                "    union \n" +
                " ( SELECT   r2.name, r2.description,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'A_LLer' THEN 1 END) AS A_LLer,\n" +
                "    COUNT(CASE s.TRANSFER_STATUSw  WHEN 'NL_Closed' THEN 1 END) AS NL_Closed,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'L_Closed' THEN 1 END) AS L_Closed,\n" +
                "   COUNT( CASE s.TRANSFER_STATUSw  WHEN 'Inbox' THEN 1 END) AS Inbox ,\n" +
                "     COUNT(CASE s.TRANSFER_STATUSw  WHEN 'delagted' THEN 1 END) AS delagted\n" +
                "FROM\n" +
                "  (      \n" +
                "   SELECT distinct(f.dkey),'A_LLer' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey and  t4.transfer_type = 'TO' where \n" +
                "    t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '166' connect by prior o.role_name = o.parent_role)  \n" +
                " and f.type='Incoming'  and  f.Reference_Number  is  not  null \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "      UNION    \n" +
                "   SELECT distinct(f.dkey),      'Inbox' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '166'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "   AND  t4.transfer_status   in ('Inbox','Created') and f.STATUS<>'Closed'\n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                " UNION\n" +
                "  SELECT distinct(f.dkey),      'delagted' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '166'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming'   and  f.Reference_Number  is  not  null    and  TRUNC(sysdate) >TRUNC(to_date(f.Folder_Duedate, 'dd/MM/yyyy'))  and f.Is_Reply_Required=1\n" +
                "   AND  t4.transfer_status   in ('Inbox','Created')   \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )  \n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'L_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t3  join "+ctsSchema+".Csfolder f on f.dkey= t3.Folder_Id   \n" +
                "join "+ctsSchema+".cts_transfer t\n" +
                "        on f.dkey= t.Folder_Id  and f.dkey= t3.Folder_Id and    t.Folder_Id= t3.Folder_Id    and  t3.dkey <>   t.PARENT_TRANSFER \n" +
                "     where t3.transfer_type = 'TO'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  AND t3.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '166'\n" +
                "              connect by prior o.role_name = o.parent_role) and t3.transfer_status = 'Closed' and  f.STATUS = 'Closed'\n" +
                "  and f.dkey    in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "    and     t3.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t3.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t3.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t3.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'NL_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t5  join "+ctsSchema+".Csfolder f on f.dkey= t5.Folder_Id \n" +
                "     where t5.transfer_type = 'TO'\n" +
                "  AND t5.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '166'\n" +
                "              connect by prior o.role_name = o.parent_role) and t5.transfer_status = 'Closed' and f.STATUS = 'Closed'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  and f.dkey   not  in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "  and     t5.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t5.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t5.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t5.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  ) s\n" +
                "   JOIN "+portalSchema+".csrole r2 ON r2.name =  '166' GROUP BY r2.name,r2.description )\n" +
                "    union \n" +
                " ( SELECT   r2.name, r2.description,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'A_LLer' THEN 1 END) AS A_LLer,\n" +
                "    COUNT(CASE s.TRANSFER_STATUSw  WHEN 'NL_Closed' THEN 1 END) AS NL_Closed,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'L_Closed' THEN 1 END) AS L_Closed,\n" +
                "   COUNT( CASE s.TRANSFER_STATUSw  WHEN 'Inbox' THEN 1 END) AS Inbox ,\n" +
                "     COUNT(CASE s.TRANSFER_STATUSw  WHEN 'delagted' THEN 1 END) AS delagted\n" +
                "FROM\n" +
                "  (      \n" +
                "   SELECT distinct(f.dkey),'A_LLer' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey and  t4.transfer_type = 'TO' where \n" +
                "    t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '46' connect by prior o.role_name = o.parent_role)  \n" +
                " and f.type='Incoming'  and  f.Reference_Number  is  not  null \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "      UNION   \n" +
                "   SELECT distinct(f.dkey),      'Inbox' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '46'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "   AND  t4.transfer_status   in ('Inbox','Created') and f.STATUS<>'Closed'\n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                " UNION\n" +
                "  SELECT distinct(f.dkey),      'delagted' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '46'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming'   and  f.Reference_Number  is  not  null    and  TRUNC(sysdate) >TRUNC(to_date(f.Folder_Duedate, 'dd/MM/yyyy'))  and f.Is_Reply_Required=1\n" +
                "   AND  t4.transfer_status   in ('Inbox','Created')   \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )  \n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'L_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t3  join "+ctsSchema+".Csfolder f on f.dkey= t3.Folder_Id   \n" +
                "join "+ctsSchema+".cts_transfer t\n" +
                "        on f.dkey= t.Folder_Id  and f.dkey= t3.Folder_Id and    t.Folder_Id= t3.Folder_Id    and  t3.dkey <>   t.PARENT_TRANSFER \n" +
                "     where t3.transfer_type = 'TO'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  AND t3.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '46'\n" +
                "              connect by prior o.role_name = o.parent_role) and t3.transfer_status = 'Closed' and  f.STATUS = 'Closed'\n" +
                "  and f.dkey    in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "    and     t3.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t3.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t3.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t3.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'NL_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t5  join "+ctsSchema+".Csfolder f on f.dkey= t5.Folder_Id \n" +
                "     where t5.transfer_type = 'TO'\n" +
                "  AND t5.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '46'\n" +
                "              connect by prior o.role_name = o.parent_role) and t5.transfer_status = 'Closed' and f.STATUS = 'Closed'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  and f.dkey   not  in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "  and     t5.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t5.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t5.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t5.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  ) s\n" +
                "   JOIN "+portalSchema+".csrole r2 ON r2.name =  '46' GROUP BY r2.name,r2.description )\n" +
                "    union \n" +
                " ( SELECT   r2.name, r2.description,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'A_LLer' THEN 1 END) AS A_LLer,\n" +
                "    COUNT(CASE s.TRANSFER_STATUSw  WHEN 'NL_Closed' THEN 1 END) AS NL_Closed,\n" +
                "   COUNT(CASE s.TRANSFER_STATUSw  WHEN 'L_Closed' THEN 1 END) AS L_Closed,\n" +
                "   COUNT( CASE s.TRANSFER_STATUSw  WHEN 'Inbox' THEN 1 END) AS Inbox ,\n" +
                "     COUNT(CASE s.TRANSFER_STATUSw  WHEN 'delagted' THEN 1 END) AS delagted\n" +
                "FROM\n" +
                "  (      \n" +
                "   SELECT distinct(f.dkey),'A_LLer' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey and  t4.transfer_type = 'TO' where \n" +
                "    t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '10468' connect by prior o.role_name = o.parent_role)  \n" +
                " and f.type='Incoming'  and  f.Reference_Number  is  not  null \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "      UNION  \n" +
                "   SELECT distinct(f.dkey),      'Inbox' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '10468'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "   AND  t4.transfer_status   in ('Inbox','Created') and f.STATUS<>'Closed'\n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                " UNION\n" +
                "  SELECT distinct(f.dkey),      'delagted' as  TRANSFER_STATUSw   \n" +
                "    From "+ctsSchema+".cts_transfer t4  join "+ctsSchema+".csfolder f  on t4.folder_id = f.dkey where t4.transfer_type = 'TO'\n" +
                "  AND t4.transfer_to_dept  in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '10468'\n" +
                "              connect by prior o.role_name = o.parent_role)\n" +
                " and f.type='Incoming'   and  f.Reference_Number  is  not  null    and  TRUNC(sysdate) >TRUNC(to_date(f.Folder_Duedate, 'dd/MM/yyyy'))  and f.Is_Reply_Required=1\n" +
                "   AND  t4.transfer_status   in ('Inbox','Created')   \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t4.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t4.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )  \n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'L_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t3  join "+ctsSchema+".Csfolder f on f.dkey= t3.Folder_Id   \n" +
                "join "+ctsSchema+".cts_transfer t\n" +
                "        on f.dkey= t.Folder_Id  and f.dkey= t3.Folder_Id and    t.Folder_Id= t3.Folder_Id    and  t3.dkey <>   t.PARENT_TRANSFER \n" +
                "     where t3.transfer_type = 'TO'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  AND t3.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '10468'\n" +
                "              connect by prior o.role_name = o.parent_role) and t3.transfer_status = 'Closed' and  f.STATUS = 'Closed'\n" +
                "  and f.dkey    in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "    and     t3.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t3.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t3.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t3.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  UNION\n" +
                "  SELECT distinct(f.dkey),    'NL_Closed' as  TRANSFER_STATUSw  \n" +
                "    From "+ctsSchema+".cts_transfer t5  join "+ctsSchema+".Csfolder f on f.dkey= t5.Folder_Id \n" +
                "     where t5.transfer_type = 'TO'\n" +
                "  AND t5.transfer_to_dept in (select r.name from "+ctsSchema+".CTS_ROLE_ORG o\n" +
                "              join "+portalSchema+".csrole r on r.name = o.role_name\n" +
                "              start with o.role_name = '10468'\n" +
                "              connect by prior o.role_name = o.parent_role) and t5.transfer_status = 'Closed' and f.STATUS = 'Closed'\n" +
                " and f.type='Incoming' and  f.Reference_Number  is  not  null \n" +
                "  and f.dkey   not  in (select Linked_Folder_Id from "+ctsSchema+".Cts_Folder_Link where ISLINKED=1)\n" +
                "  and     t5.dkey    not  in (select PARENT_TRANSFER from "+ctsSchema+".cts_transfer te where te.Folder_Id  = t5.Folder_Id and te.PARENT_TRANSFER is not  null) \n" +
                "  and ( '"  + fromDate + "' is null or  TRUNC(t5.transfer_date) >= to_date('"  + fromDate + "','dd/MM/yyyy') )and   ('"  + toDate + "' is null or TRUNC(t5.transfer_date)  <=   to_date('"  + toDate + "','dd/MM/yyyy') )\n" +
                "  ) s\n" +
                "   JOIN "+portalSchema+".csrole r2 ON r2.name =  '10468' GROUP BY r2.name,r2.description )";

		return query;
	}

	public void setQuery(String query) {
		this.query = query;
	}

	public MainRoleInfo() {
	}

	public MainRoleInfo(String name, String totalTransfers, String completedTransfers, String workingTransfers,
			String delayTranfsers, String savedTransfers  ) {

		this.name = name;
		this.totalTransfers = totalTransfers;
		this.completedTransfers = completedTransfers;
		this.workingTransfers = workingTransfers;
		this.delayTranfsers = delayTranfsers;
		this.savedTransfers = savedTransfers;
 	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getTotalTransfers() {
		return totalTransfers;
	}

	public void setTotalTransfers(String totalTransfers) {
		this.totalTransfers = totalTransfers;
	}

	public String getCompletedTransfers() {
		return completedTransfers;
	}

	public void setCompletedTransfers(String completedTransfers) {
		this.completedTransfers = completedTransfers;
	}

	public String getWorkingTransfers() {
		return workingTransfers;
	}

	public void setWorkingTransfers(String workingTransfers) {
		this.workingTransfers = workingTransfers;
	}

	public String getDelayTranfsers() {
		return delayTranfsers;
	}

	public void setDelayTranfsers(String delayTranfsers) {
		this.delayTranfsers = delayTranfsers;
	}

	public String getSavedTransfers() {
		return savedTransfers;
	}

	public void setSavedTransfers(String savedTransfers) {
		this.savedTransfers = savedTransfers;
	}

	public String getManjasTransfers() {
		return manjasTransfers;
	}

	public void setManjasTransfers(String manjasTransfers) {
		this.manjasTransfers = manjasTransfers;
	}
	

}
