<!--  HTML table specifique  -->

<xsl:template match="table[@xesEdition='true']">
	<xsl:call-template name="table_xesEdition" />
</xsl:template>

<xsl:template match="table[@xesEdition='true']" mode="PAR">
	<xsl:call-template name="table_xesEdition" />
</xsl:template>

<xsl:template match="*" mode="addParagraph">
	<xsl:apply-templates select="."  />
</xsl:template>

<xsl:template match="p|PAR"  mode="addParagraph">
	<xsl:element name="div">
		<xsl:attribute name="class">f</xsl:attribute>
		<xsl:attribute name="csNodeName">p</xsl:attribute>
		<xsl:attribute name="name">PAR</xsl:attribute>
		<xsl:attribute name="contentEditable">true</xsl:attribute>
		<xsl:copy-of select="@xesVersion" />

		<xsl:apply-templates select="*|text()" mode="addParagraph"/>
		<xsl:text disable-output-escaping="yes">&nbsp;</xsl:text>

	</xsl:element>
</xsl:template>


<xsl:template name="table_xesEdition">
	<xsl:element name="div">
		<xsl:attribute name="name">TABLE</xsl:attribute>
		<xsl:attribute name="contentEditable">false</xsl:attribute>

		<xsl:element name="table">
			<xsl:attribute name="style">height:100%;</xsl:attribute>
			<xsl:attribute name="xesEdition">true</xsl:attribute>
			<xsl:attribute name="name"><xsl:value-of select="name(.)" /></xsl:attribute>
			<xsl:attribute name="csNodeName"><xsl:value-of select="name(.)" /></xsl:attribute>
		<!--xsl:attribute name="contentEditable">false</xsl:attribute-->
			<xsl:copy-of select="@*"/>
			<xsl:element name="caption">
		<!--xsl:attribute name="contentEditable">false</xsl:attribute-->

				<xsl:element name="img">
		<!--xsl:attribute name="contentEditable">false</xsl:attribute-->
					<xsl:attribute name="src">icons/icon16/pencil.gif</xsl:attribute>
					<xsl:attribute name="alt">$T("edit")</xsl:attribute>
					<xsl:attribute name="onclick">_tableEditionShowHideButtons(this)</xsl:attribute>
				</xsl:element>
				&nbsp;
				<xsl:element name="img">
		<!--xsl:attribute name="contentEditable">false</xsl:attribute-->
					<xsl:attribute name="src">icons/icon16/delete1.gif</xsl:attribute>
					<xsl:attribute name="alt">$T("edit")</xsl:attribute>
					<xsl:attribute name="onclick">_tableEditionDelete(this)</xsl:attribute>
				</xsl:element>
			</xsl:element>
			<xsl:element name="tr">
		<!--xsl:attribute name="contentEditable">false</xsl:attribute-->
				<xsl:attribute name="name">control</xsl:attribute>
				<xsl:for-each select="*[1]/*">
					<xsl:call-template name="cellButton">
						<xsl:with-param name="curElem" select="current()"/>
						<xsl:with-param name="num"><xsl:value-of select="current()/@colspan"/></xsl:with-param>
					</xsl:call-template>
					<xsl:if test="position()= last()">
						<xsl:element name="td">
							<xsl:attribute name="name">control</xsl:attribute>
		<!--xsl:attribute name="contentEditable">false</xsl:attribute-->
							<xsl:element name="div">
								<xsl:attribute name="tableEditionButton">yes</xsl:attribute>
								<xsl:attribute name="style">display:none;border:0px;width:100%;height:100%;</xsl:attribute>
								<xsl:attribute name="tableEdition">All</xsl:attribute>
								&nbsp;
							</xsl:element>
						</xsl:element>
					</xsl:if>
				</xsl:for-each>
			</xsl:element>

			<xsl:for-each select="*">
				<xsl:attribute name="name"><xsl:value-of select="name(.)" /></xsl:attribute>
				<xsl:element name="tr">
		<!--xsl:attribute name="contentEditable">false</xsl:attribute-->
					<xsl:attribute name="style">height:100%;</xsl:attribute>
					<xsl:copy-of select="@*"/>
					<xsl:copy-of select="@_new" />
					<xsl:if test="not(@_header)">
						<xsl:attribute name="csNodeName"><xsl:value-of select="name(.)" /></xsl:attribute>
						<xsl:attribute name="name"><xsl:value-of select="name(.)" /></xsl:attribute>
					</xsl:if>
					<xsl:variable name="line"><xsl:value-of select="position()" /></xsl:variable>

					<xsl:for-each select="*">
						<xsl:element name="td">
		<!--xsl:attribute name="contentEditable">false</xsl:attribute-->
							<xsl:attribute name="style">border:1px solid lightgray;</xsl:attribute>
							<xsl:copy-of select="@*" />

							<xsl:element name="div">
		<!--xsl:attribute name="contentEditable">false</xsl:attribute-->
								<xsl:attribute name="tableEditionButton">yes</xsl:attribute>
								<xsl:attribute name="style">display:none</xsl:attribute>
								<xsl:attribute name="class">cellSplit</xsl:attribute>
								<xsl:attribute name="isButton">true</xsl:attribute>
								<xsl:element name="img">
									<xsl:attribute name="style">position:relative;float:left;text-align:left;vertical-align:top;</xsl:attribute>
									<xsl:attribute name="src">images/xmledit/mini_split.jpg</xsl:attribute>
									<xsl:attribute name="alt">$T("splitCell")</xsl:attribute>
									<xsl:attribute name="onclick">_TableSplitCell( this)</xsl:attribute>
								</xsl:element>
							</xsl:element>
							<xsl:element name="div">
		<!--xsl:attribute name="contentEditable">false</xsl:attribute-->
								<xsl:attribute name="tableEditionButton">yes</xsl:attribute>
								<xsl:attribute name="style">display:none</xsl:attribute>
								<xsl:attribute name="isButton">true</xsl:attribute>
								<xsl:attribute name="class">cellBottom</xsl:attribute>
								<xsl:element name="img">
									<xsl:attribute name="src">images/xmledit/mini_down.gif</xsl:attribute>
									<xsl:attribute name="alt">$T("mergeWithBottomCell")</xsl:attribute>
									<xsl:attribute name="onclick">_TableMergeWithBottomCell( this)</xsl:attribute>
								</xsl:element>
							</xsl:element>
							<xsl:element name="div">
		<!--xsl:attribute name="contentEditable">false</xsl:attribute-->
								<xsl:attribute name="tableEditionButton">yes</xsl:attribute>
								<xsl:attribute name="style">display:none</xsl:attribute>
								<xsl:attribute name="isButton">true</xsl:attribute>
								<xsl:attribute name="class">cellRight</xsl:attribute>
								<xsl:element name="img">
									<xsl:attribute name="style">text-align:right;vertical-align:middle;</xsl:attribute>
									<xsl:attribute name="align">right</xsl:attribute>
									<xsl:attribute name="src">images/xmledit/mini_right.jpg</xsl:attribute>
									<xsl:attribute name="alt">$T("mergeWithRightCell")</xsl:attribute>
									<xsl:attribute name="onclick">_TableMergeWithRightCell( this)</xsl:attribute>
								</xsl:element>
							</xsl:element>
							<xsl:element name="div">
								<xsl:attribute name="class">cell</xsl:attribute>
								<xsl:if test="not(@_header)">
									<xsl:attribute name="csNodeName">
										<xsl:value-of select="name(.)" />
									</xsl:attribute>
									<xsl:attribute name="name">
										<xsl:value-of select="name(.)" />
									</xsl:attribute>
								</xsl:if>
								<xsl:apply-templates select="@*"/>
								<xsl:choose>
									<xsl:when test="count(*) = 0" >
										<xsl:element name="div">
											<xsl:attribute name="class">f</xsl:attribute>
											<xsl:attribute name="csNodeName">p</xsl:attribute>
											<xsl:attribute name="name">PAR</xsl:attribute>

											<xsl:value-of select="text()"/>
											<xsl:text disable-output-escaping="yes">&nbsp;</xsl:text>

										</xsl:element>
									</xsl:when>
									<xsl:otherwise>
										<xsl:apply-templates select="text()" />
									</xsl:otherwise>
								</xsl:choose>
								<xsl:apply-templates select="*" mode="addParagraph" />
							</xsl:element>
						</xsl:element>
						<xsl:if test="position()= last()">
							<xsl:element name="td">
		<!--xsl:attribute name="contentEditable">false</xsl:attribute-->
								<xsl:if test="boolean(current()/@rowspan)">
									<xsl:attribute name="rowspan"><xsl:value-of select="current()/@rowspan"/></xsl:attribute>
								</xsl:if>
								<xsl:element name="div">
		<!--xsl:attribute name="contentEditable">false</xsl:attribute-->
									<xsl:attribute name="tableEdition">Col</xsl:attribute>
									<xsl:attribute name="tableEditionButton">yes</xsl:attribute>
									<xsl:attribute name="style">display:none;border:0px;width:100%;height:100%;</xsl:attribute>
									<xsl:element name="div">
		<!--xsl:attribute name="contentEditable">false</xsl:attribute-->
										<xsl:attribute name="style">position:relative;float:left;width:100%;text-align:center</xsl:attribute>
										<xsl:attribute name="isButton">true</xsl:attribute>
										<xsl:element name="img">
											<xsl:attribute name="src">images/xmledit/mini_delete.jpg</xsl:attribute>
											<xsl:attribute name="alt">$T("Delete this row")</xsl:attribute>
											<xsl:attribute name="onclick">_TableDeleteRow( this)</xsl:attribute>
										</xsl:element>
										&nbsp;
										<xsl:element name="img">
											<xsl:attribute name="src">images/xmledit/mini_plus.jpg</xsl:attribute>
											<xsl:attribute name="alt">$T("Insert Row before")</xsl:attribute>
											<xsl:attribute name="onclick">_TableInsertRow( this, true)</xsl:attribute>
										</xsl:element>
									</xsl:element>
								</xsl:element>
							</xsl:element>
						</xsl:if>
					</xsl:for-each>
				</xsl:element>
			</xsl:for-each>
		</xsl:element>
	</xsl:element>

	<xsl:text disable-output-escaping="yes">&nbsp;</xsl:text>

