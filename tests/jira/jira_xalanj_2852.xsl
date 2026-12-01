<?xml version="1.0"?>

<!-- XALANJ-2852: <item/> in the source is in no namespace, and is copied
     (xsl:copy-of) into a result tree fragment beneath a <container> in
     urn:test. namespace-uri() of the copied item should be empty, so the
     expected output is <uri/>. Xalan returned "urn:test" instead. -->
<xsl:stylesheet version="1.0"
  xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
  xmlns:r="urn:test"
  xmlns:exsl="http://exslt.org/common"
  extension-element-prefixes="exsl"
  exclude-result-prefixes="r exsl">

<xsl:output method="xml" omit-xml-declaration="yes"/>

<xsl:variable name="v">
  <container xmlns="urn:test">
    <xsl:copy-of select="/r:root/item"/>
  </container>
</xsl:variable>

<xsl:template match="/">
  <result><uri><xsl:value-of
    select="namespace-uri(exsl:node-set($v)/*[local-name()='container']/*[1])"/></uri></result>
</xsl:template>

</xsl:stylesheet>
