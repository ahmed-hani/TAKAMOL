<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:fo="http://www.w3.org/1999/XSL/Format" version="1.0">
	<!--
<params>
  <param>
    <DBName>${DBName}</DBName>
    <TableName>${TableName}</TableName>
    <Mode>query</Mode>
    <FieldList>min</FieldList>
    <Keys>${Keys}</Keys>
    <LinkType>both</LinkType> 
  </param>
</params>
-->
	<!-- ${TableName} ==> racine du document XML -->
	<xsl:template match="${TableName}">
		<fo:root xmlns:fo="http://www.w3.org/1999/XSL/Format">
			<!-- DEFINITION des différentes mises en pages et de leur séquence -->
			<fo:layout-master-set>
				<!-- on définit une page A4 en paysage avec une bande de titre large-->
				<fo:simple-page-master master-name="Titre" page-height="21cm" page-width="29.7cm" margin-top="0.5cm" margin-bottom="0.5cm" margin-left="0.5cm" margin-right="0.5cm">
					<fo:region-body margin-top="1cm" margin-bottom="0.5cm"/>
					<fo:region-before extent="1cm"/>
					<fo:region-after extent="0.6cm"/>
				</fo:simple-page-master>
				<!-- on définit une page A4 en paysage avec une bande de titre fine -->
				<fo:simple-page-master master-name="Reste" page-height="21cm" page-width="29.7cm" margin-top="0.5cm" margin-bottom="0.5cm" margin-left="0.5cm" margin-right="0.5cm">
					<fo:region-body margin-top="0.5cm" margin-bottom="0.5cm"/>
					<fo:region-before extent="0.6cm"/>
					<fo:region-after extent="0.6cm"/>
				</fo:simple-page-master>
				<!-- le document est composée d'une page avec un titre suivi de pages sans
 			 titre -->
				<fo:page-sequence-master master-name="TitreEtSuiv">
					<fo:repeatable-page-master-alternatives>
						<fo:conditional-page-master-reference master-reference="Titre" page-position="first"/>
						<fo:conditional-page-master-reference master-reference="Reste" page-position="rest"/>
						<!-- recommended fallback procedure -->
						<fo:conditional-page-master-reference master-reference="Reste"/>
					</fo:repeatable-page-master-alternatives>
				</fo:page-sequence-master>
			</fo:layout-master-set>
			<!-- CHOIX de la séquence de mises en pages -->
			<!-- le document est composée seulement de page A4 de format Titre
	<fo:page-sequence master-reference="Titre" format="1">
	ou bien est conforme à la sequence définie ci-dessus : -->
			<fo:page-sequence master-reference="TitreEtSuiv" format="1">
				<!-- DEBUT des données : -->
				<!-- TITRE de la page n'apparait qu'a la première page car la mise en page des 
     suivantes laisse une place insuffisante au titre pour qu'il puisse s'afficher-->
				<fo:static-content flow-name="xsl-region-before">
					<fo:block text-align="center" space-before.optimum="5pt" font-size="18pt" font-family="serif" line-height="1em + 4pt">
					Identifiants de <xsl:value-of select="name(.)"/>
					</fo:block>
					<!-- exemple d'appel de fonction -->
					<fo:block text-align="center" space-before.optimum="3pt" font-size="12pt" font-family="serif">
			   ( <xsl:call-template name="totalItems">
							<xsl:with-param name="FieldName" select="//record"/>
						</xsl:call-template>
				 identifiant(s))
			</fo:block>
				</fo:static-content>
				<!-- PIED de la page -->
				<fo:static-content flow-name="xsl-region-after">
					<fo:block text-align="center" font-size="10pt" font-family="serif" line-height="1em + 4pt">
					Page (<fo:page-number/>)
      </fo:block>
				</fo:static-content>
				<!-- CORPS de la page -->
				<fo:flow flow-name="xsl-region-body">
					<!-- declaration d'une table occupant toute la largeur de la page -->
					<fo:table width="100%">
						<!--	    <fo:table width="100%" background-color="#F0F1F5">      -->
						<!-- titre du tableau  -->
						<!--  on se base sur le premier record pour déterminer le nombre de colonnes  -->
						<xsl:for-each select="record[1]">
							<xsl:apply-templates select="*" mode="colonnes"/>
						</xsl:for-each>
						<fo:table-header background-color="#195E97">
							<fo:table-row>
								<xsl:for-each select="record[1]">
									<xsl:apply-templates select="*" mode="header"/>
								</xsl:for-each>
							</fo:table-row>
						</fo:table-header>
						<!-- corps du tableau -->
						<fo:table-body>
							<!-- pour chaque enregistrement on applique la rêgle "record" -->
							<xsl:apply-templates select="record"/>
						</fo:table-body>
					</fo:table>
				</fo:flow>
			</fo:page-sequence>
		</fo:root>
	</xsl:template>
	<!-- Gestion de la tête de tableau (nb de colonnes) -->
	<xsl:template match="*" mode="colonnes">
		<xsl:choose>
			<xsl:when test="name(.) = 'CSUKFIELD'"/>
			<xsl:when test="name(.) = 'UniqueKeyValue'"/>