</xsl:template>

<xsl:template name="cellButton" >
	<xsl:param name="curElem" />
	<xsl:param name="num" />
	<xsl:if test="$num > 1">
		<xsl:call-template name="cellButton">
			<xsl:with-param name="num"><xsl:value-of select="$num - 1"/></xsl:with-param>
		</xsl:call-template>
	</xsl:if>

	<xsl:element name="td">
		<xsl:attribute name="style">border:0px</xsl:attribute>
		<xsl:element name="div">
			<xsl:attribute name="contentEditable">false</xsl:attribute>
			<xsl:attribute name="style">display:none;border:0px;width:100%;height:100%;</xsl:attribute>
			<xsl:attribute name="tableEdition">Column</xsl:attribute>
			<xsl:attribute name="tableEditionButton">yes</xsl:attribute>
			<xsl:attribute name="style">display:none;</xsl:attribute>
			<xsl:element name="div">
				<xsl:attribute name="contentEditable">false</xsl:attribute>
				<xsl:attribute name="style">position:relative;float:left;width:100%;text-align:center</xsl:attribute>
				<xsl:attribute name="isButton">true</xsl:attribute>
				<xsl:element name="img">
					<xsl:attribute name="src">images/xmledit/mini_delete.jpg</xsl:attribute>
					<xsl:attribute name="alt">$T("Delete this line")</xsl:attribute>
					<xsl:attribute name="onclick">_TableDeleteCol( this, "<xsl:value-of select="position()" />")</xsl:attribute>
				</xsl:element>
				&nbsp;
				<xsl:element name="img">
					<xsl:attribute name="src">images/xmledit/mini_plus.jpg</xsl:attribute>
					<xsl:attribute name="alt">$T("Insert column before")</xsl:attribute>
					<xsl:attribute name="onclick">_TableInsertCol( this)</xsl:attribute>
				</xsl:element>
			</xsl:element>
		</xsl:element>
	</xsl:element>
</xsl:template>

<!-- END HTML table specifique  -->