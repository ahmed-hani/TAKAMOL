<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet
	xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
	xmlns:fo="http://www.w3.org/1999/XSL/Format"
	xmlns:fox="http://xml.apache.org/fop/extensions"
	xmlns:java="http://xml.apache.org/xslt/java"
	version="1.0">

<!-- Style pour les entêtes de tableaux -->
<xsl:attribute-set name="tableHeader">
  <xsl:attribute name="background-color">lightgrey</xsl:attribute>
  <xsl:attribute name="font-size">8pt</xsl:attribute>
  <xsl:attribute name="border">solid</xsl:attribute>
  <xsl:attribute name="padding">1mm</xsl:attribute>
</xsl:attribute-set>

<xsl:attribute-set name="tableCell" >
  <xsl:attribute name="border">solid</xsl:attribute>
  <xsl:attribute name="padding">1mm</xsl:attribute>
</xsl:attribute-set>

<!-- Style pour les champs des annotations -->

<xsl:attribute-set name="ANNOT_AN_TYPE" >
  <xsl:attribute name="column-width">1.5cm</xsl:attribute>
</xsl:attribute-set>

<xsl:attribute-set name="ANNOT_AN_DATECRE">
  <xsl:attribute name="column-width">2cm</xsl:attribute>
</xsl:attribute-set>

<xsl:attribute-set name="ANNOT_AN_DATEMOD">
  <xsl:attribute name="column-width">2cm</xsl:attribute>
</xsl:attribute-set>

<xsl:attribute-set name="ANNOT_AN_USER">
  <xsl:attribute name="column-width">2cm</xsl:attribute>
</xsl:attribute-set>

<xsl:attribute-set name="ANNOT_AN_TEXT">
  <xsl:attribute name="column-width">10cm</xsl:attribute>
</xsl:attribute-set>

<!-- Styles pour les champs de l'historique -->

<xsl:attribute-set name="HISTORIC_OPERATION_NAME">
  <xsl:attribute name="column-width">2cm</xsl:attribute>
</xsl:attribute-set>

<xsl:attribute-set name="HISTORIC_OPERATION_DATE">
  <xsl:attribute name="column-width">2cm</xsl:attribute>
</xsl:attribute-set>


<xsl:attribute-set name="HISTORIC_OPERATION_ACTOR">
  <xsl:attribute name="column-width">1.5cm</xsl:attribute>
</xsl:attribute-set>

<xsl:attribute-set name="HISTORIC_OPERATION_DURATION">
  <xsl:attribute name="column-width">1.5cm</xsl:attribute>
</xsl:attribute-set>

<xsl:attribute-set name="HISTORIC_TREATMENT_STATUS">
  <xsl:attribute name="column-width">1.5cm</xsl:attribute>
</xsl:attribute-set>

<xsl:attribute-set name="HISTORIC_TASK_TYPE">
  <xsl:attribute name="column-width">1.5cm</xsl:attribute>
</xsl:attribute-set>

<xsl:attribute-set name="HISTORIC_PROCESS_NAME">
  <xsl:attribute name="column-width">1.8cm</xsl:attribute>
</xsl:attribute-set>

<xsl:attribute-set name="HISTORIC_PROCESS_ACTION">
  <xsl:attribute name="column-width">1.5cm</xsl:attribute>
</xsl:attribute-set>

<xsl:attribute-set name="HISTORIC_BASKETCODE">
  <xsl:attribute name="column-width">1.5cm</xsl:attribute>
</xsl:attribute-set>

<!-- Style pour les champs non défini : La taille est variable -->

<xsl:attribute-set name="UNDEFINED_FIELD">
	<xsl:attribute name="column-width">proportional-column-width(1)</xsl:attribute>
</xsl:attribute-set>


<xsl:template match="/ROOT">

<fo:root xmlns:fo="http://www.w3.org/1999/XSL/Format">

<!-- Définition de la page -->
  <fo:layout-master-set>
    <fo:simple-page-master master-name="all"
		page-height="29.7cm" page-width="21cm"
        	margin-top="0.5cm" margin-bottom="0.5cm"
        	margin-left="1cm" margin-right="1cm">
			<fo:region-body margin-top="1.4cm"  margin-bottom="1cm"/>
			<fo:region-before extent="1cm" />
			<fo:region-after extent="1cm"/>
    </fo:simple-page-master>
  </fo:layout-master-set>