<!-- Colonnes de largeur spécifique -->
<!-- pour le champ Numéro (ou clé ou ENREG(DMS)) ou le champ Année -->
			<xsl:when test="name(.) = 'ENREG'">
        <fo:table-column column-width="2cm"/>
			</xsl:when>
			<xsl:when test="name(.) = 'ANNEE'">
        <fo:table-column column-width="2cm"/>
			</xsl:when>
			<xsl:when test="name(.) = 'PARAMCODE'">
        <fo:table-column column-width="2cm"/>
			</xsl:when>
			<xsl:when test="name(.) = 'USERCODE'">
        <fo:table-column column-width="2cm"/>
			</xsl:when>

<!-- Colonnes des largeur automatique -->
			<xsl:otherwise>
				<fo:table-column/>
			</xsl:otherwise>
		</xsl:choose>
	</xsl:template>
	<!-- titres du tableau  -->
	<xsl:template match="*" mode="header">
		<xsl:choose>
			<xsl:when test="name(.) = 'CSUKFIELD'"/>
			<xsl:when test="name(.) = 'UniqueKeyValue'"/>
			<xsl:otherwise>
				<fo:table-cell border-width="0.1mm" border-style="solid">
					<fo:block space-before.optimum="1pt" text-align="center" color="#CCCCFF" line-height="14pt" font-weight="bold" font-family="Helvetica">
						<xsl:value-of select="@label"/>
					</fo:block>
				</fo:table-cell>
			</xsl:otherwise>
		</xsl:choose>
	</xsl:template>
	<!-- un enregistrement ==> une ligne du tableau -->
	<xsl:template match="record">
		<fo:table-row>
			<xsl:apply-templates select="*"/>
		</fo:table-row>
	</xsl:template>
	<!-- pour chaque champ on applique la rêgle "*" -->
	<!-- un champ ==> une cellule du tableau -->
	<xsl:template match="*">
		<xsl:choose>
			<xsl:when test="name(.) = 'CSUKFIELD'"/>
			<xsl:when test="name(.) = 'UniqueKeyValue'"/>
			<xsl:otherwise>
				<fo:table-cell border-width="0.1mm" border-style="solid" padding="0.1cm 0.1cm 0.1cm 0.1cm" >
					<fo:block space-before.optimum="5pt" text-align="start" start-indent="3pt"  
                    font-size="10pt" line-height="12pt" font-family="sans-serif">
               <xsl:call-template  name="rech-remplace">
                 <xsl:with-param name="entree"><xsl:value-of select="."/></xsl:with-param>
                 <xsl:with-param name="point">.</xsl:with-param>
                 <xsl:with-param name="remp-point"> .</xsl:with-param>
                 <xsl:with-param name="sortie" />								 
              </xsl:call-template>
					</fo:block>
				</fo:table-cell>
			</xsl:otherwise>
		</xsl:choose>
	</xsl:template>
 
<!-- fonction pour remplacer une chaine de car. (ex."/") par une chaine de car. (ex. " /") -->
<!-- pour permettre le passage à la ligne des listes importantes -->
<!-- 1° chaine de car. -->
  <xsl:template  name="rech-remplace">
    <xsl:param name="entree"/>
    <xsl:param name="point"/>
    <xsl:param name="remp-point"/>
		<xsl:param name="sortie"/>
		
  	<xsl:choose>
  		<xsl:when test="$point and contains($entree,$point)">
       		<xsl:call-template name="rech-remplace">
           		<xsl:with-param name="entree" select="substring-after($entree,$point)"/>
           		<xsl:with-param name="point" select="$point"/>
           		<xsl:with-param name="remp-point" select="$remp-point"/>
           		<xsl:with-param name="sortie" select="concat($sortie,substring-before($entree,$point),$remp-point)"/>
					</xsl:call-template>
	    </xsl:when>
  		<xsl:otherwise>
       		<xsl:call-template name="rech-remplace-autre">
           		<xsl:with-param name="entree" select="concat($sortie,$entree)"/>
           		<xsl:with-param name="slash">/</xsl:with-param>
           		<xsl:with-param name="remp-slash"> /</xsl:with-param>
           		<xsl:with-param name="sortie" />
					</xsl:call-template>
   		</xsl:otherwise>
	  </xsl:choose>
  </xsl:template>

	<!-- 2° chaine de car. -->
  <xsl:template  name="rech-remplace-autre">
    <xsl:param name="entree"/>
    <xsl:param name="slash"/>
    <xsl:param name="remp-slash"/>
		<xsl:param name="sortie"/>
			
  	<xsl:choose>
  		<xsl:when test="$slash and contains($entree,$slash)">
       		<xsl:call-template name="rech-remplace-autre">
           		<xsl:with-param name="entree" select="substring-after($entree,$slash)"/>
           		<xsl:with-param name="slash" select="$slash"/>
           		<xsl:with-param name="remp-slash" select="$remp-slash"/>
           		<xsl:with-param name="sortie" select="concat($sortie,substring-before($entree,$slash),$remp-slash)"/>
					</xsl:call-template>
	    </xsl:when>
  		<xsl:otherwise>
	         <xsl:value-of select="$sortie"/>
   				 <xsl:value-of select="$entree"/>
   		</xsl:otherwise>
	  </xsl:choose>
  </xsl:template>




	<xsl:template name="totalItems">
		<xsl:param name="FieldName"/>
		<xsl:value-of select="count($FieldName)"/>
		<!-- 
	<xsl:value-of select="format-number(count($FieldName), '#.00')"/>
-->
	</xsl:template>
</xsl:stylesheet>
