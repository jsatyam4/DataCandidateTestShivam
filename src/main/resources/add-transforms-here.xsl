<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
  xmlns:xs="http://www.w3.org/2001/XMLSchema"
  xmlns:xlink="http://www.w3.org/1999/xlink"
  exclude-result-prefixes="#all"
  version="2.0">
  
	<!-- use this to ensure that the the output docs end up in the target directory, upon which the tests rely -->
  <xsl:param name="output-dir"/>

  <!-- create one or several templates to satisfy the requirements -->
  <xsl:template match="*">
  	<!-- Our runner and tests use Saxon, so this is an example result document that does not satisfy the requirements -->
    <xsl:result-document href="myDir/myResult.xml" indent="true">
    </xsl:result-document>
  </xsl:template>

  
</xsl:stylesheet>