<!-- contenu de la page -->
	<fo:page-sequence master-reference="all" format="1" initial-page-number="1">

  <!-- En-tête -->
	<fo:static-content flow-name="xsl-region-before">
					<fo:table line-height="11pt">
						<fo:table-column column-width="5cm"/>
						<fo:table-column column-width="14cm"/>
						<fo:table-body font-size="9pt" font-family="sans-serif">
							<fo:table-row>
								<fo:table-cell number-rows-spanned="2" text-align="left">
									<fo:block>
				       		  <fo:external-graphic src="images/logo/Logo60x30.gif" /> <!-- icone à afficher dans l'en-tête-->
									</fo:block>
								</fo:table-cell>
								<fo:table-cell text-align="right">
			      			<fo:block line-height="12pt" color="silver">

									</fo:block>
								</fo:table-cell>
							</fo:table-row>
							<fo:table-row>
								<fo:table-cell text-align="right">
			      			<fo:block line-height="12pt" color="silver">
							<fo:inline font-weight="bold"> <!-- Permet d'obtenir la valeur d'un des champs du document  -->
                                <xsl:apply-templates select="DEMANDS/DEMAND[1]/DOCUMENT_TYPES/DOCUMENTS[1]/HEADERS/HEADER" mode="specdoc" />
							</fo:inline>
									</fo:block>
								</fo:table-cell>
							</fo:table-row>
						</fo:table-body>
					</fo:table>
			</fo:static-content>
  <!-- Bas de page -->
			<fo:static-content flow-name="xsl-region-after">
					<fo:table>
						<fo:table-column column-width="8cm"/>
						<fo:table-column column-width="11cm"/>
						<fo:table-body font-size="9pt" font-family="serif" line-height="1em + 2pt">
							<fo:table-row>
								<fo:table-cell text-align="left">
									<fo:block>
				       		© 2016, Ever Team - EverSuite
				    	</fo:block>
								</fo:table-cell>
								<fo:table-cell text-align="right">
									<fo:block>
							Page <fo:page-number/> sur <fo:page-number-citation ref-id="terminator"/>
									</fo:block>
								</fo:table-cell>
							</fo:table-row>
						</fo:table-body>
					</fo:table>
			</fo:static-content>
  <!-- Corps du texte -->
	<fo:flow flow-name="xsl-region-body">
		<xsl:if test="boolean(DEMANDS/DEMAND)">
			<xsl:apply-templates select="DEMANDS/DEMAND"  />
		</xsl:if>

		<fo:block id="terminator"/>
	</fo:flow>
	</fo:page-sequence>
</fo:root>
</xsl:template>

