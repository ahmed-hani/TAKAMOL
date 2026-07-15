<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
	version="1.0">


	<xsl:template match="LOG">
		<html>
  			<head>






				</head>
  				<body>

  				<script>checkPrevious("${ObjectURI}")</script>
  				<div class="events" docuri="${ObjectURI}">
  				<img class="previousStatus"  src="icons/icon16/arrow_synchro.gif"  onclick="checkPrevious('${ObjectURI}')"/>
  				<br/>
  				<span class="previousResult" cols="70" border="0"></span>
				<br/>

				<button onclick="checkAllSignatures(this)" >CheckAll</button>


				<xsl:apply-templates select="PREVIOUS_LOG" />



				<xsl:apply-templates select="EVENT_SET" />
				</div>
</body>
  </html>
	</xsl:template>


	<xsl:template match="PREVIOUS_LOG">
	</xsl:template>



	<xsl:template match="EVENT_SET">
		<xsl:for-each select="./DOCSIGN ">
			<div class="event-block">
				<xsl:attribute name="eventid">
					<xsl:value-of select="event/key" />
				</xsl:attribute>



				<span class="key">
					<xsl:value-of select="event/key" />
				</span>
				<br/>
				<table>
					<tbody>

						<tr>
							<td>
								${tr.KeyStoreName} :
							</td>
							<td>
								<xsl:value-of select="document/sign_info/keystore" />
							</td>
						</tr>
						<tr>
							<td>
								${tr.UsedAlgorithm} :
							</td>
							<td>
								<xsl:value-of select="document/sign_info/algorithm" />
							</td>
						</tr>
						<tr>
							<td>
								${tr.DocUri} :
							</td>
							<td>
								<xsl:text disable-output-escaping="yes"><![CDATA[<input readonly size="70" value="]]></xsl:text>
								<xsl:value-of select="document/docuri" />
								<xsl:text disable-output-escaping="yes"><![CDATA["/>]]></xsl:text>
							</td>
						</tr>


						<tr>
							<td>
								${tr.Signature} :
							</td>
							<td>
								<textarea cols="70" border="0" readonly="readonly">
									<xsl:value-of select="document/sign_info/signature" />
								</textarea>
								<img class="eventStatus"  src="icons/icon16/arrow_synchro.gif"  onclick="checkOneSignature(this)"/>

								<br/>

								<span name="result" cols="70" border="0"></span>

							</td>
						</tr>


					</tbody>
				</table>
			</div>
		</xsl:for-each>

	</xsl:template>




</xsl:stylesheet>