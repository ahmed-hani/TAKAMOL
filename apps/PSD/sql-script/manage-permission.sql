-- system (creating the view may throw privilege error)
GRANT SELECT ANY TABLE TO PSD_CTS;
GRANT SELECT ANY TABLE TO PSD_PORTAL;

-- dPortal
CREATE OR REPLACE VIEW "PSD_PORTAL"."CSROLE_ORG_EDIT" ("DKEY", "PARENT_ROLE", "CODE", "TYPE", "ROLENAME_AR", "ROLENAME_EN", "ROLE_NAME", "ROLE_ID") AS 
SELECT RO."DKEY",RO."PARENT_ROLE",R."CODE", R."TYPE", R."DESCRIPTION_AR", R."DESCRIPTION", R."NAME", R."DKEY"
FROM CSROLE R LEFT JOIN PSD_CTS.CTS_ROLE_ORG RO ON R.NAME = RO.ROLE_NAME;

-- CTS
ALTER TABLE cts_role_org
modify org_name DEFAULT 'Ever Team';

--- Add CSROLE_ORG_EDIT to the core

<?xml version="1.0" encoding="UTF-8"?>
<table AccessDataSource="YES" TableExists="YES" DescToSynchronize="NO" DocsDBName="dPortal">
   <field>
      <order>8</order>
      <name>DKEY</name>
      <sqlType>NUMBER</sqlType>
      <sqlSize>0</sqlSize>
      <sqlPK>unchecked</sqlPK>
      <sqlNullable>checked</sqlNullable>
      <sqlAttributes />
      <desc>DKEY</desc>
      <group />
      <type>Numeric</type>
      <min>9</min>
      <min_sort_order />
      <formType>ES_Hidden</formType>
      <size>10</size>
      <multi>unchecked</multi>
      <separ />
      <mandatory>unchecked</mandatory>
      <insert>checked</insert>
      <update>checked</update>
      <search>unchecked</search>
      <show>unchecked</show>
      <unicity>unchecked</unicity>
      <fttype />
      <control>dt:hide;</control>
      <sqlOrder>1</sqlOrder>
      <javaType>3</javaType>
   </field>
   <field>
      <order>1</order>
      <name>PARENT_ROLE</name>
      <sqlType>VARCHAR2</sqlType>
      <sqlSize>100</sqlSize>
      <sqlPK>unchecked</sqlPK>
      <sqlNullable>checked</sqlNullable>
      <sqlAttributes />
      <desc>PARENT_BELONG_TO</desc>
      <group />
      <type>String</type>
      <min>1</min>
      <min_sort_order />
      <formType>ES_TextArea</formType>
      <size>30</size>
      <multi>unchecked</multi>
      <separ />
      <mandatory>checked</mandatory>
      <insert>checked</insert>
      <update>checked</update>
      <search>checked</search>
      <show>checked</show>
      <unicity>unchecked</unicity>
      <fttype />
      <control>cts_addressbook:IsInternal=true;IsExternal=false;ShowContacts=false;IsMulti=false;IsCC=false;DefaultDepartment=false;SendingRules=false</control>
      <sqlOrder>2</sqlOrder>
      <javaType>12</javaType>
   </field>
   <field>
      <order>2</order>
      <name>CODE</name>
      <sqlType>VARCHAR2</sqlType>
      <sqlSize>6</sqlSize>
      <sqlPK>unchecked</sqlPK>
      <sqlNullable>checked</sqlNullable>
      <sqlAttributes />
      <desc>CODE</desc>
      <group />
      <type>String</type>
      <min>10</min>
      <min_sort_order />
      <formType>ES_TextBox</formType>
      <size>20</size>
      <multi>unchecked</multi>
      <separ />
      <mandatory>unchecked</mandatory>
      <insert>checked</insert>
      <update>checked</update>
      <search>checked</search>
      <show>checked</show>
      <unicity>unchecked</unicity>
      <fttype />
      <control />
      <sqlOrder>3</sqlOrder>
      <javaType>12</javaType>
   </field>
   <field>
      <order>4</order>
      <name>TYPE</name>
      <sqlType>NUMBER</sqlType>
      <sqlSize>3</sqlSize>
      <sqlPK>unchecked</sqlPK>
      <sqlNullable>checked</sqlNullable>
      <sqlAttributes />
      <desc>TYPE</desc>
      <group />
      <type>Numeric</type>
      <min>5</min>
      <min_sort_order />
      <formType>ES_Hidden</formType>
      <size>5</size>
      <multi>unchecked</multi>
      <separ />
      <mandatory>unchecked</mandatory>
      <insert>checked</insert>
      <update>checked</update>
      <search>checked</search>
      <show>checked</show>
      <unicity>unchecked</unicity>
      <fttype />
      <control>link:DBName=CTS;TableName=CTS_ROLE_TYPE;PrfURI=;SrcFields=TYPE_AR;DestFields=TYPE_lbl;ReturnField=DKEY;StyleKeys=hide;TemplateType=standard;</control>
      <sqlOrder>4</sqlOrder>
      <javaType>3</javaType>
   </field>
   <field>
      <order>5</order>
      <name>ROLENAME_AR</name>
      <sqlType>VARCHAR2</sqlType>
      <sqlSize>250</sqlSize>
      <sqlPK>unchecked</sqlPK>
      <sqlNullable>checked</sqlNullable>
      <sqlAttributes />
      <desc>ArabicDesc</desc>
      <group />
      <type>String</type>
      <min>8</min>
      <min_sort_order />
      <formType>ES_TextArea</formType>
      <size>30</size>
      <multi>unchecked</multi>
      <separ />
      <mandatory>checked</mandatory>
      <insert>checked</insert>
      <update>checked</update>
      <search>checked</search>
      <show>checked</show>
      <unicity>unchecked</unicity>
      <fttype />
      <control />
      <sqlOrder>5</sqlOrder>
      <javaType>12</javaType>
   </field>
   <field>
      <order>6</order>
      <name>ROLENAME_EN</name>
      <sqlType>VARCHAR2</sqlType>
      <sqlSize>250</sqlSize>
      <sqlPK>unchecked</sqlPK>
      <sqlNullable>checked</sqlNullable>
      <sqlAttributes />
      <desc>EnglishDesc</desc>
      <group />
      <type>String</type>
      <min>7</min>
      <min_sort_order />
      <formType>ES_TextArea</formType>
      <size>30</size>
      <multi>unchecked</multi>
      <separ />
      <mandatory>checked</mandatory>
      <insert>checked</insert>
      <update>checked</update>
      <search>checked</search>
      <show>checked</show>
      <unicity>unchecked</unicity>
      <fttype />
      <control />
      <sqlOrder>6</sqlOrder>
      <javaType>12</javaType>
   </field>
   <field>
      <order>7</order>
      <name>ROLE_ID</name>
      <sqlType>NUMBER</sqlType>
      <sqlSize>10</sqlSize>
      <sqlPK>unchecked</sqlPK>
      <sqlNullable>unchecked</sqlNullable>
      <sqlAttributes />
      <desc>ROLE_ID</desc>
      <group />
      <type>Numeric</type>
      <min>9</min>
      <min_sort_order />
      <formType>ES_Hidden</formType>
      <size>10</size>
      <multi>unchecked</multi>
      <separ />
      <mandatory>checked</mandatory>
      <insert>checked</insert>
      <update>checked</update>
      <search>unchecked</search>
      <show>unchecked</show>
      <unicity>unchecked</unicity>
      <fttype />
      <control>dt:hide;</control>
      <sqlOrder>8</sqlOrder>
      <javaType>3</javaType>
   </field>
   <field>
      <order>9</order>
      <name>ROLE_NAME</name>
      <sqlType>VARCHAR2</sqlType>
      <sqlSize>50</sqlSize>
      <sqlPK>unchecked</sqlPK>
      <sqlNullable>checked</sqlNullable>
      <sqlAttributes />
      <desc>ROLE_NAME</desc>
      <group />
      <type>String</type>
      <min>11</min>
      <min_sort_order />
      <formType>ES_TextBox</formType>
      <size>50</size>
      <multi>unchecked</multi>
      <separ />
      <mandatory>unchecked</mandatory>
      <insert>unchecked</insert>
      <update>unchecked</update>
      <search>unchecked</search>
      <show>unchecked</show>
      <unicity>unchecked</unicity>
      <fttype />
      <control>dt:hide;</control>
      <sqlOrder>7</sqlOrder>
      <javaType>12</javaType>
   </field>
</table>