<!-- Template appelé en premier qui écrit tout le PDF -->
<xsl:template match="DEMAND" >
        <xsl:if test="boolean(ATTRIBUTES/ATTRIBUTE)">

	   <xsl:variable name="uri" select="@uri" />
		<fo:block>Demand n°
			<xsl:call-template name="getkeyfromuri"><!-- Affichage de la clé à partir de l'uri -->
				<xsl:with-param name="uri" select="$uri" />
				<xsl:with-param name="charsep" select="'/'" />
			</xsl:call-template>
			:
		</fo:block>
	    <fo:table>
			<fo:table-column column-width="5cm"/>
			<fo:table-column column-width="14cm"/>
			<fo:table-body font-size="8pt" font-family="sans-serif">
				<xsl:apply-templates select="ATTRIBUTES/ATTRIBUTE" mode="document" />	<!-- Affichage de chaque champ du document -->
			</fo:table-body>
		</fo:table>

		<fo:block text-align="center">
			<fo:leader leader-pattern="rule" rule-thickness="1pt" leader-length="100%" space-after="1cm"/>
		</fo:block>
    </xsl:if>
	<xsl:variable name="pos" select="position()"/>


    <xsl:apply-templates select="TREATMENTS/TREATMENT" /><!-- Affichage des traitements -->
    <xsl:apply-templates select="DOCUMENTS_TYPES/DOCUMENTS/DOCUMENT"/><!-- Affichage des documents de la demande -->

	<xsl:if test="boolean(ANNOTATIONS/HEADERS/HEADER)"><!-- Affichage des annotations de la corbeille -->
		<fo:block>Annotations de la demande :</fo:block>
		<fo:table width="19cm">
			<xsl:apply-templates select="ANNOTATIONS/HEADERS/HEADER" mode="tablecolsAnnots" />
			<fo:table-header >
				<xsl:apply-templates select="ANNOTATIONS/HEADERS/HEADER" mode="tablecols" />
			</fo:table-header>
			<fo:table-body font-size="8pt" font-family="sans-serif">
				<xsl:apply-templates select="ANNOTATIONS/ANNOTATION"  />
			</fo:table-body>
		</fo:table>
	</xsl:if>

	<fo:block text-align="center">
		<fo:leader leader-pattern="rule" rule-thickness="1pt" leader-length="100%" space-after="1cm"/>
	</fo:block>
	<xsl:if test="boolean(HISTORIC/HEADERS/HEADER)"><!-- Affichage de l'historique de la corbeille -->
		<fo:block>Historique de la demande :</fo:block>
		<fo:table width="19cm">
			<xsl:apply-templates select="HISTORIC/HEADERS/HEADER" mode="tablecolsHistoric" />
			<fo:table-header xsl:use-attribute-sets="tableHeader">
				<xsl:apply-templates select="HISTORIC/HEADERS/HEADER" mode="tablecols" />
			</fo:table-header>
			<fo:table-body font-size="8pt" font-family="sans-serif">
				<xsl:apply-templates select="HISTORIC/HISTORY" />
			</fo:table-body>
		</fo:table>
	</xsl:if>
	<fo:block space-before="2cm"/>
	<fo:table>
	<fo:table-column column-width="19cm"/>
		<fo:table-body>
			<fo:table-row>
				<fo:table-cell text-align="end"><!-- Affichage de la date -->
					<fo:block><!-- Le <xsl:value-of select="java:format(java:java.text.SimpleDateFormat.new('dd/MM/yyyy'), java:java.util.Date.new())"/>--></fo:block>
				</fo:table-cell>
			</fo:table-row>
			<fo:table-row>
				<fo:table-cell text-align="end"><!-- Affichage de l'utilisateur de la session -->
					<fo:block>${se.firstname} ${se.lastname}</fo:block>
				</fo:table-cell>
			</fo:table-row>
		</fo:table-body>
	</fo:table>
</xsl:template>




<xsl:template match="TREATMENT" >
 <xsl:if test="boolean(ATTRIBUTES/ATTRIBUTE)">
        <xsl:variable name="uri" select="@uri" />
        <fo:block>Treatment n°
            <xsl:call-template name="getkeyfromuri"><!-- Affichage de la clé à partir de l'uri -->
                <xsl:with-param name="uri" select="$uri" />
                <xsl:with-param name="charsep" select="'/'" />
            </xsl:call-template>
            :
        </fo:block>

        <fo:table>
            <fo:table-column column-width="5cm"/>
            <fo:table-column column-width="14cm"/>
            <fo:table-body font-size="8pt" font-family="sans-serif">
                <xsl:apply-templates select="ATTRIBUTES/ATTRIBUTE" mode="document" /> <!-- Affichage de chaque champ du document -->
            </fo:table-body>
        </fo:table>

        <fo:block text-align="center">
            <fo:leader leader-pattern="rule" rule-thickness="1pt" leader-length="100%" space-after="1cm"/>
        </fo:block>
        </xsl:if>
</xsl:template>


<xsl:template match="DOCUMENT" >
 <xsl:if test="boolean(ATTRIBUTES/ATTRIBUTE)">
        <xsl:variable name="uri" select="@uri" />
        <fo:block>Document n°
            <xsl:call-template name="getkeyfromuri"><!-- Affichage de la clé à partir de l'uri -->
                <xsl:with-param name="uri" select="$uri" />
                <xsl:with-param name="charsep" select="'/'" />
            </xsl:call-template>
            :
        </fo:block>

        <fo:table>
            <fo:table-column column-width="5cm"/>
            <fo:table-column column-width="14cm"/>
            <fo:table-body font-size="8pt" font-family="sans-serif">
                <xsl:apply-templates select="ATTRIBUTES/ATTRIBUTE" mode="document" /> <!-- Affichage de chaque champ du document -->
            </fo:table-body>
        </fo:table>

        <fo:block text-align="center">
            <fo:leader leader-pattern="rule" rule-thickness="1pt" leader-length="100%" space-after="1cm"/>
        </fo:block>
        </xsl:if>
</xsl:template>




<xsl:template match="ATTRIBUTE" mode="document">
	<xsl:variable name="pos" select="position()"/>
	<fo:table-row>
		<fo:table-cell text-align="start" xsl:use-attribute-sets="tableCell">
			<fo:block><xsl:value-of select="LABEL"/></fo:block>
		</fo:table-cell>
		<fo:table-cell text-align="start" xsl:use-attribute-sets="tableCell">
			<fo:block  linefeed-treatment="preserve" >
				<xsl:choose>
					<xsl:when test="string-length(translate(VALUE,' ', '')) > 0">
						<fo:block><xsl:value-of select="VALUE"/></fo:block>
					</xsl:when>
					<xsl:otherwise>
						<fo:block><xsl:value-of select="REALVALUE"/></fo:block>
					</xsl:otherwise>
			</xsl:choose>
			</fo:block>
		</fo:table-cell>
	</fo:table-row>
</xsl:template>

<xsl:template match="HEADER" mode="tablecolsAnnots">
	<xsl:choose>
		<xsl:when test="NAME = 'AN_TYPE'">
			<fo:table-column xsl:use-attribute-sets="ANNOT_AN_TYPE" />
		</xsl:when>
		<xsl:when test="NAME = 'AN_DATECRE'">
			<fo:table-column xsl:use-attribute-sets="ANNOT_AN_DATECRE" />
		</xsl:when>
		<xsl:when test="NAME = 'AN_DATEMOD'">
			<fo:table-column xsl:use-attribute-sets="ANNOT_AN_DATEMOD" />
		</xsl:when>
		<xsl:when test="NAME = 'AN_USER'">
			<fo:table-column xsl:use-attribute-sets="ANNOT_AN_USER" />
		</xsl:when>
		<xsl:when test="NAME = 'AN_TEXT'">
			<fo:table-column xsl:use-attribute-sets="ANNOT_AN_TEXT" />
		</xsl:when>
		<xsl:otherwise>
			<fo:table-column xsl:use-attribute-sets="UNDEFINED_FIELD" />
		</xsl:otherwise>
	</xsl:choose>
</xsl:template>

<xsl:template match="HEADER" mode="tablecolsHistoric">
	<xsl:choose>
		<xsl:when test="NAME = 'OPERATION_NAME'">
			<fo:table-column xsl:use-attribute-sets="HISTORIC_OPERATION_NAME" />
		</xsl:when>
		<xsl:when test="NAME = 'OPERATION_DATE'">
			<fo:table-column xsl:use-attribute-sets="HISTORIC_OPERATION_DATE" />
		</xsl:when>
		<xsl:when test="NAME = 'OPERATION_ACTOR'">
			<fo:table-column xsl:use-attribute-sets="HISTORIC_OPERATION_ACTOR" />
		</xsl:when>
		<xsl:when test="NAME = 'OPERATION_DURATION'">
			<fo:table-column xsl:use-attribute-sets="HISTORIC_OPERATION_DURATION" />
		</xsl:when>
		<xsl:when test="NAME = 'TREATMENT_STATUS'">
			<fo:table-column xsl:use-attribute-sets="HISTORIC_TREATMENT_STATUS" />
		</xsl:when>
		<xsl:when test="NAME = 'TASK_TYPE'">
			<fo:table-column xsl:use-attribute-sets="HISTORIC_TASK_TYPE" />
		</xsl:when>
		<xsl:when test="NAME = 'PROCESS_NAME'">
			<fo:table-column xsl:use-attribute-sets="HISTORIC_PROCESS_NAME" />
		</xsl:when>
		<xsl:when test="NAME = 'PROCESS_ACTION'">
			<fo:table-column xsl:use-attribute-sets="HISTORIC_PROCESS_ACTION" />
		</xsl:when>
		<xsl:when test="NAME = 'BASKETCODE'">
			<fo:table-column xsl:use-attribute-sets="HISTORIC_BASKETCODE" />
		</xsl:when>
		<xsl:otherwise>
			<fo:table-column xsl:use-attribute-sets="UNDEFINED_FIELD" />
		</xsl:otherwise>
	</xsl:choose>
</xsl:template>

<xsl:template match="HEADER" mode="tablecols">
	<fo:table-cell xsl:use-attribute-sets="tableHeader">
		<fo:block space-start="5pt"><xsl:value-of select="LABEL"/></fo:block>
	</fo:table-cell>
</xsl:template>

<xsl:template match="ANNOTATION">
	<fo:table-row>
		<xsl:apply-templates select="ATTRIBUTES/ATTRIBUTE" mode="tablecols" />
	</fo:table-row>
</xsl:template>

<xsl:template match="HISTORY">
    <fo:table-row>
        <xsl:apply-templates select="ATTRIBUTES/ATTRIBUTE" mode="tablecols" />
    </fo:table-row>
</xsl:template>

<xsl:template match="ATTRIBUTE" mode="tablecols">
	<fo:table-cell xsl:use-attribute-sets="tableCell">
		<xsl:choose>
			<xsl:when test="string-length(translate(VALUE,' ', '')) > 0">
				<fo:block><xsl:value-of select="VALUE"/></fo:block>
			</xsl:when>
			<xsl:otherwise>
				<fo:block><xsl:value-of select="REALVALUE"/></fo:block>
			</xsl:otherwise>
		</xsl:choose>
	</fo:table-cell>
</xsl:template>

<!-- Permet d'obtenir la clé à partir d'une URI EverSuite -->

<xsl:template name="getkeyfromuri">
	<xsl:param name="uri" />
	<xsl:param name="charsep" />
	<xsl:variable name="tempuri" select="substring-after($uri, $charsep)" />
	<xsl:choose>
		<xsl:when test="contains($tempuri,'/')">
			<xsl:call-template name="getkeyfromuri">
				<xsl:with-param name="uri" select="$tempuri" />
				<xsl:with-param name="charsep" select="$charsep" />
			</xsl:call-template>
		</xsl:when>
		<xsl:otherwise>
			<xsl:value-of select="$tempuri" />
		</xsl:otherwise>
	</xsl:choose>
</xsl:template>


<!-- Permet d'obtenir la table à partir d'une URI EverSuite -->
<xsl:template name="gettablefromuri">
	<xsl:param name="uri" />
	<xsl:param name="charsep" />
	<xsl:variable name="dbtbkey" select="substring-after($uri, 'esdb:///')" />
	<xsl:variable name="tbkey" select="substring-after($dbtbkey, '/')" />

	<xsl:value-of select="substring-before($tbkey, '/')" />
</xsl:template>

<!-- permet d'afficher en haut la corbeille contenant la demande -->
<xsl:template match="HEADER" mode="basket">
	<xsl:variable name="pos" select="position()"/>
	<xsl:if test="@name='ESBASKET_'">
			<fo:block>Corbeille : <xsl:value-of select="../../RECORDS/RECORD/ATTRIBUTES/ATTRIBUTE[$pos]/VALUE"/></fo:block>
	</xsl:if>
</xsl:template>

<xsl:template match="HEADER" mode="specdoc">
	<xsl:variable name="pos" select="position()"/>
	<!--
		Modifier en mettant le nom du champ à afficher dans l'en-tête.
	-->
	<xsl:if test="@name='LABEL'">
		<fo:block><xsl:value-of select="@name"/> : <xsl:value-of select="../../RECORDS/RECORD/ATTRIBUTES/ATTRIBUTE[$pos]/VALUE"/></fo:block>
	</xsl:if>
</xsl:template>

</xsl:stylesheet>
